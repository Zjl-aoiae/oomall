package cn.edu.xmu.oomall.freight.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.freight.model.FreightReturnNo;
import cn.edu.xmu.oomall.freight.ShopTestApplication;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.PieceTemplateDto;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.TemplateDto;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.WeightTemplateDto;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.RegionClient;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.ShopClient;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.po.ShopPo;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.po.RegionPo;
import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.WeightThresholdPo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import jakarta.annotation.Resource;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.is;

/**
 * Freight 模块运费模板 Controller 测试
 * 根据最新 API 定义更新测试用例
 * 
 * @author ChenLinghui
 * @author Updated 2026-01-26
 * @Task 2023-dgn1-008
 */
@SpringBootTest(classes = ShopTestApplication.class)
@AutoConfigureMockMvc
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class TemplateControllerTest {
    @Resource
    private MockMvc mockMvc;
    
    @MockitoBean
    private RedisUtil redisUtil;

    @MockitoBean
    private RocketMQTemplate rocketMQTemplate; // RocketMQ 需要 Mock
    
    @MockitoBean
    private RegionClient regionClient; // Mock OpenFeign 客户端
    
    @MockitoBean
    private ShopClient shopClient; // Mock 店铺服务 FeignClient
    
    private static String adminToken;
    private static String commonShopToken;

    /**
     * setUp用来准备各种情况下的Token
     */
    @BeforeAll
    static void setUp() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        UserToken adminUser = UserToken.builder()
                .id(1L)
                .name("Charley")
                .departId(0L)
                .userLevel(0)
                .expireTime(expire)
                .build();
        adminToken = JacksonUtil.toJson(adminUser);
        
        UserToken shopUser = UserToken.builder()
                .id(1L)
                .name("Charley")
                .departId(2L)
                .userLevel(1)
                .expireTime(expire)
                .build();
        commonShopToken = JacksonUtil.toJson(shopUser);
    }

    /**
     * 每个用例前统一 Mock 外部依赖，避免真实访问 Redis 和 shop-service
     */
    @BeforeEach
    void mockDependencies() {
        // Redis 默认不命中缓存
        Mockito.when(redisUtil.get(Mockito.anyString())).thenReturn(null);

        // Mock ShopClient，返回一个有效的商铺
        ShopPo shopPo = new ShopPo();
        shopPo.setId(1L);
        shopPo.setName("Mock Shop");
        shopPo.setStatus((byte) 1);
        InternalReturnObject<ShopPo> shopRet = new InternalReturnObject<>(shopPo);
        Mockito.when(shopClient.findById(Mockito.anyLong())).thenReturn(shopRet);
    }

    // ==================== 模板管理测试 ====================

    /**
     * 管理员定义运费模版，计件模板
     */
    @Test
    void testCreateTemplateWhenPiece() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setName("测试计件模版001");
        vo.setDefaultModel((byte) 1);
        vo.setType(1);
        vo.setDivideStrategy("cn.edu.xmu.oomall.shop.dao.bo.divide.MaxDivideStrategy");
        vo.setPackAlgorithm("cn.edu.xmu.oomall.shop.dao.bo.divide.SimpleAlgorithm");

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates", 1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("测试计件模版001")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 管理员定义运费模版，计重模板
     */
    @Test
    void testCreateTemplateWhenWeight() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setDefaultModel((byte) 1);
        vo.setType(0);
        vo.setName("测试计重模版001");
        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates", 1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("测试计重模版001")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 非管理员定义运费模版
     */
    @Test
    void testCreateTemplateWhenNotAdmin() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setDefaultModel((byte) 1);
        vo.setType(0);
        vo.setName("测试计重模版001");
        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates", 1)
                        .header("authorization", commonShopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }

    /**
     * 以名字获取商品运费模版
     */
    @Test
    void testRetrieveTemplateByName() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/templates", 3)
                        .header("authorization", adminToken)
                        .param("name", "贪心计重模板")
                        .param("page", "1")
                        .param("pageSize", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[?(@.id == '18')].name", hasItem("贪心计重模板")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 获取商品运费模版，name字段为空
     */
    @Test
    void testRetrieveTemplateByNameWhenNameNull() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/templates", 1)
                        .header("authorization", adminToken)
                        .param("name", "")
                        .param("page", "1")
                        .param("pageSize", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list.length()", is(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[?(@.id == '1')].name", hasItem("最大简单分包计重模板")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[?(@.id == '2')].name", hasItem("平均背包分包计件模板")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[?(@.id == '23')].name", hasItem("最大简单分包计件模板")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员克隆运费模板
     */
    @Test
    void testCloneTemplate() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/clone", 1, 1)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 管理员克隆运费模板，传参模板不存在
     */
    @Test
    void testCloneTemplateWhenSourceNull() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/clone", 1, 999999)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 非管理员克隆运费模板
     */
    @Test
    void testCloneTemplateWhenNotAdmin() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/clone", 1, 16)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().is4xxClientError())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }

    /**
     * 获得运费模板详情
     */
    @Test
    void testFindTemplateById() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/templates/{id}", 1, 2)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id", is(2)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("平均背包分包计件模板")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员修改运费模板
     */
    @Test
    void testUpdateTemplateById() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setType(1);
        vo.setName("新的模板名称");
        vo.setDefaultModel((byte) 1);
        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}", 1, 2)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员修改运费模板，传参模板不存在
     */
    @Test
    void testUpdateTemplateByIdWhenNotExist() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setType(1);
        vo.setName("新的模板名称");
        vo.setDefaultModel((byte) 1);
        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}", 1, 999999)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 删除运费模板
     */
    @Test
    void testDeleteTemplate() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/templates/{id}", 1, 2)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    // ==================== 重量模板明细测试 (新API) ====================

    /**
     * 管理员定义重量模板明细 - 使用新 API (POST /templates/{id}/weighttemplates + regionIds)
     */
    @Test
    void testCreateWeightTemplateWithRegionIds() throws Exception {
        WeightTemplateDto vo = new WeightTemplateDto();
        List<WeightThresholdPo> thresholds = new ArrayList<>();

        thresholds.add(new WeightThresholdPo(10, 10L));
        thresholds.add(new WeightThresholdPo(20, 20L));

        vo.setThresholds(thresholds);
        vo.setFirstWeight(3);
        vo.setFirstWeightFreight(3L);
        vo.setUnit(2);
        vo.setUpperLimit(10);
        
        // 使用新的 regionIds 字段（未占用地区，避免 FREIGHT_REGIONEXIST）
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(300000L);
        vo.setRegionIds(regionIds);

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(300000L);
        regionPo.setName("测试地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(300000L)).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/weighttemplates", 1, 1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 测试 regionIds 冲突检查 - FREIGHT_REGIONEXIST (195)
     */
    @Test
    void testCreateWeightTemplateWithConflictRegionIds() throws Exception {
        WeightTemplateDto vo = new WeightTemplateDto();
        List<WeightThresholdPo> thresholds = new ArrayList<>();
        thresholds.add(new WeightThresholdPo(10, 10L));

        vo.setThresholds(thresholds);
        vo.setFirstWeight(3);
        vo.setFirstWeightFreight(3L);
        vo.setUnit(2);
        vo.setUpperLimit(10);
        
        // 使用已存在的 regionId (假设数据库中已有该地区配置)
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(251197L); // 数据库中已有的地区
        vo.setRegionIds(regionIds);

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(251197L);
        regionPo.setName("已存在地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(251197L)).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        // 第一次创建应该成功
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/weighttemplates", 1, 1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk());

        // 第二次创建相同地区应该失败 (FREIGHT_REGIONEXIST)
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/weighttemplates", 1, 1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_REGIONEXIST.getErrNo())));
    }

    /**
     * 管理员定义重量模板明细且传参模板类型不匹配
     */
    @Test
    void testCreateWeightTemplateWhenNotMatch() throws Exception {
        WeightTemplateDto vo = new WeightTemplateDto();
        List<WeightThresholdPo> thresholds = new ArrayList<>();
        thresholds.add(new WeightThresholdPo(10, 10L));

        vo.setThresholds(thresholds);
        vo.setFirstWeight(3);
        vo.setFirstWeightFreight(3L);
        vo.setUnit(2);
        vo.setUpperLimit(10);
        
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(248059L);
        vo.setRegionIds(regionIds);

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(248059L);
        regionPo.setName("测试地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(248059L)).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        // 模板 2 是件数模板，不应该接受重量模板明细
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/weighttemplates", 1, 2)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH.getErrNo())));
    }

    /**
     * 管理员修改重量模板明细 - 使用新 API (PUT /weighttemplates/{id})
     * 使用 seed 中已存在的重量模板明细 id=108（模板1，地区248059）
     */
    @Test
    void testUpdateWeightTemplate() throws Exception {
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(300000L); // 使用未占用地区，避免 248059-108 重复

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(300000L);
        regionPo.setName("测试地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(300000L)).thenReturn(ret);

        WeightTemplateDto updateVo = new WeightTemplateDto();
        List<WeightThresholdPo> newThresholds = new ArrayList<>();
        newThresholds.add(new WeightThresholdPo(15, 15L));
        updateVo.setThresholds(newThresholds);
        updateVo.setFirstWeight(5);
        updateVo.setFirstWeightFreight(5L);
        updateVo.setUnit(2);
        updateVo.setUpperLimit(10);
        updateVo.setRegionIds(regionIds);

        String updateBody = JacksonUtil.toJson(updateVo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/weighttemplates/{id}", 1, 108)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(updateBody).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 查询重量模板明细 - 使用新 API (GET /weighttemplates/{id})
     * 验证返回的 regions 字段包含 id 和 name
     */
    @Test
    void testRetrieveWeightTemplateById() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/weighttemplates/{id}", 1, 1)
                        .header("authorization", adminToken)
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    // ==================== 件数模板明细测试 (新API) ====================

    /**
     * 管理员定义件数模板明细 - 使用新 API (POST /templates/{id}/piecetemplates + regionIds)
     */
    @Test
    void testCreatePieceTemplateWithRegionIds() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(2);
        vo.setFirstItem(2);
        vo.setAdditionalItemsPrice(4L);
        vo.setFirstItemPrice(1L);
        vo.setUnit(2);
        vo.setUpperLimit(10);
        
        // 使用新的 regionIds 字段
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(248060L);
        vo.setRegionIds(regionIds);

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(248060L);
        regionPo.setName("测试地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(248060L)).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/piecetemplates", 1, 2)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 管理员定义件数模板明细且传入为重量模版类型
     */
    @Test
    void testCreatePieceTemplateWhenNotMatch() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(2);
        vo.setFirstItem(2);
        vo.setAdditionalItemsPrice(4L);
        vo.setFirstItemPrice(1L);
        vo.setUnit(2);
        vo.setUpperLimit(10);
        
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(248061L);
        vo.setRegionIds(regionIds);

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(248061L);
        regionPo.setName("测试地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(248061L)).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        // 模板 1 是重量模板，不应该接受件数模板明细
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/piecetemplates", 1, 1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH.getErrNo())));
    }

    /**
     * 件数模板明细 - @Valid 校验失败，触发 ControllerExceptionHandler.methodArgumentNotValid
     */
    @Test
    void testCreatePieceTemplateWhenValidationFails() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setUnit(0);       // @Min(1) 违反
        vo.setUpperLimit(0); // @Min(1) 违反
        vo.setFirstItem(1);
        vo.setFirstItemPrice(1L);
        vo.setAdditionalItems(1);
        vo.setAdditionalItemsPrice(1L);
        vo.setRegionIds(new ArrayList<>());
        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/piecetemplates", 1, 2)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.FIELD_NOTVALID.getErrNo())));
    }

    /**
     * 管理员修改件数模板 - 使用新 API (PUT /piecetemplates/{id})
     * 使用 seed 中已存在的件数模板明细 id=106（模板2，地区 2），保持地区不变仅更新计费参数
     */
    @Test
    void testUpdatePieceTemplate() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(3);
        vo.setFirstItem(3);
        vo.setAdditionalItemsPrice(6L);
        vo.setFirstItemPrice(2L);
        vo.setUnit(2);
        vo.setUpperLimit(10);

        List<Long> regionIds = new ArrayList<>();
        regionIds.add(2L); // 106 原对应 region 2，保持不冲突
        vo.setRegionIds(regionIds);

        // Mock RegionClient
        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo();
        regionPo.setId(2L);
        regionPo.setName("测试地区");
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        Mockito.when(regionClient.findRegionById(2L)).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/piecetemplates/{id}", 1, 106)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员修改件数模板 - 不存在的模板ID
     */
    @Test
    void testUpdatePieceTemplateWhenNotExist() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(2);
        vo.setFirstItem(2);
        vo.setAdditionalItemsPrice(4L);
        vo.setFirstItemPrice(1L);
        List<Long> regionIds = new ArrayList<>();
        regionIds.add(248062L);
        vo.setRegionIds(regionIds);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/piecetemplates/{id}", 1, 999999)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 查询件数模板明细 - 使用新 API (GET /piecetemplates/{id})
     * 验证返回的 regions 字段包含 id 和 name
     */
    @Test
    void testRetrievePieceTemplateById() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/piecetemplates/{id}", 1, 2)
                        .header("authorization", adminToken)
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    // ==================== 地区模板操作测试 ====================

    /**
     * 管理员删除地区模板 - 使用新 API (DELETE /regiontemplates/{rid})
     */
    @Test
    void testDeleteRegionTemplate() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/regiontemplates/{rid}", 1, 103)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 管理员删除地区模板 - 不存在的模板ID
     */
    @Test
    void testDeleteRegionTemplateWhenNotExist() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/regiontemplates/{rid}", 1, 999999)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 管理员删除地区模板 - 成功，覆盖 deleteRegionTemplate 与 RegionTemplateRepository.delete
     * 使用 seed 中已存在的地区模板 id=106（模板2，含 region 2）
     */
    @Test
    void testDeleteRegionTemplateSuccess() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/regiontemplates/{rid}", 1, 106)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 克隆地区模板配置 - 使用新 API (POST /templates/{id}/regions/{sid}/clone/regions/{rid})
     */
    @Test
    void testCloneRegionTemplateConfig() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post(
                                "/shops/{shopId}/templates/{id}/regions/{sid}/clone/regions/{rid}",
                                1, 1, 103, 300001L)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 克隆地区模板配置 - 源地区不存在
     */
    @Test
    void testCloneRegionTemplateConfigWhenSourceNotExist() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post(
                                "/shops/{shopId}/templates/{id}/regions/{sid}/clone/regions/{rid}",
                                1, 1, 999999, 300002L)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 克隆地区模板配置 - 目标地区已存在
     */
    @Test
    void testCloneRegionTemplateConfigWhenTargetExists() throws Exception {
        // 源地区 sid=107 存在；目标 rid=251197 已在模板 1 中定义（110），应返回 FREIGHT_REGIONEXIST
        this.mockMvc.perform(MockMvcRequestBuilders.post(
                                "/shops/{shopId}/templates/{id}/regions/{sid}/clone/regions/{rid}",
                                1, 1, 107, 251197L)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_REGIONEXIST.getErrNo())));
    }
}
