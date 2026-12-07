package com.digixmed.pdf.web.controller;

import com.digixmed.pdf.pojo.dto.CodeToNameDTO;
import com.digixmed.pdf.services.OtherInfoService;
import com.digixmed.pdf.web.dto.RequestParamDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 调阅辅助接口。
 * GET /otherInfo/v             —— 系统版本
 * GET /otherInfo/getAllDept    —— 科室列表（当前患者科室排首位，末尾附"全部"）
 * GET /otherInfo/getFormConfig —— 表单清单（config/ConfigFormMap.properties 优先）
 * GET /otherInfo/getUploadedDates —— 已上传归档日期（降序）
 */
@RequestMapping({"/otherInfo"})
@RestController
@CrossOrigin
public class OtherInfoController {

    @Resource
    private OtherInfoService otherInfoService;

    @Value("${version}")
    private String systemVersion;

    @GetMapping({"/v"})
    public String getSystemVersion() {
        return this.systemVersion;
    }

    @GetMapping({"/getAllDept"})
    public List<CodeToNameDTO> getAllDept(@RequestParam(required = false) String mrn,
                                          @RequestParam(required = false) String hisPid) {
        return this.otherInfoService.getAllDept(mrn, hisPid);
    }

    @GetMapping({"/getFormConfig"})
    public List<CodeToNameDTO> getFormConfig(String deptCode) {
        return this.otherInfoService.getFormConfig(deptCode);
    }

    @GetMapping({"/getUploadedDates"})
    public List<Date> getUploadedDates(RequestParamDTO requestParamDTO) {
        return this.otherInfoService.getUploadedDates(requestParamDTO);
    }
}
