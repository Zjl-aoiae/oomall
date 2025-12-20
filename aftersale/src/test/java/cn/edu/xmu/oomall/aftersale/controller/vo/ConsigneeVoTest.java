package cn.edu.xmu.oomall.aftersale.controller.vo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsigneeVoTest {

    @Test
    void json_omitNulls() throws Exception {
        ConsigneeVo v = new ConsigneeVo(null, null, null, null);
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(v);
        // empty object when all null
        assertTrue(json.equals("{}") || json.contains("{}"));
    }

    @Test
    void getters_setters_work() {
        ConsigneeVo v = new ConsigneeVo(1L, "addr", "n", "m");
        assertEquals(1L, v.getRegionId());
        assertEquals("addr", v.getAddress());
        assertEquals("n", v.getName());
        assertEquals("m", v.getMobile());
    }
}
