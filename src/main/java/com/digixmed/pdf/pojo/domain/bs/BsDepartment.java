package com.digixmed.pdf.pojo.domain.bs;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 科室（BS / SmartCare，department 集合）。
 */
@Data
@Document("department")
public class BsDepartment {

    @Id
    private String id;

    private String code;

    private String name;
}
