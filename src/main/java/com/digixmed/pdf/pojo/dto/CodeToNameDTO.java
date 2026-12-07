package com.digixmed.pdf.pojo.dto;

import lombok.Data;

import java.util.Objects;

/**
 * code/name 通用映射（科室、表单配置等）。
 * equals 仅按 code 判等（与原实现一致）。
 */
@Data
public class CodeToNameDTO {

    private String code;

    private String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CodeToNameDTO that = (CodeToNameDTO) o;
        return this.code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.code);
    }
}
