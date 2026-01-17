package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 测试配置类，提供UserContext的Filter和异常处理器
 */
@TestConfiguration
public class ShopControllerTestConfig {

    @Bean
    public OncePerRequestFilter userContextFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            jakarta.servlet.http.HttpServletResponse response,
                                            FilterChain filterChain) throws ServletException, IOException {
                String authHeader = request.getHeader("authorization");
                if (authHeader != null && !authHeader.isEmpty()) {
                    try {
                        UserToken userToken = JacksonUtil.toObj(authHeader, UserToken.class);
                        UserContext.setLoginUser(userToken);
                    } catch (Exception e) {
                        // 忽略解析错误
                    }
                }
                try {
                    filterChain.doFilter(request, response);
                } finally {
                    // 清理ThreadLocal
                    UserContext.setLoginUser(null);
                }
            }
        };
    }

    /**
     * 测试用异常处理器
     */
    @RestControllerAdvice
    public static class TestExceptionHandler {
        @ExceptionHandler(BusinessException.class)
        public ReturnObject handleBusinessException(BusinessException e) {
            return new ReturnObject(e.getErrno(), e.getMessage());
        }
    }
}
