package cn.edu.xmu.oomall.aftersale.controller.vo;

import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AftersaleVoUnitTest {

    @Test
    void constructor_noConsignee_fieldsNull() {
        Aftersale a = new Aftersale();
        a.setId(1L);
        a.setAftersaleSn("AS123");
        a.setType(Aftersale.TYPE_REFUND);
        a.setQuantity(1L);
        a.setStatus(Aftersale.STATUS_NEW);

        AftersaleVo vo = new AftersaleVo(a);
        assertNull(vo.getConsignee());
        assertEquals(a.getId(), vo.getId());
    }

    @Test
    void constructor_withRegion_createsConsignee() {
        Aftersale a = new Aftersale();
        a.setRegionId(100L);
        a.setAddress(null);
        a.setConsignee(null);
        a.setMobile(null);

        AftersaleVo vo = new AftersaleVo(a);
        assertNotNull(vo.getConsignee());
        assertEquals(100L, vo.getConsignee().getRegionId());
    }

    @Test
    void constructor_withAddressAndName_createsConsigneeFields() {
        Aftersale a = new Aftersale();
        a.setAddress("addr");
        a.setConsignee("name");
        a.setMobile("m");

        AftersaleVo vo = new AftersaleVo(a);
        assertNotNull(vo.getConsignee());
        assertEquals("addr", vo.getConsignee().getAddress());
        assertEquals("name", vo.getConsignee().getName());
        assertEquals("m", vo.getConsignee().getMobile());
    }
}
