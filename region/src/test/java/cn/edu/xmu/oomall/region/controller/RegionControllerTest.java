package cn.edu.xmu.oomall.region.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.oomall.region.RegionApplication;
import cn.edu.xmu.oomall.region.service.RegionService;
import cn.edu.xmu.oomall.region.service.vo.RegionVo;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest(classes = RegionApplication.class,
        properties = {
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.flyway.enabled=false",
                "spring.main.allow-bean-definition-overriding=true",
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration"
        })
@AutoConfigureMockMvc
@Transactional
public class RegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionService regionService;

    // --- 环境隔离三件套 ---
    @MockitoBean private RedisUtil redisUtil;
    @MockitoBean private RocketMQTemplate rocketMQTemplate;
    @MockitoBean private DataSource dataSource;
    // -------------------

    @Test
    public void testFindRegionById_Success() throws Exception {
        // ... (原测试代码，验证成功情况，保持不变) ...
        Long regionId = 1L;
        RegionVo mockVo = new RegionVo();
        mockVo.setId(regionId);
        mockVo.setName("北京市");

        Mockito.when(regionService.findById(regionId)).thenReturn(mockVo);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/{id}", regionId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("北京市")));
    }

    /**
     * 新增测试: 查找失败 - 地区ID不存在
     */
    @Test
    void testFindRegionById_Fail_IdNotExist() throws Exception {
        Long nonExistId = 9999L;
        // Mock Service 抛出异常
        Mockito.when(regionService.findById(eq(nonExistId)))
                .thenThrow(new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, "地区", nonExistId));

        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/{id}", nonExistId))
                .andExpect(MockMvcResultMatchers.status().isNotFound()) // 404
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }
}