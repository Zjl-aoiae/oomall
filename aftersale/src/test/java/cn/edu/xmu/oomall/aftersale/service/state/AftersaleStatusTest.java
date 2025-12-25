package cn.edu.xmu.oomall.aftersale.service.state;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

class AftersaleStatusTest {

    @Test
    @DisplayName("可取消状态判断")
    void cancelableStatuses() {
        assertThat(isCancelable(NEW)).isTrue();
        assertThat(isCancelable(REFUND_PENDING)).isTrue();
        assertThat(isCancelable(RETURN_PENDING)).isTrue();
        assertThat(isCancelable(SERVICE_PENDING)).isTrue();
    }

    @Test
    @DisplayName("不可取消状态判断")
    void nonCancelableStatuses() {
        assertThat(isCancelable(REJECTED)).isFalse();
        assertThat(isCancelable(FINISHED)).isFalse();
        assertThat(isCancelable(CANCELED)).isFalse();
        assertThat(isCancelable(null)).isFalse();
    }
}
