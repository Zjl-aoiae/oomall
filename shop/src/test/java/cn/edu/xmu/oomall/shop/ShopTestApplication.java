package cn.edu.xmu.oomall.shop;

import static org.mockito.Mockito.*;

import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.oomall.shop.mapper.RegionClient;
import cn.edu.xmu.oomall.shop.mapper.po.RegionPo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Primary
@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.oomall.shop"})
@EnableJpaRepositories(basePackages = "cn.edu.xmu.oomall.shop.mapper")
@EnableAutoConfiguration(exclude = {
        // 数据相关排除
        org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration.class,
        
        // 云服务相关排除
        org.springframework.cloud.client.discovery.simple.SimpleDiscoveryClientAutoConfiguration.class,
        
        // 安全相关排除
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
public class ShopTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopTestApplication.class, args);
    }

    // 使用Mockito模拟RegionClient实现，用于测试环境
    @Bean
    public RegionClient regionClient() {
        // 创建RegionClient的模拟实例
        RegionClient mockRegionClient = mock(RegionClient.class);
        
        // 设置findRegionById方法的模拟行为
        when(mockRegionClient.findRegionById(anyLong())).thenAnswer(invocation -> {
            Long id = invocation.getArgument(0);
            RegionPo regionPo = new RegionPo();
            regionPo.setId(id);
            regionPo.setName("测试区域");
            regionPo.setStatus((byte) 1);
            return new InternalReturnObject<>(regionPo);
        });
        
        // 设置retrieveParentRegionsById方法的模拟行为
        when(mockRegionClient.retrieveParentRegionsById(anyLong())).thenAnswer(invocation -> {
            Long id = invocation.getArgument(0);
            RegionPo regionPo = new RegionPo();
            regionPo.setId(id);
            regionPo.setName("测试区域");
            regionPo.setStatus((byte) 1);
            return new InternalReturnObject<>(Collections.singletonList(regionPo));
        });
        
        return mockRegionClient;
    }

    // 添加SnowFlakeIdWorker bean，用于测试环境
    @Bean
    public cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker snowFlakeIdWorker() {
        return new cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker(1L, 1L);
    }
}