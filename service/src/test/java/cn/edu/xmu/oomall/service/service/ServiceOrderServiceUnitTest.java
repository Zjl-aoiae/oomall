package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.controller.dto.AcceptServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.CreateServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.FinishServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.ReceiveServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ServiceOrderServiceUnitTest {

    private ServiceOrderDao dao;
    private cn.edu.xmu.oomall.service.infrastructure.openfeign.LogisticsClient logisticsClient;
    private ServiceOrderService service;

    private final UserToken user = UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build();

    @BeforeEach
    public void setup() {
        dao = mock(ServiceOrderDao.class);
        logisticsClient = mock(cn.edu.xmu.oomall.service.infrastructure.openfeign.LogisticsClient.class);
        service = new ServiceOrderService(dao, logisticsClient);
    }

    @Test
    public void testCreateServiceOrder() {
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);

        when(dao.insert(any(ServiceOrder.class), any(UserToken.class))).thenAnswer(invocation -> {
            ServiceOrder so = invocation.getArgument(0);
            so.setId(100L);
            return so;
        });

        ServiceOrder ret = service.createServiceOrder(1L, 2L, 3L, dto, user);
        assertNotNull(ret);
        assertEquals(100L, ret.getId());
        assertEquals(1L, ret.getShopId());
    }

    @Test
    public void testAcceptServiceOrder_confirmTrue() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_PENDING);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        AcceptServiceOrderDto dto = new AcceptServiceOrderDto();
        dto.setConfirm(true);
        dto.setMaintainerName("mname");
        dto.setMaintainerMobile("138");

        service.acceptServiceOrder(2L, 1L, dto, user);

        assertEquals(ServiceOrder.STATUS_ACCEPTED, so.getStatus());
        assertEquals("mname", so.getMaintainerName());
        verify(dao).save(eq(so), any(UserToken.class));
    }

    @Test
    public void testAcceptServiceOrder_invalidState() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_ACCEPTED);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        AcceptServiceOrderDto dto = new AcceptServiceOrderDto();
        dto.setConfirm(true);

        assertThrows(BusinessException.class, () -> service.acceptServiceOrder(2L, 1L, dto, user));
    }

    @Test
    public void testReceiveServiceOrder_notShipping() {
        ServiceOrder so = new ServiceOrder();
        so.setType(ServiceOrder.TYPE_ON_SITE);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        ReceiveServiceOrderDto dto = new ReceiveServiceOrderDto();
        dto.setAccepted(true);

        assertThrows(BusinessException.class, () -> service.receiveServiceOrder(2L, 1L, dto, user));
    }

    @Test
    public void testReceiveServiceOrder_acceptedFalseBranch() {
        ServiceOrder so = new ServiceOrder();
        so.setType(ServiceOrder.TYPE_SHIPPING);
        so.setStatus(ServiceOrder.STATUS_ACCEPTED);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        ReceiveServiceOrderDto dto = new ReceiveServiceOrderDto();
        dto.setAccepted(false);
        dto.setResult("not good");

        service.receiveServiceOrder(2L, 1L, dto, user);

        assertEquals(ServiceOrder.STATUS_PROCESSING, so.getStatus());
        assertEquals("not good", so.getResult());
        verify(dao).save(eq(so), any(UserToken.class));
    }

    @Test
    public void testFinishServiceOrder_invalidState() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_ACCEPTED);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        FinishServiceOrderDto dto = new FinishServiceOrderDto();
        assertThrows(BusinessException.class, () -> service.finishServiceOrder(2L, 1L, dto, user));
    }

    @Test
    public void testFinishServiceOrder_success() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_PROCESSING);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        FinishServiceOrderDto dto = new FinishServiceOrderDto();
        dto.setResult("done");

        service.finishServiceOrder(2L, 1L, dto, user);

        assertEquals(ServiceOrder.STATUS_FINISHED, so.getStatus());
        assertEquals("done", so.getResult());
        verify(dao).save(eq(so), any(UserToken.class));
    }

    @Test
    public void testCancelServiceOrder_invalidState() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_FINISHED);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        assertThrows(BusinessException.class, () -> service.cancelServiceOrder(2L, 1L, user));
    }

    @Test
    public void testCancelServiceOrder_success() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_PENDING);
        when(dao.findByIdAndMaintainerId(1L, 2L)).thenReturn(so);

        service.cancelServiceOrder(2L, 1L, user);

        assertEquals(ServiceOrder.STATUS_CANCELLED, so.getStatus());
        verify(dao).save(eq(so), any(UserToken.class));
    }

    @Test
    public void testCancelServiceOrderByShop_invalidState() {
        ServiceOrder so = new ServiceOrder();
        so.setStatus(ServiceOrder.STATUS_FINISHED);
        when(dao.findByIdAndShopId(1L, 1L)).thenReturn(so);

        assertThrows(BusinessException.class, () -> service.cancelServiceOrderByShop(1L, 1L, user));
    }
}
