package com.digixmed.pdf.pojo.domain.bs;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 归档表单配置（BS / SmartCare，configFormPrint 集合）。
 * 仅 selected 且 valid 的 formPigeonhole 项参与调阅。
 */
@Data
@Document("configFormPrint")
public class BsFormConfig {

    @Id
    private String id;

    private String deptCode;

    private List<FormPigeonhole> formPigeonhole = new ArrayList<>();
}
