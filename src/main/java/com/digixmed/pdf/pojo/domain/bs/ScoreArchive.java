package com.digixmed.pdf.pojo.domain.bs;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

/**
 * 评分表归档文档（score-form「打印即归档」，SmartCare 库 customScoreArchive 集合）。
 * <p>
 * score-form 打印归档时写入：PDF 落磁盘 pdfPath（archiveDir/YYYY/MM/&lt;archiveId&gt;.pdf），
 * 本集合存元数据。取消归档仅置 status=cancelled，PDF 文件保留审计。
 */
@Data
@Document("customScoreArchive")
public class ScoreArchive {

    @Id
    private String id;

    /** 归档标识（arc+时间戳+随机，亦为 PDF 文件名） */
    private String archiveId;

    private String formCode;

    private String formName;

    private String pid;

    private String patientName;

    private String mrn;

    private String bed;

    /** 住院次数（第几次住院，与 SmartCare 患者表 hospitalTime 同义） */
    private String hospitalTime;

    /** 归档时间（score-form 以 UTC 存储，展示/过滤需 +8 转本地） */
    private Date archiveAt;

    private String archiveBy;

    /** 归档 PDF 磁盘绝对路径 */
    private String pdfPath;

    private String pdfSha256;

    private Long pdfSize;

    private Integer pdfPages;

    /** active | cancelled */
    private String status;
}
