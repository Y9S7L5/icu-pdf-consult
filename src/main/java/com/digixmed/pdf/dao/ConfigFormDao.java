package com.digixmed.pdf.dao;

import com.digixmed.pdf.pojo.domain.bs.BsFormConfig;
import com.digixmed.pdf.pojo.domain.bs.FormPigeonhole;
import com.digixmed.pdf.pojo.dto.CodeToNameDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * 归档表单配置查询（BS：configFormPrint 集合）。
 * 仅实现 bs-baseline；后续接入其他系统时在此按 systemType 扩展分支。
 */
@Repository
public class ConfigFormDao extends BaseDao {

    private static final Logger log = LoggerFactory.getLogger(ConfigFormDao.class);

    public List<CodeToNameDTO> getFormConfig(String deptCode) {
        return bs(deptCode);
    }

    private List<CodeToNameDTO> bs(String deptCode) {
        List<CodeToNameDTO> result = new ArrayList<>();
        BsFormConfig bsFormConfig = this.mongoTemplate.findOne(Query.query(Criteria.where("deptCode").is(deptCode)), BsFormConfig.class);
        if (bsFormConfig == null) {
            log.info(deptCode + "查不到归档的配置表！");
            return new ArrayList<>();
        }
        List<FormPigeonhole> formPigeonhole = bsFormConfig.getFormPigeonhole();
        formPigeonhole.removeIf(o -> (!o.isSelected() || !o.isValid()));
        for (FormPigeonhole pigeonhole : formPigeonhole) {
            String formCode = pigeonhole.getFormCode();
            String formName = pigeonhole.getFormName();
            CodeToNameDTO codeToNameDTO = new CodeToNameDTO();
            codeToNameDTO.setCode(formCode);
            codeToNameDTO.setName(formName);
            result.add(codeToNameDTO);
        }
        log.info("formPigeonhole valid size = " + formPigeonhole.size());
        return result;
    }
}
