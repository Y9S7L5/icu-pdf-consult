package com.digixmed.pdf.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

/**
 * GridFS 配置：归档 PDF 文件桶（BS 默认 pdf）。
 */
@Configuration
public class GridFsConfig {

    @Value("${gridFsBucket}")
    private String gridFsBucket;

    @Bean(name = {"gridFsPdfTemplate"})
    public GridFsTemplate gridFsPdfTemplate(MongoDatabaseFactory dbFactory, MongoConverter converter) {
        return new GridFsTemplate(dbFactory, converter, this.gridFsBucket);
    }
}
