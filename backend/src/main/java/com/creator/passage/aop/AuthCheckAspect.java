package com.creator.passage.aop;

import com.creator.passage.annotation.AuthCheck;
import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.UserRoleEnum;
import com.creator.passage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
public class AuthCheckAspect {

    private final UserService userService;

    @Around("@annotation(authCheck)")
    public Object doAuthCheck(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes servletRequestAttributes)) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        HttpServletRequest request = servletRequestAttributes.getRequest();
        User loginUser = userService.getLoginUser(request);

        UserRoleEnum requiredRole = authCheck.mustRole();
        if (requiredRole == UserRoleEnum.USER) {
            return joinPoint.proceed();
        }

        UserRoleEnum userRole = UserRoleEnum.fromValue(loginUser.getRole());
        if (!hasRole(userRole, requiredRole)) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
        return joinPoint.proceed();
    }

    private boolean hasRole(UserRoleEnum userRole, UserRoleEnum requiredRole) {
        if (userRole == UserRoleEnum.ADMIN) {
            return true;
        }
        if (requiredRole == UserRoleEnum.VIP) {
            return userRole == UserRoleEnum.VIP;
        }
        return true;
    }
}
