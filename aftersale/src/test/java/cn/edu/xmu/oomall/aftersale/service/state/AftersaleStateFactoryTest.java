package cn.edu.xmu.oomall.aftersale.service.state;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AftersaleStateFactoryTest {

    private final AftersaleStateFactory factory = new AftersaleStateFactory();

    @Test
    @DisplayName("待审核状态取消写入顾客原因")
    void cancelFromNewUsesCustomerReason() {
        AftersaleOrder order = new AftersaleOrder();
        order.setStatus(NEW);

        factory.from(NEW).cancel(order, "customer reason");

        assertThat(order.getStatus()).isEqualTo(CANCELED);
        assertThat(order.getReasonCustomer()).isEqualTo("customer reason");
        assertThat(order.getReasonShop()).isNull();
        assertThat(order.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待退款状态取消写入商家原因")
    void cancelFromRefundPendingUsesShopReason() {
        AftersaleOrder order = new AftersaleOrder();
        order.setStatus(REFUND_PENDING);

        factory.from(REFUND_PENDING).cancel(order, "shop reason");

        assertThat(order.getStatus()).isEqualTo(CANCELED);
        assertThat(order.getReasonShop()).isEqualTo("shop reason");
        assertThat(order.getReasonCustomer()).isNull();
    }

    @Test
    @DisplayName("不可取消状态抛出业务异常")
    void unsupportedStatusThrows() {
        AftersaleOrder order = new AftersaleOrder();
        order.setStatus(REJECTED);

        assertThatThrownBy(() -> factory.from(order.getStatus()))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.AFTERSALE_CANCEL_NOT_ALLOWED);
    }
}
