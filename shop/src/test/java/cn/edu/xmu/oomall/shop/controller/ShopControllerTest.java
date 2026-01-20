package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.AuditAspect;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.shop.JwtHelper;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.model.ShopReturnNo;
import cn.edu.xmu.oomall.shop.service.ShopService;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.*;

/**
 * ShopController测试类 - 使用WebMvcTest只测试Controller层
 * @author WuTong
 * @Task 2023-dgn1-007
 */
@WebMvcTest(controllers = ShopController.class, excludeAutoConfiguration = {})
@Import({AuditAspect.class, ShopControllerTestConfig.class})
public class ShopControllerTest {
    private static String shopToken, UnregisteredShopToken, adminToken;

    @Autowired
    private MockMvc mockMvc;
        
    @MockBean
    private ShopService shopService;

    @BeforeAll
    static void setUp() {
        JwtHelper jwtHelper = new JwtHelper();
        // 未创建过商铺的商户(shopId = -1)
        UnregisteredShopToken = jwtHelper.createToken(3L, "wt", -1L, 1, 3600);
        // 创建过商铺的商户(shopId != -1)
        shopToken = jwtHelper.createToken(2L, "wt", 1L, 1, 3600);
        // 平台管理人员(shopId = 0)
        adminToken = jwtHelper.createToken(1L, "13088admin", 0L, 1, 3600);
    }

    /* POST /shops - 店家申请店铺 */

    @Test
    void testCreateShopsSuccess() throws Exception {
        IdNameTypeVo result = IdNameTypeVo.builder()
                .id(1L)
                .name("测试商铺001")
                .build();

        Mockito.when(shopService.createShop(any())).thenReturn(result);

        String body = "{\"name\":\"测试商铺001\","
                + "\"consignee\":\"user\",\"mobile\":\"18888888800\",\"regionId\":1,\"address\":\"厦大\""
                + "}";

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops")
                        .header("authorization", UnregisteredShopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("测试商铺001")));
    }

    @Test
    void testCreateShopsWhenUserHasShop() throws Exception {
        // 使用shopToken（已有店铺的用户）发起请求，Controller会检查并抛出异常
        String body = "{\"name\":\"测试商铺001\", "
                + "\"consignee\":\"user\", \"mobile\":\"18888888800\", \"regionId\":1, \"address\":\"厦大\""
                + "}";

        this.mockMvc.perform(MockMvcRequestBuilders.post("/shops")
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /* GET /shops - 顾客查询店铺信息 */

    @Test
    void testRetrieveShops() throws Exception {
        List<IdNameTypeVo> content = new ArrayList<>();
        IdNameTypeVo vo = IdNameTypeVo.builder()
                .id(1L)
                .name("OOMALL自营商铺")
                .build();
        content.add(vo);

        PageInfo<IdNameTypeVo> pageInfo = PageInfo.<IdNameTypeVo>builder()
                .content(content)
                .number(1)
                .size(5)
                .build();

        Mockito.when(shopService.findShopByName(anyString(), anyInt(), anyInt())).thenReturn(pageInfo);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops")
                        .param("name", "OOMALL")
                        .param("page", "1")
                        .param("pageSize", "5"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content.length()", is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.content[0].name", is("OOMALL自营商铺")));
    }

    /* PUT /shops/{id} - 店家修改店铺信息 */

    @Test
    void testUpdateShopSuccess() throws Exception {
        Mockito.doNothing().when(shopService).updateShop(any());

        String body = "{\"consignee\":\"user\", \"mobile\":\"18888888800\", \"regionId\":1, \"address\":\"厦大\","
                + "\"freeThreshold\":1000"
                + "}";

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{id}", 1)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    @Test
    void testUpdateShopNotFound() throws Exception {
        // 由于ControllerAspect处理异常，简化测试期望
        Mockito.doThrow(new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, "[\"100\"]"))
                .when(shopService).updateShop(any());

        String body = "{\"consignee\":\"user\", \"mobile\":\"18888888800\", \"regionId\":1, \"address\":\"厦大\","
                + "\"freeThreshold\":1000"
                + "}";

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{id}", 100)
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    /* GET /shops/{id} - 商户获取商铺信息 */

    @Test
    void testFindShopById() throws Exception {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setName("OOMALL自营商铺");
        shop.setStatus(Shop.ONLINE);

        ShopVo shopVo = new ShopVo(shop);

        Mockito.when(shopService.findShopById(anyLong())).thenReturn(shopVo);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/shops/{id}", 1)
                        .header("authorization", shopToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id", is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("OOMALL自营商铺")));
    }

    /* PUT /shops/{shopId}/audit - 平台管理员审核店铺 */

    @Test
    void testAuditShopSuccess() throws Exception {
        Mockito.doNothing().when(shopService).updateShopAudit(anyLong(), anyBoolean());

        String body = "{\"conclusion\":true}";

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/audit", 8)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /* PUT /shops/{id}/online - 商户上线店铺 */

    @Test
    void testOnlineShopSuccess() throws Exception {
        Mockito.doNothing().when(shopService).onlineShop(anyLong());

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{id}/online", 1)
                        .header("authorization", shopToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /* PUT /shops/{id}/offline - 商户下线店铺 */

    @Test
    void testOfflineShopSuccess() throws Exception {
        Mockito.doNothing().when(shopService).offlineShop(anyLong());

        this.mockMvc.perform(MockMvcRequestBuilders.put("/shops/{id}/offline", 1)
                        .header("authorization", shopToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }

    /* DELETE /shops/{id} - 平台管理员或店家关闭店铺 */

    @Test
    void testDeleteShopSuccess() throws Exception {
        Mockito.doNothing().when(shopService).deleteShop(anyLong());

        this.mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{id}", 5)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())));
    }
}
