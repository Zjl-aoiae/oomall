package cn.edu.xmu.oomall.aftersale.controller.vo;

import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AftersaleVoTest {

    @Test
    public void testVoConstructorsDifferentDataScenarios() {
        Aftersale a = new Aftersale();
        a.setId(1L);
        a.setType(Aftersale.TYPE_RETURN);
        a.setReason("r");
        AftersaleVo vo = new AftersaleVo(a);
        assertEquals(a.getId(), vo.getId());

        // partial data
        Aftersale b = new Aftersale();
        b.setId(2L);
        b.setAddress("addr");
        AftersaleVo vo2 = new AftersaleVo(b);
        assertNotNull(vo2.getConsignee());
        assertEquals("addr", vo2.getConsignee().getAddress());
    }
}
