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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(classes = LogisticsApplication.class)
@AutoConfigureMockMvc
@Transactional
public class ShopControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    public RegionMapper regionMapper;

    @MockitoBean
    private RedisUtil redisUtil;

    private static String adminToken;
    private static String shop1Token;
    private static String shop2Token;

    @BeforeEach
    void init() {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
    }

    @BeforeAll
    static void setUp() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        // 平台管理人员(shopId = 0)
        UserToken adminUser = UserToken.builder().id(1L).name("13088admin").departId(0L).userLevel(1).expireTime(expire).build();
        adminToken = JacksonUtil.toJson(adminUser);
        // 商铺1用户
        UserToken shop1User = UserToken.builder().id(2L).name("shop1").departId(1L).userLevel(1).expireTime(expire).build();
        shop1Token = JacksonUtil.toJson(shop1User);
        // 商铺2用户
        UserToken shop2User = UserToken.builder().id(3L).name("shop2").departId(2L).userLevel(1).expireTime(expire).build();
        shop2Token = JacksonUtil.toJson(shop2User);
    }

    /**
     * @author 37220222203558
     * 2024-dsg-116
     */
    @Test
    public void TestGetWarehouses() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1043L);
        regionPo.setName("朝阳新城第二社区居民委员会");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(1043L))).thenReturn(ret);

        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{id}/warehouses", 1L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void TestCreateWarehouse() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(123L);
        regionPo.setName("崇文门东大街社区居委会");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(123L))).thenReturn(ret);

        String json = "{\"name\":\"haha\", \"address\":\"haha\", \"regionId\":\"123\", \"senderName\":\"haha\", \"senderMobile\":\"12345678911\"}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{id}/warehouses", 1L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    /**
     * @author 37220222203558
     * 2024-dsg116-修改仓库
     */
    @Test
    public void testChangeWareHouse() throws Exception {
        String json = "{\"name\":\"haha\", \"address\":\"haha\", \"regionId\":\"123\", \"senderMobile\":\"12345678911\", \"senderName\":\"haha\"}";
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/warehouses/{id}", 1L, 1L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * @author 37220222203558
     * 2024-dsg116-删除仓库
     */
    @Test
    public void testDeleteWareHouse() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1L);
        regionPo.setName("北京市");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(1L))).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/warehouses/{id}", 1L, 1L)
                        .header("authorization", shop1Token)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testAddShopLogistics() throws Exception {
        String json = "{\"account\":\"user\", \"secret\":\"secret2\", \"priority\":\"6\",\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\", \"quota\":\"8\"}";
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{id}/logistics/{lid}/contracts", 2L, 1L, 3L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.CREATED.getErrNo()));
    }

    @Test
    public void testGetShopLogistics() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{id}/contracts", 2L, 1L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testChangeLogisticsContract() throws Exception {
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 1L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testChangeLogisticsContractInvalidId() throws Exception {
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 999999L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo()));
    }

    @Test
    public void testDeleteLogisticsContract() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/contracts/{id}", 2L, 1L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testSuspendShopLogistics() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/suspend", 2L, 1L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testResumeShopLogistics() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/resume", 2L, 1L)
                        .header("authorization", shop2Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    /**
     * @author 37220222203558
     * 2024-dsg117-新增仓库配送地区
     */
    @Test
    public void testCreateWareHouseRegion() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        InternalReturnObject<List<RegionPo>> ret1 = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(2L);
        regionPo.setName("直辖区");
        List<RegionPo> regionPoList = new ArrayList<>();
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
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    public void testCreateWareHouseRegionWhenTimeAllNull() throws Exception {
        String json = "{\"beginTime\":null, \"endTime\":null}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 2L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    /**
     * @author 37220222203558
     * 2024-dsg117-修改仓库配送地区
     */
    @Test
    public void testChangeWareHouseRegion() throws Exception {
        String json = "{\"beginTime\":\"2022-12-02T14:20:05\", \"endTime\":\"2023-04-02T14:20:05\"}";
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 1L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * @author 37220222203558
     * 2024-dsg117-删除仓库配送地区
     */
    @Test
    public void testDeleteWareHouseRegion() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 1L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * @author 37220222203558
     * 2024-dsg117-通过仓库id获取仓库配送地区列表
     */
    @Test
    public void testGetWareHouseRegions() throws Exception {
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(1L);
        regionPo.setName("北京市");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionMapper.findRegionById(Mockito.eq(1L))).thenReturn(ret);

        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{wid}/regions", 1L, 1L)
                        .header("authorization", shop1Token)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }
}
