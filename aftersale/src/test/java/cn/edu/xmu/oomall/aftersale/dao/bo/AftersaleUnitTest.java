package cn.edu.xmu.oomall.aftersale.dao.bo;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AftersaleUnitTest {

    @Test
    public void testAllowStatusAndChangeAndCancel() {
        Aftersale a = new Aftersale();
        // null status
        assertFalse(a.allowStatus(Aftersale.STATUS_PROCESSING));

        a.setStatus(Aftersale.STATUS_NEW);
        assertTrue(a.allowStatus(Aftersale.STATUS_PROCESSING));
        assertTrue(a.allowStatus(Aftersale.STATUS_WAIT_SEND_BACK));

        // change status to PROCESSING
        UserToken u = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();
        a.changeStatus(Aftersale.STATUS_PROCESSING, u);
        assertEquals(Aftersale.STATUS_PROCESSING, a.getStatus());

        // cancel allowed when PROCESSING
        a.setStatus(Aftersale.STATUS_PROCESSING);
        a.cancel(u);
        assertEquals(Aftersale.STATUS_CANCELLED, a.getStatus());
    }

    @Test
    public void testChangeStatusThrowsWhenNotAllowed() {
        Aftersale a = new Aftersale();
        a.setStatus(Aftersale.STATUS_FINISHED);
        UserToken u = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();
        assertThrows(BusinessException.class, () -> a.changeStatus(Aftersale.STATUS_NEW, u));
    }

    @Test
    public void testConfirmTransitions() {
        Aftersale a = new Aftersale();
        a.setStatus(Aftersale.STATUS_NEW);
        a.setType(Aftersale.TYPE_RETURN);
        UserToken u = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();

        // confirm true for return -> WAIT_SEND_BACK
        a.confirm(true, "ok", null, u);
        assertEquals(Aftersale.STATUS_WAIT_SEND_BACK, a.getStatus());

        // confirm false leads to REJECTED
        a.setStatus(Aftersale.STATUS_NEW);
        a.confirm(false, "no", null, u);
        assertEquals(Aftersale.STATUS_REJECTED, a.getStatus());
    }

    @Test
    public void testReceiveThrowsWhenNotReturnOrExchange() {
        Aftersale a = new Aftersale();
        a.setType(Aftersale.TYPE_REPAIR);
        a.setStatus(Aftersale.STATUS_WAIT_RECEIVE);
        UserToken u = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();
        assertThrows(BusinessException.class, () -> a.receive(true, "ok", "SN", u));
    }

    @Test
    public void testReceiveThrowsWhenWrongStatus() {
        Aftersale a = new Aftersale();
        a.setType(Aftersale.TYPE_RETURN);
        a.setStatus(Aftersale.STATUS_PROCESSING);
        UserToken u = UserToken.builder().id(1L).name("u").departId(0L).userLevel(1).build();
        assertThrows(BusinessException.class, () -> a.receive(true, "ok", "SN", u));
    }
}
