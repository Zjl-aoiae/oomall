package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.aftersale.controller.vo.SimpleAftersaleVo;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CustomerControllerUnitTest {

    private AftersaleService service;
    private CustomerController controller;

    @BeforeEach
    public void setup() {
        service = mock(AftersaleService.class);
        controller = new CustomerController(service);
    }

    @Test
    public void testGetStates() {
        when(service.getStates()).thenReturn(List.of());
        ReturnObject ret = controller.getStates();
        assertEquals(ReturnNo.OK.getErrNo(), ret.getErrno());
    }

    @Test
    public void testGetAftersales() {
        when(service.getAftersales(anyInt(), anyInt(), any(), any(), nullable(UserToken.class)))
                .thenReturn(new PageDto<>(List.of(new Aftersale()), 1, 10));
        ReturnObject ret = controller.getAftersales(1, 10, null, null, null);
        assertEquals(ReturnNo.OK.getErrNo(), ret.getErrno());
    }

    @Test
    public void testGetAftersaleById_handlesServiceException() {
        when(service.getAftersaleById(eq(1L), any(UserToken.class))).thenThrow(new RuntimeException("boom"));
        assertThrows(RuntimeException.class, () -> controller.getAftersaleById(1L, null));
    }
}
