package com.digixmed.pdf.config;

import cn.hutool.extra.spring.SpringUtil;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan(basePackages = {"com.digixmed.pdf", "cn.hutool.extra.spring"})
@Import({SpringUtil.class})
public class AppConfig {
}
