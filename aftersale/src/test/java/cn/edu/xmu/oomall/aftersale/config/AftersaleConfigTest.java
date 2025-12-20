package cn.edu.xmu.oomall.aftersale.config;

import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class AftersaleConfigTest {

    @Test
    void snowFlakeIdWorker_dataCenterTooLarge_throws() throws Exception {
        AftersaleConfig cfg = new AftersaleConfig();
        // set dataCenterId > maxDatacenterId
        Field f = AftersaleConfig.class.getDeclaredField("dataCenterId");
        f.setAccessible(true);
        f.set(cfg, SnowFlakeIdWorker.maxDatacenterId + 1);

        assertThrows(IllegalArgumentException.class, cfg::snowFlakeIdWorker);
    }

    @Test
    void snowFlakeIdWorker_valid_returnsWorker() throws Exception {
        AftersaleConfig cfg = new AftersaleConfig();
        Field f = AftersaleConfig.class.getDeclaredField("dataCenterId");
        f.setAccessible(true);
        f.set(cfg, 1L);

        // should not throw in normal environment
        assertNotNull(cfg.snowFlakeIdWorker());
    }
}
