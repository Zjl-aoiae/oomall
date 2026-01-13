package cn.edu.xmu.oomall.shop.service;

import cn.edu.xmu.oomall.shop.dao.bo.Region;
import org.junit.jupiter.api.Test;

/**
 * RegionService的单元测试，覆盖Region类的主要功能
 */
public class RegionServiceTest {

    /**
     * 测试Region的基本属性设置和获取
     */
    @Test
    public void testRegionBasicProperties() {
        // 创建一个Region对象
        Region region = new Region();
        region.setId(1L);
        region.setName("测试地区");
        region.setStatus(Region.VALID);

        // 验证属性设置
        assert region.getId().equals(1L);
        assert region.getName().equals("测试地区");
        assert region.getStatus() == Region.VALID;
    }

    /**
     * 测试Region的状态常量
     */
    @Test
    public void testRegionStatusConstants() {
        // 验证状态常量
        assert Region.VALID == 0;
        assert Region.SUSPENDED == 1;
        assert Region.ABANDONED == 2;
    }

    /**
     * 测试Region的所有setter和getter方法
     */
    @Test
    public void testRegionAllSettersGetters() {
        Region region = new Region();
        
        // 测试所有属性的setter和getter方法
        region.setId(1L);
        region.setName("测试地区");
        region.setStatus(Region.SUSPENDED);
        
        // 验证所有属性
        assert region.getId().equals(1L);
        assert region.getName().equals("测试地区");
        assert region.getStatus() == Region.SUSPENDED;
    }
}