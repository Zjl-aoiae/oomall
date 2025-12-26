package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.AftersaleType;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
import cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus;
import cn.edu.xmu.oomall.aftersale.feign.RemotePackageClient;
import cn.edu.xmu.oomall.aftersale.feign.RemoteServiceCancelClient;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 售后取消策略测试
 */
class AftersaleCancelStrategyTest {

    private AftersaleOrder aftersaleOrder;
    private RemotePackageClient packageClient;
    private RemoteServiceCancelClient serviceCancelClient;

    @BeforeEach
    void setUp() {
        aftersaleOrder = new AftersaleOrder();
        aftersaleOrder.setId(1L);
        aftersaleOrder.setShopId(10L);
        aftersaleOrder.setTime(LocalDateTime.now());
        aftersaleOrder.setType(AftersaleType.RETURN);

        packageClient = Mockito.mock(RemotePackageClient.class);
        serviceCancelClient = Mockito.mock(RemoteServiceCancelClient.class);
        Mockito.when(packageClient.cancelPackage(Mockito.anyLong(), Mockito.anyLong()))
                .thenReturn(new ReturnObject(ReturnNo.OK));
        Mockito.when(serviceCancelClient.cancelService(Mockito.anyLong(), Mockito.anyString()))
                .thenReturn(new ReturnObject(ReturnNo.OK));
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
        aftersaleOrder.setType(AftersaleType.RETURN);

        strategy.execute(aftersaleOrder, "客户撤销", CancelOperator.CUSTOMER);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(AftersaleStatus.CANCELED);
        assertThat(aftersaleOrder.getReasonCustomer()).isEqualTo("客户撤销");
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待退货取消策略-支持状态2")
    void returnPendingCancelStrategySupports() {
        ReturnPendingCancelStrategy strategy = new ReturnPendingCancelStrategy(packageClient);
        assertThat(strategy.supports(2)).isTrue();
        assertThat(strategy.supports(0)).isFalse();
        assertThat(strategy.supports(1)).isFalse();
    }

    @Test
    @DisplayName("待退货取消策略-执行后写入顾客原因")
    void returnPendingCancelStrategyExecute() {
        ReturnPendingCancelStrategy strategy = new ReturnPendingCancelStrategy(packageClient);
        aftersaleOrder.setStatus(2);
        aftersaleOrder.setType(AftersaleType.RETURN);

        strategy.execute(aftersaleOrder, "取消退货", CancelOperator.CUSTOMER);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(AftersaleStatus.CANCELED);
        assertThat(aftersaleOrder.getReasonCustomer()).isEqualTo("取消退货");
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待退货取消策略-存在运单时撤回并清空")
    void returnPendingCancelStrategyExecuteWithExpress() {
        ReturnPendingCancelStrategy strategy = new ReturnPendingCancelStrategy(packageClient);
        aftersaleOrder.setStatus(2);
        aftersaleOrder.setType(AftersaleType.EXCHANGE);
        aftersaleOrder.setExpressId(123L);

        strategy.execute(aftersaleOrder, "取消退货", CancelOperator.CUSTOMER);

        assertThat(aftersaleOrder.getExpressId()).isNull();
        assertThat(aftersaleOrder.getStatus()).isEqualTo(AftersaleStatus.CANCELED);
    }

    @Test
    @DisplayName("待服务取消策略-支持状态3")
    void servicePendingCancelStrategySupports() {
        ServicePendingCancelStrategy strategy = new ServicePendingCancelStrategy(serviceCancelClient);
        assertThat(strategy.supports(3)).isTrue();
        assertThat(strategy.supports(0)).isFalse();
        assertThat(strategy.supports(2)).isFalse();
    }

    @Test
    @DisplayName("待服务取消策略-执行后写入商家原因")
    void servicePendingCancelStrategyExecute() {
        ServicePendingCancelStrategy strategy = new ServicePendingCancelStrategy(serviceCancelClient);
        aftersaleOrder.setStatus(3);
        aftersaleOrder.setType(AftersaleType.REPAIR);

        strategy.execute(aftersaleOrder, "取消服务", CancelOperator.SHOP);

        assertThat(aftersaleOrder.getStatus()).isEqualTo(AftersaleStatus.CANCELED);
        assertThat(aftersaleOrder.getReasonShop()).isEqualTo("取消服务");
        assertThat(aftersaleOrder.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待服务取消策略-顾客取消且撤回服务单")
    void servicePendingCancelStrategyExecuteByCustomerWithServiceOrder() {
        ServicePendingCancelStrategy strategy = new ServicePendingCancelStrategy(serviceCancelClient);
        aftersaleOrder.setStatus(3);
        aftersaleOrder.setType(AftersaleType.REPAIR);
        aftersaleOrder.setServiceOrderId("456");

        strategy.execute(aftersaleOrder, "不用维修了", CancelOperator.CUSTOMER);

        assertThat(aftersaleOrder.getServiceOrderId()).isNull();
        assertThat(aftersaleOrder.getReasonCustomer()).isEqualTo("不用维修了");
        assertThat(aftersaleOrder.getStatus()).isEqualTo(AftersaleStatus.CANCELED);
    }

    @Test
    @DisplayName("待退货策略-非退货/换货类型拒绝取消")
    void returnPendingCancelStrategyRejectsWrongType() {
        ReturnPendingCancelStrategy strategy = new ReturnPendingCancelStrategy(packageClient);
        aftersaleOrder.setStatus(2);
        aftersaleOrder.setType(AftersaleType.REPAIR);

        assertThatThrownBy(() -> strategy.execute(aftersaleOrder, "类型不匹配", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);
    }

    @Test
    @DisplayName("待服务策略-非维修类型拒绝取消")
    void servicePendingCancelStrategyRejectsWrongType() {
        ServicePendingCancelStrategy strategy = new ServicePendingCancelStrategy(serviceCancelClient);
        aftersaleOrder.setStatus(3);
        aftersaleOrder.setType(AftersaleType.RETURN);

        assertThatThrownBy(() -> strategy.execute(aftersaleOrder, "类型不匹配", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);
    }
}

