package cn.edu.xmu.oomall.shop.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ShopReturnNo的测试类
 */
class ShopReturnNoTest {

    @Test
    void testEnumValues() {
        // 测试枚举值是否正确定义
        assertEquals(2, ShopReturnNo.values().length);
        
        // 测试第一个枚举值
        assertEquals(ShopReturnNo.SHOP_USER_HASSHOP, ShopReturnNo.values()[0]);
        assertEquals(901, ShopReturnNo.SHOP_USER_HASSHOP.getErrNo());
        assertEquals("ReturnNo.SHOP_USER_HASSHOP", ShopReturnNo.SHOP_USER_HASSHOP.getMessage());
        assertEquals(200, ShopReturnNo.SHOP_USER_HASSHOP.getHttpStatus());
        
        // 测试第二个枚举值
        assertEquals(ShopReturnNo.SHOP_STATENOTALLOW, ShopReturnNo.values()[1]);
        assertEquals(902, ShopReturnNo.SHOP_STATENOTALLOW.getErrNo());
        assertEquals("ReturnNo.SHOP_STATENOTALLOW", ShopReturnNo.SHOP_STATENOTALLOW.getMessage());
        assertEquals(200, ShopReturnNo.SHOP_STATENOTALLOW.getHttpStatus());
    }

    @Test
    void testGetReturnNoByCode() {
        // 测试通过代码获取枚举值
        assertEquals(ShopReturnNo.SHOP_USER_HASSHOP, ShopReturnNo.getReturnNoByCode(901));
        assertEquals(ShopReturnNo.SHOP_STATENOTALLOW, ShopReturnNo.getReturnNoByCode(902));
        
        // 测试不存在的代码
        assertNull(ShopReturnNo.getReturnNoByCode(999));
    }
}