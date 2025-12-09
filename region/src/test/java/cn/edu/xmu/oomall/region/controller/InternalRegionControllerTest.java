package cn.edu.xmu.oomall.region.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.oomall.region.RegionApplication;
import cn.edu.xmu.oomall.region.service.RegionService;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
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
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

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
public class InternalRegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionService regionService;

    // --- 环境隔离三件套 ---
    @MockitoBean private RedisUtil redisUtil;
    @MockitoBean private RocketMQTemplate rocketMQTemplate;
    @MockitoBean private DataSource dataSource;
    // -------------------

    private static final String PARENTS_URL = "/internal/regions/{id}/parents";

    @Test
    void getParentsRegions_Success() throws Exception {
        // ... (原测试代码，验证成功情况，保持不变) ...
        List<IdNameTypeVo> ancestors = new ArrayList<>();
        IdNameTypeVo vo3 = new IdNameTypeVo(); vo3.setId(3L); vo3.setName("东城区"); ancestors.add(vo3);
        IdNameTypeVo vo2 = new IdNameTypeVo(); vo2.setId(2L); vo2.setName("直辖区"); ancestors.add(vo2);
        IdNameTypeVo vo1 = new IdNameTypeVo(); vo1.setId(1L); vo1.setName("北京市"); ancestors.add(vo1);

        Mockito.when(regionService.retrieveParentsRegionsById(4L)).thenReturn(ancestors);

        this.mockMvc.perform(MockMvcRequestBuilders.get(PARENTS_URL, 4)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()", is(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].name", is("东城区")));
    }

    /**
     * 新增测试: 查询失败 - 地区ID不存在
     */
    @Test
    void getParentsRegions_Fail_IdNotExist() throws Exception {
        Long nonExistId = 9999L;
        // Mock Service 抛出异常
        Mockito.when(regionService.retrieveParentsRegionsById(eq(nonExistId)))
                .thenThrow(new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, "地区", nonExistId));

        this.mockMvc.perform(MockMvcRequestBuilders.get(PARENTS_URL, nonExistId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNotFound()) // 404
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }
}