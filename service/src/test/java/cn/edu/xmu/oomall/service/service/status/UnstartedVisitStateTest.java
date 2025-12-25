package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * UnstartedVisitState 测试类
 */
public class UnstartedVisitStateTest {

    @Test
    public void testCancelServiceOrder() {
        UnstartedVisitState state = new UnstartedVisitState();
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        serviceOrder.setType(ServiceOrder.TYPE_VISIT);
        String reason = "测试取消原因";

        state.cancelServiceOrder(serviceOrder, reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, serviceOrder.getStatus());
        assertEquals(reason, serviceOrder.getResult());
    }
}

