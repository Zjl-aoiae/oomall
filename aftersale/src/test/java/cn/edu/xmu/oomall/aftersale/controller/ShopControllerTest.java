//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JwtHelper;
import cn.edu.xmu.oomall.aftersale.AftersaleTestApplication;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.CreateAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveAftersaleDto;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商户控制器测试类
 */
@SpringBootTest(classes = AftersaleTestApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional(propagation = Propagation.REQUIRES_NEW)
@Rollback
public class ShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AftersaleService aftersaleService;

    @Autowired
    private AftersaleDao aftersaleDao;

    private static String shopToken;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    public static void setup() {
        JwtHelper jwtHelper = new JwtHelper();
        shopToken = jwtHelper.createToken(1L, "testShop", 1L, 1, 3600);
    }

    @Test
    public void testGetAllAftersales() throws Exception {
        // 先创建一个售后单
        Long shopId = 1L;
        Long orderItemId = 401L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户查询列表");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto,
                UserToken.builder()
                        .id(1L).name("testCustomer").departId(0L).userLevel(1).build());
        // 设置shopId
        created.setShopId(shopId);
        aftersaleDao.save(created, UserToken.builder().id(1L).name("testShop").departId(1L).userLevel(1).build());

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{id}/aftersales", shopId)
                        .header("authorization", shopToken)
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testGetAftersaleById() throws Exception {
        // 先创建一个售后单
        Long shopId = 1L;
        Long orderItemId = 402L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户查询详情");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto,
                UserToken.builder()
                        .id(1L).name("testCustomer").departId(0L).userLevel(1).build());
        // 设置shopId
        created.setShopId(shopId);
        aftersaleDao.save(created, UserToken.builder().id(1L).name("testShop").departId(1L).userLevel(1).build());

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/aftersales/{id}", shopId, created.getId())
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(created.getId()));
    }

    @Test
    public void testCancelAftersale() throws Exception {
        // 先创建一个售后单
        Long shopId = 1L;
        Long orderItemId = 403L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户取消");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto,
                UserToken.builder()
                        .id(1L).name("testCustomer").departId(0L).userLevel(1).build());
        // 设置shopId
        created.setShopId(shopId);
        aftersaleDao.save(created, UserToken.builder().id(1L).name("testShop").departId(1L).userLevel(1).build());

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{shopId}/aftersales/{id}", shopId, created.getId())
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testConfirmAftersale() throws Exception {
        // 先创建一个售后单
        Long shopId = 1L;
        Long orderItemId = 404L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("测试商户确认");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto,
                UserToken.builder()
                        .id(1L).name("testCustomer").departId(0L).userLevel(1).build());
        // 设置shopId
        created.setShopId(shopId);
        aftersaleDao.save(created, UserToken.builder().id(1L).name("testShop").departId(1L).userLevel(1).build());

        ConfirmAftersaleDto dto = new ConfirmAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("同意售后");
        dto.setType(Aftersale.TYPE_RETURN);

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/aftersales/{id}/confirm", shopId, created.getId())
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testReceiveAftersale() throws Exception {
        // 先创建一个售后单并设置为待验收状态
        Long shopId = 1L;
        Long orderItemId = 405L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("测试商户验收");
        Aftersale created = aftersaleService.createAftersale(orderItemId, createDto,
                UserToken.builder()
                        .id(1L).name("testCustomer").departId(0L).userLevel(1).build());
        
        // 设置shopId和状态为待验收（模拟买家已寄回）
        created.setShopId(shopId);
        created.setStatus(Aftersale.STATUS_WAIT_RECEIVE);
        aftersaleDao.save(created, UserToken.builder().id(1L).name("testShop").departId(1L).userLevel(1).build());

        ReceiveAftersaleDto dto = new ReceiveAftersaleDto();
        dto.setConfirm(true);
        dto.setConclusion("验收通过");
        dto.setSerialNo("SN123456");

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.put("/shops/{shopId}/aftersales/{id}/receive", shopId, created.getId())
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testGetAfterService() throws Exception {
        // 先创建一个售后单
        Long shopId = 1L;
        Long orderItemId = 406L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试商户查询服务");
        Aftersale created = aftersaleService.createAftersale(orderItemId, dto,
                UserToken.builder()
                        .id(1L).name("testCustomer").departId(0L).userLevel(1).build());
        // 设置shopId
        created.setShopId(shopId);
        aftersaleDao.save(created, UserToken.builder().id(1L).name("testShop").departId(1L).userLevel(1).build());

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{shopId}/aftersales/{id}/services", shopId, created.getId())
                        .header("authorization", shopToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }
}



