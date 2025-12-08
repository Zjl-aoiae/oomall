package cn.edu.xmu.oomall.region.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JwtHelper;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.oomall.region.RegionApplication;
import org.junit.jupiter.api.BeforeAll;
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

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.any;
/**
 * @author 刘建超 19720232202772
 * Modified at 2025-12-08
 */
@SpringBootTest(classes = RegionApplication.class)
@AutoConfigureMockMvc
@Transactional
public class AdminRegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RedisUtil redisUtil;

    private static String adminToken;

    // URL 模板
    private final String SUB_REGIONS_URL = "/platforms/{did}/regions/{id}/subregions";
    private final String REGION_URL = "/platforms/{did}/regions/{id}";
    private final String SUSPEND_URL = "/platforms/{did}/regions/{id}/suspend";
    private final String RESUME_URL = "/platforms/{did}/regions/{id}/resume";

    @BeforeAll
    static void setUp() {
        JwtHelper jwtHelper = new JwtHelper();
        // 模拟平台管理员
        adminToken = jwtHelper.createToken(1L, "admin", 0L, 0, 3600);
    }

    // ==========================================
    // 1. getShopSubRegionsById (查询子地区)
    // ==========================================

    @Test
    public void getSubRegions_Success() throws Exception {
        // 覆盖：if (!PLATFORM.equals(did)) 为 false 的分支
        // 覆盖：regionService.retrieveSubRegionsById
        Mockito.when(redisUtil.get(any())).thenReturn(null);

        this.mockMvc.perform(MockMvcRequestBuilders.get(SUB_REGIONS_URL, 0, 4) // did=0
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    @Test
    public void getSubRegions_Fail_NoPermission() throws Exception {
        // 覆盖：if (!PLATFORM.equals(did)) 为 true 的分支 (抛异常)
        this.mockMvc.perform(MockMvcRequestBuilders.get(SUB_REGIONS_URL, 1, 4) // did=1 (非平台)
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }

    // ==========================================
    // 2. createSubRegions (创建子地区)
    // ==========================================

    @Test
    void createSubRegion_Success() throws Exception {
        Mockito.when(redisUtil.get(any())).thenReturn(null);
        String body = "{\"name\":\"新街\", \"shortName\":\"新\", \"mergerName\":\"全称\",\"pinyin\":\"xin\",\"lng\":116.1,\"lat\":39.1,\"areaCode\":\"999\",\"zipCode\":\"100\",\"cityCode\":\"010\"}";

        this.mockMvc.perform(MockMvcRequestBuilders.post(SUB_REGIONS_URL, 0, 3) // did=0
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.CREATED.getErrNo())));
    }

    @Test
    void createSubRegion_Fail_NoPermission() throws Exception {
        String body = "{\"name\":\"新街\", \"shortName\":\"新\", \"lng\":1.0,\"lat\":1.0,\"areaCode\":\"1\",\"zipCode\":\"1\",\"cityCode\":\"1\"}";

        this.mockMvc.perform(MockMvcRequestBuilders.post(SUB_REGIONS_URL, 1, 3) // did=1
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    // ==========================================
    // 3. updateRegionById (修改地区)
    // ==========================================

    @Test
    void updateRegion_Success() throws Exception {
        Mockito.when(redisUtil.hasKey(any())).thenReturn(false);
        String body = "{\"name\":\"改名\", \"shortName\":\"改\", \"mergerName\":\"全\",\"pinyin\":\"g\",\"lng\":1.0,\"lat\":1.0,\"areaCode\":\"1\",\"zipCode\":\"1\",\"cityCode\":\"1\"}";

        this.mockMvc.perform(MockMvcRequestBuilders.put(REGION_URL, 0, 5) // did=0
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    @Test
    void updateRegion_Fail_NoPermission() throws Exception {
        String body = "{\"name\":\"改名\"}";
        this.mockMvc.perform(MockMvcRequestBuilders.put(REGION_URL, 1, 5) // did=1
                        .header("authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    // ==========================================
    // 4. deleteRegionById (废弃地区)
    // ==========================================

    @Test
    void deleteRegion_Success() throws Exception {
        Mockito.when(redisUtil.get(any())).thenReturn(null);
        // ID 7 初始是有效，可以废弃
        this.mockMvc.perform(MockMvcRequestBuilders.delete(REGION_URL, 0, 7) // did=0
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    void deleteRegion_Fail_NoPermission() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.delete(REGION_URL, 1, 7) // did=1
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    // ==========================================
    // 5. suspendRegionById (停用地区)
    // ==========================================

    @Test
    void suspendRegion_Success() throws Exception {
        Mockito.when(redisUtil.get(any())).thenReturn(null);
        // ID 6 初始是有效，可以停用
        this.mockMvc.perform(MockMvcRequestBuilders.put(SUSPEND_URL, 0, 6) // did=0
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
        Mockito.verify(redisUtil, Mockito.atLeastOnce()).del(any(String[].class));
    }

    @Test
    void suspendRegion_Fail_NoPermission() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put(SUSPEND_URL, 1, 6) // did=1
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    // ==========================================
    // 6. resumeRegionById (恢复地区)
    // ==========================================

    @Test
    void resumeRegion_Success() throws Exception {
        Mockito.when(redisUtil.get(any())).thenReturn(null);
        // ID 16 初始是停用，可以恢复
        this.mockMvc.perform(MockMvcRequestBuilders.put(RESUME_URL, 0, 16) // did=0
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    void resumeRegion_Fail_NoPermission() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.put(RESUME_URL, 1, 16) // did=1
                        .header("authorization", adminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }
}