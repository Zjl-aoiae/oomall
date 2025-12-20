package cn.edu.xmu.oomall.service.controller.vo;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ServiceOrderVoTest {

    @Test
    public void testConsigneeVoNullWhenAllFieldsNull() {
        ServiceOrder so = new ServiceOrder();
        so.setId(1L);
        // all consignee-related fields are null by default

        ServiceOrderVo vo = new ServiceOrderVo(so);
        assertNull(vo.getConsigneeVo(), "consigneeVo should be null when no consignee info");
    }

    @Test
    public void testConsigneeVoCreatedWhenPartialFieldsPresent() {
        ServiceOrder so = new ServiceOrder();
        so.setId(2L);
        so.setAddress("some address");
        // other fields left null

        ServiceOrderVo vo = new ServiceOrderVo(so);
        assertNotNull(vo.getConsigneeVo(), "consigneeVo should be created when at least one field present");
        assertEquals("some address", vo.getConsigneeVo().getAddress());
        assertNull(vo.getConsigneeVo().getName());
    }

    @Test
    public void testConsigneeVoForRegionOnly() {
        ServiceOrder so = new ServiceOrder();
        so.setId(3L);
        so.setRegionId(1001L);

        ServiceOrderVo vo = new ServiceOrderVo(so);
        assertNotNull(vo.getConsigneeVo());
        assertEquals(1001L, vo.getConsigneeVo().getRegionId());
    }

    @Test
    public void testConsigneeVoForNameOnly() {
        ServiceOrder so = new ServiceOrder();
        so.setId(4L);
        so.setConsignee("Zhang San");

        ServiceOrderVo vo = new ServiceOrderVo(so);
        assertNotNull(vo.getConsigneeVo());
        assertEquals("Zhang San", vo.getConsigneeVo().getName());
    }

    @Test
    public void testConsigneeVoForMobileOnly() {
        ServiceOrder so = new ServiceOrder();
        so.setId(5L);
        so.setMobile("13800138000");

        ServiceOrderVo vo = new ServiceOrderVo(so);
        assertNotNull(vo.getConsigneeVo());
        assertEquals("13800138000", vo.getConsigneeVo().getMobile());
    }
}
