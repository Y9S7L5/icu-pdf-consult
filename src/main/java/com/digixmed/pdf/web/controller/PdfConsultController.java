package com.digixmed.pdf.web.controller;

import com.digixmed.pdf.services.PdfConsultService;
import com.digixmed.pdf.web.dto.RequestParamDTO;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

/**
 * PDF 调阅接口。
 * GET /pdf/doConsult —— 调阅 PDF（流式输出，响应头 totalPage）
 * POST /pdf/icuTime   —— 患者 ICU 入出时间（日期范围选择用）
 */
@RequestMapping({"/pdf"})
@RestController
@CrossOrigin
public class PdfConsultController {

    @Resource
    private PdfConsultService pdfConsultService;

    @GetMapping({"/doConsult"})
    public void doConsult(RequestParamDTO requestParam, HttpServletResponse response) {
        this.pdfConsultService.getPdf(requestParam, response);
    }

    @PostMapping({"/icuTime"})
    public List<Date> icuTime(RequestParamDTO requestParam) {
        return this.pdfConsultService.icuTime(requestParam);
    }
}
