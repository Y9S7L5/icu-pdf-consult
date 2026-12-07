package com.digixmed.pdf.services.feign;

import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * score-form 归档 PDF 取件接口（回退通道）。
 * <p>
 * 归档 pdfPath 在本机磁盘可读时直读文件；跨机部署时回退 HTTP：
 * GET {score-archive.base-url}/api/archive/{archiveId}/pdf?inline=1
 */
@FeignClient(name = "ScoreArchive", url = "${score-archive.base-url:http://127.0.0.1:8093}")
@Lazy
public interface ScoreArchiveFeign {

    @GetMapping({"/api/archive/{archiveId}/pdf"})
    Response getPdf(@PathVariable("archiveId") String archiveId,
                    @RequestParam("inline") String inline);
}
