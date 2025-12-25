package cn.edu.xmu.oomall.aftersale.service.state;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.CANCELED;
import static org.assertj.core.api.Assertions.assertThat;

class CancelableStateTest {

    private final CancelableState customerCancelable = new CancelableState(AftersaleStatus.NEW, true);

    @Test
    @DisplayName("supports 对 null 与不匹配状态返回 false")
    void supportsReturnsFalseForNullOrDifferentStatus() {
        assertThat(customerCancelable.supports(null)).isFalse();
        assertThat(customerCancelable.supports(AftersaleStatus.RETURN_PENDING)).isFalse();
    }

    @Test
    @DisplayName("cancel 会写入正确原因并更新状态时间")
    void cancelUpdatesOrderAndTime() {
        AftersaleOrder order = new AftersaleOrder();

        customerCancelable.cancel(order, "customer reason");

        assertThat(order.getStatus()).isEqualTo(CANCELED);
        assertThat(order.getReasonCustomer()).isEqualTo("customer reason");
        assertThat(order.getReasonShop()).isNull();
        assertThat(order.getConfirmTime()).isNotNull();
    }
}
