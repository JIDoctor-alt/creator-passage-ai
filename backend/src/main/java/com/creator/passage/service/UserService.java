package com.creator.passage.service;

import com.creator.passage.model.dto.UserLoginRequest;
import com.creator.passage.model.dto.UserQuotaVO;
import com.creator.passage.model.dto.UserRegisterRequest;
import com.creator.passage.model.dto.UserVO;
import com.creator.passage.model.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface UserService {

    Long register(UserRegisterRequest request);

    UserVO login(UserLoginRequest request, HttpServletRequest httpRequest);

    User getLoginUser(HttpServletRequest request);

    User refreshAndGetUser(HttpServletRequest request);

    UserVO getLoginUserVO(User user);

    void logout(HttpServletRequest request);

    UserQuotaVO getQuota(HttpServletRequest request);

    void deductQuota(User user);

    void refreshVipStatus(User user);

    void upgradeToVip(Long userId, int durationDays);
}
