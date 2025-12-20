//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JwtHelper;
import cn.edu.xmu.oomall.service.ServiceTestApplication;
import cn.edu.xmu.oomall.service.controller.dto.AcceptServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.CreateServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.FinishServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.ReceiveServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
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
 * 服务商控制器测试类
 */
@SpringBootTest(classes = ServiceTestApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
@Rollback
public class MaintainerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceOrderService serviceOrderService;

    @Autowired
    private ServiceOrderDao serviceOrderDao;

    private static String maintainerToken;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    public static void setup() {
        JwtHelper jwtHelper = new JwtHelper();
        maintainerToken = jwtHelper.createToken(10L, "testMaintainer", 0L, 1, 3600);
    }

    @Test
    public void testGetServiceOrders() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 300L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/maintainers/{did}/services", maintainerId)
                        .header("Authorization", "Bearer " + maintainerToken)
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
    public void testGetServiceOrderById() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 301L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/maintainers/{did}/services/{id}", maintainerId, created.getId())
                        .header("Authorization", "Bearer " + maintainerToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(created.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.maintainerId").value(maintainerId));
    }

    @Test
    public void testAcceptServiceOrder() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 302L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        AcceptServiceOrderDto dto = new AcceptServiceOrderDto();
        dto.setConfirm(true);
        dto.setMaintainerName("服务商A");
        dto.setMaintainerMobile("13900139000");

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.put("/maintainers/{did}/services/{id}/accept", maintainerId, created.getId())
                        .header("Authorization", "Bearer " + maintainerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));

        // 验证服务单已被接受
        ServiceOrder accepted = serviceOrderService.getServiceOrderByIdForMaintainer(maintainerId, created.getId(),
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        assertEquals(ServiceOrder.STATUS_ACCEPTED, accepted.getStatus());
    }

    @Test
    public void testRefuseServiceOrder() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 303L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.put("/maintainers/{did}/services/{id}/refuse", maintainerId, created.getId())
                        .header("Authorization", "Bearer " + maintainerToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));

        // 验证服务单已被拒绝
        ServiceOrder refused = serviceOrderService.getServiceOrderByIdForMaintainer(maintainerId, created.getId(),
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        assertEquals(ServiceOrder.STATUS_REFUSED, refused.getStatus());
    }

    @Test
    public void testReceiveServiceOrder() throws Exception {
        // 先创建一个寄件类型的服务单并设置为已接受状态
        Long shopId = 1L;
        Long productId = 304L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_SHIPPING);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        created.setStatus(ServiceOrder.STATUS_ACCEPTED);
        serviceOrderDao.save(created,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        ReceiveServiceOrderDto dto = new ReceiveServiceOrderDto();
        dto.setAccepted(true);
        dto.setResult("商品已收到");

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.put("/maintainers/{did}/services/{id}/receive", maintainerId, created.getId())
                        .header("Authorization", "Bearer " + maintainerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));

        // 验证服务单状态已更新
        ServiceOrder received = serviceOrderService.getServiceOrderByIdForMaintainer(maintainerId, created.getId(),
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        assertEquals(ServiceOrder.STATUS_PROCESSING, received.getStatus());
    }

    @Test
    public void testFinishServiceOrder() throws Exception {
        // 先创建一个服务单并设置为处理中状态
        Long shopId = 1L;
        Long productId = 305L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        created.setStatus(ServiceOrder.STATUS_PROCESSING);
        serviceOrderDao.save(created,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        FinishServiceOrderDto dto = new FinishServiceOrderDto();
        dto.setResult("服务已完成");

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.put("/maintainers/{did}/services/{id}/finish", maintainerId, created.getId())
                        .header("Authorization", "Bearer " + maintainerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));

        // 验证服务单已完成
        ServiceOrder finished = serviceOrderService.getServiceOrderByIdForMaintainer(maintainerId, created.getId(),
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        assertEquals(ServiceOrder.STATUS_FINISHED, finished.getStatus());
    }

    @Test
    public void testCancelServiceOrder() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 306L;
        Long maintainerId = 10L;
        CreateServiceOrderDto createDto = new CreateServiceOrderDto();
        createDto.setType(ServiceOrder.TYPE_ON_SITE);
        ServiceOrder created = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, createDto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.delete("/maintainers/{did}/services/{id}", maintainerId, created.getId())
                        .header("Authorization", "Bearer " + maintainerToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));

        // 验证服务单已被取消
        ServiceOrder cancelled = serviceOrderService.getServiceOrderByIdForMaintainer(maintainerId, created.getId(),
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());
        assertEquals(ServiceOrder.STATUS_CANCELLED, cancelled.getStatus());
    }

    @Test
    public void testGetServiceOrdersWithStatus() throws Exception {
        // 先创建一个服务单
        Long shopId = 1L;
        Long productId = 307L;
        Long maintainerId = 10L;
        CreateServiceOrderDto dto = new CreateServiceOrderDto();
        dto.setType(ServiceOrder.TYPE_ON_SITE);
        serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto,
            cn.edu.xmu.javaee.core.model.UserToken.builder().id(1L).name("test").departId(0L).userLevel(1).build());

        // 执行测试
        mockMvc.perform(MockMvcRequestBuilders.get("/maintainers/{did}/services", maintainerId)
                        .header("Authorization", "Bearer " + maintainerToken)
                        .param("status", String.valueOf(ServiceOrder.STATUS_PENDING))
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list").isArray());
    }
}

