//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JwtHelper;
import cn.edu.xmu.oomall.aftersale.AftersaleTestApplication;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConsigneeDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.CreateAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ModifyAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.vo.StateVo;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.dao.bo.History;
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
import com.jayway.jsonpath.JsonPath;

import java.util.ArrayList;
import java.util.List;


/**
 * 顾客控制器测试类
 */
@SpringBootTest(classes = AftersaleTestApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AftersaleService aftersaleService;

    private static String customerToken;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    public static void setup() {
        JwtHelper jwtHelper = new JwtHelper();
        customerToken = jwtHelper.createToken(1L, "testCustomer", 0L, 1, 3600);
    }

    @Test
    public void testGetStates() throws Exception {
        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/aftersales/states")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(8));
    }

    @Test
    public void testCreateAftersale() throws Exception {
        // 准备测试数据
        Long orderItemId = 300L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(2L);
        dto.setReason("商品质量问题");

        ConsigneeDto consigneeDto = new ConsigneeDto();
        consigneeDto.setRegionId(1001L);
        consigneeDto.setAddress("测试地址");
        consigneeDto.setName("张三");
        consigneeDto.setMobile("13800138000");
        dto.setConsignee(consigneeDto);

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.post("/orderitems/{id}/aftersales", orderItemId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.CREATED.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.aftersaleSn").exists());
    }

    @Test
    public void testQueryAllReturnOrder() throws Exception {
        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/aftersales-orderitems")
                        .header("Authorization", "Bearer " + customerToken)
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.page").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.pageSize").value(10));
    }

    @Test
    public void testGetAftersales() throws Exception {
        // 先通过MockMvc创建一个售后单，确保在同一个事务中
        Long orderItemId = 301L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试查询列表");
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/orderitems/{id}/aftersales", orderItemId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andReturn().getResponse().getContentAsString();
        
        // 从响应中提取ID
        Long aftersaleId = JsonPath.parse(response).read("$.data.id", Long.class);

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/aftersales")
                        .header("Authorization", "Bearer " + customerToken)
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.page").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.pageSize").value(10));
    }

    @Test
    public void testGetAftersaleById() throws Exception {
        // 先通过MockMvc创建一个售后单，确保在同一个事务中
        Long orderItemId = 302L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试查询详情");
        
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/orderitems/{id}/aftersales", orderItemId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andReturn().getResponse().getContentAsString();
        
        // 从响应中提取ID
        Long aftersaleId = JsonPath.parse(response).read("$.data.id", Long.class);

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/aftersales/{id}", aftersaleId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").value(aftersaleId));
    }

    @Test
    public void testModifyAftersale() throws Exception {
        // 先通过MockMvc创建一个售后单，确保在同一个事务中
        Long orderItemId = 303L;
        CreateAftersaleDto createDto = new CreateAftersaleDto();
        createDto.setType(Aftersale.TYPE_RETURN);
        createDto.setQuantity(1L);
        createDto.setReason("原原因");
        
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/orderitems/{id}/aftersales", orderItemId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andReturn().getResponse().getContentAsString();
        
        // 从响应中提取ID
        Long aftersaleId = JsonPath.parse(response).read("$.data.id", Long.class);

        ModifyAftersaleDto dto = new ModifyAftersaleDto();
        dto.setReason("新原因");

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.put("/aftersales/{id}", aftersaleId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testCancelAftersale() throws Exception {
        // 先通过MockMvc创建一个售后单，确保在同一个事务中
        Long orderItemId = 304L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试取消");
        
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/orderitems/{id}/aftersales", orderItemId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andReturn().getResponse().getContentAsString();
        
        // 从响应中提取ID
        Long aftersaleId = JsonPath.parse(response).read("$.data.id", Long.class);

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.delete("/aftersales/{id}", aftersaleId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()));
    }

    @Test
    public void testGetAllHistory() throws Exception {
        // 先通过MockMvc创建一个售后单，确保在同一个事务中
        Long orderItemId = 305L;
        CreateAftersaleDto dto = new CreateAftersaleDto();
        dto.setType(Aftersale.TYPE_RETURN);
        dto.setQuantity(1L);
        dto.setReason("测试历史记录");
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/orderitems/{id}/aftersales", orderItemId)
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id").exists())
                .andReturn().getResponse().getContentAsString();
        Long aftersaleId = JsonPath.parse(response).read("$.data.id", Long.class);

        // 执行测试（使用真实的 Service）
        mockMvc.perform(MockMvcRequestBuilders.get("/aftersales/{id}/history", aftersaleId)
                        .header("Authorization", "Bearer " + customerToken)
                        .param("page", "1")
                        .param("pageSize", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno").value(ReturnNo.OK.getErrNo()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.page").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.pageSize").value(10));
    }
}


