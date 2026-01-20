package cn.edu.xmu.oomall.shop.mapper.po;

import cn.edu.xmu.oomall.shop.dao.bo.Region;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegionPoTest {

    @Test
    void testRegionPoGettersAndSetters() {
        // 创建RegionPo对象
        RegionPo regionPo = new RegionPo();

        // 设置属性
        regionPo.setId(1L);
        regionPo.setName("测试地区");
        regionPo.setStatus(Region.VALID);

        // 验证getter方法
        assertEquals(1L, regionPo.getId());
        assertEquals("测试地区", regionPo.getName());
        assertEquals(Region.VALID, regionPo.getStatus());
    }

    @Test
    void testRegionPoConstructors() {
        // 测试无参构造函数
        RegionPo regionPo1 = new RegionPo();
        assertNull(regionPo1.getId());
        assertNull(regionPo1.getName());
        assertNull(regionPo1.getStatus());

        // 测试有参构造函数
        RegionPo regionPo2 = new RegionPo(1L, "测试地区", Region.VALID);
        assertEquals(1L, regionPo2.getId());
        assertEquals("测试地区", regionPo2.getName());
        assertEquals(Region.VALID, regionPo2.getStatus());
    }
}
