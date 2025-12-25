package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.service.ServiceApplication;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ServiceOrderServiceImpl 测试类
 */
@SpringBootTest(classes = ServiceApplication.class)
@Transactional
public class ServiceOrderServiceImplTest {

    @Autowired
    private ServiceOrderService serviceOrderService;

    @Autowired
    private ServiceOrderDao serviceOrderDao;

    @BeforeEach
    void setUp() {
        // 测试前准备
    }

    /**
     * 测试创建服务单 - 成功场景
     */
    @Test
    public void testCreateServiceSuccess() {
        Long shopId = 1L;
        Long serviceId = 100L;
        ServiceOrderDto dto = new ServiceOrderDto();
        dto.setType(0);
        ServiceOrderDto.ConsigneeDTO consignee = new ServiceOrderDto.ConsigneeDTO();
        consignee.setName("测试用户");
        consignee.setMobile("13800138000");
        consignee.setAddress("测试地址");
        consignee.setRegionId(1001);
        dto.setConsignee(consignee);

        ServiceOrder result = serviceOrderService.createService(shopId, serviceId, dto);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(shopId, result.getShopId());
        assertEquals(serviceId, result.getServiceId());
        assertEquals(ServiceOrder.STATUS_NO_PROVIDER, result.getStatus());
        assertEquals(ServiceOrder.TYPE_VISIT, result.getType());
        assertEquals("测试用户", result.getConsignee());
        assertEquals("13800138000", result.getMobile());
        assertEquals("测试地址", result.getAddress());
        assertEquals(Integer.valueOf(1001), result.getRegionId());
    }

