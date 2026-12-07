package com.digixmed.pdf.pojo.dto;

import lombok.Data;

import java.util.Date;

/**
 * 归档上传记录视图。
 */
@Data
public class UploadRecordDTO {

    private String id;

    private String pid;

    private String hisPid;

    private String mrn;

    private String inHospitalNum;

    private String deptCode;

    private String title;

    private String formCode;

    private Date pdfTime;

    private String pdfGridId;

    private String creatId;

    private String creatName;

    private Date creatTime;

    private String updateId;

    private String updateName;

    private Date updateTime;

    @Override
    public String toString() {
        return "UploadRecordDTO{pdfTime=" + this.pdfTime + '}';
    }
}
