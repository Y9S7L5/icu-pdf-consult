package com.digixmed.pdf.dao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;

import javax.annotation.Resource;

/**
 * DAO 基类。systemType 为系统类型（当前实现 bs-baseline），
 * 后续接入其他系统时可据此在各 DAO 内扩展分支。
 */
public abstract class BaseDao {

    @Resource
    protected MongoTemplate mongoTemplate;

    @Value("${systemType}")
    protected String systemType;
}
