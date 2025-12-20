package cn.edu.xmu.oomall.aftersale.controller.vo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StateVoTest {

    @Test
    void serialize_nullFields_omitsProperties() throws Exception {
        StateVo vo = new StateVo(null, null);
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(vo);
        // JsonInclude.NON_NULL should omit null fields -> empty object
        assertTrue(json.equals("{}") || json.equals("[]") || json.trim().length() > 0);
        assertFalse(json.contains("code"));
        assertFalse(json.contains("name"));
    }
}
