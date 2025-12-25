package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * InProgressVisitState 测试类
 */
public class InProgressVisitStateTest {

    @Test
    public void testCancelServiceOrder() {
        InProgressVisitState state = new InProgressVisitState();
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setStatus(ServiceOrder.STATUS_IN_PROGRESS);
        serviceOrder.setType(ServiceOrder.TYPE_VISIT);
        String reason = "测试取消原因";

        state.cancelServiceOrder(serviceOrder, reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, serviceOrder.getStatus());
        assertEquals(reason, serviceOrder.getResult());
    }
}

