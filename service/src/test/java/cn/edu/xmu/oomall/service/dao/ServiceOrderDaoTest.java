package cn.edu.xmu.oomall.service.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.oomall.service.mapper.ServiceOrderPoMapper;
import cn.edu.xmu.oomall.service.mapper.po.ServiceOrderPo;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ServiceOrderDaoTest {

    private ServiceOrderPoMapper mapper;
    private SnowFlakeIdWorker snowFlake;
    private ServiceOrderDao dao;

    private final UserToken user = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();

    @BeforeEach
    public void setup() {
        mapper = mock(ServiceOrderPoMapper.class);
        snowFlake = mock(SnowFlakeIdWorker.class);
        dao = new ServiceOrderDao(mapper, snowFlake);
    }

    @Test
    public void testFindById_null() {
        assertThrows(IllegalArgumentException.class, () -> dao.findById(null));
    }

    @Test
    public void testFindById_notFound() {
        when(mapper.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> dao.findById(1L));
    }

    @Test
    public void testFindById_buildAndServiceDaoSet() {
        ServiceOrderPo po = new ServiceOrderPo();
        po.setId(5L);
        when(mapper.findById(5L)).thenReturn(Optional.of(po));

        ServiceOrder so = dao.findById(5L);
        assertNotNull(so);
        // built ServiceOrder should have dao set, so calling dao.save via so.save should not throw
        so.setId(5L);
        dao.save(so, user); // should not throw
        verify(mapper, atLeastOnce()).save(any(ServiceOrderPo.class));
    }

    @Test
    public void testFindByIdAndShopId_nullParams() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByIdAndShopId(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> dao.findByIdAndShopId(1L, null));
    }

    @Test
    public void testFindByIdAndShopId_notFound() {
        when(mapper.findByIdAndShopId(1L, 2L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> dao.findByIdAndShopId(1L, 2L));
    }

    @Test
    public void testFindByIdAndMaintainerId_nullParamsAndNotFound() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByIdAndMaintainerId(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> dao.findByIdAndMaintainerId(1L, null));
        when(mapper.findByIdAndMaintainerId(3L, 4L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> dao.findByIdAndMaintainerId(3L, 4L));
    }

    @Test
    public void testRetrieveByMaintainerId_branches() {
        ServiceOrderPo po = new ServiceOrderPo();
        Page<ServiceOrderPo> page = new PageImpl<>(Collections.singletonList(po));
        when(mapper.findByMaintainerId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(mapper.findByMaintainerIdAndStatus(eq(1L), eq((byte)0), any(Pageable.class))).thenReturn(page);

        dao.retrieveByMaintainerId(1L, null, 1, 10);
        verify(mapper).findByMaintainerId(eq(1L), any(Pageable.class));

        dao.retrieveByMaintainerId(1L, (byte)0, 1, 10);
        verify(mapper).findByMaintainerIdAndStatus(eq(1L), eq((byte)0), any(Pageable.class));
    }

    @Test
    public void testSave_withId_callsMapper() {
        ServiceOrder so = new ServiceOrder();
        so.setId(99L);
        dao.save(so, user);
        verify(mapper).save(any(ServiceOrderPo.class));
    }

    @Test
    public void testRetrieveByShopId_branches() {
        ServiceOrderPo po = new ServiceOrderPo();
        Page<ServiceOrderPo> page = new PageImpl<>(Collections.singletonList(po));
        when(mapper.findByShopId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(mapper.findByShopIdAndStatus(eq(1L), eq((byte)0), any(Pageable.class))).thenReturn(page);

        // without status
        dao.retrieveByShopId(1L, null, 1, 10);
        verify(mapper).findByShopId(eq(1L), any(Pageable.class));

        // with status
        dao.retrieveByShopId(1L, (byte)0, 1, 10);
        verify(mapper).findByShopIdAndStatus(eq(1L), eq((byte)0), any(Pageable.class));
    }

    @Test
    public void testInsertUsesSnowFlake() {
        when(snowFlake.nextId()).thenReturn(123L);
        ServiceOrder so = new ServiceOrder();
        so.setShopId(1L);
        so.setProductId(2L);
        so.setMaintainerId(3L);

        ServiceOrder ret = dao.insert(so, user);
        assertEquals(123L, ret.getId());
        verify(mapper).save(any(ServiceOrderPo.class));
    }

    @Test
    public void testSave_invalidId() {
        ServiceOrder so = new ServiceOrder();
        // id is null
        assertThrows(IllegalArgumentException.class, () -> dao.save(so, user));
    }
}
