package cn.edu.xmu.oomall.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

// 核心注解（必须）
// 排除JPA自动配置，因为使用MyBatis
@SpringBootApplication(
    scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.oomall.service"},
    exclude = {
        HibernateJpaAutoConfiguration.class,
        JpaRepositoriesAutoConfiguration.class
    }
)
@MapperScan("cn.edu.xmu.oomall.service.mapper")
public class ServiceApplication {

    // 程序入口（必须）
    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }
}