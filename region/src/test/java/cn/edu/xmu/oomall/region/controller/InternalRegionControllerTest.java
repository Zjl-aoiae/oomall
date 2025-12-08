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
class InternalRegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RedisUtil redisUtil;

    // 确保这个 URL 和 Controller 里的一模一样
    private static final String PARENTS_URL = "/internal/regions/{id}/parents";

    @Test
    void getParentsRegions_Success() throws Exception {
        // 模拟 Redis 未命中，走数据库
        Mockito.when(redisUtil.get(any())).thenReturn(null);

        // ID 4 (东华门) -> 期望找到父级
        this.mockMvc.perform(MockMvcRequestBuilders.get(PARENTS_URL, 4)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                // 验证数据不为空，证明 Service 层代码被执行了
                .andExpect(MockMvcResultMatchers.jsonPath("$.data").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").isNotEmpty());
    }
}