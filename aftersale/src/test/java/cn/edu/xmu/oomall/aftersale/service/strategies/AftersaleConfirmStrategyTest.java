package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 售后确认策略测试
 */
class AftersaleConfirmStrategyTest {

    private AftersaleOrder aftersaleOrder;

    @BeforeEach
    void setUp() {
        aftersaleOrder = new AftersaleOrder();
        aftersaleOrder.setId(1L);
        aftersaleOrder.setStatus(0); // 待审核
        aftersaleOrder.setShopId(10L);
        aftersaleOrder.setTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("仅退款策略-支持RefundOnly")
    void refundOnlyStrategySupports() {
        RefundOnlyConfirmStrategy strategy = new RefundOnlyConfirmStrategy();
        assertThat(strategy.supports(Confirm.RefundOnly)).isTrue();
        assertThat(strategy.supports(Confirm.RefundAndReturn)).isFalse();
        assertThat(strategy.supports(Confirm.Service)).isFalse();
        assertThat(strategy.supports(Confirm.Reject)).isFalse();
    }

    @Test
    @DisplayName("仅退款策略-执行后状态变为已完成")
    void refundOnlyStrategyExecute() {
        RefundOnlyConfirmStrategy strategy = new RefundOnlyConfirmStrategy();
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        strategy.execute(aftersaleOrder, dto);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(5); // 已完成
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("退款退货策略-支持RefundAndReturn")
    void refundAndReturnStrategySupports() {
        RefundAndReturnConfirmStrategy strategy = new RefundAndReturnConfirmStrategy();
        assertThat(strategy.supports(Confirm.RefundAndReturn)).isTrue();
        assertThat(strategy.supports(Confirm.RefundOnly)).isFalse();
    }

    @Test
    @DisplayName("退款退货策略-执行后状态变为待退货")
    void refundAndReturnStrategyExecute() {
        RefundAndReturnConfirmStrategy strategy = new RefundAndReturnConfirmStrategy();
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundAndReturn);

        strategy.execute(aftersaleOrder, dto);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(2); // 待退货
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("拒绝策略-支持Reject")
    void rejectStrategySupports() {
        RejectConfirmStrategy strategy = new RejectConfirmStrategy();
        assertThat(strategy.supports(Confirm.Reject)).isTrue();
        assertThat(strategy.supports(Confirm.RefundOnly)).isFalse();
    }

    @Test
    @DisplayName("拒绝策略-执行后状态变为已拒绝")
    void rejectStrategyExecute() {
        RejectConfirmStrategy strategy = new RejectConfirmStrategy();
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.Reject);

        strategy.execute(aftersaleOrder, dto);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(4); // 已拒绝
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("服务策略-支持Service")
    void serviceStrategySupports() {
        // 需要mock RemoteServiceOrderFeignClient
        cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient feignClient = 
            org.mockito.Mockito.mock(cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient.class);
        ServiceConfirmStrategy strategy = new ServiceConfirmStrategy(feignClient);
        assertThat(strategy.supports(Confirm.Service)).isTrue();
        assertThat(strategy.supports(Confirm.RefundOnly)).isFalse();
    }

    @Test
    @DisplayName("服务策略-执行后状态变为待服务")
    void serviceStrategyExecute() {
        // 需要mock RemoteServiceOrderFeignClient
        cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient feignClient = 
            org.mockito.Mockito.mock(cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient.class);
        ServiceConfirmStrategy strategy = new ServiceConfirmStrategy(feignClient);
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.Service);
        dto.setServiceType(1);
        aftersaleOrder.setContact("张三");
        aftersaleOrder.setMobile("13800138000");
        aftersaleOrder.setAddress("测试地址");

        strategy.execute(aftersaleOrder, dto);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(3); // 待服务
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }
}

