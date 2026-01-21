//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.aop;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * @auther mingqiu
 * @date 2020/6/26 下午2:16
 *      modifiedBy Ming Qiu 2020/11/3 22:59
 *
 */
@Aspect
@Component
@Order(20)
@Slf4j
public class AuditAspect {

    /**
     * @Audit的Around Advice
     * @param joinPoint
     * @return
     * @throws Throwable
     */
    @Around("cn.edu.xmu.javaee.core.aop.CommonPointCuts.auditAnnotation()")
    public Object aroundAudit(JoinPoint joinPoint) throws  Throwable{

        MethodSignature ms = (MethodSignature) joinPoint.getSignature();
        Method method = ms.getMethod();
        // 对于 CGLIB/JDK 代理，signature 上的 method 可能拿不到参数注解；需要定位到目标类的最具体方法
        Method targetMethod = null;
        try {
            targetMethod = joinPoint.getTarget().getClass().getMethod(method.getName(), method.getParameterTypes());
        } catch (NoSuchMethodException ignored) {
            // fallback：使用签名方法
            targetMethod = method;
        }

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        Object[] args = joinPoint.getArgs();
        //解析明文的用户信息
        String authorization = request.getHeader("Authorization");
        if (Objects.nonNull(authorization)) {
            UserToken user = JacksonUtil.toObj(authorization, UserToken.class);
            if (Objects.nonNull(user)){
                UserContext.setLoginUser(user);
                checkDepartId(request, targetMethod, user);

                // 将解析出的用户信息注入到标注了 @LoginUser 的方法参数中
                Annotation[][] parameterAnnotations = targetMethod.getParameterAnnotations();
                Class<?>[] parameterTypes = targetMethod.getParameterTypes();
                for (int i = 0; i < parameterAnnotations.length; i++) {
                    if (!UserToken.class.isAssignableFrom(parameterTypes[i])) {
                        continue;
                    }
                    for (Annotation annotation : parameterAnnotations[i]) {
                        if (annotation instanceof LoginUser) {
                            args[i] = user;
                            break;
                        }
                    }
                }
            }
        }else{
            throw new BusinessException(ReturnNo.NEED_LOGIN);
        }

        Object obj = null;
        try {
            obj = ((ProceedingJoinPoint) joinPoint).proceed(args);
        } catch (Throwable e) {
            throw e;
        }
        return obj;
    }

    /**
     * 检查路径上的departId是否与token里一致
     * @param request
     * @param method
     * @param userToken
     * @throws BusinessException
     */
    private void checkDepartId(HttpServletRequest request, Method method, UserToken userToken) throws BusinessException{
        //检验/shop的api中传入token是否和departId一致
        String pathInfo = request.getRequestURI();
        log.debug("checkDepartId : the api path is {}", pathInfo);
        if(Objects.isNull(pathInfo)) {
            log.info("checkDepartId : the api path is null");
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST);
        }

        String departName=null;
        Audit auditAnnotation = method.getAnnotation(Audit.class);
        if(Objects.nonNull(auditAnnotation)){
            departName = ((Audit) auditAnnotation).departName();
        }

        boolean flag=false;
        if(!"".equals(departName)) {
            log.debug("checkDepartId: getPathInfo = {}", pathInfo);
            String paths[] = pathInfo.split("/");
            for (int i = 0; i < paths.length; i++) {
                //如果departId为0,可以操作所有的depart
                if (0 == userToken.getDepartId()) {
                    flag = true;
                    break;
                }
                if (paths[i].equals(departName)) {
                    if (i + 1 < paths.length) {
                        //找到路径上对应id 将其与string类型的departId比较
                        String pathId = paths[i + 1];
                        log.debug("checkDepartId : did = {}" , pathId);
                        if (!pathId.equals(userToken.getDepartId().toString())) {
                            log.info("checkDepartId : 不匹配departId = {}", userToken.getDepartId());
                            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE);
                        } else {
                            flag = true;
                            log.debug("checkDepartId : success match Id!");
                        }
                    }
                    else {
                        flag = true;//这是没有departId的情况
                        break;
                    }
                }
            }
            if (!flag) {
                log.info("checkDepartId : 不匹配departId = {}", userToken.getDepartId());
                throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE);
            }
        }
        else {
            userToken.setDepartId(null);
        }
    }
}
