package com.digixmed.pdf.dao;

import com.digixmed.pdf.pojo.domain.bs.BsDepartment;
import com.digixmed.pdf.pojo.dto.CodeToNameDTO;
import com.digixmed.pdf.utils.MyCollectionUtil;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 科室查询（BS：department 集合）。
 * 仅实现 bs-baseline；后续接入其他系统时在此按 systemType 扩展分支。
 */
@Repository
public class DepartmentDao extends BaseDao {

    public List<CodeToNameDTO> findAll() {
        return bs();
    }

    private List<CodeToNameDTO> bs() {
        List<BsDepartment> bsDepartmentList = this.mongoTemplate.findAll(BsDepartment.class);
        return MyCollectionUtil.copyList(bsDepartmentList, CodeToNameDTO.class);
    }
}
