package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * UnstartedMailState 测试类
 */
public class UnstartedMailStateTest {

    @Test
    public void testCancelServiceOrder() {
        UnstartedMailState state = new UnstartedMailState();
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        serviceOrder.setType(ServiceOrder.TYPE_MAIL);
        String reason = "测试取消原因";

        state.cancelServiceOrder(serviceOrder, reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, serviceOrder.getStatus());
        assertEquals(reason, serviceOrder.getResult());
    }
}

