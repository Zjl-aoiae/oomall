//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JwtHelper;
import cn.edu.xmu.oomall.service.ServiceTestApplication;
import cn.edu.xmu.oomall.service.controller.dto.CreateServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.service.ServiceOrderService;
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
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 商户控制器测试类
 */
@SpringBootTest(classes = ServiceTestApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@Rollback
public class ShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceOrderService serviceOrderService;

    private static String shopToken;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    public static void setup() {
        JwtHelper jwtHelper = new JwtHelper();
        shopToken = jwtHelper.createToken(1L, "testShop", 0L, 1, 3600);
    }

    @Test
    public void testGetServiceOrders() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 200L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, 
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{did}/services", shopId)
                        .header("Authorization", "Bearer " + shopToken)
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.page").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.pageSize").value(10))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list").isArray());
    }

    @Test
    public void testGetServiceOrdersWithStatus() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 201L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{did}/services", shopId)
                        .header("Authorization", "Bearer " + shopToken)
                        .param("status", String.valueOf(ServiceOrder.STATUS_PENDING))
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list").isArray());
    }

    @Test
    public void testGetServiceOrderById() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 202L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/{did}/services/{id}", shopId, created.getId())
                        .header("Authorization", "Bearer " + shopToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(created.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.shopId").value(shopId));
    }

    @Test
    public void testCancelServiceOrder() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 203L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.delete("/shops/{did}/services/{id}", shopId, created.getId())
                        .header("Authorization", "Bearer " + shopToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));

        // 验证服务单已被取消
        ServiceOrder cancelled = serviceOrderService.getServiceOrderByIdForShop(shopId, created.getId(),
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        assertEquals(ServiceOrder.STATUS_CANCELLED, cancelled.getStatus());
    }
}

