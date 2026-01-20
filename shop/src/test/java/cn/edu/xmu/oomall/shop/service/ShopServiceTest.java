package cn.edu.xmu.oomall.shop.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.ShopDao;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShopServiceTest {

    @Mock
    private ShopDao shopDao;

    @Mock
    private RedisUtil redisUtil;

    @InjectMocks
    private ShopService shopService;

    private Shop shop;
    private UserToken userToken;

    private MockedStatic<UserContext> mockedUserContext;

    @BeforeEach
    void setUp() {
        // 创建测试数据
        shop = new Shop();
        shop.setId(1L);
        shop.setName("测试店铺");
        shop.setStatus(Shop.ONLINE);
        shop.setGmtCreate(Instant.now());
        shop.setGmtModified(Instant.now());

        // 设置shopDao
        shop.setShopDao(shopDao);

        userToken = new UserToken();
        userToken.setId(1L);
        userToken.setName("testuser");

        // 设置登录用户
        mockedUserContext = mockStatic(UserContext.class);
        mockedUserContext.when(UserContext::getLoginUser).thenReturn(userToken);
    }

    @AfterEach
    void tearDown() {
        // 关闭mock
        mockedUserContext.close();
    }

    @Test
    void findShopById() {
        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(shop);

        // 调用findShopById方法
        ShopVo shopVo = shopService.findShopById(1L);

        // 验证结果
        assertNotNull(shopVo);
        assertEquals(1L, shopVo.getId());
        assertEquals("测试店铺", shopVo.getName());
    }

    @Test
    void findShopByName() {
        // 创建Shop列表
        List<Shop> shops = new ArrayList<>();
        shops.add(shop);

        // 模拟shopDao的findByNameAndStatusIn方法
        when(shopDao.findByNameAndStatusIn("测试", List.of(Shop.ONLINE, Shop.OFFLINE), 1, 10)).thenReturn(shops);

        // 调用findShopByName方法
        List<Shop> result = shopService.findShopByName("测试", 1, 10);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("测试店铺", result.get(0).getName());
    }

    @Test
    void updateShop() {
        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(shop);

        // 模拟shopDao的update方法
        when(shopDao.update(shop)).thenReturn("S1");

        // 调用updateShop方法
        shopService.updateShop(shop);

        // 验证方法调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(shop);
        verify(redisUtil, times(1)).del("S1");
    }

    @Test
    void updateShopAbandon() {
        // 创建废弃状态的店铺
        Shop abandonShop = new Shop();
        abandonShop.setId(1L);
        abandonShop.setName("废弃店铺");
        abandonShop.setStatus(Shop.ABANDON);

        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(abandonShop);

        // 验证调用updateShop方法会抛出BusinessException
        assertThrows(BusinessException.class, () -> shopService.updateShop(abandonShop));
    }

    @Test
    void onlineShop() {
        // 创建离线状态的店铺
        Shop offlineShop = new Shop();
        offlineShop.setId(1L);
        offlineShop.setName("测试店铺");
        offlineShop.setStatus(Shop.OFFLINE);
        offlineShop.setGmtCreate(Instant.now());
        offlineShop.setGmtModified(Instant.now());
        offlineShop.setShopDao(shopDao);

        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(offlineShop);

        // 调用onlineShop方法
        shopService.onlineShop(1L);

        // 验证方法调用
        verify(shopDao, times(1)).findById(1L);
    }

    @Test
    void offlineShop() {
        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(shop);

        // 模拟shopDao的update方法，使用any()匹配器
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 调用offlineShop方法
        shopService.offlineShop(1L);

        // 验证方法调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
    }

    @Test
    void updateShopAudit() {
        // 创建新申请状态的店铺
        Shop newShop = new Shop();
        newShop.setId(1L);
        newShop.setName("测试店铺");
        newShop.setStatus(Shop.NEW);
        newShop.setGmtCreate(Instant.now());
        newShop.setGmtModified(Instant.now());
        newShop.setShopDao(shopDao);

        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(newShop);

        // 模拟shopDao的update方法，使用any()匹配器
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 调用updateShopAudit方法
        shopService.updateShopAudit(1L, true);

        // 验证方法调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
    }

    @Test
    void deleteShop() {
        // 创建离线状态的店铺
        Shop offlineShop = new Shop();
        offlineShop.setId(1L);
        offlineShop.setName("测试店铺");
        offlineShop.setStatus(Shop.OFFLINE);
        offlineShop.setGmtCreate(Instant.now());
        offlineShop.setGmtModified(Instant.now());
        offlineShop.setShopDao(shopDao);

        // 模拟shopDao的findById方法
        when(shopDao.findById(1L)).thenReturn(offlineShop);

        // 模拟shopDao的update方法，使用any()匹配器
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 调用deleteShop方法
        shopService.deleteShop(1L);

        // 验证方法调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
    }

    @Test
    void findAllShops() {
        // 创建Shop列表
        List<Shop> shops = new ArrayList<>();
        shops.add(shop);

        // 模拟shopDao的findByNameAndStatusIn方法
        when(shopDao.findByNameAndStatusIn("测试", List.of(Shop.OFFLINE, Shop.NEW, Shop.ONLINE, Shop.ABANDON), 1, 10)).thenReturn(shops);

        // 调用findAllShops方法
        List<Shop> result = shopService.findAllShops(null, "测试", 1, 10);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("测试店铺", result.get(0).getName());
    }

    @Test
    void findAllShopsWithStatus() {
        // 创建Shop列表
        List<Shop> shops = new ArrayList<>();
        shops.add(shop);

        // 模拟shopDao的findByNameAndStatusIn方法
        when(shopDao.findByNameAndStatusIn("测试", List.of(Shop.ONLINE), 1, 10)).thenReturn(shops);

        // 调用findAllShops方法
        List<Shop> result = shopService.findAllShops(Shop.ONLINE, "测试", 1, 10);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("测试店铺", result.get(0).getName());
    }
}
