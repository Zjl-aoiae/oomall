package cn.edu.xmu.oomall.freight.adapter.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.freight.adapter.controller.dto.PieceTemplateDto;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ControllerExceptionHandler 单元测试，覆盖 methodArgumentNotValid
 */
class ControllerExceptionHandlerTest {

    @Test
    void methodArgumentNotValid() throws Exception {
        ControllerExceptionHandler handler = new ControllerExceptionHandler();
        HttpServletResponse response = mock(HttpServletResponse.class);

        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new PieceTemplateDto(), "dto");
        bindingResult.addError(new FieldError("dto", "unit", "计量单位至少为1"));
        bindingResult.addError(new FieldError("dto", "upperLimit", "数量上限至少为1"));

        Method method = ShopTemplateController.class.getMethod("createPieceTemplate",
                Long.class, Long.class, PieceTemplateDto.class,
                cn.edu.xmu.javaee.core.model.UserToken.class);
        MethodParameter parameter = new MethodParameter(method, 2);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        Object result = handler.methodArgumentNotValid(ex, response);

        assertInstanceOf(ResponseEntity.class, result);
        @SuppressWarnings("unchecked")
        ResponseEntity<cn.edu.xmu.javaee.core.model.ReturnObject> entity =
                (ResponseEntity<cn.edu.xmu.javaee.core.model.ReturnObject>) result;
        assertEquals(HttpStatus.BAD_REQUEST, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertEquals(ReturnNo.FIELD_NOTVALID.getErrNo(), entity.getBody().getErrno());
        assertNotNull(entity.getBody().getErrMsg());
        assertTrue(entity.getBody().getErrMsg().contains("计量单位至少为1"));
        assertTrue(entity.getBody().getErrMsg().contains("数量上限至少为1"));
        verify(response).setContentType("application/json;charset=UTF-8");
    }
}
