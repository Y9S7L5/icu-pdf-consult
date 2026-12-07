package com.digixmed.pdf.dao;

import cn.hutool.core.collection.CollectionUtil;
import com.digixmed.pdf.pojo.domain.bs.BsUploadRecord;
import com.digixmed.pdf.pojo.dto.UploadRecordDTO;
import com.digixmed.pdf.utils.MyCollectionUtil;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 归档上传记录查询（BS：uploadPDFRecord 集合）。
 * 仅实现 bs-baseline；后续接入其他系统时在此按 systemType 扩展分支。
 */
@Repository
public class UploadRecordDao extends BaseDao {

    public List<UploadRecordDTO> findRecordByMrn(String deptCode, String mrn, String formCode, Date pdfTime) {
        List<UploadRecordDTO> results = new ArrayList<>();
        Criteria cr = Criteria.where("mrn").is(mrn);
        if (!"all".equals(deptCode)) cr.and("deptCode").is(deptCode);
        cr.and("formCode").is(formCode);
        if (pdfTime != null) {
            cr.and("pdfTime").is(pdfTime);
        }
        List<BsUploadRecord> uploadRecordList = this.mongoTemplate.find(Query.query(cr), BsUploadRecord.class);
        if (CollectionUtil.isNotEmpty(uploadRecordList)) {
            uploadRecordList.forEach(bu -> {
                UploadRecordDTO uploadRecordDTO = new UploadRecordDTO();
                org.springframework.beans.BeanUtils.copyProperties(bu, uploadRecordDTO);
                results.add(uploadRecordDTO);
            });
        }
        return results;
    }

    public List<UploadRecordDTO> findRecordByHisPid(String deptCode, String hisPid, String formCode, Date pdfTime) {
        List<UploadRecordDTO> results = new ArrayList<>();
        Criteria cr = Criteria.where("hisPid").is(hisPid);
        cr.and("formCode").is(formCode);
        if (!"all".equals(deptCode)) cr.and("deptCode").is(deptCode);
        if (pdfTime != null) {
            cr.and("pdfTime").is(pdfTime);
        }
        List<BsUploadRecord> uploadRecordList = this.mongoTemplate.find(Query.query(cr), BsUploadRecord.class);
        if (CollectionUtil.isNotEmpty(uploadRecordList)) {
            uploadRecordList.forEach(bu -> {
                UploadRecordDTO uploadRecordDTO = new UploadRecordDTO();
                org.springframework.beans.BeanUtils.copyProperties(bu, uploadRecordDTO);
                results.add(uploadRecordDTO);
            });
        }
        return results;
    }

    public List<UploadRecordDTO> findUploadedDatesByMrn(String mrn, String formCode, String deptCode) {
        Criteria cr = Criteria.where("mrn").is(mrn);
        if (!"all".equals(deptCode)) cr.and("deptCode").is(deptCode);
        cr.and("formCode").is(formCode);
        List<BsUploadRecord> uploadRecordList = this.mongoTemplate.find(Query.query(cr), BsUploadRecord.class);
        return MyCollectionUtil.copyList(uploadRecordList, UploadRecordDTO.class);
    }

    public List<UploadRecordDTO> findUploadedDatesByHisPid(String hisPid, String formCode, String deptCode) {
        Criteria cr = Criteria.where("hisPid").is(hisPid);
        if (!"all".equals(deptCode)) cr.and("deptCode").is(deptCode);
        cr.and("formCode").is(formCode);
        List<BsUploadRecord> uploadRecordList = this.mongoTemplate.find(Query.query(cr), BsUploadRecord.class);
        return MyCollectionUtil.copyList(uploadRecordList, UploadRecordDTO.class);
    }
}
