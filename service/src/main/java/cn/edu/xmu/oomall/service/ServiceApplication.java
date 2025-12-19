package cn.edu.xmu.oomall.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 核心注解（必须）
@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.oomall.service"})
@MapperScan("cn.edu.xmu.oomall.service.mapper")
public class ServiceApplication {

    // 程序入口（必须）
    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }
}