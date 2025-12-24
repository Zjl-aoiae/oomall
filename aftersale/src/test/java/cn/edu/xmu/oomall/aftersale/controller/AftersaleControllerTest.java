package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 售后Controller层单元测试
 */
@WebMvcTest(AftersaleController.class)
@AutoConfigureMockMvc
class AftersaleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AftersaleService aftersaleService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Long SHOP_ID = 10L;
    private static final Long AFTERSALE_ID = 1L;

    @BeforeEach
    void setUp() {
        reset(aftersaleService);
    }

    @Test
    @DisplayName("确认售后-成功")
    void confirmAftersaleSuccess() throws Exception {
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);
        dto.setConclusion("同意退款");

        doNothing().when(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/confirm", SHOP_ID, AFTERSALE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(aftersaleService, times(1)).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));
    }

    @Test
    @DisplayName("确认售后-仅退款")
    void confirmAftersaleWithRefundOnly() throws Exception {
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundOnly);
        dto.setConclusion("同意退款");

        doNothing().when(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/confirm", SHOP_ID, AFTERSALE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));
    }

    @Test
    @DisplayName("确认售后-退款退货")
    void confirmAftersaleWithRefundAndReturn() throws Exception {
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.RefundAndReturn);
        dto.setConclusion("同意退货退款");

        doNothing().when(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/confirm", SHOP_ID, AFTERSALE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));
    }

    @Test
    @DisplayName("确认售后-服务")
    void confirmAftersaleWithService() throws Exception {
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.Service);
        dto.setConclusion("同意服务");
        dto.setServiceType(1);

        doNothing().when(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/confirm", SHOP_ID, AFTERSALE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));
    }

    @Test
    @DisplayName("确认售后-拒绝")
    void confirmAftersaleWithReject() throws Exception {
        ConfirmDto dto = new ConfirmDto();
        dto.setConfirm(Confirm.Reject);
        dto.setConclusion("拒绝原因：不符合售后条件");

        doNothing().when(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/confirm", SHOP_ID, AFTERSALE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(aftersaleService).confirmAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), any(ConfirmDto.class));
    }

    @Test
    @DisplayName("取消售后-成功")
    void cancelAftersaleSuccess() throws Exception {
        String reason = "客户撤销";

        doNothing().when(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/{reason}/cancel", SHOP_ID, AFTERSALE_ID, reason))
                .andExpect(status().isOk());

        verify(aftersaleService, times(1)).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));
    }

    @Test
    @DisplayName("取消售后-商家取消")
    void cancelAftersaleByShop() throws Exception {
        String reason = "商家取消";

        doNothing().when(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/{reason}/cancel", SHOP_ID, AFTERSALE_ID, reason))
                .andExpect(status().isOk());

        verify(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));
    }

    @Test
    @DisplayName("取消售后-业务异常")
    void cancelAftersaleWithBusinessException() throws Exception {
        String reason = "取消原因";

        doThrow(new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS))
                .when(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/{reason}/cancel", SHOP_ID, AFTERSALE_ID, reason))
                .andExpect(status().isInternalServerError());

        verify(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));
    }

    @Test
    @DisplayName("取消售后-售后单不存在")
    void cancelAftersaleWhenNotExists() throws Exception {
        String reason = "取消原因";

        doThrow(new BusinessException(ReturnNo.AFTERSALE_NULL_ID))
                .when(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/{reason}/cancel", SHOP_ID, AFTERSALE_ID, reason))
                .andExpect(status().isInternalServerError());

        verify(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));
    }

    @Test
    @DisplayName("取消售后-跨店错误")
    void cancelAftersaleCrossShop() throws Exception {
        String reason = "取消原因";

        doThrow(new BusinessException(ReturnNo.AFTERSALE_WRONG_SHOP_ID))
                .when(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));

        mockMvc.perform(put("/shops/{shopId}/aftersales/{id}/{reason}/cancel", SHOP_ID, AFTERSALE_ID, reason))
                .andExpect(status().isInternalServerError());

        verify(aftersaleService).cancelAftersale(eq(SHOP_ID), eq(AFTERSALE_ID), eq(reason));
    }
}

