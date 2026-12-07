package com.digixmed.pdf.web.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用响应包装。
 */
@Data
public class R<T> implements Serializable {

    private String code;

    private String message;

    private String error;

    private T data;
}
