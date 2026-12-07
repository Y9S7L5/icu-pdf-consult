package com.digixmed.pdf.services;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import com.digixmed.pdf.config.ScoreArchiveProperties;
import com.digixmed.pdf.dao.GridFsDao;
import com.digixmed.pdf.dao.InitSystemConfigDao;
import com.digixmed.pdf.dao.PatientDao;
import com.digixmed.pdf.dao.ScoreArchiveDao;
import com.digixmed.pdf.dao.UploadRecordDao;
import com.digixmed.pdf.pojo.domain.bs.ScoreArchive;
import com.digixmed.pdf.pojo.dto.PatientDTO;
import com.digixmed.pdf.pojo.dto.UploadRecordDTO;
import com.digixmed.pdf.services.feign.ScoreArchiveFeign;
import com.digixmed.pdf.services.feign.SmartCareFeign;
import com.digixmed.pdf.utils.DateConstant;
import com.digixmed.pdf.web.dto.RequestParamDTO;
import feign.Response;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * PDF 调阅核心服务。
 * <p>
 * 调阅链路（BS）：uploadPDFRecord 查归档记录 -> GridFS（gridFsBucket）取 PDF
 * -> 多份按 pdfTime 排序后 PDFBox 合并 -> 输出（响应头 totalPage）。
 * 归档表无记录时兜底请求 SmartCare（customNurseForm/findPdf）。
 */
@Service
public class PdfConsultService {

    private static final Logger log = LoggerFactory.getLogger(PdfConsultService.class);

    @Resource
    private UploadRecordDao uploadRecordDao;

    @Resource
    private PatientDao patientDao;

    @Resource
    private GridFsDao gridFsDao;

    @Value("${systemType}")
    private String systemType;

    @Resource
    private SmartCareFeign smartCareFeign;

    @Resource
    private InitSystemConfigDao initSystemConfigDao;

    @Resource
    private ScoreArchiveDao scoreArchiveDao;

    @Resource
    private ScoreArchiveProperties scoreArchiveProperties;

    @Resource
    private ScoreArchiveFeign scoreArchiveFeign;

    public void getPdf(RequestParamDTO requestParam, HttpServletResponse response) {
        String mrn = requestParam.getMrn();
        String formCode = requestParam.getFormCode();
        Date pdfTime = requestParam.getPdfTime();
        String deptCode = requestParam.getDeptCode();
        String hisPid = requestParam.getHisPid();
        String inHospitalNum = requestParam.getInHospitalNum();

        // 评分表归档（score-form 打印即归档）：customScoreArchive + 磁盘 PDF，走独立调阅分支
        if (scoreArchiveProperties.isForm(formCode)) {
            getPdfFromScoreArchive(requestParam, response);
            return;
        }

        List<UploadRecordDTO> uploadRecordDTOList;
        if (StrUtil.isNotBlank(hisPid)) {
            uploadRecordDTOList = this.uploadRecordDao.findRecordByHisPid(deptCode, hisPid, formCode, pdfTime);
        } else {
            uploadRecordDTOList = this.uploadRecordDao.findRecordByMrn(deptCode, mrn, formCode, pdfTime);
        }

        if (StrUtil.isNotBlank(inHospitalNum)) {
            uploadRecordDTOList.removeIf(u -> {
                String pid = u.getPid();
                PatientDTO patient = this.patientDao.getById(pid);
                String hospitalNum = patient.getInHospitalNum();
                response.setHeader("pid", pid);
                return !inHospitalNum.equals(hospitalNum);
            });
        }

        if (uploadRecordDTOList.isEmpty()) {
            // 归档记录表无数据：请求 SmartCare 兜底拿 pdf（仅 BS）
            if ("bs-baseline".equals(this.systemType)) {
                if (null == pdfTime || (StrUtil.isBlank(mrn) && StrUtil.isBlank(hisPid))
                        || StrUtil.isBlank(deptCode) || StrUtil.isBlank(formCode)) {
                    return;
                }
                log.info("请求SmartCare拿pdf");
                log.info(requestParam.toString());
                Response feignPdf = this.smartCareFeign.findPdf(mrn, formCode,
                        Long.valueOf(pdfTime.getTime()), deptCode, hisPid, inHospitalNum);
                try {
                    archiveFileDownLoad(response, feignPdf);
                } catch (Exception e) {
                    log.error(e.getMessage());
                }
            }
            return;
        }

        for (UploadRecordDTO uploadRecordDTO : uploadRecordDTOList) {
            log.info("查出来的数据 = " + uploadRecordDTO.toString());
        }
        List<String> pdfgridIds = uploadRecordDTOList.stream()
                .sorted(Comparator.comparing(UploadRecordDTO::getPdfTime))
                .map(UploadRecordDTO::getPdfGridId)
                .distinct()
                .collect(Collectors.toList());
        if (pdfgridIds.size() == 1) {
            getStreamByGridFsId(response, pdfgridIds.get(0));
        } else {
            getStreamByGridFsId(response, pdfgridIds);
        }
    }

