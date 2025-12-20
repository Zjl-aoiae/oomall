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
}
