package cn.edu.xmu.oomall.shop.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.mapper.ShopPoMapper;
import cn.edu.xmu.oomall.shop.mapper.po.ShopPo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ShopDao 单元测试类
 */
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

    private UserToken userToken;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 设置 timeout 属性
        ReflectionTestUtils.setField(shopDao, "timeout", 3600L);

        userToken = UserToken.builder()
                .id(1L)
                .name("testUser")
                .departId(1L)
                .expireTime(Instant.now().plusSeconds(3600))
                .userLevel(1)
                .build();
        UserContext.setLoginUser(userToken);
    }

    /* findById 测试 */

    @Test
    void testFindByIdFromCache() {
        Long shopId = 1L;
        Shop cachedShop = new Shop();
        cachedShop.setId(shopId);
        cachedShop.setName("缓存商铺");

        when(redisUtil.get("S1")).thenReturn(cachedShop);

        Shop result = shopDao.findById(shopId);

        assertNotNull(result);
        assertEquals(shopId, result.getId());
        assertEquals("缓存商铺", result.getName());

        // 验证从缓存读取，不查询数据库
        verify(redisUtil, times(1)).get("S1");
        verify(shopPoMapper, times(0)).findById(anyLong());
    }

    @Test
    void testFindByIdFromDatabase() {
        Long shopId = 1L;
        ShopPo shopPo = new ShopPo();
        shopPo.setId(shopId);
        shopPo.setName("数据库商铺");
        shopPo.setStatus(Shop.ONLINE);

        when(redisUtil.get("S1")).thenReturn(null);
        when(shopPoMapper.findById(shopId)).thenReturn(Optional.of(shopPo));

        Shop result = shopDao.findById(shopId);

        assertNotNull(result);
        assertEquals(shopId, result.getId());
        assertEquals("数据库商铺", result.getName());

        // 验证查询数据库并写入缓存
        verify(redisUtil, times(1)).get("S1");
        verify(shopPoMapper, times(1)).findById(shopId);
        verify(redisUtil, times(1)).set(eq("S1"), any(Shop.class), anyLong());
    }

    @Test
    void testFindByIdNotFound() {
        Long shopId = 999L;

        when(redisUtil.get("S999")).thenReturn(null);
        when(shopPoMapper.findById(shopId)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shopDao.findById(shopId);
        });

        assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, exception.getErrno());

        verify(shopPoMapper, times(1)).findById(shopId);
    }

    @Test
    void testFindByIdWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> {
            shopDao.findById(null);
        });

        verify(shopPoMapper, times(0)).findById(anyLong());
    }

    /* findByNameAndStatusIn 测试 */

    @Test
    void testFindByNameAndStatusIn() {
        String name = "测试商铺";
        List<Byte> validStatus = List.of(Shop.ONLINE, Shop.OFFLINE);
        Integer page = 1;
        Integer pageSize = 10;

        List<ShopPo> shopPos = new ArrayList<>();
        ShopPo shopPo1 = new ShopPo();
        shopPo1.setId(1L);
        shopPo1.setName("测试商铺1");
        shopPo1.setStatus(Shop.ONLINE);
        shopPos.add(shopPo1);

        ShopPo shopPo2 = new ShopPo();
        shopPo2.setId(2L);
        shopPo2.setName("测试商铺2");
        shopPo2.setStatus(Shop.OFFLINE);
        shopPos.add(shopPo2);

        when(shopPoMapper.findByNameContainingAndStatusIn(eq(name), eq(validStatus), any(Pageable.class)))
                .thenReturn(shopPos);

        List<Shop> result = shopDao.findByNameAndStatusIn(name, validStatus, page, pageSize);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("测试商铺1", result.get(0).getName());
        assertEquals("测试商铺2", result.get(1).getName());

        verify(shopPoMapper, times(1)).findByNameContainingAndStatusIn(eq(name), eq(validStatus), any(Pageable.class));
    }

    @Test
    void testFindByNameAndStatusInEmpty() {
        String name = "不存在的商铺";
        List<Byte> validStatus = List.of(Shop.ONLINE);
        Integer page = 1;
        Integer pageSize = 10;

        when(shopPoMapper.findByNameContainingAndStatusIn(eq(name), eq(validStatus), any(Pageable.class)))
                .thenReturn(new ArrayList<>());

        List<Shop> result = shopDao.findByNameAndStatusIn(name, validStatus, page, pageSize);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    /* insert 测试 */

    @Test
    void testInsert() {
        Shop shop = new Shop();
        shop.setName("新商铺");
        shop.setAddress("厦门大学");

        Long generatedId = 123456L;
        when(snowFlakeIdWorker.nextId()).thenReturn(generatedId);
        when(shopPoMapper.save(any(ShopPo.class))).thenAnswer(invocation -> {
            ShopPo po = invocation.getArgument(0);
            return po;
        });

        Shop result = shopDao.insert(shop);

        assertNotNull(result);
        assertEquals(generatedId, result.getId());
        assertEquals("新商铺", result.getName());
        assertEquals(Shop.NEW, result.getStatus());
        assertEquals("testUser", result.getCreator());
        assertNotNull(result.getGmtCreate());

        verify(snowFlakeIdWorker, times(1)).nextId();
        verify(shopPoMapper, times(1)).save(any(ShopPo.class));
    }

    /* update 测试 */

    @Test
    void testUpdate() {
        Long shopId = 1L;
        Shop shop = new Shop();
        shop.setId(shopId);
        shop.setName("更新后的商铺");
        shop.setAddress("新地址");

        ShopPo oldPo = new ShopPo();
        oldPo.setId(shopId);
        oldPo.setName("旧商铺");
        oldPo.setStatus(Shop.ONLINE);

        when(shopPoMapper.findById(shopId)).thenReturn(Optional.of(oldPo));
        when(shopPoMapper.save(any(ShopPo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String key = shopDao.update(shop);

        assertEquals("S1", key);

        verify(shopPoMapper, times(1)).findById(shopId);
        verify(shopPoMapper, times(1)).save(any(ShopPo.class));
    }

    @Test
    void testUpdateNotFound() {
        Long shopId = 999L;
        Shop shop = new Shop();
        shop.setId(shopId);

        when(shopPoMapper.findById(shopId)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shopDao.update(shop);
        });

        assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, exception.getErrno());

        verify(shopPoMapper, times(1)).findById(shopId);
        verify(shopPoMapper, times(0)).save(any(ShopPo.class));
    }

    /* retrieveByCreator 测试 */

    @Test
    void testRetrieveByCreator() {
        String creator = "testUser";
        Integer page = 1;
        Integer pageSize = 10;

        List<ShopPo> shopPos = new ArrayList<>();
        ShopPo shopPo = new ShopPo();
        shopPo.setId(1L);
        shopPo.setName("用户商铺");
        shopPo.setCreator(creator);
        shopPos.add(shopPo);

        when(shopPoMapper.findByCreator(eq(creator), any(Pageable.class))).thenReturn(shopPos);

        List<Shop> result = shopDao.retrieveByCreator(creator, page, pageSize);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("用户商铺", result.get(0).getName());

        verify(shopPoMapper, times(1)).findByCreator(eq(creator), any(Pageable.class));
    }

    @Test
    void testRetrieveByCreatorEmpty() {
        String creator = "noShopUser";
        Integer page = 1;
        Integer pageSize = 10;

        when(shopPoMapper.findByCreator(eq(creator), any(Pageable.class))).thenReturn(new ArrayList<>());

        List<Shop> result = shopDao.retrieveByCreator(creator, page, pageSize);

        assertNotNull(result);
        assertEquals(0, result.size());
    }
}
