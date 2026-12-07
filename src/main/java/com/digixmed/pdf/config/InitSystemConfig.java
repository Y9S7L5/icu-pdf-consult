package com.digixmed.pdf.config;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 科室系统初始化配置（MongoDB initSystemConfig 集合）。
 * banCiInfoList[0].banCiStartHour 用于 icuTime 入科时间的班次修正。
 */
@Document("initSystemConfig")
@Component("initSystemConfig")
public class InitSystemConfig {

    @Id
    private String id;

    @Indexed(unique = true)
    private String deptCode;

    private List<BanCiInfoConfig> banCiInfoList;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String deptCode) {
        this.deptCode = deptCode;
    }

    public List<BanCiInfoConfig> getBanCiInfoList() {
        return banCiInfoList;
    }

    public void setBanCiInfoList(List<BanCiInfoConfig> banCiInfoList) {
        this.banCiInfoList = banCiInfoList;
    }
}
