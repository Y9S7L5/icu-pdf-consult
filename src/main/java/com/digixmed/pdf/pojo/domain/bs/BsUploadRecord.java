package com.digixmed.pdf.pojo.domain.bs;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

/**
 * 归档 PDF 上传记录（BS / SmartCare，uploadPDFRecord 集合）。
 * pdfGridId 指向 GridFS（gridFsBucket 桶）中的 PDF 文件。
 */
@Data
@Document("uploadPDFRecord")
public class BsUploadRecord {

    @Id
    private String id;

    private String pid;

    private String hisPid;

    private String mrn;

    @Field("hospitalTime")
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

    private Boolean valid;
}
