package com.digixmed.pdf.services.feign;

import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * SmartCare（BS 重症系统）归档 PDF 兜底接口：
 * 归档记录表未查到时，请求 SmartCare 直接拿 PDF。
 */
@FeignClient(name = "SmartCare", url = "localhost:60000")
@Lazy
public interface SmartCareFeign {

    @GetMapping({"/customNurseForm/findPdf"})
    Response findPdf(@RequestParam("mrn") String mrn,
                     @RequestParam("formCode") String formCode,
                     @RequestParam("pdfTime") Long pdfTime,
                     @RequestParam("deptCode") String deptCode,
                     @RequestParam("hisPid") String hisPid,
                     @RequestParam("inHospitalNum") String inHospitalNum);
}
