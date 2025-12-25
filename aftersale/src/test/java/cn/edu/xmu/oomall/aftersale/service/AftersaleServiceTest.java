package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveDto;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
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
        }).when(strategy).execute(any(AftersaleOrder.class), anyString(), any(CancelOperator.class));

        aftersaleService.cancelAftersale(10L, 1L, "客户撤销", CancelOperator.CUSTOMER);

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
        }).when(strategy).execute(any(AftersaleOrder.class), anyString(), any(CancelOperator.class));

        aftersaleService.cancelAftersale(10L, 5L, "取消退货", CancelOperator.CUSTOMER);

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
        }).when(strategy).execute(any(AftersaleOrder.class), anyString(), any(CancelOperator.class));

        aftersaleService.cancelAftersale(10L, 6L, "取消服务", CancelOperator.CUSTOMER);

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

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 3L, "原因", CancelOperator.CUSTOMER))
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

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 4L, "原因", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("商户取消但状态非待服务抛出错误")
    void cancelByShopWithWrongStatus() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(12L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 12L, "商户误操作", CancelOperator.SHOP))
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

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 7L, "原因", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("售后单不存在时取消抛出错误")
    void cancelWhenAftersaleNotExists() {
        when(aftersaleDao.findById(999L)).thenReturn(null);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 999L, "原因", CancelOperator.CUSTOMER))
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

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 1L, "", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.FIELD_NOTVALID);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 1L, null, CancelOperator.CUSTOMER))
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

    @Test
    @DisplayName("确认售后-退款并退货策略")
    void confirmAftersaleWithRefundAndReturn() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(2L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundAndReturn);
        dto.setConclusion("同意退款并退货");

        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy.class);
        when(confirmStrategyFactory.getStrategy(Confirm.RefundAndReturn)).thenReturn(strategy);

        aftersaleService.confirmAftersale(10L, 2L, dto);

        verify(strategy).execute(eq(order), eq(dto));
        verify(aftersaleDao).save(order);
        assertThat(order.getReasonShop()).isEqualTo("同意退款并退货");
    }

    @Test
    @DisplayName("确认售后-服务策略")
    void confirmAftersaleWithService() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(3L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.Service);
        dto.setConclusion("同意提供服务");
        dto.setServiceType(0); // 上门服务

        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy.class);
        when(confirmStrategyFactory.getStrategy(Confirm.Service)).thenReturn(strategy);

        aftersaleService.confirmAftersale(10L, 3L, dto);

        verify(strategy).execute(eq(order), eq(dto));
        verify(aftersaleDao).save(order);
        assertThat(order.getReasonShop()).isEqualTo("同意提供服务");
    }

    @Test
    @DisplayName("确认售后-拒绝策略")
    void confirmAftersaleWithReject() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(4L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.Reject);
        dto.setConclusion("拒绝原因：不符合退款条件");

        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy.class);
        when(confirmStrategyFactory.getStrategy(Confirm.Reject)).thenReturn(strategy);

        aftersaleService.confirmAftersale(10L, 4L, dto);

        verify(strategy).execute(eq(order), eq(dto));
        verify(aftersaleDao).save(order);
        assertThat(order.getReasonShop()).isEqualTo("拒绝原因：不符合退款条件");
    }

    @Test
    @DisplayName("确认售后-结论为空时正常处理")
    void confirmAftersaleWithEmptyConclusion() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(5L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);
        dto.setConclusion(null);

        cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy strategy = 
            mock(cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy.class);
        when(confirmStrategyFactory.getStrategy(Confirm.RefundOnly)).thenReturn(strategy);

        aftersaleService.confirmAftersale(10L, 5L, dto);

        verify(strategy).execute(eq(order), eq(dto));
        verify(aftersaleDao).save(order);
        assertThat(order.getReasonShop()).isNull();
    }

    @Test
    @DisplayName("确认售后-待退款状态抛出错误")
    void confirmAftersaleInRefundPendingStatus() {
        AftersaleOrder order = buildOrder(REFUND_PENDING, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        assertThatThrownBy(() -> aftersaleService.confirmAftersale(10L, 1L, dto))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("确认售后-待退货状态抛出错误")
    void confirmAftersaleInReturnPendingStatus() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        assertThatThrownBy(() -> aftersaleService.confirmAftersale(10L, 1L, dto))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("确认售后-待服务状态抛出错误")
    void confirmAftersaleInServicePendingStatus() {
        AftersaleOrder order = buildOrder(SERVICE_PENDING, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);

        assertThatThrownBy(() -> aftersaleService.confirmAftersale(10L, 1L, dto))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("取消售后-待退款状态抛出错误（状态不允许）")
    void cancelInRefundPendingRejected() {
        // 注意：根据代码，cancelAftersale 只允许 NEW(0), RETURN_PENDING(2), SERVICE_PENDING(3)
        // REFUND_PENDING(1) 不在允许列表中，所以这个测试应该抛出错误
        AftersaleOrder order = buildOrder(REFUND_PENDING, 10L);
        when(aftersaleDao.findById(8L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 8L, "原因", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    // ========== 验收退货测试 ==========

    @Test
    @DisplayName("验收通过：待退货转已完成，记录商家结论")
    void receiveReturnedGoodsPass() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        order.setType(0); // 退货
        when(aftersaleDao.findById(20L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(true);
        dto.setGoodsStatus("箱说齐全");
        dto.setConclusion("外观完好，退款中");

        aftersaleService.receiveReturnedGoods(10L, 20L, dto);

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        AftersaleOrder saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(FINISHED);
        assertThat(saved.getResult()).isZero();
        assertThat(saved.getReasonShop()).contains("外观完好");
        assertThat(saved.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("验收不通过：待退货转已拒绝")
    void receiveReturnedGoodsReject() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        order.setType(0);
        when(aftersaleDao.findById(21L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(false);
        dto.setGoodsStatus("屏幕碎裂");
        dto.setConclusion("人为损坏不退");

        aftersaleService.receiveReturnedGoods(10L, 21L, dto);

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        AftersaleOrder saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(REJECTED);
        assertThat(saved.getResult()).isEqualTo(1);
        assertThat(saved.getReasonShop()).contains("人为损坏");
        assertThat(saved.getConfirmTime()).isNotNull();
    }

    @Test
    @DisplayName("验收时售后类型不支持退货流程")
    void receiveReturnedGoodsWithWrongType() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        order.setType(2); // 维修
        when(aftersaleDao.findById(22L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(true);

        assertThatThrownBy(() -> aftersaleService.receiveReturnedGoods(10L, 22L, dto))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("验收时状态非待退货抛出错误")
    void receiveReturnedGoodsWithWrongStatus() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        order.setType(0);
        when(aftersaleDao.findById(23L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(true);

        assertThatThrownBy(() -> aftersaleService.receiveReturnedGoods(10L, 23L, dto))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.AFTERSALE_WRONG_STATUS);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("验收请求缺少qualified抛出字段非法")
    void receiveReturnedGoodsWithInvalidDto() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        order.setType(0);
        when(aftersaleDao.findById(24L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setGoodsStatus("缺失标志");

        assertThatThrownBy(() -> aftersaleService.receiveReturnedGoods(10L, 24L, dto))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.FIELD_NOTVALID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("验收请求为null抛出字段非法")
    void receiveReturnedGoodsWithNullDto() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(25L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.receiveReturnedGoods(10L, 25L, null))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.FIELD_NOTVALID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("验收请求结论超长抛出字段非法")
    void receiveReturnedGoodsWithLongConclusion() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(26L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(true);
        dto.setConclusion("x".repeat(501));

        assertThatThrownBy(() -> aftersaleService.receiveReturnedGoods(10L, 26L, dto))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.FIELD_NOTVALID);

        verify(aftersaleDao, never()).save(any());
    }

    @Test
    @DisplayName("验收仅记录货物状态")
    void receiveReturnedGoodsOnlyGoodsStatus() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(27L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(true);
        dto.setGoodsStatus("仅状态");

        aftersaleService.receiveReturnedGoods(10L, 27L, dto);

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        assertThat(captor.getValue().getReasonShop()).contains("仅状态");
    }

    @Test
    @DisplayName("验收仅记录结论且修剪空白")
    void receiveReturnedGoodsOnlyConclusion() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(28L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(false);
        dto.setConclusion("  仅结论  ");

        aftersaleService.receiveReturnedGoods(10L, 28L, dto);

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        assertThat(captor.getValue().getReasonShop()).contains("仅结论");
    }

    @Test
    @DisplayName("验收无状态无结论不写入reasonShop")
    void receiveReturnedGoodsWithEmptyMemo() {
        AftersaleOrder order = buildOrder(RETURN_PENDING, 10L);
        when(aftersaleDao.findById(29L)).thenReturn(order);

        ReceiveDto dto = new ReceiveDto();
        dto.setQualified(true);

        aftersaleService.receiveReturnedGoods(10L, 29L, dto);

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        assertThat(captor.getValue().getReasonShop()).isNull();
    }

    @Test
    @DisplayName("商户取消时reason为空白字符抛出字段非法")
    void cancelAftersaleWithBlankReason() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(30L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 30L, "   ", CancelOperator.CUSTOMER))
                .isInstanceOf(BusinessException.class)
                .extracting("errno")
                .isEqualTo(ReturnNo.FIELD_NOTVALID);

        verify(aftersaleDao, never()).save(any());
    }

    private AftersaleOrder buildOrder(int status, Long shopId) {
        AftersaleOrder order = new AftersaleOrder();
        order.setId(1L);
        order.setStatus(status);
        order.setShopId(shopId);
        order.setTime(LocalDateTime.now());
        order.setType(0); // 默认退货类型，便于验收测试
        return order;
    }
}
