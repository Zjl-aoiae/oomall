package cn.edu.xmu.oomall.aftersale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.oomall.aftersale"})
@EnableDiscoveryClient
@EnableFeignClients // 添加这个注解以启用Feign客户端
@EnableJpaRepositories(basePackages = "cn.edu.xmu.oomall.aftersale.mapper") // 明确扫描 Repository
@EntityScan(basePackages = "cn.edu.xmu.oomall.aftersale.mapper.po") // 明确扫描 Entity
public class AftersaleApplication {
    public static void main(String[] args) {
        SpringApplication.run(AftersaleApplication.class, args);
    }
}