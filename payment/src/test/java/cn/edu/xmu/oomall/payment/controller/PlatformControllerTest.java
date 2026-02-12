package cn.edu.xmu.oomall.payment.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.payment.model.PaymentReturnNo;
import cn.edu.xmu.oomall.payment.PaymentApplication;
import cn.edu.xmu.oomall.payment.domain.bo.PayTrans;
import cn.edu.xmu.oomall.payment.domain.bo.RefundTrans;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.PayTransPoMapper;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.RefundTransPoMapper;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.PayTransPo;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.RefundTransPo;
import cn.edu.xmu.oomall.payment.infrastructure.openfeign.AliPayMapper;
import cn.edu.xmu.oomall.payment.infrastructure.openfeign.WePayMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.context.bean.override.mockito.MockitoBean; 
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
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author ych
 * task 2023-dgn1-004
 */

@SpringBootTest(classes = PaymentApplication.class, properties = {
        "spring.cloud.nacos.config.enabled=false",    // 禁止 Nacos 配置中心
        "spring.cloud.nacos.discovery.enabled=false"  // 禁止 Nacos 服务发现
})
@AutoConfigureMockMvc
@Transactional(propagation = Propagation.REQUIRED)
public class PlatformControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RedisUtil redisUtil;
    @MockitoBean
    private AliPayMapper aliPayMapper;
    @Autowired
    private PayTransPoMapper payTransPoMapper;
    @Autowired
    private RefundTransPoMapper refundTransPoMapper;
    @MockitoBean
    private WePayMapper wePayMapper;
    private static String adminToken;
    private static String shopToken;
    private static String shop1Token;
    private static String shop2Token;
    private static String shop8Token;
    private static String shop73Token;
    private final String ADMIN_VALID_CHANNELS="/platforms/{shopId}/channels/{id}/valid";
    private final String ADMIN_INVALID_CHANNELS="/platforms/{shopId}/channels/{id}/invalid";
    private final String ADMIN_GET_ALL_ACCOUNTS ="/shops/{shopId}/accounts";
    private final String ADMIN_GET_ACCOUNTS ="/shops/{shopId}/accounts/{id}";
    private final String ADMIN_ADD_ACCOUNTS ="/shops/{shopId}/channels/{id}/accounts";
    private final String ADMIN_DEL_ACCOUNTS ="/shops/{shopId}/accounts/{id}";
    private final String SHOP_VALID_CHANNELS="/shops/{shopId}/accounts/{id}/valid";
    private final String SHOP_INVALID_CHANNELS ="/shops/{shopId}/accounts/{id}/invalid";
    private final String ADMIN_RETRIEVE_PAYMENT = "/shops/{shopId}/channels/{id}/payments";
    private final String ADMIN_GET_PAYMENT = "/shops/{shopId}/payments/{id}";
    private final String ADMIN_ADJUST_PAYMENT = "/shops/{shopId}/payments/{id}";
    private final String ADMIN_REFUNDS_ID = "/shops/{shopId}/refunds/{id}";
    private final String ADMIN_CHANNELS_ID_REFUNDS = "/shops/{shopId}/channels/{id}/refunds";

    @BeforeAll
    static void setUp() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        UserToken admin = UserToken.builder()
                .id(1L)
                .name("13088admin")
                .departId(0L)
                .userLevel(0)
                .expireTime(expire)
                .build();
        adminToken = JacksonUtil.toJson(admin);
        UserToken shop = UserToken.builder()
                .id(1L)
                .name("shop1")
                .departId(1L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        shopToken = JacksonUtil.toJson(shop);
        shop1Token = shopToken;
        UserToken shop2 = UserToken.builder()
                .id(1L)
                .name("shop2")
                .departId(2L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        shop2Token = JacksonUtil.toJson(shop2);
        UserToken shop8 = UserToken.builder()
                .id(14L)
                .name("shop8")
                .departId(8L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        shop8Token = JacksonUtil.toJson(shop8);
        UserToken shop73 = UserToken.builder()
                .id(1L)
                .name("shop72")
                .departId(73L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        shop73Token = JacksonUtil.toJson(shop73);
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 管理员查
     */
    @Test
    public void retrievePaymentsWhenUserIsAdmin() throws Exception {

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_RETRIEVE_PAYMENT+"?beginTime=2022-11-05T12:30:45", 0, 501)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.content").isNotEmpty());
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * shop查
     */
    @Test
    public void testRetrievePaymentsWhenUserIsShop() throws Exception {

        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_RETRIEVE_PAYMENT+"?beginTime=2022-11-05T12:30:45", 1, 501)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.content").isNotEmpty());
    }

    /**
     * 不存在该渠道
     * @author ych
     * @throws Exception
     */
    @Test
    public void testRetrievePayments1() throws Exception {

        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_RETRIEVE_PAYMENT+"?beginTime=2022-11-05T12:30:45", 0, 500)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo()));
    }

    /**
     * 没有该商铺渠道
     * @throws Exception
     */
    @Test
    public void testRetrievePayments2() throws Exception {

        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_RETRIEVE_PAYMENT+"?beginTime=2022-11-05T12:30:45", 2, 501)
                        .header("authorization", shop2Token)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo()));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 类型不是新建的
     */
    @Test
    public void testGetPaymentWhenStateNotEqualsNew()throws Exception{
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 551)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(100L));
    }

    /**
     * task 2023-dgn1-004
     * @author ych
     * 状态为0（新建） TransNo空 （微信）
     */
    @Test
    public void testGetPaymentWhenStateEqualsNewAndTransNoIsNull()throws Exception{
        String returnStr = "{\"sp_appid\": \"wxdace645e0bc2cXXX\","
                + "\"sp_mchid\": \"1900007XXX\","
                +"\"sub_mchid\": \"1900008XXX\","
                +"\"out_trade_no\": \"b3682ea011c547a49e8d7cc93107b71c\","
                +"\"transaction_id\": \"4200000985202103031441826014\","
                +"\"trade_type\": \"JSAPI\","
                +"\"trade_state\": \"SUCCESS\","
                +"\"trade_state_desc\": \"支付成功\","
                +"\"success_time\": \"2021-03-03T15:27:14+08:00\","
                +"\"transRetPayer\": {\"sp_openid\":\"o4GgauMQHaUO8ujCGIXNKATQlXXX\"},"
                +"\"transRetAmount\":{\"total\":\"2\",\"payer_total\":\"2\"}" +
                "}";
        Mockito.when(wePayMapper.getOrderByOutNo(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(returnStr);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 860)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(5308L));
    }

    /**
     * @author 37720222205040
     */
    @Test
    public void testGetPaymentWhenCheckTransNoIsNull()throws Exception{
        String returnStr = "{\"sp_appid\": \"wxdace645e0bc2cXXX\","
                + "\"sp_mchid\": \"1900007XXX\","
                +"\"sub_mchid\": \"1900008XXX\","
                +"\"out_trade_no\": \"b3682ea011c547a49e8d7cc93107b71c\","
                +"\"transaction_id\": \"4200000985202103031441826014\","
                +"\"trade_type\": \"JSAPI\","
                +"\"trade_state\": \"SUCCESS\","
                +"\"trade_state_desc\": \"支付成功\","
                +"\"success_time\": \"2021-03-03T15:27:14+08:00\","
                +"\"transRetPayer\": {\"sp_openid\":\"o4GgauMQHaUO8ujCGIXNKATQlXXX\"},"
                +"\"transRetAmount\":{\"total\":\"2\",\"payer_total\":\"2\"}" +
                "}";
        Mockito.when(wePayMapper.getOrderByOutNo(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(returnStr);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 860)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(5308L));
    }
    /**
     * task 2023-dgn1-004
     * @author ych
     * 状态为0（新建） TransNo不空 （支付宝）
     */
    @Test
    public void testGetPaymentWhenStateEqualsNewAndTransNoIsNotNull()throws Exception{
        String returnStr = "{\"trade_no\": \"2013112011001004330000121536\","
                + "\"out_trade_no\": \"6823789339978248\","
                +"\"buyer_logon_id\": \"159****5620\","
                +"\"trade_status\": \"TRADE_CLOSED\","
                +"\"total_amount\": \"88\"}";

        Mockito.when(aliPayMapper.retrieveOrder(Mockito.anyString(), Mockito.any())).thenReturn(returnStr);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 862)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(25944L));
    }

    /**
     * 02  查询退款单
     * 快乐路径-管理员-查询列表
     */
    @Test
    void testRetrieveRefundsGivenManagerTokenWithoutTranNo() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_CHANNELS_ID_REFUNDS, 0, 501)
                        .header("authorization", adminToken)
                        .param("status", "0")
                        .param("beginTime", "2022-11-05T12:30:45")
                        .param("endTime","2022-12-30T12:30:45")
                        .param("page", "1")
                        .param("pageSize", "100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())    
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content.length()", is(6)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '501')].outNo", hasItem("501")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '597')].outNo", hasItem("597")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '598')].outNo", hasItem("1")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '599')].outNo", hasItem("4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '611')].outNo", hasItem("62")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '613')].outNo", hasItem("134")));
    }


    /**
     * 02  查询退款单
     * 快乐路径-管理员-查询指定退款单
     */
    @Test
    void testRetrieveRefundsGivenManagerTokenWithTranNo() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_CHANNELS_ID_REFUNDS, 0, 502)
                        .header("authorization",  adminToken)
                        .param("transNo","3502")
                        .param("beginTime", "2022-11-05T12:30:45")
                        .param("status","1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content.length()", is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '1758')].outNo", hasItem("3502")));
    }

    /**
     * 02  查询退款单
     * 快乐路径-商户-查询列表
     */
    @Test
    void testRetrieveRefundsGivenShopTokenWithoutTransNo() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_CHANNELS_ID_REFUNDS, 1, 501)
                        .header("authorization", shopToken)
                        .param("status","0")
                        .param("beginTime", "2022-11-05T12:30:45")
                        .param("endTime","2023-11-30T12:30:45")
                        .param("page","1")
                        .param("pageSize","100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content.length()", is(6)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '501')].outNo", hasItem("501")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '597')].outNo", hasItem("597")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '598')].outNo", hasItem("1")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '599')].outNo", hasItem("4")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '611')].outNo", hasItem("62")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '613')].outNo", hasItem("134")));
    }

    /**
     * 02  查询退款单
     * 快乐路径-商户-查询指定退款单
     */
    @Test
    void testRetrieveRefundsGivenShopTokenWithTransNo() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_CHANNELS_ID_REFUNDS, 1, 502)
                        .header("authorization", shopToken)
                        .param("transNo","3533")
                        .param("status","1")
                        .param("beginTime", "2022-11-05T12:30:45")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content.length()", is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '1766')].outNo", hasItem("3533")));
    }

    /**
     * 02  查询退款单
     * 意外路径-商户-错误的支付渠道
     */
    @Test
    void testRetrieveRefundsGivenShopTokenWithWrongChannelId() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_CHANNELS_ID_REFUNDS, 1, 86000)
                        .header("authorization", shop1Token)
                        .param("transNo","3533")
                        .param("status","1")
                        .param("beginTime", "2022-11-05T12:30:45")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(PaymentReturnNo.CHANNEL_INVALID.getErrNo())));
    }

    /**
     * 04 获取已经完成的退款单
     * 快乐路径
     * 修正用例,为mock的AliPayMapper添加返回值
     * @Author 37220222203851
     */
    @Test
    void testGetRefundGivenStatusSuccess() throws Exception {
        when(redisUtil.set(eq("SC501"), any(), eq(3600))).thenReturn(true);
        when(redisUtil.set(eq("SC502"), any(), eq(3600))).thenReturn(true);
        when(aliPayMapper.getRefund(any(), any())).thenReturn("{\"trade_no\":\"134\",\"out_trade_no\":\"3518\",\"out_request_no\":\"3518\",\"total_amount\":2163.12,\"refund_amount\":2163.12,\"refund_status\":\"REFUND_SUCCESS\",\"refund_royaltys\":[{\"refund_amount\":216310,\"result_code\":\"SUCCESS\"}]}");
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS_ID, 2, 1761)
                        .header("authorization",  adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.outNo", is("3518")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.amount", is(216312)));

    }

    /**
     * @Author 37720222205040
     */
    @Test
    void testGetRefundWhenCheckOutNoIsNull() throws Exception {
        when(aliPayMapper.getRefund(any(), any())).thenReturn("{\"trade_no\":\"134\",\"out_trade_no\":\"3518\",\"out_request_no\":\"3518\",\"total_amount\":216312,\"refund_amount\":216310,\"refund_status\":\"REFUND_SUCCESS\",\"refund_royaltys\":[{\"refund_amount\":216310,\"result_code\":\"SUCCESS\"}]}");
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS_ID, 0, 1761)
                        .header("authorization",  adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.INCONSISTENT_DATA.getErrNo())));
    }

    /**
     * 04 获取待退款的退款单
     * 快乐路径-微信端与本地的status相同
     */
    @Test
    void testGetRefundGivenStatusNewAndWechatStatusNew() throws Exception {

        String responseBody = "{\"refund_id\":\"134\",\"out_refund_no\":\"134\",\"transaction_id\":\"613\",\"out_trade_no\":\"666\",\"channel\":\"ORIGINAL\",\"user_received_account\":\"TingLans@oomall.com\",\"success_time\":[2023,11,29,9,29,12,33395800],\"create_time\":[2023,11,29,9,29,12,33395800],\"status\":\"PROCESSING\",\"refundRetAmount\":{\"total\":80280,\"refund\":80280,\"payer_total\":80280,\"payer_refund\":80280,\"settlement_refund\":80280,\"settlement_total\":80280,\"discount_refund\":10,\"currency\":\"CNY\",\"refundRetFrom\":{\"account\":\"AVAILABLE\",\"amount\":10436}}}";

        when(wePayMapper.getRefund(eq("134"), anyString())).thenReturn(responseBody);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS_ID, 0, 613)
                        .header("authorization",  adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.outNo", is("134")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.amount", is(80280)));
    }

    /**
     * 04 获取待退款的退款单
     * 快乐路径-微信端与本地的status不同，对账正确
     */
    @Test
    void testGetRefundGivenStatusNewAndWechatStatusSuccess() throws Exception {

        String responseBody = "{\"refund_id\":\"134\",\"out_refund_no\":\"134\",\"transaction_id\":\"613\",\"out_trade_no\":\"666\",\"channel\":\"ORIGINAL\",\"user_received_account\":\"TingLans@oomall.com\",\"success_time\":[2023,11,29,8,58,8,429467300],\"create_time\":[2023,11,29,8,58,8,429467300],\"status\":\"SUCCESS\",\"refundRetAmount\":{\"total\":80280,\"refund\":80280,\"payer_total\":80280,\"payer_refund\":80280,\"settlement_refund\":80280,\"settlement_total\":80280,\"discount_refund\":80280,\"currency\":\"CNY\",\"refundRetFrom\":{\"account\":\"AVAILABLE\",\"amount\":10436}}}";

        when(wePayMapper.getRefund(eq("134"), anyString())).thenReturn(responseBody);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS_ID, 0, 613)
                        .header("authorization",  adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.outNo", is("134")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.amount", is(80280)));
    }

       /**
     * 04 获取待退款的退款单
     * 意外路径-微信端与本地的status不同，错账
     */
    @Test
    void testGetRefundGivenStatusNewAndWrongAmount() throws Exception {

        String responseBody = "{\"refund_id\":\"134\",\"out_refund_no\":\"134\",\"transaction_id\":\"613\",\"out_trade_no\":\"666\",\"channel\":\"ORIGINAL\",\"user_received_account\":\"TingLans@oomall.com\",\"success_time\":[2023,11,29,8,58,45,751174800],\"create_time\":[2023,11,29,8,58,45,751174800],\"status\":\"SUCCESS\",\"refundRetAmount\":{\"total\":1000,\"refund\":500,\"payer_total\":1000,\"payer_refund\":500,\"settlement_refund\":490,\"settlement_total\":800,\"discount_refund\":10,\"currency\":\"CNY\",\"refundRetFrom\":{\"account\":\"AVAILABLE\",\"amount\":500}}}";

        when(wePayMapper.getRefund(eq("134"), anyString())).thenReturn(responseBody);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS_ID, 0, 613)
                        .header("authorization",  adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.outNo", is("134")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.amount", is(80280)));
                // .andExpect(MockMvcResultMatchers.jsonPath("$.data.ledger.transNo", is("134"))); // 对账失败则会产生一个台账
    }

    /**
     * @author huangzian
     * 2023-dgn1-006
     * 有效支付渠道 超出权限范围
     */
    @Test
    void testUpdateChannelValidWhenIdOutScope() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_VALID_CHANNELS, 1,501)
                        .header("authorization", shop1Token))
                .andExpect(MockMvcResultMatchers.status().is(403))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }
    /**
     * @author huangzian
     * 2023-dgn1-006
     * 有效支付渠道 成功路径
     */
    @Test
    void updateChannelValid() throws Exception
    {
        //先无效
        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_INVALID_CHANNELS, 0,501)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));

        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_VALID_CHANNELS, 0,501)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * @author huangzian
     * 2023-dgn1-006
     * 无效支付渠道
     */
    @Test
    void updateChannelInValid() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_INVALID_CHANNELS, 0,501)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * @author huangzian
     * 2023-dgn1-006
     * 无效支付渠道
     */
    @Test
    void testUpdateChannelInValidWhenIdOutScope() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_INVALID_CHANNELS, 1,501)
                        .header("authorization", shop1Token))
                .andExpect(MockMvcResultMatchers.status().is(403))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }

    /**
     *获得商铺所有的支付渠道
     * @author huangzian
     * 2023-dgn1-006
     */
    @Test
    void retrieveAccount() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_ALL_ACCOUNTS, 1)
                        .header("authorization", adminToken)
                        .param("page","0")
                        .param("pageSize","10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content.length()", is(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '501')].subMchid",hasItem("1900008XXX")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '501')].status",hasItem(0)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '528')].subMchid",hasItem("198881")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[?(@.id == '528')].status",hasItem(0)));
    }

    /**
     * @author huangzian
     * 2023-dgn1-006
     *获得商铺支付渠道 成功路径 redis为空
     */
    @Test
    void testRetrieveAccountsWhenRedisNotHasKey() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_ACCOUNTS, 1,501)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.channel.name",is("微信支付")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.channel.beginTime",is("2022-05-03T02:49:48")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.creator",is("admin111")));
    }
    /**
     * @author huangzian
     * 2023-dgn1-006
     *有效商铺的支付渠道 成功路径
     */
    @Test
    void updateAccountValid() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SHOP_VALID_CHANNELS, 8,545)
                        .header("authorization", shop8Token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }
    /**
     * @author huangzian
     * 2023-dgn1-006
     * 本来就有效了
     */
    @Test
    void testUpdateAccountValidGivenValidAccount() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SHOP_VALID_CHANNELS, 1,501)
                        .header("authorization", shop1Token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.STATENOTALLOW.getErrNo())));
    }

    /**
     * @author huangzian
     * 2023-dgn1-006
     *无效商铺的支付渠道 成功路径
     */
    @Test
    void updateAccountInvalid() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SHOP_INVALID_CHANNELS, 1,501)
                        .header("authorization", shop1Token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }
    /**
     * @author huangzian
     * 2023-dgn1-006
     * 本来就无效
     */
    @Test
    void testUpdateAccountInvalidGivenInvalidAccount() throws Exception
    {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SHOP_INVALID_CHANNELS, 8,545)
                        .header("authorization", shop8Token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.STATENOTALLOW.getErrNo())));
    }

    /**
    *查找支付对账无误-微信
    *@Author 37220222203851
    */
    @Test
    public void testGetPaymentWhenSuccessWithWePay() throws Exception{
        String respond = "{\"sp_appid\": \"wxdace645e0bc2cXXX\","
                + "\"sp_mchid\": \"1900007XXX\","
                +"\"sub_mchid\": \"1900008XXX\","
                +"\"out_trade_no\": \"b3682ea011c547a49e8d7cc93107b71c\","
                +"\"transaction_id\": \"4200000985202103031441826014\","
                +"\"trade_type\": \"JSAPI\","
                +"\"trade_state\": \"SUCCESS\","
                +"\"trade_state_desc\": \"支付成功\","
                +"\"success_time\": \"2022-12-17T11:04:56+08:00\","
                +"\"transRetPayer\": {\"sp_openid\":\"o4GgauMQHaUO8ujCGIXNKATQlXXX\"},"
                +"\"transRetAmount\":{\"total\":\"1000\",\"payer_total\":\"1000\"}" +
                "}";
        Mockito.when(wePayMapper.getOrderByOutNo(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(respond);
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 768)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(1000L));
    }

    /**
    *查找支付对账无误-支付宝
    *@Author 37220222203851
    */
    @Test
    public void testGetPaymentWhenSuccessWithAliPay() throws Exception {
        String returnStr = "{\"trade_no\": \"2013112011001004330000121536\","
                + "\"out_trade_no\": \"6823789339978248\","
                +"\"buyer_logon_id\": \"159****5620\","
                +"\"trade_status\": \"TRADE_SUCCESS\","
                +"\"total_amount\": \"4462.06\"}";

        Mockito.when(aliPayMapper.retrieveOrder(Mockito.anyString(), Mockito.any())).thenReturn(returnStr);
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 3898)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(446206L));
    }

    /**
    *查找支付，错账
    *@Author 37220222203851
    */
    @Test
    public void testGetPaymentWhenSuccessAndWrongAmount() throws Exception {
        String returnStr = "{\"trade_no\": \"2013112011001004330000121536\","
                + "\"out_trade_no\": \"6823789339978248\","
                +"\"buyer_logon_id\": \"159****5620\","
                +"\"trade_status\": \"TRADE_SUCCESS\","
                +"\"total_amount\": \"4462.07\"}";

        Mockito.when(aliPayMapper.retrieveOrder(Mockito.anyString(), Mockito.any())).thenReturn(returnStr);
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_GET_PAYMENT, 0, 3898)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errNo").value(0))
                .andExpect(jsonPath("$.data.amount").value(446206L))
                .andExpect(jsonPath("$.data.status").value(PayTrans.WRONG.intValue()));
    }

    /**
    *查询退款,无误
    *@Author 37220222203851
    */
    @Test
    void testGetRefundWhenSuccessWithWePay() throws Exception {

        String responseBody = "{\"refund_id\":\"140\"," +
                "\"out_refund_no\":\"140\"," +
                "\"transaction_id\":\"614\"," +
                "\"out_trade_no\":\"666\"," +
                "\"channel\":\"ORIGINAL\"," +
                "\"user_received_account\":\"TingLans@oomall.com\"," +
                "\"success_time\":[2023,11,29,9,29,12,33395800]," +
                "\"create_time\":[2023,11,29,9,29,12,33395800]," +
                "\"status\":\"PROCESSING\"," +
                "\"refundRetAmount\":{\"total\":228795,\"refund\":228795,\"payer_total\":228795,\"payer_refund\":228795,\"settlement_refund\":228795,\"settlement_total\":228795,\"discount_refund\":10,\"currency\":\"CNY\",\"refundRetFrom\":{\"account\":\"AVAILABLE\",\"amount\":10436}}}";

        when(wePayMapper.getRefund(eq("140"), anyString())).thenReturn(responseBody);

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_REFUNDS_ID, 1, 614)
                        .header("authorization",  adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.outNo", is("140")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.amount", is(228795)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.status", is(RefundTrans.SUCCESS.intValue())));
    }


}
