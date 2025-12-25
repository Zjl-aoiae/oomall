package cn.edu.xmu.oomall.aftersale.dao.bo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AftersaleOrderTest {

    @Test
    @DisplayName("Builder 赋值成功")
    void builderSetsFields() {
        LocalDateTime now = LocalDateTime.now();
        AftersaleOrder order = AftersaleOrder.builder()
                .id(1L)
                .type(0)
                .quantity(2)
                .address("addr")
                .contact("c")
                .mobile("m")
                .serialNo("sn")
                .orderId(9L)
                .orderItemId(3)
                .status(5)
                .applyRefundAmount(100L)
                .time(now)
                .result(1)
                .reasonCustomer("rc")
                .reasonShop("rs")
                .shopId(10L)
                .serviceOrderId("svc")
                .expressId(7L)
                .confirmTime(now)
                .confirmedBy(8L)
                .build();

        assertThat(order.getId()).isEqualTo(1L);
        assertThat(order.getReasonCustomer()).isEqualTo("rc");
        assertThat(order.getReasonShop()).isEqualTo("rs");
        assertThat(order.getConfirmTime()).isEqualTo(now);
        assertThat(order.getOrderItemId()).isEqualTo(3);
    }
}
