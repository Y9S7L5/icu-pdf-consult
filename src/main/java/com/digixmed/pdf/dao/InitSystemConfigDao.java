package com.digixmed.pdf.dao;

import cn.hutool.core.collection.CollUtil;
import com.digixmed.pdf.config.BanCiInfoConfig;
import com.digixmed.pdf.config.InitSystemConfig;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 科室班次配置查询（initSystemConfig 集合）。
 */
@Repository
public class InitSystemConfigDao extends BaseDao {

    public int getBanCiStartHour(String deptCode) {
        Criteria criteria = Criteria.where("deptCode").is(deptCode);
        InitSystemConfig initSystemConfig = this.mongoTemplate.findOne(Query.query(criteria), InitSystemConfig.class);
        if (initSystemConfig == null) return 8;
        List<BanCiInfoConfig> banCiInfoList = initSystemConfig.getBanCiInfoList();
        if (CollUtil.isEmpty(banCiInfoList)) return 8;
        return banCiInfoList.get(0).getBanCiStartHour();
    }
}
