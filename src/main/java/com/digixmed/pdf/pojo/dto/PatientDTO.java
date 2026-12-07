package com.digixmed.pdf.pojo.dto;

import lombok.Data;

import java.util.Date;

/**
 * 患者调阅视图（住院次数、科室、ICU 入出时间）。
 */
@Data
public class PatientDTO {

    private String inHospitalNum;

    private String deptName;

    private String deptCode;

    private Date icuAdmissionTime;

    private Date icuDischargeTime;
}
