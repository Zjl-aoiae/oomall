package cn.edu.xmu.oomall.payment.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.payment.PaymentApplication;
import cn.edu.xmu.oomall.payment.adapter.controller.dto.PayTransDto;
import cn.edu.xmu.oomall.payment.infrastructure.openfeign.AliPayMapper;
import cn.edu.xmu.oomall.payment.infrastructure.openfeign.WePayMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static cn.edu.xmu.javaee.core.model.Constants.END_TIME;
import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * @author ych
 * task 2023-dgn1-004
 */

@SpringBootTest(classes = PaymentApplication.class)
@AutoConfigureMockMvc
@Transactional(propagation = Propagation.REQUIRED)
public class InternalControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private RedisUtil redisUtil;
    @MockBean
    private WePayMapper wePayMapper;
    @MockBean
    private AliPayMapper aliPayMapper;

    private static String adminToken;
    private final String ADMIN_CREATE_PAYMENT = "/internal/accounts/{id}/payments";
    private final String ADMIN_CANCEL_PAYMENT = "/internal/shops/{shopId}/payments/{id}";
    private final String ADMIN_DIV_PAYMENT = "/internal/channels/{id}/payments/div";
    private final String ADMIN_REFUNDS = "/internal/shops/{shopId}/channels/{id}/refund";
    private static String shopToken1;
    private static String shopToken2;

    @BeforeAll
    static void setUp() {
        JwtHelper jwtHelper = new JwtHelper();
        shopToken1 = jwtHelper.createToken(1L, "shop1", 1L, 1, 3600);
        shopToken2 = jwtHelper.createToken(2L, "shop2", 2L, 1, 3600);
        adminToken = jwtHelper.createToken(0L, "13088admin", 0L, 0, 3600);
    }

    @Test
    void testRetrieveRefundsAsPlatform() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS, 0, 501)
                        .param("page", "1")
                        .param("pageSize", "5")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list").exists());
    }
    /**
     * task 2023-dgn1-004
     * @author ych
     * 微信创建支付
     */
    @Test
    public void testCreatePaymentWhenChannelIsWePay() throws Exception {
        when(wePayMapper.pay(any())).thenReturn("{\"prepayId\": \"wx201410272009395522657a690389285100\"}");

        PayTransDto payTransDto = new PayTransDto();
        payTransDto.setTimeBegin(END_TIME);
        payTransDto.setTimeExpire(END_TIME.plusHours(2));
        payTransDto.setAmount(100L);
        payTransDto.setOutNo("123456");
        payTransDto.setDescription("这是支付描述");

        String payVoJson = objectMapper.writeValueAsString(payTransDto);

        this.mockMvc.perform(MockMvcRequestBuilders.post(ADMIN_CREATE_PAYMENT,501)
                        .header("authorization", adminToken)
                        .content(payVoJson)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(jsonPath("$.data.prepayId").value("wx201410272009395522657a690389285100"));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 支付宝创建支付
     */
    @Test
    public void testCreatePaymentChannelIsAliPay() throws Exception {
        when(aliPayMapper.pay(anyString(), any())).thenReturn("{\"out_trade_no\": \"123456\",\"trade_no\": \"TRADE123\",\"total_amount\": 9,\"seller_id\": \"SELLER001\",\"merchant_order_no\": \"MO001\"}");

        PayTransDto payTransDto = new PayTransDto();
        payTransDto.setTimeBegin(END_TIME);
        payTransDto.setTimeExpire(END_TIME.plusHours(2));
        payTransDto.setAmount(100L);
        payTransDto.setOutNo("123456");
        payTransDto.setDescription("这是支付描述");

        String payVoJson = objectMapper.writeValueAsString(payTransDto);

        this.mockMvc.perform(MockMvcRequestBuilders.post(ADMIN_CREATE_PAYMENT,528)
                        .header("authorization", adminToken)
                        .content(payVoJson)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(jsonPath("$.data.outTradeNo").value("123456"))
                .andExpect(jsonPath("$.data.prepayId").value("TRADE123"))
                .andExpect(jsonPath("$.data.totalAmount").value(9));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 结束时间不能早于开始时间
     */
    @Test
    public void testCreatePaymentGivenWrongTime() throws Exception {
        when(wePayMapper.pay(any())).thenReturn("{\"prepayId\": \"wx201410272009395522657a690389285100\"}");

        PayTransDto payTransDto = new PayTransDto();
        payTransDto.setTimeBegin(END_TIME);
        payTransDto.setTimeExpire(END_TIME.minusHours(2));
        payTransDto.setAmount(100L);
        payTransDto.setOutNo("123456");
        payTransDto.setDescription("这是支付描述");

        String payVoJson = objectMapper.writeValueAsString(payTransDto);

        this.mockMvc.perform(MockMvcRequestBuilders.post(ADMIN_CREATE_PAYMENT,501)
                        .header("authorization", adminToken)
                        .content(payVoJson)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.FIELD_NOTVALID.getErrNo()));
    }
    /**
     * task 2023-dgn1-004
     * @author ych
     * 微信取消支付 成功
     */
    @Test
    public void testCancelPaymentWhenChannelIsWePay() throws Exception {

        Mockito.when(wePayMapper.cancelOrder(Mockito.anyString(), Mockito.any())).thenReturn(null);

        this.mockMvc.perform(MockMvcRequestBuilders.delete(ADMIN_CANCEL_PAYMENT,1,860)
                        .header("authorization", shopToken1)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo").value(0));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 微信取消支付 无法取消不符合状态的支付
     */
    @Test
    public void testCancelPaymentWhenChannelIsWePayAndGivenWrongState() throws Exception {

        Mockito.when(wePayMapper.cancelOrder(Mockito.anyString(), Mockito.any())).thenReturn(null);

        this.mockMvc.perform(MockMvcRequestBuilders.delete(ADMIN_CANCEL_PAYMENT,1,859)
                        .header("authorization", shopToken1)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.STATENOTALLOW.getErrNo()));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 支付宝取消支付 成功
     */
    @Test
    public void testCancelPaymentWhenChannelIsAliPay() throws Exception {

        String returnStr = "{\"trade_no\": \"2013112111001004500000675971\","
                + "\"out_trade_no\": \"YX_001\"}";

        Mockito.when(aliPayMapper.cancelOrder(Mockito.anyString(), Mockito.any())).thenReturn(returnStr);

        this.mockMvc.perform(MockMvcRequestBuilders.delete(ADMIN_CANCEL_PAYMENT,1,862)
                        .header("authorization", shopToken1)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo").value(0));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 支付宝取消支付 无法取消已支付的支付交易
     */
    @Test
    public void testCancelPaymentWhenChannelIsAliPayAndGivenWrongState() throws Exception {

        String returnStr = "{\"trade_no\": \"2013112111001004500000675971\","
                + "\"out_trade_no\": \"YX_001\"}";

        Mockito.when(aliPayMapper.cancelOrder(Mockito.anyString(), Mockito.any())).thenReturn(returnStr);

        this.mockMvc.perform(MockMvcRequestBuilders.delete(ADMIN_CANCEL_PAYMENT,2,920)
                        .header("authorization", shopToken2)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.STATENOTALLOW.getErrNo()));
    }

}