    /**
     * 测试创建服务单 - serviceId为null
     */
    @Test
    public void testCreateServiceWithNullServiceId() {
        Long shopId = 1L;
        ServiceOrderDto dto = new ServiceOrderDto();
        dto.setType(0);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.createService(shopId, null, dto);
        });

        assertEquals(ReturnNo.SERVICE_NULL_ID, exception.getErrno());
    }

    /**
     * 测试创建服务单 - 寄件服务
     */
    @Test
    public void testCreateServiceMailType() {
        Long shopId = 1L;
        Long serviceId = 101L;
        ServiceOrderDto dto = new ServiceOrderDto();
        dto.setType(1); // 寄件服务
        ServiceOrderDto.ConsigneeDTO consignee = new ServiceOrderDto.ConsigneeDTO();
        consignee.setName("测试用户2");
        consignee.setMobile("13900139000");
        consignee.setAddress("测试地址2");
        dto.setConsignee(consignee);

        ServiceOrder result = serviceOrderService.createService(shopId, serviceId, dto);

        assertNotNull(result);
        assertEquals(ServiceOrder.TYPE_MAIL, result.getType());
    }

    /**
     * 测试创建服务单 - 不带类型（默认上门服务）
     */
    @Test
    public void testCreateServiceWithoutType() {
        Long shopId = 1L;
        Long serviceId = 102L;
        ServiceOrderDto dto = new ServiceOrderDto();
        // 不设置type

        ServiceOrder result = serviceOrderService.createService(shopId, serviceId, dto);

        assertNotNull(result);
        assertEquals(ServiceOrder.TYPE_VISIT, result.getType()); // 应该默认为上门服务
    }

    /**
     * 测试创建服务单 - 不带收货人信息
     */
    @Test
    public void testCreateServiceWithoutConsignee() {
        Long shopId = 1L;
        Long serviceId = 103L;
        ServiceOrderDto dto = new ServiceOrderDto();
        dto.setType(0);

        ServiceOrder result = serviceOrderService.createService(shopId, serviceId, dto);

        assertNotNull(result);
        assertNull(result.getConsignee());
    }

    /**
     * 测试创建服务单 - dto为null
     */
    @Test
    public void testCreateServiceWithNullDto() {
        Long shopId = 1L;
        Long serviceId = 104L;

        ServiceOrder result = serviceOrderService.createService(shopId, serviceId, null);

        assertNotNull(result);
        assertEquals(ServiceOrder.TYPE_VISIT, result.getType()); // 应该默认为上门服务
    }

    /**
     * 测试取消服务单 - 成功场景
     */
    @Test
    public void testCancelServiceOrderSuccess() {
        // 创建一个服务单
        ServiceOrder order = ServiceOrder.create(1L, 200L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        serviceOrderService.cancelServiceOrder(1L, order.getId(), reason);

        // 验证服务单已被取消
        ServiceOrder canceledOrder = serviceOrderDao.findById(order.getId());
        assertEquals(ServiceOrder.STATUS_CANCELED, canceledOrder.getStatus());
        assertEquals(reason, canceledOrder.getResult());
    }

    /**
     * 测试取消服务单 - 服务单不存在
     */
    @Test
    public void testCancelServiceOrderNotFound() {
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(1L, 99999L, "测试");
        });

        assertEquals(ReturnNo.SERVICE_NULL_ID, exception.getErrno());
    }

    /**
     * 测试取消服务单 - 服务商ID不匹配
     */
    @Test
    public void testCancelServiceOrderWrongProviderId() {
        // 创建一个服务单
        ServiceOrder order = ServiceOrder.create(1L, 201L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        serviceOrderDao.save(order);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(999L, order.getId(), "测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_PROVIDERID, exception.getErrno());
    }

    /**
     * 测试取消服务单 - serviceProviderId为null
     */
    @Test
    public void testCancelServiceOrderWithNullProviderId() {
        // 创建一个没有服务商的服务单
        ServiceOrder order = ServiceOrder.create(1L, 202L, null);
        order.setServiceProviderId(null);
        order.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        serviceOrderDao.save(order);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(1L, order.getId(), "测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_PROVIDERID, exception.getErrno());
    }

    /**
     * 测试取消服务单 - 已完成状态不允许取消
     */
    @Test
    public void testCancelServiceOrderFinishedStatus() {
        // 创建一个已完成的服务单
        ServiceOrder order = ServiceOrder.create(1L, 203L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_FINISHED);
        serviceOrderDao.save(order);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(1L, order.getId(), "测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_STATUS, exception.getErrno());
    }

    /**
     * 测试取消服务单 - 已取消状态不允许再次取消
     */
    @Test
    public void testCancelServiceOrderCanceledStatus() {
        // 创建一个已取消的服务单
        ServiceOrder order = ServiceOrder.create(1L, 204L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_CANCELED);
        serviceOrderDao.save(order);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(1L, order.getId(), "测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_STATUS, exception.getErrno());
    }

    /**
     * 测试取消服务单 - 进行中状态（上门服务）
     */
    @Test
    public void testCancelServiceOrderInProgressVisit() {
        // 创建一个进行中状态的上门服务单
        ServiceOrder order = ServiceOrder.create(1L, 205L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_IN_PROGRESS);
        order.setType(ServiceOrder.TYPE_VISIT);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        serviceOrderService.cancelServiceOrder(1L, order.getId(), reason);

        ServiceOrder canceledOrder = serviceOrderDao.findById(order.getId());
        assertEquals(ServiceOrder.STATUS_CANCELED, canceledOrder.getStatus());
        assertEquals(reason, canceledOrder.getResult());
    }

    /**
     * 测试取消服务单 - 进行中状态（寄件服务）
     */
    @Test
    public void testCancelServiceOrderInProgressMail() {
        // 创建一个进行中状态的寄件服务单
        ServiceOrder order = ServiceOrder.create(1L, 206L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_IN_PROGRESS);
        order.setType(ServiceOrder.TYPE_MAIL);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        serviceOrderService.cancelServiceOrder(1L, order.getId(), reason);

        ServiceOrder canceledOrder = serviceOrderDao.findById(order.getId());
        assertEquals(ServiceOrder.STATUS_CANCELED, canceledOrder.getStatus());
        assertEquals(reason, canceledOrder.getResult());
    }

    /**
     * 测试取消服务单 - 暂停状态（上门服务）
     */
    @Test
    public void testCancelServiceOrderPausedVisit() {
        // 创建一个暂停状态的上门服务单
        ServiceOrder order = ServiceOrder.create(1L, 207L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_PAUSED);
        order.setType(ServiceOrder.TYPE_VISIT);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        serviceOrderService.cancelServiceOrder(1L, order.getId(), reason);

        ServiceOrder canceledOrder = serviceOrderDao.findById(order.getId());
        assertEquals(ServiceOrder.STATUS_CANCELED, canceledOrder.getStatus());
        assertEquals(reason, canceledOrder.getResult());
    }

    /**
     * 测试取消服务单 - 暂停状态（寄件服务）
     */
    @Test
    public void testCancelServiceOrderPausedMail() {
        // 创建一个暂停状态的寄件服务单
        ServiceOrder order = ServiceOrder.create(1L, 208L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_PAUSED);
        order.setType(ServiceOrder.TYPE_MAIL);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        serviceOrderService.cancelServiceOrder(1L, order.getId(), reason);

        ServiceOrder canceledOrder = serviceOrderDao.findById(order.getId());
        assertEquals(ServiceOrder.STATUS_CANCELED, canceledOrder.getStatus());
        assertEquals(reason, canceledOrder.getResult());
    }

    /**
     * 测试取消服务单 - 尚未有服务商接单状态
     */
    @Test
    public void testCancelServiceOrderNoProvider() {
        // 创建一个尚未有服务商接单的服务单
        ServiceOrder order = ServiceOrder.create(1L, 209L, null);
        order.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        serviceOrderDao.save(order);

        // 注意：这个场景在service层会失败，因为没有serviceProviderId
        // 但我们可以测试这个场景
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            serviceOrderService.cancelServiceOrder(1L, order.getId(), "测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_PROVIDERID, exception.getErrno());
    }

    /**
     * 测试取消服务单 - reason为null
     */
    @Test
    public void testCancelServiceOrderWithNullReason() {
        // 创建一个服务单
        ServiceOrder order = ServiceOrder.create(1L, 210L, null);
        order.setServiceProviderId(1L);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        serviceOrderDao.save(order);

        serviceOrderService.cancelServiceOrder(1L, order.getId(), null);

        ServiceOrder canceledOrder = serviceOrderDao.findById(order.getId());
        assertEquals(ServiceOrder.STATUS_CANCELED, canceledOrder.getStatus());
        assertNull(canceledOrder.getResult());
    }
}

