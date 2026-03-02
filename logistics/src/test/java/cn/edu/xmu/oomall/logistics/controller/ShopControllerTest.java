package cn.edu.xmu.oomall.logistics.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.LogisticsApplication;
import cn.edu.xmu.oomall.logistics.domain.bo.Contract;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.ContractPoMapper;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.ContractRegionRelPoMapper;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.LogisticsPoMapper;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.ContractPo;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.po.RegionPo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.hamcrest.CoreMatchers.is;
import cn.edu.xmu.oomall.logistics.infrastructure.openfeign.RegionClient;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@SpringBootTest(classes = LogisticsApplication.class)
@AutoConfigureMockMvc
@Transactional
public class ShopControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    public RegionClient regionClient;
    private static String adminToken;

    @MockitoSpyBean
    ContractPoMapper contractPoMapper;

    @MockitoSpyBean
    LogisticsPoMapper logisticsPoMapper;

    @MockitoBean
    private RedisUtil redisUtil;

    @BeforeAll
    public static void setup() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        UserToken adminUser = UserToken.builder().id(1L).name("13088admin").departId(0L).userLevel(1).expireTime(expire).build();
        adminToken = JacksonUtil.toJson(adminUser);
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

        Mockito.when(regionClient.findRegionById(Mockito.eq(1043L))).thenReturn(ret);

        String json = "{\"page\":\"1\", \"pageSize\":\"1\"}";
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{id}/warehouses", 1L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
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

        Mockito.when(regionClient.findRegionById(Mockito.eq(123L))).thenReturn(ret);

        String json = "{\"name\":\"haha\", \"address\":\"haha\", \"regionId\":\"123\", \"senderName\":\"haha\", \"senderMobile\":\"12345678911\"}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{id}/warehouses", 1L)
                        .header("authorization", adminToken)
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
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        String json = "{\"name\":\"haha\", \"address\":\"haha\", \"regionId\":\"123\", \"senderMobile\":\"12345678911\", \"senderName\":\"haha\"}";
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/warehouses/{id}", 1L, 1L)
                        .header("authorization", adminToken)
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

        Mockito.when(regionClient.findRegionById(Mockito.eq(1L))).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/warehouses/{id}", 1L, 1L)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testAddShopLogistics() throws Exception {
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
        mockContractPo.setLogisticsId(3L);
        mockContractPo.setQuota(8);
        doReturn(mockContractPo).when(contractPoMapper).save(Mockito.any(ContractPo.class));
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById(Mockito.anyLong());
        String json = "{\"account\":\"user\", \"secret\":\"secret2\", \"priority\":\"6\",\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\", \"quota\":\"8\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{id}/logistics/{lid}/contracts", 2L,1L,3L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.CREATED.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.logistics.name").value("极兔速递"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.quota").value("8"));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testGetShopLogistics() throws Exception {
        List<ContractPo> mockContracts = new ArrayList<>();
        ContractPo po1 = new ContractPo();
        po1.setId(1L);
        po1.setLogisticsId(1L);
        po1.setShopId(2L);
        po1.setPriority(1);
        mockContracts.add(po1);

        ContractPo po2 = new ContractPo();
        po2.setId(2L);
        po2.setLogisticsId(3L);
        po2.setShopId(2L);
        po2.setPriority(2);
        mockContracts.add(po2);
        doReturn(mockContracts).when(contractPoMapper).findAllByShopIdAndWarehouseIdOrderByPriorityAsc(eq(2L),eq(1L),Mockito.any(Pageable.class));
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        String json = "{\"page\":\"3\", \"pageSize\":\"3\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{id}/contracts", 2L,1L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].logistics.name",is("顺丰快递")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[1].logistics.name",is("极兔速递")));

        // display:
        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }

    /**
     * @author shitijian
     */
    @Test
    public void testGetContractDetail() throws Exception {
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
        mockContractPo.setLogisticsId(1L);
        mockContractPo.setAccount("ACC-001");
        mockContractPo.setInvalid((byte) 0);
        mockContractPo.setPriority(1);
        mockContractPo.setQuota(10);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById(6L);

        ContractRegionRelPo rel1 = new ContractRegionRelPo();
        rel1.setId(200L);
        rel1.setContractId(6L);
        rel1.setRegionId(1L);
        ContractRegionRelPo rel2 = new ContractRegionRelPo();
        rel2.setId(201L);
        rel2.setContractId(6L);
        rel2.setRegionId(2L);
        doReturn(List.of(rel1, rel2)).when(contractRegionRelPoMapper).findAllByContractId(6L);

        InternalReturnObject<RegionPo> ret1 = new InternalReturnObject<>();
        RegionPo r1 = new RegionPo();
        r1.setId(1L);
        r1.setName("北京市");
        ret1.setData(r1);
        ret1.setErrno(ReturnNo.OK.getErrNo());
        ret1.setErrmsg(ReturnNo.OK.getMessage());

        InternalReturnObject<RegionPo> ret2 = new InternalReturnObject<>();
        RegionPo r2 = new RegionPo();
        r2.setId(2L);
        r2.setName("上海市");
        ret2.setData(r2);
        ret2.setErrno(ReturnNo.OK.getErrNo());
        ret2.setErrmsg(ReturnNo.OK.getMessage());
        Mockito.when(regionClient.findRegionById(1L)).thenReturn(ret1);
        Mockito.when(regionClient.findRegionById(2L)).thenReturn(ret2);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(6))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.logistics.id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.regions[0].id").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.regions[1].id").value(2));
    }



    @Test
    public void testChangeLogisticsContract() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        when(redisUtil.get(Mockito.anyString())).thenReturn(null);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
        mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(1L);
        mockContractPo.setWarehouseId(2L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        doReturn(mockContractPo).when(contractPoMapper).save(Mockito.any(ContractPo.class));
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testChangeLogisticsContractWhenLogisticisNull() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        when(redisUtil.get(Mockito.anyString())).thenReturn(null);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
        mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setWarehouseId(1L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().is5xxServerError())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(2));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }
    //需要等仓库模块完成后测试
    @Test
    public void testChangeLogisticsContractWhenWarehouseisNull() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        when(redisUtil.get(Mockito.anyString())).thenReturn(null);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
        mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(2L);
        mockContractPo.setWarehouseId(99L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        doReturn(mockContractPo).when(contractPoMapper).save(Mockito.any(ContractPo.class));
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(4));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }
    @Test
    public void testChangeLogisticsContractRedis() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        Contract mockContract = new Contract();
        mockContract.setId(6L);
        mockContract.setShopId(2L); // 模拟越权的 shopId
        mockContract.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContract.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContract.setQuota(10);
        mockContract.setWarehouseId(2L);
        mockContract.setLogisticsId(2L);
        when(redisUtil.get(Mockito.anyString())).thenReturn((Serializable)mockContract);
        doReturn(new ContractPo()).when(contractPoMapper).save(Mockito.any(ContractPo.class));
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }


    @Test
    public void testChangeLogisticsContractInvalidShopId() throws Exception {
        // Mock Redis 行为
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        when(redisUtil.get(Mockito.anyString())).thenReturn(null);

        // 构造请求体
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";

        ResultActions resultActions = this.mockMvc.perform(
                        MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, -1)
                                .header("authorization", adminToken)
                                .contentType("application/json;charset=UTF-8")
                                .content(json))
                .andExpect(MockMvcResultMatchers.status().isNotFound()) // 改为期望的状态码
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(4)); // 返回的错误码

        // 打印结果
        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
        resultActions.andDo(print());
    }
    @Test
    public void testChangeLogisticsContractRedisNo() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        Contract mockContract = new Contract();
        mockContract.setId(6L);
        mockContract.setShopId(2L); // 模拟越权的 shopId
        mockContract.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContract.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContract.setQuota(10);
        mockContract.setLogisticsId(2L);
        mockContract.setWarehouseId(1L);
        when(redisUtil.get(Mockito.anyString())).thenReturn((Serializable)mockContract);
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 1L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }
    @Test
    public void testChangeLogisticsContractRetNull() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        when(redisUtil.get(Mockito.anyString())).thenReturn(null);
        doReturn(Optional.empty()).when(contractPoMapper).findById((6L));
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testDeleteLogisticsContract() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        when(redisUtil.get(Mockito.anyString())).thenReturn(null);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(2L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        doNothing().when(contractPoMapper).deleteById(Mockito.anyLong());
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/contracts/{id}", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }
    @Test
    public void testChangeContract() throws Exception {
        // 无权更改
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(2L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        String json = "{\"beginTime\":\"2024-12-05T15:30:00\", \"endTime\":\"2026-12-05T15:30:00\",\"quota\":\"10\"}";
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}", 1L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testSuspendShopLogistics() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(2L);
        mockContractPo.setWarehouseId(1L);
        mockContractPo.setInvalid(Contract.VALID);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        doReturn(mockContractPo).when(contractPoMapper).save(Mockito.any(ContractPo.class));
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/suspend", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testSuspendShopLogisticsGivenUnauthorizedShop() throws Exception {
        // 无权更改
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(2L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/suspend", 9L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
    }

    @Test
    public void testResumeShopLogistics() throws Exception {
        when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
mockContractPo.setBeginTime(LocalDateTime.of(2024, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
mockContractPo.setEndTime(LocalDateTime.of(2026, 12, 5, 15, 30).toInstant(java.time.ZoneOffset.UTC));
        mockContractPo.setQuota(10);
        mockContractPo.setLogisticsId(2L);
        mockContractPo.setInvalid(Contract.INVALID);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById((6L));
        doReturn(mockContractPo).when(contractPoMapper).save(Mockito.any(ContractPo.class));
        ResultActions resultActions = this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/contracts/{id}/resume", 2L, 6L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));

        // display:
//        resultActions.andReturn().getResponse().setCharacterEncoding("UTF-8");
//        resultActions.andDo(print());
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

        Mockito.when(regionClient.findRegionById(Mockito.eq(2L))).thenReturn(ret);
        Mockito.when(regionClient.retrieveParentRegionsById(Mockito.eq(2L))).thenReturn(ret1);

        String json = "{\"beginTime\":\"2022-12-02T14:20:05\", \"endTime\":\"2023-04-02T14:20:05\"}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 2L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    public void testCreateWareHouseRegionWhenTimeAllNull() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        String json = "{\"beginTime\":null, \"endTime\":null}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 2L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    public void testCreateWareHouseRegionWhenTimeNull() throws Exception {
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        String json = "{\"beginTime\":\"2022-12-02T14:20:05\", \"endTime\":null}";
        mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 2L)
                        .header("authorization", adminToken)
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
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        String json = "{\"beginTime\":\"2022-12-02T14:20:05\", \"endTime\":\"2023-04-02T14:20:05\"}";
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 1L)
                        .header("authorization", adminToken)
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
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);
        Mockito.when(redisUtil.set(Mockito.anyString(), Mockito.any(), Mockito.anyLong())).thenReturn(true);
        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/warehouses/{wid}/regions/{id}", 1L, 1L, 1L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /**
     * @author shitijian
     */
    @Test
    public void testAddContractRegion() throws Exception {
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(1L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById(6L);
        when(contractRegionRelPoMapper.existsByContractIdAndRegionId(6L, 2L)).thenReturn(false);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(2L);
        regionPo.setName("直辖区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());
        Mockito.when(regionClient.findRegionById(2L)).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/contracts/{wid}/regions/{id}", 1L, 6L, 2L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    /**
     * @author shitijian
     */
    @Test
    public void testAddContractRegionDuplicate() throws Exception {
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(1L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById(6L);
        when(contractRegionRelPoMapper.existsByContractIdAndRegionId(6L, 2L)).thenReturn(true);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(2L);
        regionPo.setName("直辖区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());
        Mockito.when(regionClient.findRegionById(2L)).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/contracts/{wid}/regions/{id}", 1L, 6L, 2L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.FREIGHT_WAREHOUSEREGION_EXIST.getErrNo()));
    }

    /**
     * @author shitijian
     */
    @Test
    public void testDeleteContractRegionByShop() throws Exception {
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(1L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById(6L);
        ContractRegionRelPo relPo = new ContractRegionRelPo();
        relPo.setId(100L);
        relPo.setContractId(6L);
        relPo.setRegionId(2L);
        doReturn(relPo).when(contractRegionRelPoMapper).findByContractIdAndRegionId(6L, 2L);

        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/contracts/{wid}/regions/{id}", 1L, 6L, 2L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
    }

    /**
     * @author shitijian
     */
    @Test
    public void testDeleteContractRegionByPlatform() throws Exception {
        ContractPo mockContractPo = new ContractPo();
        mockContractPo.setId(6L);
        mockContractPo.setShopId(2L);
        doReturn(Optional.of(mockContractPo)).when(contractPoMapper).findById(6L);
        ContractRegionRelPo relPo = new ContractRegionRelPo();
        relPo.setId(101L);
        relPo.setContractId(6L);
        relPo.setRegionId(2L);
        doReturn(relPo).when(contractRegionRelPoMapper).findByContractIdAndRegionId(6L, 2L);

        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/contracts/{wid}/regions/{id}", 0L, 6L, 2L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo").value(ReturnNo.OK.getErrNo()));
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

        Mockito.when(regionClient.findRegionById(Mockito.eq(1L))).thenReturn(ret);

        String json = "{\"page\":\"1\", \"pageSize\":\"1\"}";
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/warehouses/{wid}/regions", 1L, 1L)
                        .header("authorization", adminToken)
                        .contentType("application/json;charset=UTF-8")
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }
}
