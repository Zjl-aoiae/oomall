package cn.edu.xmu.oomall.shop.dao.bo;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.shop.dao.RegionRepository;
import cn.edu.xmu.oomall.shop.dao.ShopDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Shop BO 单元测试类 - 测试状态转换逻辑
 */
class ShopTest {

    @Mock
    private ShopDao shopDao;

    @Mock
    private RegionRepository regionRepository;

    private UserToken userToken;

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
    }

    /* allowStatus 测试 */

    @Test
    void testAllowStatusFromNewToOffline() {
        Shop shop = new Shop();
        shop.setStatus(Shop.NEW);

        assertTrue(shop.allowStatus(Shop.OFFLINE));
        assertFalse(shop.allowStatus(Shop.ONLINE));
        assertFalse(shop.allowStatus(Shop.ABANDON));
    }

    @Test
    void testAllowStatusFromOfflineToOnlineOrAbandon() {
        Shop shop = new Shop();
        shop.setStatus(Shop.OFFLINE);

        assertTrue(shop.allowStatus(Shop.ONLINE));
        assertTrue(shop.allowStatus(Shop.ABANDON));
        assertFalse(shop.allowStatus(Shop.NEW));
    }

    @Test
    void testAllowStatusFromOnlineToOffline() {
        Shop shop = new Shop();
        shop.setStatus(Shop.ONLINE);

        assertTrue(shop.allowStatus(Shop.OFFLINE));
        assertFalse(shop.allowStatus(Shop.NEW));
        assertFalse(shop.allowStatus(Shop.ABANDON));
    }

    @Test
    void testAllowStatusFromAbandonToNone() {
        Shop shop = new Shop();
        shop.setStatus(Shop.ABANDON);

        assertFalse(shop.allowStatus(Shop.NEW));
        assertFalse(shop.allowStatus(Shop.OFFLINE));
        assertFalse(shop.allowStatus(Shop.ONLINE));
    }

    @Test
    void testAllowStatusWithNullStatus() {
        Shop shop = new Shop();
        shop.setStatus(null);

        assertFalse(shop.allowStatus(Shop.OFFLINE));
    }

    @Test
    void testAllowStatusWithNullTargetStatus() {
        Shop shop = new Shop();
        shop.setStatus(Shop.NEW);

        assertFalse(shop.allowStatus(null));
    }

    /* getStatusName 测试 */

    @Test
    void testGetStatusNameForNew() {
        Shop shop = new Shop();
        shop.setStatus(Shop.NEW);

        assertEquals("Shop.status.NEW", shop.getStatusName());
    }

    @Test
    void testGetStatusNameForOffline() {
        Shop shop = new Shop();
        shop.setStatus(Shop.OFFLINE);

        assertEquals("Shop.status.OFFLINE", shop.getStatusName());
    }

    @Test
    void testGetStatusNameForOnline() {
        Shop shop = new Shop();
        shop.setStatus(Shop.ONLINE);

        assertEquals("Shop.status.ONLINE", shop.getStatusName());
    }

    @Test
    void testGetStatusNameForAbandon() {
        Shop shop = new Shop();
        shop.setStatus(Shop.ABANDON);

        assertEquals("Shop.status.ABANDON", shop.getStatusName());
    }

    /* approved 测试 */

    @Test
    void testApprovedSuccess() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.NEW);
        shop.setShopDao(shopDao);

        when(shopDao.update(any(Shop.class), any(UserToken.class))).thenReturn("S1");

        assertDoesNotThrow(() -> shop.approved(userToken));

        verify(shopDao, times(1)).update(any(Shop.class), any(UserToken.class));
    }

    @Test
    void testApprovedWhenNotNewStatus() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.OFFLINE);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shop.approved(userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    /* abandon 测试 */

    @Test
    void testAbandonSuccess() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.OFFLINE);
        shop.setShopDao(shopDao);

        when(shopDao.update(any(Shop.class), any(UserToken.class))).thenReturn("S1");

        assertDoesNotThrow(() -> shop.abandon(userToken));

        verify(shopDao, times(1)).update(any(Shop.class), any(UserToken.class));
    }

    @Test
    void testAbandonWhenNotOfflineStatus() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.ONLINE);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shop.abandon(userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    /* online 测试 */

    @Test
    void testOnlineSuccess() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.OFFLINE);
        shop.setShopDao(shopDao);

        when(shopDao.update(any(Shop.class), any(UserToken.class))).thenReturn("S1");

        assertDoesNotThrow(() -> shop.online(userToken));

        verify(shopDao, times(1)).update(any(Shop.class), any(UserToken.class));
    }

    @Test
    void testOnlineWhenNotOfflineStatus() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.NEW);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shop.online(userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    /* offline 测试 */

    @Test
    void testOfflineSuccess() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.ONLINE);
        shop.setShopDao(shopDao);

        when(shopDao.update(any(Shop.class), any(UserToken.class))).thenReturn("S1");

        assertDoesNotThrow(() -> shop.offline(userToken));

        verify(shopDao, times(1)).update(any(Shop.class), any(UserToken.class));
    }

    @Test
    void testOfflineWhenNotOnlineStatus() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setStatus(Shop.OFFLINE);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            shop.offline(userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    /* getRegion 测试 */

    @Test
    void testGetRegionWhenNotCached() {
        Shop shop = new Shop();
        shop.setRegionId(1L);
        shop.setRegionRepository(regionRepository);

        Region expectedRegion = new Region();
        expectedRegion.setId(1L);
        expectedRegion.setName("福建省");

        when(regionRepository.findById(1L)).thenReturn(expectedRegion);

        Region result = shop.getRegion();

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("福建省", result.getName());

        verify(regionRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRegionWhenCached() {
        Shop shop = new Shop();
        shop.setRegionId(1L);
        shop.setRegionRepository(regionRepository);

        Region expectedRegion = new Region();
        expectedRegion.setId(1L);
        expectedRegion.setName("福建省");

        when(regionRepository.findById(1L)).thenReturn(expectedRegion);

        // 第一次调用
        Region result1 = shop.getRegion();
        // 第二次调用应该使用缓存
        Region result2 = shop.getRegion();

        assertSame(result1, result2);
        // 验证只调用了一次 repository
        verify(regionRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRegionWhenRepositoryIsNull() {
        Shop shop = new Shop();
        shop.setRegionId(1L);
        shop.setRegionRepository(null);

        Region result = shop.getRegion();

        assertNull(result);
    }
}
