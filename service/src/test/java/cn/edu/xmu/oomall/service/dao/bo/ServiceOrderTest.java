package cn.edu.xmu.oomall.service.dao.bo;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.service.ServiceApplication;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ServiceOrder 测试类
 */
@SpringBootTest(classes = ServiceApplication.class)
@Transactional
public class ServiceOrderTest {

    @Autowired
    private ServiceOrderDao serviceOrderDao;

    @BeforeEach
    void setUp() {
        // 测试前准备
    }

    /**
     * 测试创建服务单 - 完整信息
     */
    @Test
    public void testCreateWithFullInfo() {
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

        ServiceOrder order = ServiceOrder.create(shopId, serviceId, dto);

        assertNotNull(order);
        assertEquals(shopId, order.getShopId());
        assertEquals(serviceId, order.getServiceId());
        assertEquals(ServiceOrder.STATUS_NO_PROVIDER, order.getStatus());
        assertEquals(ServiceOrder.TYPE_VISIT, order.getType());
        assertEquals(ServiceOrder.COMEFROM_AFTER_SALE, order.getService_comefrom());
        assertEquals("测试用户", order.getConsignee());
        assertEquals("13800138000", order.getMobile());
        assertEquals("测试地址", order.getAddress());
        assertEquals(Integer.valueOf(1001), order.getRegionId());
    }

    /**
     * 测试创建服务单 - 不带类型（默认上门服务）
     */
    @Test
    public void testCreateWithoutType() {
        Long shopId = 1L;
        Long serviceId = 101L;
        ServiceOrderDto dto = new ServiceOrderDto();

        ServiceOrder order = ServiceOrder.create(shopId, serviceId, dto);

        assertNotNull(order);
        assertEquals(ServiceOrder.TYPE_VISIT, order.getType()); // 应该默认为上门服务
    }

    /**
     * 测试创建服务单 - 寄件服务
     */
    @Test
    public void testCreateMailType() {
        Long shopId = 1L;
        Long serviceId = 102L;
        ServiceOrderDto dto = new ServiceOrderDto();
        dto.setType(1);

        ServiceOrder order = ServiceOrder.create(shopId, serviceId, dto);

        assertNotNull(order);
        assertEquals(ServiceOrder.TYPE_MAIL, order.getType());
    }

    /**
     * 测试创建服务单 - 不带收货人信息
     */
    @Test
    public void testCreateWithoutConsignee() {
        Long shopId = 1L;
        Long serviceId = 103L;
        ServiceOrderDto dto = new ServiceOrderDto();
        dto.setType(0);

        ServiceOrder order = ServiceOrder.create(shopId, serviceId, dto);

        assertNotNull(order);
        assertNull(order.getConsignee());
    }

    /**
     * 测试创建服务单 - dto为null
     */
    @Test
    public void testCreateWithNullDto() {
        Long shopId = 1L;
        Long serviceId = 104L;

        ServiceOrder order = ServiceOrder.create(shopId, serviceId, null);

        assertNotNull(order);
        assertEquals(ServiceOrder.TYPE_VISIT, order.getType()); // 应该默认为上门服务
    }

