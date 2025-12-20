//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service;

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
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 服务模块测试应用
 * 用于单元测试和集成测试
 */
@ComponentScan(basePackages = {
        "cn.edu.xmu.javaee.core",
        "cn.edu.xmu.oomall.service"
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
})
@EnableJpaRepositories(basePackages = "cn.edu.xmu.oomall.service.mapper")
public class ServiceTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceTestApplication.class, args);
    }
}

