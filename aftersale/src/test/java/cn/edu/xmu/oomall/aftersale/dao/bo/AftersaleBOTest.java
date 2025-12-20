package cn.edu.xmu.oomall.aftersale.dao.bo;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.UserToken;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AftersaleBOTest {

    @Test
    void allowStatus_nulls_returnFalse() {
        Aftersale a = new Aftersale();
        a.setStatus(null);
        assertFalse(a.allowStatus(Aftersale.STATUS_FINISHED));
        assertFalse(a.allowStatus(null));
    }

    @Test
    void getNameMethods_unknownValues_returnNull() {
        Aftersale a = new Aftersale();
        a.setStatus((byte)99);
        a.setType((byte)99);
        assertNull(a.getStatusName());
        assertNull(a.getTypeName());
    }

    @Test
    void isReturnOrExchange_checks() {
        Aftersale a = new Aftersale();
        a.setType(Aftersale.TYPE_RETURN);
        assertTrue(a.isReturnOrExchange());
        a.setType(Aftersale.TYPE_REPAIR);
        assertFalse(a.isReturnOrExchange());
    }

    @Test
    void cancel_onlyAllowedStates() {
        Aftersale a = new Aftersale();
        a.setId(1L);
        a.setStatus(Aftersale.STATUS_NEW);
        UserToken user = new UserToken(1L, "u", null, null);
        a.cancel(user);
        assertEquals(Aftersale.STATUS_CANCELLED, a.getStatus());

        Aftersale b = new Aftersale();
        b.setStatus(Aftersale.STATUS_FINISHED);
        assertThrows(BusinessException.class, () -> b.cancel(user));
    }

    @Test
    void confirm_branches_confirmTrueFalse() {
        Aftersale a = new Aftersale();
        a.setId(1L);
        a.setStatus(Aftersale.STATUS_NEW);
        UserToken user = new UserToken(1L, "u", null, null);

        // refund/other type -> finished
        a.setType(Aftersale.TYPE_REFUND);
        a.confirm(true, "ok", null, user);
        assertEquals(Aftersale.STATUS_FINISHED, a.getStatus());

        // return type -> wait send back
        Aftersale r = new Aftersale();
        r.setStatus(Aftersale.STATUS_NEW);
        r.confirm(true, null, Aftersale.TYPE_RETURN, user);
        assertEquals(Aftersale.STATUS_WAIT_SEND_BACK, r.getStatus());

        // not confirmed -> rejected
        Aftersale n = new Aftersale();
        n.setStatus(Aftersale.STATUS_NEW);
        n.confirm(false, null, null, user);
        assertEquals(Aftersale.STATUS_REJECTED, n.getStatus());
    }

    @Test
    void receive_checks() {
        Aftersale a = new Aftersale();
        a.setType(Aftersale.TYPE_RETURN);
        a.setStatus(Aftersale.STATUS_WAIT_RECEIVE);
        UserToken user = new UserToken(1L, "u", null, null);
        a.receive(true, null, "s", user);
        assertTrue(a.getStatus().equals(Aftersale.STATUS_WAIT_SEND_OUT) || a.getStatus().equals(Aftersale.STATUS_FINISHED));

        Aftersale b = new Aftersale();
        b.setType(Aftersale.TYPE_REFUND);
        b.setStatus(Aftersale.STATUS_WAIT_RECEIVE);
        assertThrows(BusinessException.class, () -> b.receive(true, null, null, user));
    }
}
