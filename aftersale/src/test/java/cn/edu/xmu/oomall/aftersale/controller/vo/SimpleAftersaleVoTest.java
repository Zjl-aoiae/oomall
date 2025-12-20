package cn.edu.xmu.oomall.aftersale.controller.vo;

import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SimpleAftersaleVoTest {

    @Test
    void constructor_transfersFields() {
        Aftersale a = new Aftersale();
        a.setId(10L);
        a.setAftersaleSn("AS0001");
        a.setType(Aftersale.TYPE_RETURN);
        a.setQuantity(5L);
        a.setReason("r");
        a.setStatus(Aftersale.STATUS_PROCESSING);
        LocalDateTime now = LocalDateTime.now();
        a.setGmtCreate(now);

        SimpleAftersaleVo vo = new SimpleAftersaleVo(a);

        assertEquals(10L, vo.getId());
        assertEquals("AS0001", vo.getAftersaleSn());
        assertEquals(Aftersale.TYPE_RETURN, vo.getType());
        assertEquals(5L, vo.getQuantity());
        assertEquals("r", vo.getReason());
        assertEquals(Aftersale.STATUS_PROCESSING, vo.getStatus());
        assertEquals(now, vo.getCreateTime());
    }

    @Test
    void constructor_withNulls_handlesGracefully() {
        Aftersale a = new Aftersale();
        // all nulls
        SimpleAftersaleVo vo = new SimpleAftersaleVo(a);
        assertNull(vo.getAftersaleSn());
        assertNull(vo.getType());
        assertNull(vo.getCreateTime());
    }
}
