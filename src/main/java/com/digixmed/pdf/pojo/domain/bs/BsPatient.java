package com.digixmed.pdf.pojo.domain.bs;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 重症患者（BS / SmartCare，patient 集合）。
 */
@Data
@Document("patient")
public class BsPatient {

    @Id
    private String id;

    @Indexed
    private String hisPid;

    private String patientId;

    private String mrn;

    private Date createdTime;

    private Date admissionTime;

    private String admissionDiagnosis;

    private String name;

    private String height;

    private Date birthday;

    private String nativePlace;

    private String weight;

    private String documentType;

    private String occupation;

    private String homePhone;

    private String gender;

    private String maritalStatus;

    private String address;

    private String bloodType;

    private String bloodRH;

    private String nation;

    private String pastHistory;

    private String allergic;

    private String contactsName;

    private String contactRelationship;

    private String contactPhone;

    private String contactAddress;

    private String settlementMethod;

    @Field("hospitalTime")
    private String inHospitalNum;

    private String oneMonthWeight;

    private String twoMonthWeight;

    private String threeMonthWeight;

    private String diet;

    private String isolation;

    private String position;

    private String hisBed;

    private Date bedTime;

    private String status;

    private Date icuAdmissionTime;

    private String admissionSource;

    private String admissionSourceCode;

    private String admissionPlan;

    private String clinicalDiagnosis;

    private Date clinicalDiagnosisTime;

    private List<String> clinicalDiagnosisCodeList;

    private String insuranceType;

    private String insuranceNumber;

    private String hospitalNumber;

    private String dept;

    @Indexed
    private String deptCode;

    private String idCard;

    private String tel;

    private String operation;

    private Date operationTime;

    private String vip;

    private String chiefComplaint;

    private String bedDoctorId;

    private String bedDoctor;

    private String bedPhysician;

    private String treatedDoctorId;

    private String treatedDoctor;

    private String admissionType;

    private String illnessLevel;

    private String nursingLevel;

    private String responsibleNurse;

    private String diagnosisType;

    private String manual;

    private String dischargedType;

    private String dischargedDepartment;

    private String dischargedDepartmentCode;

    private Date icuDischargeTime;

    private String dischargedDiagnosis;

    private List<String> dischargedDiagnosisIcd = new ArrayList<>();

    private Date deathTime;

    private Date dischargeTime;

    private Boolean merge;

    private String idType;

    private String contactsPhone;

    private String contactsRelation;

    private String operationsNumber;

    private String icuOrderNumber;

    private String editInICUAccountId;

    private Date editInICUTime;

    private Boolean allowReturn;
}
