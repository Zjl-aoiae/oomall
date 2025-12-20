package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.mapper.AftersalePoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AftersaleDaoMoreTest {

    AftersalePoMapper mapper;
    AftersaleDao dao;

    @BeforeEach
    void setup() {
        mapper = mock(AftersalePoMapper.class);
        dao = new AftersaleDao(mapper, null);
    }

    @Test
    void findByIdAndCustomerId_nullArgs_throw() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByIdAndCustomerId(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> dao.findByIdAndCustomerId(1L, null));
    }

    @Test
    void findByIdAndCustomerId_notFound_throw() {
        when(mapper.findByIdAndCustomerId(1L, 2L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> dao.findByIdAndCustomerId(1L, 2L));
    }

    @Test
    void retrieveByCustomerId_withTypeAndStatus_usesMapper() {
        when(mapper.findByCustomerIdAndTypeAndStatus(eq(1L), any(), any(), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(new cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo())));
        var list = dao.retrieveByCustomerId(1L, (byte)1, (byte)1, 1, 10);
        assertNotNull(list);
    }

    @Test
    void save_nullId_throws() {
        Aftersale a = new Aftersale();
        UserToken u = new UserToken(1L, "u", null, null);
        assertThrows(IllegalArgumentException.class, () -> dao.save(a, u));
    }

    @Test
    void generateAftersaleSn_format() throws Exception {
        // use reflection to call private method
        var method = AftersaleDao.class.getDeclaredMethod("generateAftersaleSn", Long.class);
        method.setAccessible(true);
        String sn = (String) method.invoke(dao, 12345L);
        assertTrue(sn.startsWith("AS"));
    }
}
