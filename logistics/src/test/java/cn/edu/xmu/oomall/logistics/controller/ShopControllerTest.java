package cn.edu.xmu.oomall.logistics.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.LogisticsApplication;
import cn.edu.xmu.oomall.logistics.mapper.openfeign.RegionMapper;
import cn.edu.xmu.oomall.logistics.mapper.po.RegionPo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(classes = LogisticsApplication.class)
@AutoConfigureMockMvc
@Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
@ActiveProfiles("test")
public class ShopControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    public RegionMapper regionMapper;

    @MockitoBean
    private RedisUtil redisUtil;

    private static String shopToken;
    private static String adminToken;
    private static String wrongShopToken;

    @BeforeAll
    public static void setup() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        // 商户用户
        UserToken shopUser = UserToken.builder()
                .id(2L)
                .name("shopadmin")
                .departId(1L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        shopToken = JacksonUtil.toJson(shopUser);

        // 平台管理员
        UserToken adminUser = UserToken.builder()
                .id(1L)
                .name("13088admin")
                .departId(0L)
                .userLevel(0)
                .expireTime(expire)
                .build();
        adminToken = JacksonUtil.toJson(adminUser);

        // 其他店铺用户
        UserToken wrongShopUser = UserToken.builder()
                .id(3L)
                .name("othershop")
                .departId(2L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        wrongShopToken = JacksonUtil.toJson(wrongShopUser);
    }

    /**
     * 获得仓库列表
     */
    @Test
    public void testGetWarehouses() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1043L);
        regionPo.setName("朝阳新城第二社区居民委员会");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(1043L))).thenReturn(ret);

        String json = "{\"page\":\"1\", \"pageSize\":\"10\"}";
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{id}/warehouses", 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * 创建仓库
     */
    @Test
    public void testCreateWarehouse() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(123L);
        regionPo.setName("崇文门东大街社区居委会");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(123L))).thenReturn(ret);
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        String json = "{\"name\":\"测试仓库\", \"address\":\"测试地址\", \"regionId\":123, \"senderName\":\"张三\", \"senderMobile\":\"13800138000\"}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{id}/warehouses", 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    /**
     * 修改仓库
     */
    @Test
    public void testChangeWarehouse() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        String json = "{\"name\":\"修改后的仓库\", \"address\":\"修改后的地址\", \"senderMobile\":\"13800138001\", \"senderName\":\"李四\"}";
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/warehouses/{id}", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * 删除仓库
     */
    @Test
    public void testDeleteWarehouse() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1L);
        regionPo.setName("北京市");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(1L))).thenReturn(ret);

        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/warehouses/{id}", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * 获取仓库物流合同列表
     */
    @Test
    public void testGetShopLogistics() throws Exception {
        String json = "{\"page\":\"1\", \"pageSize\":\"10\"}";
        ResultActions resultActions = mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{id}/contracts", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());

        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }

    /**
     * 新增仓库物流合同
     */
    @Test
    public void testAddShopLogistics() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        String json = "{\"account\":\"testuser\", \"secret\":\"testsecret\", \"priority\":1,\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\", \"quota\":100}";
        ResultActions resultActions = mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{id}/logistics/{lid}/contracts", 1L, 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.CREATED.getErrNo()));

        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }

    /**
     * 修改物流合同
     */
    @Test
    public void testChangeLogisticsContract() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        Mockito.when(redisUtil.get(Mockito.anyString())).thenReturn(null);

        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":100}";
        ResultActions resultActions = mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));

        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }

    /**
     * 删除物流合同
     */
    @Test
    public void testDeleteLogisticsContract() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/contracts/{id}", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    /**
     * 停用物流合同
     */
    @Test
    public void testSuspendShopLogistics() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/suspend", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    /**
     * 恢复物流合同
     */
    @Test
    public void testResumeShopLogistics() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/resume", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    /**
     * 新增仓库配送地区
     */
    @Test
    public void testCreateWarehouseRegion() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        InternalReturnObject<java.util.List<RegionPo>> ret1 = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(2L);
        regionPo.setName("直辖区");
        java.util.List<RegionPo> regionPoList = new java.util.ArrayList<>();
        regionPoList.add(regionPo);
        ret.setData(regionPo);
        ret1.setData(regionPoList);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());
        ret1.setErrno(ReturnNo.OK.getErrNo());
        ret1.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(2L))).thenReturn(ret);
        Mockito.when(regionMapper.retrieveParentRegionsById(Mockito.eq(2L))).thenReturn(ret1);

        String json = "{\"beginTime\":\"2022-12-02T14:20:05\", \"endTime\":\"2023-04-02T14:20:05\"}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 2L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    /**
     * 修改仓库配送地区
     */
    @Test
    public void testChangeWarehouseRegion() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        String json = "{\"beginTime\":\"2022-12-02T14:20:05\", \"endTime\":\"2023-04-02T14:20:05\"}";
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * 删除仓库配送地区
     */
    @Test
    public void testDeleteWarehouseRegion() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * 获取仓库配送地区列表
     */
    @Test
    public void testGetWarehouseRegions() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1L);
        regionPo.setName("北京市");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(1L))).thenReturn(ret);

        String json = "{\"page\":\"1\", \"pageSize\":\"10\"}";
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{id}/regions", 1L, 1L)
                        .header("authorization", shopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * 测试越权访问 - 不同店铺访问
     */
    @Test
    public void testUnauthorizedAccess() throws Exception {
        String json = "{\"name\":\"测试\", \"address\":\"测试\", \"regionId\":123, \"senderName\":\"测试\", \"senderMobile\":\"13800138000\"}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{id}/warehouses", 1L)
                        .header("authorization", wrongShopToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo()));
    }
}
