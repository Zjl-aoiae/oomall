//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration;
import org.springframework.boot.autoconfigure.cassandra.CassandraAutoConfiguration;
import org.springframework.boot.autoconfigure.data.cassandra.CassandraDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.cassandra.CassandraRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
// 测试环境不需要这些，已移除
// import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
// import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 售后模块测试应用
 * 用于单元测试和集成测试
 */
@ComponentScan(basePackages = {
        "cn.edu.xmu.javaee.core",
        "cn.edu.xmu.oomall.aftersale"
}, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {SpringBootApplication.class}),
        // 排除 RedisConfig 和 RedisUtil，测试环境不需要 Redis 连接
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
                cn.edu.xmu.javaee.core.config.RedisConfig.class,
                cn.edu.xmu.javaee.core.mapper.RedisUtil.class
        })
})
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
        RedisAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        CacheAutoConfiguration.class,
        CassandraAutoConfiguration.class,
        CassandraDataAutoConfiguration.class,
        CassandraRepositoriesAutoConfiguration.class,
        // 排除 Security 自动配置，测试环境不需要
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        // 排除 Spring Cloud 兼容性检查器，避免版本兼容性检查失败
        org.springframework.cloud.configuration.CompatibilityVerifierAutoConfiguration.class
        // Druid 已通过 application-test.yaml 配置禁用，不需要在这里排除
})
@EnableJpaRepositories(basePackages = "cn.edu.xmu.oomall.aftersale.mapper")
// 测试环境不需要 Feign 和 Discovery，移除以避免连接 Nacos 等外部服务
// @EnableFeignClients
// @EnableDiscoveryClient
public class AftersaleTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(AftersaleTestApplication.class, args);
    }
}

