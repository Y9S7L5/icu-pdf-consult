package com.digixmed.pdf.pojo.domain.bs;

import lombok.Data;

/**
 * 归档表单项（configFormPrint.formPigeonhole 内嵌结构）。
 */
@Data
public class FormPigeonhole {

    private String formCode;

    private String formName;

    private boolean selected;

    private boolean valid;
}
