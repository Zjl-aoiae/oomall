package cn.edu.xmu.oomall.shop.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.ShopDao;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.model.ShopReturnNo;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ShopService 单元测试类
 */
class ShopServiceTest {

    @Mock
    private ShopDao shopDao;

    @Mock
    private RedisUtil redisUtil;

    @InjectMocks
    private ShopService shopService;

    private UserToken userToken;
    private UserToken adminToken;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userToken = UserToken.builder()
                .id(1L)
                .name("testUser")
                .departId(1L)
                .expireTime(Instant.now().plusSeconds(3600))
                .userLevel(1)
                .build();
        adminToken = UserToken.builder()
                .id(2L)
                .name("admin")
                .departId(0L)
                .expireTime(Instant.now().plusSeconds(3600))
                .userLevel(1)
                .build();
    }

    /* createShop 测试 */

    @Test
    void testCreateShopSuccess() {
        // 准备测试数据
        UserContext.setLoginUser(userToken);
        Shop shop = new Shop();
        shop.setName("测试商铺");

        Shop savedShop = new Shop();
        savedShop.setId(1L);
        savedShop.setName("测试商铺");

        // Mock 方法
        when(shopDao.retrieveByCreator(anyString(), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(shopDao.insert(any(Shop.class))).thenReturn(savedShop);

        // 执行测试
        IdNameTypeVo result = shopService.createShop(shop);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试商铺", result.getName());

        // 验证调用
        verify(shopDao, times(1)).retrieveByCreator(anyString(), anyInt(), anyInt());
        verify(shopDao, times(1)).insert(any(Shop.class));
    }

    @Test
    void testCreateShopWhenUserAlreadyHasShop() {
        // 准备测试数据
        UserContext.setLoginUser(userToken);
        Shop shop = new Shop();
        shop.setName("测试商铺");

        Shop existingShop = new Shop();
        existingShop.setId(2L);
        List<Shop> existingShops = new ArrayList<>();
        existingShops.add(existingShop);

        // Mock 方法
        when(shopDao.retrieveByCreator(anyString(), anyInt(), anyInt())).thenReturn(existingShops);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shopService.createShop(shop);
        });

        assertEquals(ShopReturnNo.SHOP_USER_HASSHOP, exception.getErrno());

        // 验证没有调用 insert
        verify(shopDao, times(0)).insert(any(Shop.class));
    }

    /* findShopById 测试 */

    @Test
    void testFindShopById() {
        // 准备测试数据
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setName("测试商铺");

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(shop);

        // 执行测试
        ShopVo result = shopService.findShopById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试商铺", result.getName());

        // 验证调用
        verify(shopDao, times(1)).findById(1L);
    }

    /* findShopByName 测试 */

    @Test
    void testFindShopByName() {
        // 准备测试数据
        List<Shop> shops = new ArrayList<>();
        Shop shop1 = new Shop();
        shop1.setId(1L);
        shop1.setName("OOMALL自营商铺");
        shop1.setStatus(Shop.ONLINE);
        shops.add(shop1);

        // Mock 方法
        when(shopDao.findByNameAndStatusIn(anyString(), anyList(), anyInt(), anyInt())).thenReturn(shops);

        // 执行测试
        PageInfo<IdNameTypeVo> result = shopService.findShopByName("OOMALL", 1, 10);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertEquals(1, result.getContent().size());
        assertEquals("OOMALL自营商铺", result.getContent().get(0).getName());
        assertEquals(1, result.getNumber());
        assertEquals(10, result.getSize());

        // 验证调用
        verify(shopDao, times(1)).findByNameAndStatusIn(anyString(), anyList(), anyInt(), anyInt());
    }

    /* updateShop 测试 */

    @Test
    void testUpdateShopSuccess() {
        // 准备测试数据
        UserContext.setLoginUser(userToken);
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setName("更新后的商铺");

        Shop oldShop = new Shop();
        oldShop.setId(1L);
        oldShop.setStatus(Shop.OFFLINE);

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(oldShop);
        when(shopDao.update(any(Shop.class))).thenReturn("S1");
        doNothing().when(redisUtil).del(anyString());

        // 执行测试
        assertDoesNotThrow(() -> shopService.updateShop(shop));

        // 验证调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
        verify(redisUtil, times(1)).del(anyString());
    }

    @Test
    void testUpdateShopWhenStatusIsAbandon() {
        // 准备测试数据
        Shop shop = new Shop();
        shop.setId(1L);

        Shop oldShop = new Shop();
        oldShop.setId(1L);
        oldShop.setStatus(Shop.ABANDON);

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(oldShop);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shopService.updateShop(shop);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());

        // 验证没有调用 update
        verify(shopDao, times(0)).update(any(Shop.class));
    }

    /* updateShopAudit 测试 */

    @Test
    void testUpdateShopAuditRejected() {
        // 准备测试数据 - 拒绝审核，不应该调用任何 DAO 方法

        // 执行测试
        assertDoesNotThrow(() -> shopService.updateShopAudit(1L, false));

        // 验证没有调用 findById
        verify(shopDao, times(0)).findById(anyLong());
    }

    /* findAllShops 测试 */

    @Test
    void testFindAllShopsWithoutStatusFilter() {
        // 准备测试数据
        List<Shop> shops = new ArrayList<>();
        Shop shop1 = new Shop();
        shop1.setId(1L);
        shop1.setName("商铺1");
        shop1.setStatus(Shop.ONLINE);
        shops.add(shop1);

        // Mock 方法
        when(shopDao.findByNameAndStatusIn(anyString(), anyList(), anyInt(), anyInt())).thenReturn(shops);

        // 执行测试 - 不传状态参数
        PageInfo<IdNameTypeVo> result = shopService.findAllShops(null, "商铺", 1, 10);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertEquals(1, result.getContent().size());

        // 验证调用 - 应该查询所有状态
        verify(shopDao, times(1)).findByNameAndStatusIn(anyString(), anyList(), anyInt(), anyInt());
    }

    @Test
    void testFindAllShopsWithStatusFilter() {
        // 准备测试数据
        List<Shop> shops = new ArrayList<>();
        Shop shop1 = new Shop();
        shop1.setId(1L);
        shop1.setName("商铺1");
        shop1.setStatus(Shop.ONLINE);
        shops.add(shop1);

        // Mock 方法
        when(shopDao.findByNameAndStatusIn(anyString(), anyList(), anyInt(), anyInt())).thenReturn(shops);

        // 执行测试 - 传状态参数
        PageInfo<IdNameTypeVo> result = shopService.findAllShops(Shop.ONLINE, "商铺", 1, 10);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getContent());
        assertEquals(1, result.getContent().size());

        // 验证调用
        verify(shopDao, times(1)).findByNameAndStatusIn(anyString(), anyList(), anyInt(), anyInt());
    }
    @Test
    void testUpdateShopAuditApproved() {
        // 准备测试数据
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.NEW);
        shop.setName("待审核商铺");
        shop.setShopDao(shopDao); // Inject mock DAO

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(shop);
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 执行测试
        assertDoesNotThrow(() -> shopService.updateShopAudit(1L, true));

        // 验证调用
        verify(shopDao, times(1)).findById(1L);
        // Verify update was called (via shop.changeStatus)
        verify(shopDao, times(1)).update(any(Shop.class));
    }

    /* onlineShop 测试 */
    @Test
    void testOnlineShopSuccess() {
        // 准备测试数据
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.OFFLINE);
        shop.setShopDao(shopDao);

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(shop);
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 执行测试
        assertDoesNotThrow(() -> shopService.onlineShop(1L));

        // 验证调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
    }

    /* offlineShop 测试 */
    @Test
    void testOfflineShopSuccess() {
        // 准备测试数据
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.ONLINE);
        shop.setShopDao(shopDao);

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(shop);
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 执行测试
        assertDoesNotThrow(() -> shopService.offlineShop(1L));

        // 验证调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
    }

    /* deleteShop 测试 */
    @Test
    void testDeleteShopSuccess() {
        // 准备测试数据
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.OFFLINE);
        shop.setShopDao(shopDao);

        // Mock 方法
        when(shopDao.findById(1L)).thenReturn(shop);
        when(shopDao.update(any(Shop.class))).thenReturn("S1");

        // 执行测试
        assertDoesNotThrow(() -> shopService.deleteShop(1L));

        // 验证调用
        verify(shopDao, times(1)).findById(1L);
        verify(shopDao, times(1)).update(any(Shop.class));
    }
}
