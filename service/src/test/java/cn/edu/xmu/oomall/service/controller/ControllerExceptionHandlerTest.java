package cn.edu.xmu.oomall.service.controller;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class ControllerExceptionHandlerTest {

    public static class Dummy {
        public void method(String s) {}
    }

    @Test
    public void testMethodArgumentNotValid() throws NoSuchMethodException {
        ControllerExceptionHandler handler = new ControllerExceptionHandler();

        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new FieldError("obj", "field", "必须填写"));

        org.springframework.core.MethodParameter mp = new org.springframework.core.MethodParameter(
                Dummy.class.getMethod("method", String.class), 0);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(mp, bindingResult);

        HttpServletResponse resp = mock(HttpServletResponse.class);
        Object ret = handler.methodArgumentNotValid(ex, resp);
        assertNotNull(ret);
        // 返回的是 ResponseEntity
        assertTrue(ret instanceof org.springframework.http.ResponseEntity);
    }
}
