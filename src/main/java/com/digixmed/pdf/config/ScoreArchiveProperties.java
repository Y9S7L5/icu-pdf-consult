package com.digixmed.pdf.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 评分表归档调阅配置（yaml 前缀 score-archive）。
 * <p>
 * score-form「打印即归档」的 PDF 不在 GridFS，而在 customScoreArchive 集合 + 磁盘文件；
 * form-codes 中列出的 formCode 走该调阅分支，其余仍走 uploadPDFRecord/GridFS。
 */
@Component
@ConfigurationProperties(prefix = "score-archive")
public class ScoreArchiveProperties {

    /** 是否启用评分表归档调阅分支 */
    private boolean enabled = false;

    /** 走评分表归档调阅的 formCode 清单（后续在 yaml 配置） */
    private List<String> formCodes = new ArrayList<>();

    /** score-form 服务地址（归档 PDF 不在本机磁盘时回退 HTTP 取件） */
    private String baseUrl = "http://127.0.0.1:8093";

    /** 该 formCode 是否走评分表归档调阅 */
    public boolean isForm(String formCode) {
        if (!enabled || formCode == null || formCode.trim().isEmpty()) {
            return false;
        }
        return formCodes.contains(formCode.trim());
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getFormCodes() {
        return formCodes;
    }

    public void setFormCodes(List<String> formCodes) {
        this.formCodes = formCodes;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
