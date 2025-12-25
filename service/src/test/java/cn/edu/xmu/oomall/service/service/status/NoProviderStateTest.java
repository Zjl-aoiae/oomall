package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * NoProviderState 测试类
 */
public class NoProviderStateTest {

    @Test
    public void testCancelServiceOrder() {
        NoProviderState state = new NoProviderState();
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        serviceOrder.setType(ServiceOrder.TYPE_VISIT); // 设置type以避免数据库约束错误
        String reason = "测试取消原因";

        state.cancelServiceOrder(serviceOrder, reason);

        assertEquals(ServiceOrder.STATUS_CANCELED, serviceOrder.getStatus());
        assertEquals(reason, serviceOrder.getResult());
    }

    @Test
    public void testCancelServiceOrderWithNullReason() {
        NoProviderState state = new NoProviderState();
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        serviceOrder.setType(ServiceOrder.TYPE_VISIT); // 设置type以避免数据库约束错误

        state.cancelServiceOrder(serviceOrder, null);

        assertEquals(ServiceOrder.STATUS_CANCELED, serviceOrder.getStatus());
        assertNull(serviceOrder.getResult());
    }
}

