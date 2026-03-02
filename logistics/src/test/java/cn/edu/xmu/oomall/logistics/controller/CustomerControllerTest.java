package cn.edu.xmu.oomall.logistics.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.LogisticsApplication;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.RegionClient;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.po.RegionPo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = LogisticsApplication.class)
@AutoConfigureMockMvc
@Transactional
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static String adminToken, customerToken;

    @MockitoBean
    public RegionClient regionClient;

    @MockitoBean
    private RedisUtil redisUtil;

    @BeforeAll
    public static void setup() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        UserToken adminUser = UserToken.builder().id(1L).name("admin").departId(0L).userLevel(0).expireTime(expire).build();
        adminToken = JacksonUtil.toJson(adminUser);
        UserToken customerUser = UserToken.builder().id(1L).name("customer").departId(2L).userLevel(2).expireTime(expire).build();
        customerToken = JacksonUtil.toJson(customerUser);
    }

    @Test
    public void testGetLogisticsCompanyGivenWrongBillCode() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.get("/logistics")
                        .header("authorization", adminToken)
                        .param("billCode", "9999999999")
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testGetLogisticsCompany() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        this.mockMvc.perform(MockMvcRequestBuilders.get("/logistics")
                        .header("authorization", adminToken)
                        .param("billCode", "JT1234567891234")
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(3));
    }

    @Test
    public void testGetLogisticsCompanyWithoutBillCode() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        this.mockMvc.perform(MockMvcRequestBuilders.get("/logistics")
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    /**
     * 2024-dsg-112
     *
     * @author Hao Chen
     * 测试顾客查看不可送达地区，happy path
     */
    @Test
    public void testGetUndeliverable() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        ret.setErrno(ReturnNo.OK.getErrNo());
        RegionPo region = new RegionPo();
        region.setId(483250L);
        region.setName("黄图岗社区居委会");
        ret.setData(region);

        when(regionClient.findRegionById(483250L)).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/logistics/{id}/undeliverableregions", 1L)
                        .header("authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].id",is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].region.id",is(483250)));
    }

    /**
     * 2024-dsg-112
     *
     * @author Hao Chen
     * 测试查看不可送达地区，但没有不可送达地区
     */
    @Test
    public void testGetUndeliverableWithEmpty() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/logistics/{id}/undeliverableregions", 2L)
                        .header("authorization", customerToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list.length()",is(0)));
    }
}
