package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.mapper.AftersalePoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AftersaleDaoTest {

    AftersalePoMapper mapper;
    SnowFlakeIdWorker worker;
    AftersaleDao dao;

    @BeforeEach
    void setup() {
        mapper = mock(AftersalePoMapper.class);
        worker = mock(SnowFlakeIdWorker.class);
        dao = new AftersaleDao(mapper, worker);
    }

    @Test
    void findById_null_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.findById(null));
    }

    @Test
    void findById_notFound_throwsBusinessException() {
        when(mapper.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> dao.findById(1L));
    }

    @Test
    void insert_setsFields_and_generatesSn() {
        Aftersale aftersale = new Aftersale();
        when(worker.nextId()).thenReturn(12345L);
        UserToken user = new UserToken(100L, "tester", null, null);

        // mapper.save returns the saved entity; mock it to return the passed argument
        when(mapper.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Aftersale ret = dao.insert(aftersale, user);

        assertEquals(100L, ret.getCreatorId());
        assertEquals(12345L, ret.getId());
        assertEquals(Aftersale.STATUS_NEW, ret.getStatus());
        assertNotNull(ret.getAftersaleSn());
        assertTrue(ret.getAftersaleSn().startsWith("AS"));
    }
}
