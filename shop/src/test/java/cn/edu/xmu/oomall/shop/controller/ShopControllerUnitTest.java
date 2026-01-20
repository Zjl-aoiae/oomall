package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.controller.dto.ShopDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopModifyDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopConsigneeDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.ShopService;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ShopController的单元测试
 */
@ExtendWith(MockitoExtension.class)
class ShopControllerUnitTest {

    @Mock
    private ShopService shopService;

    @InjectMocks
    private ShopController shopController;

    @Test
    void testRetrieveShopStates() {
        // 测试retrieveShopStates方法
        ReturnObject result = shopController.retrieveShopStates();
        assertNotNull(result);
        assertEquals(0, result.getErrno());
        assertNotNull(result.getData());
        assertTrue(result.getData() instanceof List);
    }

    @Test
    void testCreateShops() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(-1L); // NOSHOP
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 创建测试数据
            ShopDto shopDto = new ShopDto();
            shopDto.setName("测试店铺");

            ShopConsigneeDto consigneeDto = new ShopConsigneeDto();
            consigneeDto.setName("收货人");
            consigneeDto.setAddress("测试地址");
            consigneeDto.setMobile("13800138000");
            consigneeDto.setRegionId(1L);
            shopDto.setConsigneeInfo(consigneeDto);

            // 模拟service层方法
            IdNameTypeVo idNameTypeVo = new IdNameTypeVo();
            idNameTypeVo.setId(1L);
            when(shopService.createShop(any(Shop.class))).thenReturn(idNameTypeVo);

            // 测试createShops方法
            ReturnObject result = shopController.createShops(shopDto);
            assertNotNull(result);
            assertEquals(1, result.getErrno()); // ReturnNo.CREATED的状态码是1
            assertNotNull(result.getData());
            assertTrue(result.getData() instanceof IdNameTypeVo);

            // 验证service方法被调用
            verify(shopService, times(1)).createShop(any(Shop.class));
        }
    }

    @Test
    void testRetrieveShops() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(100L);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 模拟service层方法
            List<Shop> shops = new ArrayList<>();
            Shop shop = new Shop();
            shop.setId(1L);
            shop.setName("测试店铺");
            shops.add(shop);
            when(shopService.findShopByName(anyString(), anyInt(), anyInt())).thenReturn(shops);

            // 测试retrieveShops方法
            ReturnObject result = shopController.retrieveShops("测试", 1, 10);
            assertNotNull(result);
            assertEquals(0, result.getErrno());
            assertNotNull(result.getData());
            assertTrue(result.getData() instanceof PageDto);

            // 验证service方法被调用
            verify(shopService, times(1)).findShopByName("测试", 1, 10);
        }
    }

    @Test
    void testFindShopById() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(100L);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 模拟service层方法
            Shop shop = new Shop();
            shop.setId(1L);
            shop.setName("测试店铺");
            shop.setGmtCreate(java.time.Instant.now());
            shop.setGmtModified(java.time.Instant.now());
            ShopVo shopVo = new ShopVo(shop);
            when(shopService.findShopById(1L)).thenReturn(shopVo);

            // 测试findShopById方法
            ReturnObject result = shopController.findShopById(1L);
            assertNotNull(result);
            assertEquals(0, result.getErrno());
            assertNotNull(result.getData());
            assertTrue(result.getData() instanceof ShopVo);

            // 验证service方法被调用
            verify(shopService, times(1)).findShopById(1L);
        }
    }

    @Test
    void testUpdateShop() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(100L);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 创建测试数据
            ShopModifyDto shopModifyDto = new ShopModifyDto();

            ShopConsigneeDto consigneeDto = new ShopConsigneeDto();
            consigneeDto.setName("新收货人");
            consigneeDto.setAddress("新地址");
            consigneeDto.setMobile("13900139000");
            consigneeDto.setRegionId(1L);
            shopModifyDto.setConsigneeInfo(consigneeDto);

            // 模拟service层方法
            doNothing().when(shopService).updateShop(any(Shop.class));

            // 创建模拟的UserToken
            UserToken userToken = new UserToken();
            userToken.setId(1L);
            userToken.setName("testuser");
            
            // 测试updateShop方法
            ReturnObject result = shopController.updateShop(1L, shopModifyDto, userToken);
            assertNotNull(result);
            assertEquals(0, result.getErrno());

            // 验证service方法被调用
            verify(shopService, times(1)).updateShop(any(Shop.class));
        }
    }

    @Test
    void testDeleteShop() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(100L);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 模拟service层方法
            doNothing().when(shopService).deleteShop(1L);

            // 测试deleteShop方法
            ReturnObject result = shopController.deleteShop(1L);
            assertNotNull(result);
            assertEquals(0, result.getErrno());

            // 验证service方法被调用
            verify(shopService, times(1)).deleteShop(1L);
        }
    }

    @Test
    void testUpdateShopOnline() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(100L);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 模拟service层方法
            doNothing().when(shopService).onlineShop(1L);

            // 测试updateShopOnline方法
            ReturnObject result = shopController.updateShopOnline(1L);
            assertNotNull(result);
            assertEquals(0, result.getErrno());

            // 验证service方法被调用
            verify(shopService, times(1)).onlineShop(1L);
        }
    }

    @Test
    void testUpdateShopOffline() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(100L);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 模拟service层方法
            doNothing().when(shopService).offlineShop(1L);

            // 测试updateShopOffline方法
            ReturnObject result = shopController.updateShopOffline(1L);
            assertNotNull(result);
            assertEquals(0, result.getErrno());

            // 验证service方法被调用
            verify(shopService, times(1)).offlineShop(1L);
        }
    }
}