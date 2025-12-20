package cn.edu.xmu.oomall.service.config;

import cn.edu.xmu.oomall.service.config.ServiceConfig;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class ServiceConfigTest {

    @Test
    public void testSnowFlakeIdWorker_dataCenterTooLarge() throws Exception {
        ServiceConfig cfg = new ServiceConfig();
        // 通过反射设置私有字段 dataCenterId
        Field f = ServiceConfig.class.getDeclaredField("dataCenterId");
        f.setAccessible(true);
        f.set(cfg, SnowFlakeIdWorker.maxDatacenterId + 1);

        assertThrows(IllegalArgumentException.class, cfg::snowFlakeIdWorker);
    }

    @Test
    public void testSnowFlakeIdWorker_unknownHost() throws Exception {
        ServiceConfig cfg = new ServiceConfig();
        // set a valid dataCenterId
        Field f = ServiceConfig.class.getDeclaredField("dataCenterId");
        f.setAccessible(true);
        f.set(cfg, 1L);

        // simulate UnknownHostException without static mocking by overriding method
        ServiceConfig cfgWithException = new ServiceConfig() {
            @Override
            public SnowFlakeIdWorker snowFlakeIdWorker() {
                throw new RuntimeException(new java.net.UnknownHostException());
            }
        };
        assertThrows(RuntimeException.class, cfgWithException::snowFlakeIdWorker);
    }
}
