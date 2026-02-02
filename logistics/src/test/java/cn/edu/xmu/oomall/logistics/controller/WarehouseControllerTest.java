package cn.edu.xmu.oomall.logistics.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.LogisticsApplication;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest(classes = LogisticsApplication.class)
@AutoConfigureMockMvc
@Transactional
public class WarehouseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    private static String adminToken;
    private static String shopToken;

    @MockitoBean
    private RedisUtil redisUtil;

    @BeforeEach
    void init() {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
    }

    @BeforeAll
    static void setUp() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        UserToken adminUser = UserToken.builder().id(1L).name("13088admin").departId(0L).userLevel(1).expireTime(expire).build();
        adminToken = JacksonUtil.toJson(adminUser);
        UserToken shopUser = UserToken.builder().id(1L).name("shopUser").departId(10L).userLevel(1).expireTime(expire).build();
        shopToken = JacksonUtil.toJson(shopUser);
    }

    // 测试说明：
    // 测试仓库物流合同相关的API（对应ShopController中的/contracts路径）

    @Test
    public void testGetWarehouseContracts() throws Exception {
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{id}/contracts", 10L, 22L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));

        // display:
        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }

    @Test
    public void testAddWarehouseContract() throws Exception {
        // 根据ContractDto，需要包含：beginTime, endTime, priority(NewGroup), quota
        String json = "{\"beginTime\":\"2020-11-11T11:11:11\", \"endTime\":\"2029-11-11T11:11:11\", \"priority\": 1, \"quota\": 100}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{id}/logistics/{lid}/contracts", 10L, 22L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());

        // display:
        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }

    @Test
    public void testModifyContract() throws Exception {
        // 根据ContractDto，修改时需要包含：beginTime, endTime, quota
        String json = "{\"beginTime\":\"2020-11-11T11:11:11\", \"endTime\":\"2030-12-12T12:12:12\", \"quota\": 200}";
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 10L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testDeleteContract() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/contracts/{id}", 10L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testResumeContract() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/resume", 10L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testSuspendContract() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/suspend", 10L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }
}
