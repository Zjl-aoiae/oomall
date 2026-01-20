package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.shop.service.ShopService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.is;

/**
 * @author WuTong
 * @Task 2023-dgn1-007
 */
@WebMvcTest(controllers = ShopController.class, excludeAutoConfiguration = {})
public class UnAuthorizedShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShopService shopService;

    private static final String STATES = "/shops/states";

    @Test
    void testRetrieveShopStates() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(STATES)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Accept-Language", "zh-CN"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errNo", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()", is(4)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[?(@.code == '0')].name", hasItem("Shop.status.NEW")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[?(@.code == '1')].name", hasItem("Shop.status.OFFLINE")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[?(@.code == '2')].name", hasItem("Shop.status.ONLINE")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[?(@.code == '3')].name", hasItem("Shop.status.ABANDON")));
    }
}
