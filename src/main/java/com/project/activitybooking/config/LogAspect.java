package com.project.activitybooking.config;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    // 拦截所有 Controller 方法
    @Around("execution(* com.project.activitybooking.controller.ActivityBookingController.*(..)) || " +
            "execution(* com.project.activitybooking.controller.ActivityController.*(..)) || " +
            "execution(* com.project.activitybooking.controller.UserController.*(..)) || " +
            "execution(* com.project.activitybooking.controller.RedisController.*(..))")

    public Object logRequest(ProceedingJoinPoint joinPoint) throws Throwable {

        // 获取请求信息
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        String method = "UNKNOWN";
        String uri = "UNKNOWN";
        String username = "anonymous";

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            method = request.getMethod();
            uri = request.getRequestURI();

            // 从 SecurityContext 获取当前用户
            var auth = org.springframework.security.core.context
                    .SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                username = auth.getName();
            }
        }

        // 获取参数
        String params = Arrays.toString(joinPoint.getArgs());

        long start = System.currentTimeMillis();
        Object result = null;
        String status = "SUCCESS";

        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            status = "ERROR: " + e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - start;
            log.info("[{}] {} | user={} | params={} | 耗时={}ms | 状态={}",
                    method, uri, username, params, duration, status);
        }

        return result;
    }
}