package com.digixmed.pdf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * PDF 调阅服务入口。
 * <p>
 * 为重症系统（当前实现 BS / SmartCare 基线版）提供已归档表单 PDF 的 URL 调阅服务。
 * 配置文件外置于工作目录 config/ 下，切换系统类型仅需修改配置。
 */
@SpringBootApplication
@EnableFeignClients
public class PdfConsultApplication {
    public static void main(String[] args) {
        SpringApplication.run(PdfConsultApplication.class, args);
    }
}
