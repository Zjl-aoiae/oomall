//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.ServiceTestApplication;
import cn.edu.xmu.oomall.service.controller.dto.AcceptServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.CreateServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.FinishServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.ReceiveServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 服务单服务测试类
 * 使用真实的 DAO 和 H2 数据库，确保代码覆盖率统计准确
 */
@SpringBootTest(classes = ServiceTestApplication.class)
@ActiveProfiles("test")
@Transactional(propagation = Propagation.REQUIRES_NEW)
@Rollback
public class ServiceOrderServiceTest {

    @Autowired
    private ServiceOrderService serviceOrderService;

    @Autowired
    private ServiceOrderDao serviceOrderDao;

    private UserToken userToken;

    @BeforeEach
    void setUp() {
        userToken = UserToken.builder()
                .id(1L)
                .name("testUser")
                .departId(1L)
                .userLevel(1)
                .build();
    }

    @Test
    void testCreateServiceOrder() {
        // 准备测试数据
        Long shopId = 1L;
        Long productId = 100L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);

        cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto consigneeDto = 
            new cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        // 执行测试
        ServiceOrder result = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(shopId, result.getShopId());
        assertEquals(productId, result.getProductId());
        assertEquals(maintainerId, result.getMaintainerId());
        assertEquals(ServiceOrder.TYPE_ON_SITE, result.getType());
        assertEquals(ServiceOrder.STATUS_PENDING, result.getStatus());
        assertEquals(1001L, result.getRegionId());
        assertEquals("测试地址", result.getAddress());
        assertEquals("张三", result.getConsignee());
        assertEquals("13800138000", result.getMobile());
    }

    @Test
    void testCreateServiceOrderWithoutConsignee() {
        // 测试不包含收货信息的服务单
        Long shopId = 1L;
        Long productId = 101L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_OFFLINE);
        dto.setConsignee(null);

        ServiceOrder result = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(ServiceOrder.TYPE_OFFLINE, result.getType());
        assertEquals(ServiceOrder.STATUS_PENDING, result.getStatus());
    }

    @Test
    void testGetServiceOrdersByShop() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 102L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        // 执行测试
        PageDto<ServiceOrder> result = serviceOrderService.getServiceOrdersByShop(shopId, null, 1, 10, userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
        assertTrue(result.getList().size() >= 1);
        // 验证创建的服务单在列表中
        boolean found = result.getList().stream()
                .anyMatch(s -> s.getId().equals(created.getId()));
        assertTrue(found);
    }

    @Test
    void testGetServiceOrdersByShopWithStatus() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 103L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        // 测试按状态查询
        PageDto<ServiceOrder> result = serviceOrderService.getServiceOrdersByShop(
            shopId, ServiceOrder.STATUS_PENDING, 1, 10, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().allMatch(s -> 
            Objects.equals(s.getStatus(), ServiceOrder.STATUS_PENDING)));
    }

    @Test
    void testGetServiceOrderByIdForShop() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 104L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        // 执行测试
        ServiceOrder result = serviceOrderService.getServiceOrderByIdForShop(shopId, created.getId(), userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
        assertEquals(shopId, result.getShopId());
    }

    @Test
    void testGetServiceOrdersByMaintainer() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 105L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        // 执行测试
        PageDto<ServiceOrder> result = serviceOrderService.getServiceOrdersByMaintainer(
            maintainerId, null, 1, 10, userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(10, result.getPageSize());
        assertTrue(result.getList().size() >= 1);
        // 验证创建的服务单在列表中
        boolean found = result.getList().stream()
                .anyMatch(s -> s.getId().equals(created.getId()));
        assertTrue(found);
    }

    @Test
    void testGetServiceOrderByIdForMaintainer() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 106L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        // 执行测试
        ServiceOrder result = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);

        // 验证结果
        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
        assertEquals(maintainerId, result.getMaintainerId());
    }

    @Test
    void testAcceptServiceOrder() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 107L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        AcceptServiceOrderDto dto = new AcceptServiceOrderDto();
        dto.setConfirm(true);
        dto.setMaintainerName("服务商A");
        dto.setMaintainerMobile("13900139000");

        // 执行测试
        serviceOrderService.acceptServiceOrder(maintainerId, created.getId(), dto, userToken);

        // 验证结果
        ServiceOrder accepted = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_ACCEPTED, accepted.getStatus());
        assertEquals("服务商A", accepted.getMaintainerName());
        assertEquals("13900139000", accepted.getMaintainerMobile());
    }

    @Test
    void testAcceptServiceOrderReject() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 108L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        AcceptServiceOrderDto dto = new AcceptServiceOrderDto();
        dto.setConfirm(false);
        dto.setMaintainerName("服务商A");
        dto.setMaintainerMobile("13900139000");

        // 执行测试
        serviceOrderService.acceptServiceOrder(maintainerId, created.getId(), dto, userToken);

        // 验证结果
        ServiceOrder rejected = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_REFUSED, rejected.getStatus());
    }

    @Test
    void testAcceptServiceOrderWithInvalidStatus() {
        // 先创建一个服务单并修改状态为已接受
        Long shopId = 1L;
        Long productId = 109L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);
        
        // 修改状态为已接受
        created.setStatus(ServiceOrder.STATUS_ACCEPTED);
        serviceOrderDao.save(created, userToken);

        AcceptServiceOrderDto dto = new AcceptServiceOrderDto();
        dto.setConfirm(true);
        dto.setMaintainerName("服务商A");
        dto.setMaintainerMobile("13900139000");

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.acceptServiceOrder(maintainerId, created.getId(), dto, userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    @Test
    void testRefuseServiceOrder() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 110L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        // 执行测试
        serviceOrderService.refuseServiceOrder(maintainerId, created.getId(), userToken);

        // 验证结果
        ServiceOrder refused = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_REFUSED, refused.getStatus());
    }

    @Test
    void testRefuseServiceOrderWithInvalidStatus() {
        // 先创建一个服务单并修改状态为已接受
        Long shopId = 1L;
        Long productId = 111L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);
        
        // 修改状态为已接受
        created.setStatus(ServiceOrder.STATUS_ACCEPTED);
        serviceOrderDao.save(created, userToken);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.refuseServiceOrder(maintainerId, created.getId(), userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    @Test
    void testReceiveServiceOrder() {
        // 先创建一个寄件类型的服务单并设置为已接受状态
        Long shopId = 1L;
        Long productId = 112L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_SHIPPING);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);
        created.setStatus(ServiceOrder.STATUS_ACCEPTED);
        serviceOrderDao.save(created, userToken);

        ReceiveServiceOrderDto dto = new ReceiveServiceOrderDto();
        dto.setAccepted(true);
        dto.setResult("商品已收到，状态良好");

        // 执行测试
        serviceOrderService.receiveServiceOrder(maintainerId, created.getId(), dto, userToken);

        // 验证结果
        ServiceOrder received = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_PROCESSING, received.getStatus());
        assertEquals("商品已收到，状态良好", received.getResult());
    }

    @Test
    void testReceiveServiceOrderWithNonShippingType() {
        // 先创建一个非寄件类型的服务单
        Long shopId = 1L;
        Long productId = 113L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        ReceiveServiceOrderDto dto = new ReceiveServiceOrderDto();
        dto.setAccepted(true);
        dto.setResult("测试");

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.receiveServiceOrder(maintainerId, created.getId(), dto, userToken);
        });

        assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, exception.getErrno());
    }

    @Test
    void testFinishServiceOrder() {
        // 先创建一个服务单并设置为处理中状态
        Long shopId = 1L;
        Long productId = 114L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);
        created.setStatus(ServiceOrder.STATUS_PROCESSING);
        serviceOrderDao.save(created, userToken);

        FinishServiceOrderDto dto = new FinishServiceOrderDto();
        dto.setResult("服务已完成，设备已修复");

        // 执行测试
        serviceOrderService.finishServiceOrder(maintainerId, created.getId(), dto, userToken);

        // 验证结果
        ServiceOrder finished = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_FINISHED, finished.getStatus());
        assertEquals("服务已完成，设备已修复", finished.getResult());
    }

    @Test
    void testFinishServiceOrderWithInvalidStatus() {
        // 先创建一个服务单并设置为待接受状态
        Long shopId = 1L;
        Long productId = 115L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        FinishServiceOrderDto dto = new FinishServiceOrderDto();
        dto.setResult("测试");

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.finishServiceOrder(maintainerId, created.getId(), dto, userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    @Test
    void testCancelServiceOrder() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 116L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        // 执行测试
        serviceOrderService.cancelServiceOrder(maintainerId, created.getId(), userToken);

        // 验证结果
        ServiceOrder cancelled = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_CANCELLED, cancelled.getStatus());
    }

    @Test
    void testCancelServiceOrderByShop() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 117L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        // 执行测试
        serviceOrderService.cancelServiceOrderByShop(shopId, created.getId(), userToken);

        // 验证结果
        ServiceOrder cancelled = serviceOrderService.getServiceOrderByIdForShop(
            shopId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_CANCELLED, cancelled.getStatus());
    }

    @Test
    void testCancelServiceOrderWithInvalidStatus() {
        // 先创建一个服务单并设置为已完成状态
        Long shopId = 1L;
        Long productId = 118L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);
        created.setStatus(ServiceOrder.STATUS_FINISHED);
        serviceOrderDao.save(created, userToken);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(maintainerId, created.getId(), userToken);
        });

        assertEquals(ReturnNo.STATENOTALLOW, exception.getErrno());
    }

    @Test
    void testGetServiceOrdersByMaintainerWithStatus() {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 119L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);

        // 测试按状态查询
        PageDto<ServiceOrder> result = serviceOrderService.getServiceOrdersByMaintainer(
            maintainerId, ServiceOrder.STATUS_PENDING, 1, 10, userToken);
        assertNotNull(result);
        assertTrue(result.getList().stream().anyMatch(s -> s.getId().equals(created.getId())));
    }

    @Test
    void testCreateServiceOrderWithShippingType() {
        // 测试创建寄件类型的服务单
        Long shopId = 1L;
        Long productId = 120L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_SHIPPING);

        cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto consigneeDto = 
            new cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        ServiceOrder result = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, userToken);

        assertNotNull(result);
        assertEquals(ServiceOrder.TYPE_SHIPPING, result.getType());
        assertTrue(result.isShippingType());
    }

    @Test
    void testReceiveServiceOrderWithProcessingStatus() {
        // 测试处理中状态也可以收到商品
        Long shopId = 1L;
        Long productId = 121L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_SHIPPING);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto, userToken);
        created.setStatus(ServiceOrder.STATUS_PROCESSING);
        serviceOrderDao.save(created, userToken);

        ReceiveServiceOrderDto dto = new ReceiveServiceOrderDto();
        dto.setAccepted(true);
        dto.setResult("再次确认商品状态");

        // 执行测试（应该不会抛出异常）
        serviceOrderService.receiveServiceOrder(maintainerId, created.getId(), dto, userToken);

        ServiceOrder received = serviceOrderService.getServiceOrderByIdForMaintainer(
            maintainerId, created.getId(), userToken);
        assertEquals(ServiceOrder.STATUS_PROCESSING, received.getStatus());
    }
}

