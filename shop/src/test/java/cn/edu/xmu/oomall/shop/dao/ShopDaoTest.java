package cn.edu.xmu.oomall.shop.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.mapper.ShopPoMapper;
import cn.edu.xmu.oomall.shop.mapper.po.ShopPo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShopDaoTest {

    @Mock
    private RedisUtil redisUtil;

    @Mock
    private ShopPoMapper shopPoMapper;

    @Mock
    private RegionRepository regionRepository;

    @Mock
    private SnowFlakeIdWorker snowFlakeIdWorker;

    @InjectMocks
    private ShopDao shopDao;

    @Test
    void findById() {
        // 创建ShopPo对象
        ShopPo shopPo = new ShopPo();
        shopPo.setId(1L);
        shopPo.setName("测试店铺");
        shopPo.setStatus(Shop.ONLINE);

        // 模拟redisUtil的get方法返回null
        when(redisUtil.get("S1")).thenReturn(null);

        // 模拟shopPoMapper的findById方法
        when(shopPoMapper.findById(1L)).thenReturn(Optional.of(shopPo));

        // 调用findById方法
        Shop shop = shopDao.findById(1L);

        // 验证结果
        assertNotNull(shop);
        assertEquals(1L, shop.getId());
        assertEquals("测试店铺", shop.getName());
        assertEquals(Shop.ONLINE, shop.getStatus());
    }

    @Test
    void findByIdFromRedis() {
        // 创建Shop对象
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setName("测试店铺");
        shop.setStatus(Shop.ONLINE);

        // 模拟redisUtil的get方法返回shop对象
        when(redisUtil.get("S1")).thenReturn(shop);

        // 调用findById方法
        Shop result = shopDao.findById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试店铺", result.getName());
        assertEquals(Shop.ONLINE, result.getStatus());
    }

    @Test
    void findByIdShopNotFound() {
        // 模拟redisUtil的get方法返回null
        when(redisUtil.get("S1")).thenReturn(null);

        // 模拟shopPoMapper的findById方法返回Optional.empty()
        when(shopPoMapper.findById(1L)).thenReturn(Optional.empty());

        // 验证调用findById方法会抛出BusinessException
        assertThrows(BusinessException.class, () -> shopDao.findById(1L));
    }

    @Test
    void findByNameAndStatusIn() {
        // 创建ShopPo列表
        List<ShopPo> shopPos = new ArrayList<>();
        ShopPo shopPo1 = new ShopPo();
        shopPo1.setId(1L);
        shopPo1.setName("测试店铺1");
        shopPo1.setStatus(Shop.ONLINE);
        shopPos.add(shopPo1);

        ShopPo shopPo2 = new ShopPo();
        shopPo2.setId(2L);
        shopPo2.setName("测试店铺2");
        shopPo2.setStatus(Shop.OFFLINE);
        shopPos.add(shopPo2);

        // 模拟shopPoMapper的findByNameContainingAndStatusIn方法
        when(shopPoMapper.findByNameContainingAndStatusIn(eq("测试"), eq(List.of(Shop.ONLINE, Shop.OFFLINE)), any())).thenReturn(shopPos);

        // 调用findByNameAndStatusIn方法
        List<Shop> shops = shopDao.findByNameAndStatusIn("测试", List.of(Shop.ONLINE, Shop.OFFLINE), 1, 10);

        // 验证结果
        assertNotNull(shops);
        assertEquals(2, shops.size());
        assertEquals(1L, shops.get(0).getId());
        assertEquals("测试店铺1", shops.get(0).getName());
        assertEquals(2L, shops.get(1).getId());
        assertEquals("测试店铺2", shops.get(1).getName());
    }

    @Test
    void retrieveByCreator() {
        // 创建ShopPo列表
        List<ShopPo> shopPos = new ArrayList<>();
        ShopPo shopPo = new ShopPo();
        shopPo.setId(1L);
        shopPo.setName("测试店铺");
        shopPo.setStatus(Shop.ONLINE);
        shopPo.setCreator("testuser");
        shopPos.add(shopPo);

        // 模拟shopPoMapper的findByCreator方法
        when(shopPoMapper.findByCreator(eq("testuser"), any())).thenReturn(shopPos);

        // 调用retrieveByCreator方法
        List<Shop> shops = shopDao.retrieveByCreator("testuser", 1, 10);

        // 验证结果
        assertNotNull(shops);
        assertEquals(1, shops.size());
        assertEquals(1L, shops.get(0).getId());
        assertEquals("测试店铺", shops.get(0).getName());
        assertEquals("testuser", shops.get(0).getCreator());
    }

    @Test
    void insert() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setName("testuser");
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 创建Shop对象
            Shop shop = new Shop();
            shop.setName("测试店铺");

            // 模拟snowFlakeIdWorker.nextId()
            when(snowFlakeIdWorker.nextId()).thenReturn(1L);

            // 调用insert方法
            Shop result = shopDao.insert(shop);

            // 验证结果
            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("测试店铺", result.getName());
            assertEquals("testuser", result.getCreator());
            assertEquals(Shop.NEW, result.getStatus());
            assertNotNull(result.getGmtCreate());

            // 验证save方法被调用
            verify(shopPoMapper, times(1)).save(any(ShopPo.class));
        }
    }

    @Test
    void update() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setName("testuser");
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 创建ShopPo对象
            ShopPo shopPo = new ShopPo();
            shopPo.setId(1L);
            shopPo.setName("旧店铺名称");
            shopPo.setStatus(Shop.OFFLINE);
            shopPo.setCreator("creator");
            shopPo.setGmtCreate(Instant.now());

            // 创建Shop对象
            Shop shop = new Shop();
            shop.setId(1L);
            shop.setName("新店铺名称");

            // 模拟findPo方法
            when(shopPoMapper.findById(1L)).thenReturn(Optional.of(shopPo));

            // 调用update方法
            String key = shopDao.update(shop);

            // 验证结果
            assertNotNull(key);
            assertEquals("S1", key);

            // 验证save方法被调用
            verify(shopPoMapper, times(1)).save(any(ShopPo.class));
        }
    }

    @Test
    void findPo() {
        // 创建ShopPo对象
        ShopPo shopPo = new ShopPo();
        shopPo.setId(1L);
        shopPo.setName("测试店铺");

        // 模拟shopPoMapper.findById方法
        when(shopPoMapper.findById(1L)).thenReturn(Optional.of(shopPo));

        // 调用findPo方法（通过反射或其他方式）
        // 由于findPo是私有方法，我们可以通过调用update方法间接测试它
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setName("testuser");
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            Shop shop = new Shop();
            shop.setId(1L);
            shop.setName("新店铺名称");

            shopDao.update(shop);
        }
        // 验证shopPoMapper.findById方法被调用
        verify(shopPoMapper, times(1)).findById(1L);
    }

    @Test
    void findPoNotFound() {
        // 模拟shopPoMapper.findById方法返回Optional.empty()
        when(shopPoMapper.findById(1L)).thenReturn(Optional.empty());

        // 调用findPo方法（通过反射或其他方式）
        // 由于findPo是私有方法，我们可以通过调用update方法间接测试它
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setName("testuser");
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            Shop shop = new Shop();
            shop.setId(1L);
            shop.setName("新店铺名称");

            // 验证抛出BusinessException
            assertThrows(BusinessException.class, () -> shopDao.update(shop));
        }
    }
}
