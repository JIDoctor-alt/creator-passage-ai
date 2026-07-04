package com.creator.passage.annotation;

import com.creator.passage.model.enums.UserRoleEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthCheck {

    /**
     * 必须具有的角色，默认仅校验登录
     */
    UserRoleEnum mustRole() default UserRoleEnum.USER;
}
