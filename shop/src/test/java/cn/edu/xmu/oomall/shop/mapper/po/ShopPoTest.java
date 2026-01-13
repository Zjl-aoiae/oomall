package cn.edu.xmu.oomall.shop.mapper.po;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ShopPoTest {

    @Test
    void testShopPoGettersAndSetters() {
        // 创建ShopPo对象
        ShopPo shopPo = new ShopPo();

        // 设置属性
        shopPo.setId(1L);
        shopPo.setName("测试店铺");
        shopPo.setDeposit(10000L);
        shopPo.setDepositThreshold(5000L);
        shopPo.setStatus((byte) 1);
        shopPo.setCreator("testuser");
        shopPo.setModifier("admin");
        Instant now = Instant.now();
        shopPo.setGmtCreate(now);
        shopPo.setGmtModified(now);
        shopPo.setAddress("测试地址");
        shopPo.setConsignee("收货人");
        shopPo.setMobile("13800138000");
        shopPo.setFreeThreshold(100);
        shopPo.setRegionId(1L);

        // 验证getter方法
        assertEquals(1L, shopPo.getId());
        assertEquals("测试店铺", shopPo.getName());
        assertEquals(10000L, shopPo.getDeposit());
        assertEquals(5000L, shopPo.getDepositThreshold());
        assertEquals((byte) 1, shopPo.getStatus());
        assertEquals("testuser", shopPo.getCreator());
        assertEquals("admin", shopPo.getModifier());
        assertEquals(now, shopPo.getGmtCreate());
        assertEquals(now, shopPo.getGmtModified());
        assertEquals("测试地址", shopPo.getAddress());
        assertEquals("收货人", shopPo.getConsignee());
        assertEquals("13800138000", shopPo.getMobile());
        assertEquals(100, shopPo.getFreeThreshold());
        assertEquals(1L, shopPo.getRegionId());
    }

    @Test
    void testShopPoDefaultValues() {
        // 创建ShopPo对象
        ShopPo shopPo = new ShopPo();

        // 验证默认值
        assertNull(shopPo.getId());
        assertNull(shopPo.getName());
        assertNull(shopPo.getDeposit());
        assertNull(shopPo.getDepositThreshold());
        assertNull(shopPo.getStatus());
        assertNull(shopPo.getCreator());
        assertNull(shopPo.getModifier());
        assertNull(shopPo.getGmtModified());
        assertNull(shopPo.getAddress());
        assertNull(shopPo.getConsignee());
        assertNull(shopPo.getMobile());
        assertNull(shopPo.getRegionId());
    }
}
