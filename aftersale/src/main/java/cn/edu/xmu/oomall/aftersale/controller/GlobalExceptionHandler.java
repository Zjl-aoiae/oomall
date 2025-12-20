package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice(basePackages = "cn.edu.xmu.oomall.aftersale")
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ReturnObject> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.error("Business error on {} {} : {}", request.getMethod(), request.getRequestURI(), e.toString());
        return ResponseEntity.status(e.getErrno().getHttpStatus())
                .body(new ReturnObject(e.getErrno(), e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReturnObject> handleException(Exception e, HttpServletRequest request) {
        log.error("Unhandled error on {} {} : {}", request.getMethod(), request.getRequestURI(), e.toString(), e);
        ReturnObject body = new ReturnObject(cn.edu.xmu.javaee.core.model.ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        return ResponseEntity.status(body.getCode().getHttpStatus()).body(body);
    }
}
