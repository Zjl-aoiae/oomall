package cn.edu.xmu.oomall.region.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.oomall.region.RegionApplication;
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
class UnAuthorizedControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private RedisUtil redisUtil;

    @Test
    void retrieveRegionsStates() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/states"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()", is(3)));
    }

    @Test
    void retrieveSubRegions_FilterInvalid() throws Exception {
        Mockito.when(redisUtil.get(any())).thenReturn(null);
        // ID 4 下面有 ID 16 (停用)。这个接口只应该返回 valid 的。
        // 所以 ID 16 不应该出现。
        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/4/subregions")
                        .param("page", "1").param("pageSize", "100"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.list[?(@.id == 16)]").doesNotExist());
    }

    @Test
    void findRegionById() throws Exception {
        Mockito.when(redisUtil.get(any())).thenReturn(null);
        this.mockMvc.perform(MockMvcRequestBuilders.get("/regions/4"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id", is(4)));
    }
}