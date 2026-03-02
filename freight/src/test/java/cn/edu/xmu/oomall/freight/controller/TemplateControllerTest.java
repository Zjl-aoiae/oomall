package cn.edu.xmu.oomall.freight.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.freight.ShopTestApplication;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.PieceTemplateDto;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.TemplateDto;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.WeightTemplateDto;
import cn.edu.xmu.oomall.freight.domain.bo.template.Template;
import cn.edu.xmu.oomall.freight.model.FreightReturnNo;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.RegionClient;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.ShopClient;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.po.RegionPo;
import cn.edu.xmu.oomall.freight.infrastructure.openfeign.po.ShopPo;
import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.WeightThresholdPo;
import org.junit.jupiter.api.BeforeAll;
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
 * @author ChenLinghui
 * @Task 2023-dgn1-008
 */
@SpringBootTest(classes = ShopTestApplication.class)
@AutoConfigureMockMvc
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class TemplateControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RedisUtil redisUtil;

    @MockitoBean
    private RegionClient regionClient;
    @MockitoBean
    private ShopClient shopClient;
    @MockitoBean
    private RocketMQTemplate rocketmq;

    private static String adminToken;
    private static String commonShopToken;

    /**
     * setUp用来准备各种情况下的Token
     */
    @BeforeAll
    static void setUp() {
        Instant expire = Instant.now().plus(3600, ChronoUnit.SECONDS);
        UserToken adminUser = UserToken.builder().id(1L).name("admin").departId(0L).userLevel(0).expireTime(expire).build();
        adminToken = JacksonUtil.toJson(adminUser);
        UserToken commonUser = UserToken.builder().id(1L).name("shop2user").departId(2L).userLevel(1).expireTime(expire).build();
        commonShopToken = JacksonUtil.toJson(commonUser);
    }

    private InternalReturnObject<ShopPo> mockShop(Long shopId) {
        ShopPo shopPo = new ShopPo();
        shopPo.setId(shopId);
        shopPo.setName("testShop" + shopId);
        shopPo.setStatus((byte) 0);
        InternalReturnObject<ShopPo> ret = new InternalReturnObject<>();
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setData(shopPo);
        return ret;
    }

    /**
     * 管理员定义运费模版，计件模板
     */
    @Test
    void testCreateTemplateWhenPiece() throws Exception {
        Mockito.when(shopClient.findById(1L)).thenReturn(mockShop(1L));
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
        Mockito.when(shopClient.findById(1L)).thenReturn(mockShop(1L));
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
     * 非管理员定义运费模版，计重模板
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
                .andExpect(MockMvcResultMatchers.status().isForbidden())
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
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/clone", 1, 7)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 非管理员克隆运费模板（shopId=1但模板属于shopId=2）
     */
    @Test
    void testCloneTemplateWhenNotAdmin() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/clone", 1, 16)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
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
     * findById时redis命中
     */
    @Test
    void testUpdateTemplateByIdWithRedis() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setType(1);
        vo.setName("新的模板名称");
        vo.setDefaultModel((byte) 1);
        String body = JacksonUtil.toJson(vo);
        Template bo = new Template();
        bo.setId(2L);
        bo.setShopId(1L);
        Mockito.when(redisUtil.get("t2")).thenReturn(bo);
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}", 1, 2)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * save时Id为-1(即不存在)
     */
    @Test
    void testUpdateTemplateByIdWhenIdNotExist() throws Exception {
        TemplateDto vo = new TemplateDto();
        vo.setType(1);
        vo.setName("新的模板名称");
        vo.setDefaultModel((byte) 1);
        String body = JacksonUtil.toJson(vo);
        Template bo = new Template();
        bo.setId(-1L);
        bo.setShopId(1L);
        Mockito.when(redisUtil.get("t-1")).thenReturn(bo);
        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}", 1, -1)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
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

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}", 1, 3)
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

    /**
     * 管理员定义重量模板明细
     */
    @Test
    void testCreateWeightTemplate() throws Exception {
        WeightTemplateDto vo = new WeightTemplateDto();
        List<WeightThresholdPo> thresholds = new ArrayList<>();

        WeightThresholdPo weightThresholdPo = new WeightThresholdPo();
        weightThresholdPo.setBelow(10);
        weightThresholdPo.setPrice(10L);
        thresholds.add(weightThresholdPo);

        WeightThresholdPo weightThresholdPo2 = new WeightThresholdPo();
        weightThresholdPo2.setBelow(20);
        weightThresholdPo2.setPrice(20L);
        thresholds.add(weightThresholdPo2);

        vo.setThresholds(thresholds);
        vo.setFirstWeight(3);
        vo.setFirstWeightFreight(3L);
        vo.setUnit(2);
        vo.setUpperLimit(10);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        String body = JacksonUtil.toJson(vo);

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/regions/{rid}/weighttemplate", 1, 1, 248059)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 管理员定义重量模板明细且传参模板类型不匹配
     */
    @Test
    void testCreateWeightTemplateWhenNotMatch() throws Exception {
        WeightTemplateDto vo = new WeightTemplateDto();
        List<WeightThresholdPo> thresholds = new ArrayList<>();

        WeightThresholdPo weightThresholdPo = new WeightThresholdPo();
        weightThresholdPo.setBelow(10);
        weightThresholdPo.setPrice(10L);
        thresholds.add(weightThresholdPo);

        WeightThresholdPo weightThresholdPo2 = new WeightThresholdPo();
        weightThresholdPo2.setBelow(20);
        weightThresholdPo2.setPrice(20L);
        thresholds.add(weightThresholdPo2);

        vo.setThresholds(thresholds);
        vo.setFirstWeight(3);
        vo.setFirstWeightFreight(3L);
        vo.setUnit(2);
        vo.setUpperLimit(10);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        String body = JacksonUtil.toJson(vo);

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/regions/{rid}/weighttemplate", 1, 2, 248059)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH.getErrNo())));
    }

    /**
     * 管理员修改重量模板明细
     */
    @Test
    void testUpdateWeightTemplate() throws Exception {
        WeightTemplateDto vo = new WeightTemplateDto();
        List<WeightThresholdPo> thresholds = new ArrayList<>();

        thresholds.add(new WeightThresholdPo());
        thresholds.add(new WeightThresholdPo(10, 10L));
        thresholds.add(new WeightThresholdPo(20, 20L));

        vo.setThresholds(thresholds);
        vo.setFirstWeight(3);
        vo.setFirstWeightFreight(3L);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}/regions/{rid}/weighttemplate", 1, 1, 248059)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员删除地区模板
     */
    @Test
    void testDeleteRegionTemplate() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/templates/{id}/regions/{rid}", 1, 1, 248059)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员删除地区模板（redis中存在）
     */
    @Test
    void testDeleteRegionTemplateWithRedis() throws Exception {
        Mockito.when(redisUtil.hasKey("R248059T1")).thenReturn(true);
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/templates/{id}/regions/{rid}", 1, 1, 248059)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员删除地区模板，地区模板不存在
     */
    @Test
    void testDeleteRegionTemplateWhenRetIsEmpty() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/templates/{id}/regions/{rid}", 1, 1, 999999)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    /**
     * 管理员定义件数模板明细
     */
    @Test
    void testCreatePieceTemplate() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(2);
        vo.setFirstItem(2);
        vo.setAdditionalItemsPrice(4L);
        vo.setFirstItemPrice(1L);
        vo.setUnit(2);
        vo.setUpperLimit(10);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/regions/{rid}/piecetemplates", 1, 2, 248059)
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

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/regions/{rid}/piecetemplates", 1, 1, 248059)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH.getErrNo())));
    }

    /**
     * 管理员修改件数模板
     */
    @Test
    void testUpdatePieceTemplate() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(2);
        vo.setFirstItem(2);
        vo.setAdditionalItemsPrice(4L);
        vo.setFirstItemPrice(1L);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/templates/{id}/regions/{rid}/piecetemplates", 1, 2, 248059)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 管理员修改件数模板且传参模板类型不匹配
     */
    @Test
    void testUpdatePieceTemplateWhenNotMatch() throws Exception {
        PieceTemplateDto vo = new PieceTemplateDto();
        vo.setAdditionalItems(2);
        vo.setFirstItem(2);
        vo.setAdditionalItemsPrice(4L);
        vo.setFirstItemPrice(1L);

        InternalReturnObject<RegionPo> ret = new InternalReturnObject<>();
        RegionPo regionPo = new RegionPo(248059L, "测试地区的名字", (byte) 0);
        ret.setData(regionPo);
        ret.setErrno(ReturnNo.OK.getErrNo());
        ret.setErrmsg(ReturnNo.OK.getMessage());

        Mockito.when(regionClient.findRegionById(Mockito.eq(248059L))).thenReturn(ret);

        String body = JacksonUtil.toJson(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/regions/{rid}/piecetemplates", 1, 1, 248059)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body).accept(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH.getErrNo())));
    }

    /**
     * 店家或管理员查询运费模板明细
     */
    @Test
    void testRetrieveRegionTemplateById() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/templates/{id}/regions", 1, 2)
                        .header("authorization", adminToken)
                        .param("page", "1").param("pageSize", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()", is(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[?(@.id == '105')].regionId", hasItem(248059)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 克隆地区模板
     */
    @Test
    void testCloneRegionTemplate() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops/{shopId}/templates/{id}/regions/{sid}/clone/regions/{rid}",
                                1, 1, 107, 0)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }
}
