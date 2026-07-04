package com.creator.passage.controller;

import com.creator.passage.annotation.AuthCheck;
import com.creator.passage.common.Result;
import com.creator.passage.model.dto.UserLoginRequest;
import com.creator.passage.model.dto.UserQuotaVO;
import com.creator.passage.model.dto.UserRegisterRequest;
import com.creator.passage.model.dto.UserVO;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.UserRoleEnum;
import com.creator.passage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody UserRegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody UserLoginRequest request, HttpServletRequest httpRequest) {
        return Result.success(userService.login(request, httpRequest));
    }

    @PostMapping("/logout")
    @AuthCheck
    public Result<Void> logout(HttpServletRequest request) {
        userService.logout(request);
        return Result.success();
    }

    @GetMapping("/current")
    @AuthCheck
    public Result<UserVO> getCurrentUser(HttpServletRequest request) {
        User user = userService.refreshAndGetUser(request);
        return Result.success(userService.getLoginUserVO(user));
    }

    @GetMapping("/quota")
    @AuthCheck
    public Result<UserQuotaVO> getQuota(HttpServletRequest request) {
        return Result.success(userService.getQuota(request));
    }

    /**
     * 示例：仅 VIP 可访问的接口，验证 @AuthCheck 角色控制
     */
    @GetMapping("/vip-only")
    @AuthCheck(mustRole = UserRoleEnum.VIP)
    public Result<String> vipOnly() {
        return Result.success("VIP 专属内容");
    }
}
