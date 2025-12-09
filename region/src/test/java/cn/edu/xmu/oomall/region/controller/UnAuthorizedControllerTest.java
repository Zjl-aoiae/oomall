package cn.edu.xmu.oomall.region.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.StatusDto;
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
public class UnAuthorizedControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionService regionService;

    // --- 环境隔离三件套 ---
    @MockitoBean private RedisUtil redisUtil;
    @MockitoBean private RocketMQTemplate rocketMQTemplate;
    @MockitoBean private DataSource dataSource;
    // -------------------

    private static final String SUBREGIONS_URL = "/regions/{id}/subregions";

    @Test
    void retrieveRegionsStates() throws Exception {
        // ... (原测试代码，验证状态列表，保持不变) ...
        List<StatusDto> states = new ArrayList<>();
        states.add(new StatusDto((byte) 0, "有效"));
        states.add(new StatusDto((byte) 1, "停用"));
        states.add(new StatusDto((byte) 2, "废弃"));

        Mockito.when(regionService.retrieveRegionsStates()).thenReturn(states);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/states"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()", is(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].code", is(0)));
    }

    @Test
    void retrieveSubRegions_Success() throws Exception {
        // ... (原测试代码，验证成功查询，保持不变) ...
        List<IdNameTypeVo> subRegions = new ArrayList<>();
        IdNameTypeVo vo1 = new IdNameTypeVo(); vo1.setId(5L); vo1.setName("多福巷社区居委会"); subRegions.add(vo1);
        IdNameTypeVo vo2 = new IdNameTypeVo(); vo2.setId(6L); vo2.setName("银闸社区居委会"); subRegions.add(vo2);
        IdNameTypeVo vo3 = new IdNameTypeVo(); vo3.setId(16L); vo3.setName("王府井社区居委会"); subRegions.add(vo3);

        Mockito.when(regionService.retrieveValidSubRegionsById(eq(4L), eq(1), eq(10)))
                .thenReturn(subRegions);

        this.mockMvc.perform(MockMvcRequestBuilders.get(SUBREGIONS_URL, 4)
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list.length()", is(3)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[0].name", is("多福巷社区居委会")));
    }

    /**
     * 新增测试: 查询失败 - 父地区ID不存在
     */
    @Test
    void retrieveSubRegions_Fail_ParentIdNotExist() throws Exception {
        Long nonExistId = 9999L;
        // Mock Service 抛出异常
        Mockito.when(regionService.retrieveValidSubRegionsById(eq(nonExistId), eq(1), eq(10)))
                .thenThrow(new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, "地区", nonExistId));

        this.mockMvc.perform(MockMvcRequestBuilders.get(SUBREGIONS_URL, nonExistId)
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isNotFound()) // 404
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    @Test
    void findRegionById_Success() throws Exception {
        // ... (原测试代码，验证成功查询，保持不变) ...
        RegionVo vo = new RegionVo();
        vo.setId(4L);
        vo.setName("东华门街道办事处");

        Mockito.when(regionService.findById(4L)).thenReturn(vo);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/4"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id", is(4)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("东华门街道办事处")));
    }
}