package com.digixmed.pdf.services;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.digixmed.pdf.config.ScoreArchiveProperties;
import com.digixmed.pdf.dao.ConfigFormDao;
import com.digixmed.pdf.dao.DepartmentDao;
import com.digixmed.pdf.dao.PatientDao;
import com.digixmed.pdf.dao.ScoreArchiveDao;
import com.digixmed.pdf.dao.UploadRecordDao;
import com.digixmed.pdf.pojo.dto.CodeToNameDTO;
import com.digixmed.pdf.pojo.dto.PatientDTO;
import com.digixmed.pdf.pojo.dto.UploadRecordDTO;
import com.digixmed.pdf.utils.OrderedProperties;
import com.digixmed.pdf.web.dto.RequestParamDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 调阅辅助信息服务：科室列表、表单配置、已上传日期列表。
 * <p>
 * 表单配置优先读工作目录 config/ConfigFormMap.properties（name=code），
 * 未配置时回落到 SmartCare configFormPrint 集合按科室取归档表单。
 */
@Service
public class OtherInfoService {

    private static final Logger log = LoggerFactory.getLogger(OtherInfoService.class);

    @Resource
    private DepartmentDao departmentDao;

    @Resource
    private ConfigFormDao configFormDao;

    @Resource
    private UploadRecordDao uploadRecordDao;

    @Resource
    private PatientDao patientDao;

    @Resource
    private ScoreArchiveDao scoreArchiveDao;

    @Resource
    private ScoreArchiveProperties scoreArchiveProperties;

    /** 系统类型（保留原结构；当前仅 BS，后续接入其他系统在此分支） */
    @Value("${systemType}")
    private String systemType;

    public List<CodeToNameDTO> getAllDept(String mrn, String hisPid) {
        List<CodeToNameDTO> deptList = this.departmentDao.findAll();

        PatientDTO curPatient = null;
        if (StrUtil.isNotBlank(mrn)) {
            curPatient = this.patientDao.findOneByMrn(mrn);
        }
        if (StrUtil.isNotBlank(hisPid)) {
            curPatient = this.patientDao.findOneByHisPid(hisPid);
        }
        if (curPatient != null) {
            sortByCurPatDept(deptList, curPatient);
        }

        CodeToNameDTO deptAll = new CodeToNameDTO();
        deptAll.setCode("all");
        deptAll.setName("全部");
        deptList.add(deptAll);
        return deptList;
    }

    /** 当前患者所在科室排到列表首位 */
    private void sortByCurPatDept(List<CodeToNameDTO> deptList, PatientDTO curPatient) {
        String deptCode = curPatient.getDeptCode();
        String deptName = curPatient.getDeptName();
        if (StrUtil.isBlank(deptCode) || StrUtil.isBlank(deptName)) {
            return;
        }
        CodeToNameDTO curPatDept = new CodeToNameDTO();
        curPatDept.setCode(deptCode);
        curPatDept.setName(deptName);
        int index = deptList.indexOf(curPatDept);
        if (index == -1) {
            deptList.add(0, curPatDept);
        } else if (index != 0) {
            Collections.swap(deptList, index, 0);
        }
    }

    public List<CodeToNameDTO> getFormConfig(String deptCode) {
        List<CodeToNameDTO> configMap4Properties = getConfigMap4Properties("ConfigFormMap.properties");
        log.info("ConfigFormMap.properties size = " + configMap4Properties.size());
        if (configMap4Properties.isEmpty()) {
            return this.configFormDao.getFormConfig(deptCode);
        }
        return configMap4Properties;
    }

    /** 已上传归档日期列表（降序去重） */
    public List<Date> getUploadedDates(RequestParamDTO requestParamDTO) {
        String mrn = requestParamDTO.getMrn();
        String formCode = requestParamDTO.getFormCode();
        String deptCode = requestParamDTO.getDeptCode();
        String hisPid = requestParamDTO.getHisPid();

        // 评分表归档（score-form）：customScoreArchive 无 deptCode 字段，走独立分支
        if (scoreArchiveProperties.isForm(formCode)) {
            if (StrUtil.isBlank(mrn) && StrUtil.isBlank(hisPid)) {
                return new ArrayList<>();
            }
            if (StrUtil.isBlank(mrn)) {
                mrn = scoreArchiveDao.mrnOfHisPid(hisPid);
            }
            return scoreArchiveDao.findUploadedDates(mrn, formCode);
        }

        if ((StrUtil.isBlank(mrn) && StrUtil.isBlank(hisPid)) || StrUtil.isEmpty(formCode) || StrUtil.isEmpty(deptCode)) {
            return new ArrayList<>();
        }

        List<UploadRecordDTO> uploadRecordList;
        if (StrUtil.isNotBlank(hisPid)) {
            uploadRecordList = this.uploadRecordDao.findUploadedDatesByHisPid(hisPid, formCode, deptCode);
        } else {
            uploadRecordList = this.uploadRecordDao.findUploadedDatesByMrn(mrn, formCode, deptCode);
        }

        List<Date> uploadDateList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(uploadRecordList)) {
            uploadDateList = uploadRecordList.stream()
                    .filter(u -> (u.getPdfTime() != null))
                    .map(UploadRecordDTO::getPdfTime)
                    .distinct()
                    .collect(Collectors.toList());
            uploadDateList.sort(Comparator.comparing(Date::getTime).reversed());
        }
        return uploadDateList;
    }

    /** 读取工作目录 config/ 下的 name=code 映射文件（保持插入顺序） */
    private List<CodeToNameDTO> getConfigMap4Properties(String fileName) {
        List<CodeToNameDTO> result = new ArrayList<>();

        String pathPrefix = System.getProperty("user.dir") + File.separator + "config" + File.separator;
        InputStream resourceAsStream;
        try {
            resourceAsStream = new FileInputStream(pathPrefix + fileName);
        } catch (FileNotFoundException e) {
            return result;
        }
        OrderedProperties orderedProperties = new OrderedProperties();
        try {
            orderedProperties.load(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8));
            for (String key : orderedProperties.stringPropertyNames()) {
                String value = orderedProperties.getProperty(key);
                CodeToNameDTO dto = new CodeToNameDTO();
                dto.setName(key);
                dto.setCode(value);
                result.add(dto);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }
}