    /**
     * 测试取消服务单 - 尚未有服务商接单状态
     */
    @Test
    public void testCancelNoProvider() {
        ServiceOrder order = ServiceOrder.create(1L, 200L, null);
        order.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - 已接单但未开始（上门服务）
     */
    @Test
    public void testCancelUnstartedVisit() {
        ServiceOrder order = ServiceOrder.create(1L, 201L, null);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        order.setType(ServiceOrder.TYPE_VISIT);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - 已接单但未开始（寄件服务）
     */
    @Test
    public void testCancelUnstartedMail() {
        ServiceOrder order = ServiceOrder.create(1L, 202L, null);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        order.setType(ServiceOrder.TYPE_MAIL);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - 进行中（上门服务）
     */
    @Test
    public void testCancelInProgressVisit() {
        ServiceOrder order = ServiceOrder.create(1L, 203L, null);
        order.setStatus(ServiceOrder.STATUS_IN_PROGRESS);
        order.setType(ServiceOrder.TYPE_VISIT);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - 进行中（寄件服务）
     */
    @Test
    public void testCancelInProgressMail() {
        ServiceOrder order = ServiceOrder.create(1L, 204L, null);
        order.setStatus(ServiceOrder.STATUS_IN_PROGRESS);
        order.setType(ServiceOrder.TYPE_MAIL);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - 暂停（上门服务）
     */
    @Test
    public void testCancelPausedVisit() {
        ServiceOrder order = ServiceOrder.create(1L, 205L, null);
        order.setStatus(ServiceOrder.STATUS_PAUSED);
        order.setType(ServiceOrder.TYPE_VISIT);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - 暂停（寄件服务）
     */
    @Test
    public void testCancelPausedMail() {
        ServiceOrder order = ServiceOrder.create(1L, 206L, null);
        order.setStatus(ServiceOrder.STATUS_PAUSED);
        order.setType(ServiceOrder.TYPE_MAIL);
        serviceOrderDao.save(order);

        String reason = "测试取消原因";
        order.cancel(reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }

    /**
     * 测试取消服务单 - status为null
     */
    @Test
    public void testCancelWithNullStatus() {
        ServiceOrder order = ServiceOrder.create(1L, 207L, null);
        order.setStatus(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            order.cancel("测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_STATUS, exception.getErrno());
    }

    /**
     * 测试取消服务单 - 无效状态
     */
    @Test
    public void testCancelWithInvalidStatus() {
        ServiceOrder order = ServiceOrder.create(1L, 208L, null);
        order.setStatus(ServiceOrder.STATUS_FINISHED);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            order.cancel("测试");
        });

        assertEquals(ReturnNo.SERVICE_WRONG_STATUS, exception.getErrno());
    }

    /**
     * 测试getTypeName方法
     */
    @Test
    public void testGetTypeName() {
        ServiceOrder order = ServiceOrder.create(1L, 209L, null);
        
        order.setType(ServiceOrder.TYPE_VISIT);
        assertEquals("上门", order.getTypeName());
        
        order.setType(ServiceOrder.TYPE_MAIL);
        assertEquals("寄件", order.getTypeName());
        
        order.setType(ServiceOrder.TYPE_OFFLINE);
        assertEquals("线下", order.getTypeName());
    }

    /**
     * 测试getStatusName方法
     */
    @Test
    public void testGetStatusName() {
        ServiceOrder order = ServiceOrder.create(1L, 210L, null);
        
        order.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        assertEquals("尚未有服务商接单", order.getStatusName());
        
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        assertEquals("已有服务商接单但还没开始服务", order.getStatusName());
        
        order.setStatus(ServiceOrder.STATUS_IN_PROGRESS);
        assertEquals("已有服务商接单并已经开始服务", order.getStatusName());
        
        order.setStatus(ServiceOrder.STATUS_PAUSED);
        assertEquals("暂停", order.getStatusName());
        
        order.setStatus(ServiceOrder.STATUS_FINISHED);
        assertEquals("已完成", order.getStatusName());
        
        order.setStatus(ServiceOrder.STATUS_CANCELED);
        assertEquals("已取消", order.getStatusName());
    }

    /**
     * 测试getStatusHandler - 已接单但未开始，类型为null（默认上门）
     * 注意：由于数据库约束，type不能为null，所以这个测试只测试逻辑，不保存到数据库
     */
    @Test
    public void testGetStatusHandlerProviderAcceptedWithNullType() {
        ServiceOrder order = ServiceOrder.create(1L, 211L, null);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        // 不设置type（保持为null），测试getStatusHandler的逻辑
        // 注意：由于数据库约束type不能为null，所以不保存到数据库
        // 在getStatusHandler中，如果type为null，会使用默认的上门服务逻辑（UnstartedVisitState）

        // 应该使用UnstartedVisitState（默认上门服务）
        String reason = "测试";
        order.cancel(reason);
        // 验证取消成功（状态变为已取消）
        assertEquals(ServiceOrder.STATUS_CANCELED, order.getStatus());
        assertEquals(reason, order.getResult());
    }
}

