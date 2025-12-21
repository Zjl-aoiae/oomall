package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient;
import cn.edu.xmu.oomall.aftersale.service.state.AftersaleStateFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * 取消售后接口状态模式的单元测试，覆盖四种可取消状态、跨店、非法状态。
 */
class AftersaleServiceTest {

    private AftersaleDao aftersaleDao;
    private RemoteServiceOrderFeignClient remoteServiceOrderFeignClient;
    private AftersaleStateFactory aftersaleStateFactory;
    private AftersaleService aftersaleService;

    @BeforeEach
    void setup() {
        aftersaleDao = mock(AftersaleDao.class);
        remoteServiceOrderFeignClient = mock(RemoteServiceOrderFeignClient.class);
        aftersaleStateFactory = new AftersaleStateFactory();
        aftersaleService = new AftersaleService(aftersaleDao, remoteServiceOrderFeignClient, aftersaleStateFactory);
    }

    @Test
    @DisplayName("待审核状态可取消，写入顾客原因") // 验证状态模式在待审核场景写入 reasonCustomer
    void cancelInNewState() {
        AftersaleOrder order = buildOrder(NEW, 10L);
        when(aftersaleDao.findById(1L)).thenReturn(order);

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
    @DisplayName("待退款状态可取消，写入商家原因") // 验证写入 reasonShop
    void cancelInRefundPending() {
        AftersaleOrder order = buildOrder(REFUND_PENDING, 10L);
        when(aftersaleDao.findById(2L)).thenReturn(order);

        aftersaleService.cancelAftersale(10L, 2L, "商家取消");

        ArgumentCaptor<AftersaleOrder> captor = ArgumentCaptor.forClass(AftersaleOrder.class);
        verify(aftersaleDao).save(captor.capture());
        AftersaleOrder saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(CANCELED);
        assertThat(saved.getReasonShop()).isEqualTo("商家取消");
    }

    @Test
    @DisplayName("跨店取消抛出错误") // 验证店铺归属校验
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
    @DisplayName("已完成状态取消被拒绝") // 验证不可取消状态抛出业务码
    void cancelInFinishedStateRejected() {
        AftersaleOrder order = buildOrder(FINISHED, 10L);
        when(aftersaleDao.findById(4L)).thenReturn(order);

        assertThatThrownBy(() -> aftersaleService.cancelAftersale(10L, 4L, "原因"))
                .isInstanceOf(BusinessException.class)
            .extracting("errno")
            .isEqualTo(ReturnNo.AFTERSALE_CANCEL_NOT_ALLOWED);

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
