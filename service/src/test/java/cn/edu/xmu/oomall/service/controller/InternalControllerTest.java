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
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 内部接口控制器测试类
 */
@SpringBootTest(classes = ServiceTestApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@Rollback
public class InternalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceOrderService serviceOrderService;

    private static String internalToken;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    public static void setup() {
        JwtHelper jwtHelper = new JwtHelper();
        internalToken = jwtHelper.createToken(1L, "internal", 0L, 1, 3600);
    }

    @Test
    public void testCreateServiceOrder() throws Exception {
        // 准备测试数据
        Long shopId = 1L;
        Long productId = 400L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);

        cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto consigneeDto = 
            new cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.post("/internal/shops/{shopId}/products/{id}/maintainers/{maintainerId}/services",
                        shopId, productId, maintainerId)
                        .header("Authorization", "Bearer " + internalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.CREATED.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.type").value(ServiceOrder.TYPE_ON_SITE.intValue()));
    }

    @Test
    public void testCreateServiceOrderWithShippingType() throws Exception {
        // 准备测试数据
        Long shopId = 1L;
        Long productId = 401L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_SHIPPING);

        cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto consigneeDto = 
            new cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.post("/internal/shops/{shopId}/products/{id}/maintainers/{maintainerId}/services",
                        shopId, productId, maintainerId)
                        .header("Authorization", "Bearer " + internalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.CREATED.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.type").value(ServiceOrder.TYPE_SHIPPING.intValue()));
    }

    @Test
    public void testCreateServiceOrderWithOfflineType() throws Exception {
        // 准备测试数据
        Long shopId = 1L;
        Long productId = 402L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_OFFLINE);
        dto.setConsignee(null); // 线下服务可能不需要收货信息

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.post("/internal/shops/{shopId}/products/{id}/maintainers/{maintainerId}/services",
                        shopId, productId, maintainerId)
                        .header("Authorization", "Bearer " + internalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.CREATED.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.type").value(ServiceOrder.TYPE_OFFLINE.intValue()));
    }

    @Test
    public void testCreateServiceOrderAndVerify() throws Exception {
        // 准备测试数据
        Long shopId = 1L;
        Long productId = 403L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);

        cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto consigneeDto = 
            new cn.edu.xmu.oomall.service.controller.dto.ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        // 执行测试
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/internal/shops/{shopId}/products/{id}/maintainers/{maintainerId}/services",
                        shopId, productId, maintainerId)
                        .header("Authorization", "Bearer " + internalToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 验证创建的服务单可以通过Service查询到
        // 这里需要从响应中提取ID，但为了简化，我们直接通过Service查询
        ServiceOrder created = serviceOrderService.getServiceOrdersByShop(shopId, null, 1, 10,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build())
            .getList().stream()
            .filter(s -> s.getProductId().equals(productId) && s.getMaintainerId().equals(maintainerId))
            .findFirst()
            .orElse(null);

        assertNotNull(created);
        assertEquals(ServiceOrder.STATUS_PENDING, created.getStatus());
        assertEquals(shopId, created.getShopId());
        assertEquals(productId, created.getProductId());
        assertEquals(maintainerId, created.getMaintainerId());
    }
}

