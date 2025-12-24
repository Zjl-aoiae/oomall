package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategyFactory;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 售后服务单元测试，覆盖取消售后、确认售后等功能。
 */
class AftersaleServiceTest {

    private AftersaleDao aftersaleDao;
    private AftersaleConfirmStrategyFactory confirmStrategyFactory;
    private AftersaleCancelStrategyFactory cancelStrategyFactory;
    private AftersaleService aftersaleService;

    @BeforeEach
    void setup() {
        aftersaleDao = mock(AftersaleDao.class);
        // 创建策略工厂的mock，实际测试中可以使用真实的工厂
        confirmStrategyFactory = mock(AftersaleConfirmStrategyFactory.class);
        cancelStrategyFactory = mock(AftersaleCancelStrategyFactory.class);
        aftersaleService = new AftersaleService(aftersaleDao, confirmStrategyFactory, cancelStrategyFactory);
    }

    // ========== 取消售后测试 ==========

    @Test
    @DisplayName("待审核状态可取消，写入顾客原因")
    void cancelInNewState() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        // Mock取消策略
        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy.class);
        when(cancelStrategyFactory.getStrategy(NEW)).thenReturn(strategy);
        doAnswer(invocation -> {
            AftersaleOrder o = invocation.getArgument(0);
            o.setStatus(CANCELED);
            o.setReasonCustomer(invocation.getArgument(1));
            o.setConfirmTime(LocalDateTime.now());
            return null;
        }).when(strategy).execute(any(AftersaleOrder.class), anyString());

        aftersaleService.cancelAftersale(10L, 1L, "客户撤销");

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        AftersaleOrder saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(CANCELED);
        assertThat(saved.getReasonCustomer()).isEqualTo("客户撤销");
        assertThat(saved.getReasonShop()).isNull();
        assertThat(saved.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("待退货状态可取消")
    void cancelInReturnPending() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(5L)).thenReturn(order);

        // Mock取消策略
        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy.class);
        when(cancelStrategyFactory.getStrategy(RETURN_PENDING)).thenReturn(strategy);
        doAnswer(invocation -> {
            AftersaleOrder o = invocation.getArgument(0);
            o.setStatus(CANCELED);
            return null;
        }).when(strategy).execute(any(AftersaleOrder.class), anyString());

        aftersaleService.cancelAftersale(10L, 5L, "取消退货");

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        AftersaleOrder saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(CANCELED);
    }

    @Test
    @DisplayName("待服务状态可取消")
    void cancelInServicePending() {
        AftersaleOrder order = buildOrder(SERVICE_PENDING, 10L);
        when(aftersaleDao.findById(6L)).thenReturn(order);

        // Mock取消策略
        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy.class);
        when(cancelStrategyFactory.getStrategy(SERVICE_PENDING)).thenReturn(strategy);
        doAnswer(invocation -> {
            AftersaleOrder o = invocation.getArgument(0);
            o.setStatus(CANCELED);
            return null;
        }).when(strategy).execute(any(AftersaleOrder.class), anyString());

        aftersaleService.cancelAftersale(10L, 6L, "取消服务");

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        AftersaleOrder saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(CANCELED);
    }

    @Test
    @DisplayName("跨店取消抛出错误")
    void cancelCrossShop() {
        AftersaleOrder order = buildOrder(NEW, 11L);
        when(aftersaleDao.findById(3L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 3L, "原因"))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_SHOP_ID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("已完成状态取消被拒绝")
    void cancelInFinishedStateRejected() {
        AftersaleOrder order = buildOrder(FINISHED, 10L);
        when(aftersaleDao.findById(4L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 4L, "原因"))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("已拒绝状态取消被拒绝")
    void cancelInRejectedStateRejected() {
        AftersaleOrder order = buildOrder(REJECTED, 10L);
        when(aftersaleDao.findById(7L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 7L, "原因"))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("售后单不存在时取消抛出错误")
    void cancelWhenAftersaleNotExists() {
        when(aftersaleDao.findById(999L)).thenReturn(null);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 999L, "原因"))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_NULL_ID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("取消原因为空时抛出错误")
    void cancelWithEmptyReason() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 1L, ""))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.FIELD_NOTVALID);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 1L, null))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.FIELD_NOTVALID);

        verify(aftersaleDao, never()).save(any());
    }

    // ========== 确认售后测试 ==========

    @Test
    @DisplayName("确认售后-仅退款策略")
    void confirmAftersaleWithRefundOnly() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);
        dto.setConclusion("同意退款");

        // 需要mock策略工厂返回策略
        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy.class);
        when(confirmStrategyFactory.getStrategy(Confirm.RefundOnly)).thenReturn(strategy);

        aftersaleService.confirmAftersale(10L, 1L, dto);

        verify(strategy).execute(eq(order), eq(dto));
        verify(aftersaleDao).save(order);
        assertThat(order.getReasonShop()).isEqualTo("同意退款");
    }

    @Test
    @DisplayName("确认售后-跨店抛出错误")
    void confirmAftersaleCrossShop() {
        AftersaleOrder order = buildOrder(NEW, 11L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        assertThatThrownBy(() -> aftersaleService.confirmAftersale(10L, 1L, dto))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_SHOP_ID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("确认售后-售后单不存在时抛出错误")
    void confirmAftersaleWhenNotExists() {
        when(aftersaleDao.findById(999L)).thenReturn(null);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        assertThatThrownBy(() -> aftersaleService.confirmAftersale(10L, 999L, dto))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_NULL_ID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("确认售后-非待审核状态抛出错误")
    void confirmAftersaleWithWrongStatus() {
        AftersaleOrder order = buildOrder(FINISHED, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        assertThatThrownBy(() -> aftersaleService.confirmAftersale(10L, 1L, dto))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    private AftersaleOrder buildOrder(int status, Long shopId) {
        AftersaleOrder order = new AftersaleOrder();
        order.setId(1L);
        order.setStatus(status);
        order.setShopId(shopId);
        order.setTime(LocalDateTime.now());
        return order;
    }
}