    /**
     * 评分表归档调阅（score-form「打印即归档」）。
     * <p>
     * 查 customScoreArchive（active）：mrn + formCode [+ hospitalTime=inHospitalNum] [+ 归档日期=pdfTime]；
     * 单份读磁盘 pdfPath 直出，多份按 archiveAt 升序 PDFBox 合并；
     * pdfPath 本机不可读（跨机部署）时回退 score-form HTTP 取件接口。
     * 无记录即静默返回（评分表归档无 SmartCare 兜底）。
     */
    private void getPdfFromScoreArchive(RequestParamDTO requestParam, HttpServletResponse response) {
        String formCode = requestParam.getFormCode();
        String mrn = requestParam.getMrn();
        String hisPid = requestParam.getHisPid();
        Date pdfTime = requestParam.getPdfTime();
        String inHospitalNum = requestParam.getInHospitalNum();

        // 归档集合只存 mrn：只传 hisPid 时先反查
        if (StrUtil.isBlank(mrn) && StrUtil.isNotBlank(hisPid)) {
            mrn = scoreArchiveDao.mrnOfHisPid(hisPid);
        }
        if (StrUtil.isBlank(mrn)) {
            log.info("评分表归档调阅缺少 mrn/hisPid: {}", requestParam);
            return;
        }

        List<ScoreArchive> archives = scoreArchiveDao.findActive(mrn, formCode, inHospitalNum, pdfTime);
        if (archives.isEmpty()) {
            log.info("评分表归档无记录: mrn={}, formCode={}, pdfTime={}", mrn, formCode, pdfTime);
            return;
        }
        for (ScoreArchive a : archives) {
            log.info("评分表归档 = archiveId={}, archiveAt={}, pdfPath={}",
                    a.getArchiveId(), a.getArchiveAt(), a.getPdfPath());
        }

        if (archives.size() == 1) {
            InputStream in = openScoreArchiveStream(archives.get(0));
            if (in == null) {
                log.error("评分表归档 PDF 打开失败: archiveId={}", archives.get(0).getArchiveId());
                return;
            }
            writeFileToRes(in, response);
            return;
        }
        // 多份按 archiveAt 升序合并（列表已排序）
        PDFMergerUtility pdfMerger = new PDFMergerUtility();
        for (ScoreArchive a : archives) {
            InputStream in = openScoreArchiveStream(a);
            if (in != null) {
                pdfMerger.addSource(in);
            }
        }
        ByteArrayOutputStream merged = new ByteArrayOutputStream();
        pdfMerger.setDestinationStream(merged);
        try {
            pdfMerger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
            writeFileToRes(new ByteArrayInputStream(merged.toByteArray()), response);
        } catch (IOException e) {
            log.error("评分表归档 PDF 合并失败", e);
        }
    }

    /**
     * 打开归档 PDF 流：优先读本机磁盘 pdfPath；不可读则回退 score-form HTTP 取件。
     */
    private InputStream openScoreArchiveStream(ScoreArchive archive) {
        String pdfPath = archive.getPdfPath();
        if (StrUtil.isNotBlank(pdfPath)) {
            java.io.File file = new java.io.File(pdfPath);
            if (file.isFile()) {
                try {
                    return new java.io.FileInputStream(file);
                } catch (IOException e) {
                    log.error("读取归档文件失败: {}", pdfPath, e);
                }
            }
        }
        // 回退：HTTP 取件（跨机部署 / 文件被清理）
        try {
            log.info("回退 score-form HTTP 取件: archiveId={}", archive.getArchiveId());
            Response feignPdf = scoreArchiveFeign.getPdf(archive.getArchiveId(), "1");
            if (feignPdf == null || feignPdf.body() == null) {
                log.error("score-form 取件返回空: archiveId={}", archive.getArchiveId());
                return null;
            }
            return feignPdf.body().asInputStream();
        } catch (Exception e) {
            log.error("score-form HTTP 取件失败: archiveId={}", archive.getArchiveId(), e);
            return null;
        }
    }

