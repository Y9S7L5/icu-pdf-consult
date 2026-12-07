package com.digixmed.pdf.dao;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.digixmed.pdf.pojo.domain.bs.BsPatient;
import com.digixmed.pdf.pojo.dto.PatientDTO;
import com.digixmed.pdf.utils.EntityConvertUtils;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 患者查询（BS：patient 集合）。
 * 仅实现 bs-baseline；后续接入其他系统时在此按 systemType 扩展分支。
 */
@Repository
public class PatientDao extends BaseDao {

    public PatientDTO getById(String pid) {
        return bs(pid);
    }

    public PatientDTO findOneByHisPid(String hisPid) {
        Criteria criteria = Criteria.where("hisPid").is(hisPid).and("status").ne("invalid");
        return findOneByHisPidOrMrn(criteria);
    }

    public PatientDTO findOneByMrn(String mrn) {
        Criteria criteria = Criteria.where("mrn").is(mrn).and("status").ne("invalid");
        return findOneByHisPidOrMrn(criteria);
    }

    private PatientDTO findOneByHisPidOrMrn(Criteria criteria) {
        PatientDTO result = new PatientDTO();
        List<BsPatient> bsPatients = this.mongoTemplate.find(Query.query(criteria), BsPatient.class);
        if (CollectionUtil.isEmpty(bsPatients)) {
            return result;
        }
        BsPatient bsPatient = bsPatients.get(0);
        BeanUtil.copyProperties(bsPatient, result);
        result.setDeptName(bsPatient.getDept());
        result.setDeptCode(bsPatient.getDeptCode());
        return result;
    }

    private PatientDTO bs(String pid) {
        PatientDTO result = new PatientDTO();
        BsPatient bsPatient = this.mongoTemplate.findById(pid, BsPatient.class);
        if (bsPatient == null) return result;
        BeanUtil.copyProperties(bsPatient, result);
        result.setDeptName(bsPatient.getDept());
        result.setDeptCode(bsPatient.getDeptCode());
        return result;
    }

    public List<PatientDTO> findByMrnHisPidDeptCode(String mrn, String hisPid, String deptCode) {
        Criteria criteria = new Criteria();
        if (StrUtil.isNotBlank(mrn)) {
            criteria = criteria.and("mrn").is(mrn);
        }
        if (StrUtil.isNotBlank(hisPid)) {
            criteria = criteria.and("hisPid").is(hisPid);
        }
        criteria = criteria.and("status").ne("invalid").and("deptCode").is(deptCode);
        List<BsPatient> bsPatients = this.mongoTemplate.find(Query.query(criteria), BsPatient.class);
        return EntityConvertUtils.copyList(bsPatients, PatientDTO.class);
    }
}
