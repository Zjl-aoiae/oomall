package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 售后取消策略测试
 */
class AftersaleCancelStrategyTest {

    private AftersaleOrder aftersaleOrder;

    @BeforeEach
    void setUp() {
        aftersaleOrder = new AftersaleOrder();
        aftersaleOrder.setId(1L);
        aftersaleOrder.setShopId(10L);
        aftersaleOrder.setTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("待审核取消策略-支持状态0")
    void newCancelStrategySupports() {
        NewCancelStrategy strategy = new NewCancelStrategy();
        assertThat(strategy.supports(0)).isTrue();
        assertThat(strategy.supports(1)).isFalse();
        assertThat(strategy.supports(2)).isFalse();
    }

    @Test
    @DisplayName("待审核取消策略-执行后写入顾客原因")
    void newCancelStrategyExecute() {
        NewCancelStrategy strategy = new NewCancelStrategy();
        aftersaleOrder.setStatus(0);

        strategy.execute(aftersaleOrder, "客户撤销");

        assertThat(aftersaleOrder.getStatus()).isEqualTo(1); // 已取消
        assertThat(aftersaleOrder.getReasonCustomer()).isEqualTo("客户撤销");
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待退货取消策略-支持状态2")
    void returnPendingCancelStrategySupports() {
        ReturnPendingCancelStrategy strategy = new ReturnPendingCancelStrategy();
        assertThat(strategy.supports(2)).isTrue();
        assertThat(strategy.supports(0)).isFalse();
        assertThat(strategy.supports(1)).isFalse();
    }

    @Test
    @DisplayName("待退货取消策略-执行后写入顾客原因")
    void returnPendingCancelStrategyExecute() {
        ReturnPendingCancelStrategy strategy = new ReturnPendingCancelStrategy();
        aftersaleOrder.setStatus(2);

        strategy.execute(aftersaleOrder, "取消退货");

        assertThat(aftersaleOrder.getStatus()).isEqualTo(1); // 已取消
        assertThat(aftersaleOrder.getReasonCustomer()).isEqualTo("取消退货");
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待服务取消策略-支持状态3")
    void servicePendingCancelStrategySupports() {
        ServicePendingCancelStrategy strategy = new ServicePendingCancelStrategy();
        assertThat(strategy.supports(3)).isTrue();
        assertThat(strategy.supports(0)).isFalse();
        assertThat(strategy.supports(2)).isFalse();
    }

    @Test
    @DisplayName("待服务取消策略-执行后写入商家原因")
    void servicePendingCancelStrategyExecute() {
        ServicePendingCancelStrategy strategy = new ServicePendingCancelStrategy();
        aftersaleOrder.setStatus(3);

        strategy.execute(aftersaleOrder, "取消服务");

        assertThat(aftersaleOrder.getStatus()).isEqualTo(1); // 已取消
        assertThat(aftersaleOrder.getReasonShop()).isEqualTo("取消服务");
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }
}

