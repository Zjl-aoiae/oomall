package cn.edu.xmu.oomall.service;

import cn.edu.xmu.oomall.service.infrastructure.openfeign.LogisticsClient;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Test configuration to provide mock OpenFeign clients during tests.
 */
@Configuration
@Profile("test")
public class TestFeignConfig {

    @Bean
    public LogisticsClient logisticsClient() {
        return Mockito.mock(LogisticsClient.class);
    }
}
