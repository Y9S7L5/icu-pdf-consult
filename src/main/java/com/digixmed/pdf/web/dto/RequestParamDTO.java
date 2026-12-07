package com.digixmed.pdf.web.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 调阅请求参数（doConsult / icuTime / getUploadedDates 共用）。
 * pdfTime 格式 yyyy-MM-dd HH:mm。
 */
@Data
public class RequestParamDTO implements Serializable {

    private String mrn;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date pdfTime;

    private String formCode;

    private String deptCode;

    private String hisPid;

    private String inHospitalNum;

    @Override
    public String toString() {
        return "RequestParamDTO{mrn='" + this.mrn + '\'' + ", pdfTime=" +
                ((this.pdfTime == null) ? "没有日期" : (new SimpleDateFormat("yyyy-MM-dd HH:mm")).format(this.pdfTime)) +
                ", formCode='" + this.formCode + '\'' + ", deptCode='" + this.deptCode + '\'' +
                ", hisPid='" + this.hisPid + '\'' + ", inHospitalNum='" + this.inHospitalNum + '\'' + '}';
    }
}
