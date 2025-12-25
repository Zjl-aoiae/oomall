package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.service.ServiceApplication;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;

/**
 * 服务单Controller测试类
 */
@SpringBootTest(classes = ServiceApplication.class)
@AutoConfigureMockMvc
@Transactional
public class ServiceOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RedisUtil redisUtil;

    @Autowired
    private ServiceOrderDao serviceOrderDao;

    private static final String CANCEL_SERVICE_ORDER = "/internal/maintainers/{did}/service/{id}/cancel";
    private static final String CREATE_SERVICE_ORDER = "/internal/shops/{shopId}/aftersales/{id}/serviceorders";

    private Long testServiceOrderId;
    private Long testProviderId = 1L;

    @BeforeAll
    static void setUp() {
        // 初始化测试数据
    }

    @BeforeEach
    void setUpEach() {
        // Mock Redis
        Mockito.when(redisUtil.hasKey(Mockito.anyString())).thenReturn(false);

        // 创建测试用的服务单
        ServiceOrderDto dto = new ServiceOrderDto();
        ServiceOrder order = ServiceOrder.create(1L, 1L, dto);
        order.setServiceProviderId(testProviderId);
        order.setStatus(ServiceOrder.STATUS_PROVIDER_ACCEPTED);
        serviceOrderDao.save(order);
        testServiceOrderId = order.getId();
    }

    /**
     * 测试取消服务单 - 成功场景
     */
    @Test
    public void testCancelServiceOrderSuccess() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("result", "客户要求取消服务");

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, testServiceOrderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 测试取消服务单 - 服务单不存在
     */
    @Test
    public void testCancelServiceOrderNotFound() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("result", "测试不存在的服务单");

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.SERVICE_NULL_ID.getErrNo())));
    }

    /**
     * 测试取消服务单 - 服务商ID不匹配
     */
    @Test
    public void testCancelServiceOrderWrongProviderId() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("result", "测试服务商ID不匹配");

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, 999L, testServiceOrderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.SERVICE_WRONG_PROVIDERID.getErrNo())));
    }

    /**
     * 测试取消服务单 - 已完成状态不允许取消
     */
    @Test
    public void testCancelServiceOrderFinishedStatus() throws Exception {
        // 创建一个已完成的服务单
        ServiceOrderDto dto = new ServiceOrderDto();
        ServiceOrder finishedOrder = ServiceOrder.create(1L, 2L, dto);
        finishedOrder.setServiceProviderId(testProviderId);
        finishedOrder.setStatus(ServiceOrder.STATUS_FINISHED);
        serviceOrderDao.save(finishedOrder);

        Map<String, String> body = new HashMap<>();
        body.put("result", "测试已完成状态");

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, finishedOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.SERVICE_WRONG_STATUS.getErrNo())));
    }

    /**
     * 测试取消服务单 - 尚未有服务商接单状态
     */
    @Test
    public void testCancelServiceOrderNoProvider() throws Exception {
        // 创建一个尚未有服务商接单的服务单
        ServiceOrderDto dto = new ServiceOrderDto();
        ServiceOrder noProviderOrder = ServiceOrder.create(1L, 3L, dto);
        noProviderOrder.setStatus(ServiceOrder.STATUS_NO_PROVIDER);
        serviceOrderDao.save(noProviderOrder);

        Map<String, String> body = new HashMap<>();
        body.put("result", "测试尚未有服务商接单状态");

        // 注意：这个测试会失败，因为没有serviceProviderId，验证会失败
        // 如果需要测试这个场景，需要调整验证逻辑或使用null作为providerId
        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, noProviderOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.SERVICE_WRONG_PROVIDERID.getErrNo())));
    }

    /**
     * 测试取消服务单 - 不带result参数（可选）
     */
    @Test
    public void testCancelServiceOrderWithoutResult() throws Exception {
        Map<String, String> body = new HashMap<>();

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, testServiceOrderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 测试取消服务单 - 暂停状态（上门服务）
     */
    @Test
    public void testCancelServiceOrderPausedVisit() throws Exception {
        // 创建一个暂停状态的上门服务单
        ServiceOrderDto dto = new ServiceOrderDto();
        ServiceOrder pausedOrder = ServiceOrder.create(1L, 4L, dto);
        pausedOrder.setServiceProviderId(testProviderId);
        pausedOrder.setStatus(ServiceOrder.STATUS_PAUSED);
        pausedOrder.setType(ServiceOrder.TYPE_VISIT);
        serviceOrderDao.save(pausedOrder);

        Map<String, String> body = new HashMap<>();
        body.put("result", "取消暂停中的上门服务");

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, pausedOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 测试取消服务单 - 暂停状态（寄件服务）
     */
    @Test
    public void testCancelServiceOrderPausedMail() throws Exception {
        // 创建一个暂停状态的寄件服务单
        ServiceOrderDto dto = new ServiceOrderDto();
        ServiceOrder pausedMailOrder = ServiceOrder.create(1L, 5L, dto);
        pausedMailOrder.setServiceProviderId(testProviderId);
        pausedMailOrder.setStatus(ServiceOrder.STATUS_PAUSED);
        pausedMailOrder.setType(ServiceOrder.TYPE_MAIL);
        serviceOrderDao.save(pausedMailOrder);

        Map<String, String> body = new HashMap<>();
        body.put("result", "取消暂停中的寄件服务");

        this.mockMvc.perform(MockMvcRequestBuilders.put(CANCEL_SERVICE_ORDER, testProviderId, pausedMailOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }
}

