package cn.edu.xmu.oomall.service.dao.bo;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ServiceOrderUnitTest {

    @Test
    public void testAllowStatusAndNamesAndShipping() {
        ServiceOrder so = new ServiceOrder();

        // when current type is null
        assertFalse(so.allowStatus(ServiceOrder.STATUS_ACCEPTED));

        // set status to PENDING and test allowed transitions
        so.setStatus(ServiceOrder.STATUS_PENDING);
        assertTrue(so.allowStatus(ServiceOrder.STATUS_ACCEPTED));
        assertTrue(so.allowStatus(ServiceOrder.STATUS_REFUSED));
        assertTrue(so.allowStatus(ServiceOrder.STATUS_CANCELLED));
        // disallowed transition
        assertFalse(so.allowStatus(ServiceOrder.STATUS_FINISHED));

        // test type/name methods
        so.setType(ServiceOrder.TYPE_ON_SITE);
        assertEquals("上门", so.getTypeName());

        so.setStatus(ServiceOrder.STATUS_PENDING);
        assertEquals("待接受", so.getStatusName());

        // isShippingType
        so.setType(ServiceOrder.TYPE_SHIPPING);
        assertTrue(so.isShippingType());
        so.setType(ServiceOrder.TYPE_ON_SITE);
        assertFalse(so.isShippingType());
    }

    @Test
    public void testSaveThrowsWhenDaoNotSet() {
        ServiceOrder so = new ServiceOrder();
        // no dao set
        assertThrows(BusinessException.class, () -> so.save(null));
    }

    @Test
    public void testAllowStatusMoreCasesAndNullParam() {
        ServiceOrder so = new ServiceOrder();
        // null current status
        assertFalse(so.allowStatus(null));

        // set to ACCEPTED
        so.setStatus(ServiceOrder.STATUS_ACCEPTED);
        assertTrue(so.allowStatus(ServiceOrder.STATUS_PROCESSING));
        assertTrue(so.allowStatus(ServiceOrder.STATUS_CANCELLED));

        // set to PROCESSING
        so.setStatus(ServiceOrder.STATUS_PROCESSING);
        assertTrue(so.allowStatus(ServiceOrder.STATUS_FINISHED));
        assertTrue(so.allowStatus(ServiceOrder.STATUS_CANCELLED));

        // set to a status with no mapping (e.g., FINISHED) -> should be false
        so.setStatus(ServiceOrder.STATUS_FINISHED);
        assertFalse(so.allowStatus(ServiceOrder.STATUS_PENDING));
    }

    @Test
    public void testGetNameReturnsNullForUnknown() {
        ServiceOrder so = new ServiceOrder();
        so.setType((byte) 99);
        assertNull(so.getTypeName());
        so.setStatus((byte) 99);
        assertNull(so.getStatusName());
    }

    @Test
    public void testSaveCallsDaoWhenSet() {
        ServiceOrder so = new ServiceOrder();
        ServiceOrderDao mockDao = mock(ServiceOrderDao.class);
        so.setServiceOrderDao(mockDao);

        UserToken user = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();
        // should delegate to dao.save; no exception
        doNothing().when(mockDao).save(eq(so), any(UserToken.class));
        so.setId(1L);
        so.save(user);
        verify(mockDao).save(eq(so), any(UserToken.class));
    }
}
