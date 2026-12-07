package com.sgcc.nxrt.pms.ocp.foundation;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 基础门户服务启动类。
 *
 * <p>Mapper 扫描限定在 {@code @Mapper} 注解的接口上，避免把普通接口误注册成 Mapper。</p>
 */
@SpringBootApplication
@EnableTransactionManagement
@MapperScan(basePackages = "com.sgcc.nxrt.pms.ocp.foundation", annotationClass = Mapper.class)
public class FoundationPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoundationPortalApplication.class, args);
    }
}
