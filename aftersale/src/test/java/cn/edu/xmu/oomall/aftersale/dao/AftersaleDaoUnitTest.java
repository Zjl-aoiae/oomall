package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.oomall.aftersale.mapper.AftersalePoMapper;
import cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AftersaleDaoUnitTest {

    private AftersalePoMapper mapper;
    private SnowFlakeIdWorker snowFlake;
    private AftersaleDao dao;
    private final UserToken user = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();

    @BeforeEach
    public void setup() {
        mapper = mock(AftersalePoMapper.class);
        snowFlake = mock(SnowFlakeIdWorker.class);
        dao = new AftersaleDao(mapper, snowFlake);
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
    public void testInsertAndGenerateSn() {
        when(snowFlake.nextId()).thenReturn(12345L);
        Aftersale a = new Aftersale();
        a.setOrderItemId(1L);
        Aftersale ret = dao.insert(a, user);
        assertEquals(12345L, ret.getId());
        assertNotNull(ret.getAftersaleSn());
        verify(mapper).save(any(AftersalePo.class));
    }

    @Test
    public void testSave_nullId() {
        Aftersale a = new Aftersale();
        assertThrows(IllegalArgumentException.class, () -> dao.save(a, user));
    }

    @Test
    public void testRetrieveByCustomerId_branches() {
        AftersalePo po = new AftersalePo();
        Page<AftersalePo> page = new PageImpl<>(Collections.singletonList(po));
        when(mapper.findByCustomerId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(mapper.findByCustomerIdAndType(eq(1L), anyByte(), any(Pageable.class))).thenReturn(page);
        when(mapper.findByCustomerIdAndStatus(eq(1L), anyByte(), any(Pageable.class))).thenReturn(page);
        when(mapper.findByCustomerIdAndTypeAndStatus(eq(1L), anyByte(), anyByte(), any(Pageable.class))).thenReturn(page);

        // no type/status
        dao.retrieveByCustomerId(1L, null, null, 1, 10);
        verify(mapper).findByCustomerId(eq(1L), any(Pageable.class));

        // type only
        dao.retrieveByCustomerId(1L, (byte)0, null, 1, 10);
        verify(mapper).findByCustomerIdAndType(eq(1L), eq((byte)0), any(Pageable.class));

        // status only
        dao.retrieveByCustomerId(1L, null, (byte)1, 1, 10);
        verify(mapper).findByCustomerIdAndStatus(eq(1L), eq((byte)1), any(Pageable.class));

        // both
        dao.retrieveByCustomerId(1L, (byte)0, (byte)1, 1, 10);
        verify(mapper).findByCustomerIdAndTypeAndStatus(eq(1L), eq((byte)0), eq((byte)1), any(Pageable.class));
    }
}
