package cn.edu.xmu.oomall.region.controller;

import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.Constants;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JwtHelper;
import cn.edu.xmu.oomall.region.RegionApplication;
import cn.edu.xmu.oomall.region.service.RegionService;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.BeforeEach;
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

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

// 【终极修改】增加了 allow-bean-definition-overriding 和 排除 OAuth2 自动配置
@SpringBootTest(classes = RegionApplication.class,
        properties = {
                // 1. 禁用 Nacos
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false",
                // 2. 禁用 Flyway (防止数据库版本检查)
                "spring.flyway.enabled=false",
                // 3. 【核心】允许 Bean 覆盖 (解决 MockitoBean 报错的关键)
                "spring.main.allow-bean-definition-overriding=true",
                // 4. 【核心】排除 OAuth2 资源服务器配置 (防止因找不到 issuer-uri 报错)
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration"
        })
@AutoConfigureMockMvc
@Transactional
public class AdminRegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionService regionService;

    // --- 环境隔离三件套 (必须保留) ---
    @MockitoBean
    private RedisUtil redisUtil;

    @MockitoBean
    private RocketMQTemplate rocketMQTemplate;

    @MockitoBean
    private DataSource dataSource;
    // -----------------------------

    @Autowired
    private JwtHelper jwtHelper;

    private String adminToken;

    private final String SUB_REGIONS_URL = "/platforms/{did}/regions/{id}/subregions";
    private final String REGION_URL = "/platforms/{did}/regions/{id}";
    private final String SUSPEND_URL = "/platforms/{did}/regions/{id}/suspend";
    private final String RESUME_URL = "/platforms/{did}/regions/{id}/resume";

    @BeforeEach
    void setUp() {
        adminToken = jwtHelper.createToken(1L, "admin", Constants.PLATFORM, 0, 3600);
    }

    @Test
    void createSubRegion_Success() throws Exception {
        IdNameTypeVo retVo = new IdNameTypeVo();
        retVo.setId(100L);
        retVo.setName("新街");

        Mockito.when(regionService.createSubRegions(eq(3L), any(), any())).thenReturn(retVo);

        String body = "{\"name\":\"新街\", \"shortName\":\"新\", \"mergerName\":\"全称\",\"pinyin\":\"xin\",\"lng\":116.1,\"lat\":39.1,\"areaCode\":\"999\",\"zipCode\":\"100\",\"cityCode\":\"010\"}";

        this.mockMvc.perform(MockMvcRequestBuilders.post(SUB_REGIONS_URL, Constants.PLATFORM, 3)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.CREATED.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("新街")));
    }

    @Test
    void updateRegion_Success() throws Exception {
        String body = "{\"name\":\"改名\", \"shortName\":\"改\", \"mergerName\":\"全\",\"pinyin\":\"g\",\"lng\":1.0,\"lat\":1.0,\"areaCode\":\"1\",\"zipCode\":\"1\",\"cityCode\":\"1\"}";

        this.mockMvc.perform(MockMvcRequestBuilders.put(REGION_URL, Constants.PLATFORM, 5)
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        Mockito.verify(regionService).updateById(any(), any());
    }

    @Test
    void deleteRegion_Success() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete(REGION_URL, Constants.PLATFORM, 7)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        Mockito.verify(regionService).abandonRegion(eq(7L), any());
    }

    @Test
    void suspendRegion_Success() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SUSPEND_URL, Constants.PLATFORM, 6)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        Mockito.verify(regionService).suspendRegion(eq(6L), any());
    }

    @Test
    void resumeRegion_Success() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put(RESUME_URL, Constants.PLATFORM, 16)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        Mockito.verify(regionService).resumeRegion(eq(16L), any());
    }

    @Test
    void suspendRegion_Fail_NoPermission() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SUSPEND_URL, 100L, 6)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }
}