    private void getStreamByGridFsId(HttpServletResponse response, List<String> gridFsIds) {
        Map<String, InputStream> fileByIdIn = this.gridFsDao.getFileByIdIn(gridFsIds);
        if (fileByIdIn == null) return;
        PDFMergerUtility pdfMerger = new PDFMergerUtility();
        for (String gridFsId : gridFsIds) {
            InputStream inputStream = fileByIdIn.get(gridFsId);
            pdfMerger.addSource(inputStream);
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        pdfMerger.setDestinationStream(outputStream);
        try {
            pdfMerger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
            writeFileToRes(new ByteArrayInputStream(outputStream.toByteArray()), response);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void getStreamByGridFsId(HttpServletResponse response, String gridFsId) {
        if (gridFsId == null) return;
        InputStream inputStream = this.gridFsDao.getFileInputStreamById(gridFsId);
        if (Objects.isNull(inputStream)) return;
        writeFileToRes(inputStream, response);
    }

    private void writeFileToRes(InputStream inputStream, HttpServletResponse response) {
        ServletOutputStream servletOutputStream = null;
        try {
            byte[] bytes = IoUtil.readBytes(inputStream);
            PDDocument pdDocument = PDDocument.load(bytes);
            int totalPage = pdDocument.getNumberOfPages();
            StringBuilder exposeHeaders = new StringBuilder("Cache-Control,Content-Language,Content-Type,Expires,Last-Modified,Date");
            response.addHeader("totalPage", totalPage + "");
            exposeHeaders.append(",").append("totalPage");

            response.setHeader("Access-Control-Expose-Headers", exposeHeaders.toString());
            servletOutputStream = response.getOutputStream();
            servletOutputStream.write(bytes);
            pdDocument.close();
        } catch (Exception ex) {
            log.error("downloadPdf", ex);
        } finally {
            IoUtil.flush(servletOutputStream);
            IoUtil.close(inputStream);
            IoUtil.close(servletOutputStream);
        }
    }

    private void archiveFileDownLoad(HttpServletResponse servletResponse, Response response) {
        try {
            InputStream inputStream = response.body().asInputStream();
            if (Objects.isNull(inputStream)) {
                log.info("pdf为空！");
                return;
            }
            writeFileToRes(inputStream, servletResponse);
        } catch (Exception ex) {
            log.error("downloadPdf", ex);
        }
    }

    /**
     * 患者 ICU 入出时间（前端日期范围选择用）。
     * 入科时间按班次起点修正：早于班次起点小时数则归前一天，再清零时分秒。
     */
    public List<Date> icuTime(RequestParamDTO requestParam) {
        String mrn = requestParam.getMrn();
        String deptCode = requestParam.getDeptCode();
        String hisPid = requestParam.getHisPid();
        List<PatientDTO> patientDTOList = this.patientDao.findByMrnHisPidDeptCode(mrn, hisPid, deptCode);
        patientDTOList.sort(Comparator.comparing(PatientDTO::getIcuAdmissionTime));
        List<Date> resultDateList = new ArrayList<>();
        if (CollectionUtil.isEmpty(patientDTOList)) return resultDateList;

        Date date1 = patientDTOList.get(0).getIcuAdmissionTime();
        PatientDTO patientDTO = patientDTOList.get(patientDTOList.size() - 1);
        Date icuDischargeTime = patientDTO.getIcuDischargeTime();
        if (null == icuDischargeTime) icuDischargeTime = new Date();
        resultDateList.add(date1);
        resultDateList.add(icuDischargeTime);

        Date icuAdmissionTime = resultDateList.get(0);
        int startHour = this.initSystemConfigDao.getBanCiStartHour(deptCode);
        if (DateConstant.getHourFlag(icuAdmissionTime) < startHour) {
            icuAdmissionTime = DateConstant.getDate8AddDay(icuAdmissionTime, -1);
        }
        icuAdmissionTime = DateConstant.getDateClearHMS(icuAdmissionTime);
        resultDateList.set(0, icuAdmissionTime);
        return resultDateList;
    }
}
