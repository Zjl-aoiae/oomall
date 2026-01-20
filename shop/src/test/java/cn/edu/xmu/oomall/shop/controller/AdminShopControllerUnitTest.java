package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.controller.dto.ShopAuditDto;
import cn.edu.xmu.oomall.shop.service.ShopService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AdminShopController的单元测试
 */
@ExtendWith(MockitoExtension.class)
class AdminShopControllerUnitTest {

    @Mock
    private ShopService shopService;

    @InjectMocks
    private AdminShopController adminShopController;

    @Test
    void retrieveAllShops_AsAdmin_ReturnsShopList() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(PLATFORM);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 测试retrieveAllShops方法
            ReturnObject result = adminShopController.retrieveAllShops(PLATFORM, null, null, 1, 10);
            assertNotNull(result);
            assertEquals(0, result.getErrno());
        }
    }

    @Test
    void testUpdateShopAudit() {
        // 模拟UserContext
        try (MockedStatic<UserContext> mockedUserContext = mockStatic(UserContext.class)) {
            UserToken user = new UserToken();
            user.setId(1L);
            user.setDepartId(PLATFORM);
            mockedUserContext.when(UserContext::getLoginUser).thenReturn(user);

            // 创建测试数据
            ShopAuditDto auditDto = new ShopAuditDto();
            auditDto.setConclusion(true);

            // 模拟service层方法
            doNothing().when(shopService).updateShopAudit(1L, true);

            // 测试updateShopAudit方法
            ReturnObject result = adminShopController.updateShopAudit(PLATFORM, 1L, auditDto);
            assertNotNull(result);
            assertEquals(0, result.getErrno());

            // 验证service方法被调用
            verify(shopService, times(1)).updateShopAudit(1L, true);
        }
    }
}