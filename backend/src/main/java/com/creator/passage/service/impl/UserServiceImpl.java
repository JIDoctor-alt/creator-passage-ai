package com.creator.passage.service.impl;

import com.creator.passage.common.BusinessException;
import com.creator.passage.common.ErrorCode;
import com.creator.passage.constant.SessionConstants;
import com.creator.passage.mapper.UserMapper;
import com.creator.passage.model.dto.UserLoginRequest;
import com.creator.passage.model.dto.UserQuotaVO;
import com.creator.passage.model.dto.UserRegisterRequest;
import com.creator.passage.model.dto.UserVO;
import com.creator.passage.model.entity.User;
import com.creator.passage.model.enums.UserRoleEnum;
import com.creator.passage.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${user.quota.daily-limit:3}")
    private int dailyLimit;

    @Value("${user.quota.vip-daily-limit:100}")
    private int vipDailyLimit;

    @Override
    public Long register(UserRegisterRequest request) {
        if (!request.getPassword().equals(request.getCheckPassword())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次密码不一致");
        }

        long count = userMapper.selectCountByQuery(
                QueryWrapper.create().where("username = ?", request.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户名已存在");
        }

        if (StringUtils.hasText(request.getEmail())) {
            long emailCount = userMapper.selectCountByQuery(
                    QueryWrapper.create().where("email = ?", request.getEmail())
            );
            if (emailCount > 0) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "邮箱已被注册");
            }
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(UserRoleEnum.USER.getValue())
                .build();

        userMapper.insert(user);
        return user.getId();
    }

    @Override
    public UserVO login(UserLoginRequest request, HttpServletRequest httpRequest) {
        User user = userMapper.selectOneByQuery(
                QueryWrapper.create().where("username = ?", request.getUsername())
        );
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户名或密码错误");
        }

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SessionConstants.USER_LOGIN_STATE, user);
        return getLoginUserVO(user);
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Object userObj = session.getAttribute(SessionConstants.USER_LOGIN_STATE);
        if (userObj == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return (User) userObj;
    }

    @Override
    public User refreshAndGetUser(HttpServletRequest request) {
        User sessionUser = getLoginUser(request);
        User dbUser = userMapper.selectOneById(sessionUser.getId());
        if (dbUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        refreshVipStatus(dbUser);
        request.getSession().setAttribute(SessionConstants.USER_LOGIN_STATE, dbUser);
        return dbUser;
    }

    @Override
    public UserVO getLoginUserVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .vipExpireTime(user.getVipExpireTime())
                .avatar(user.getAvatar())
                .createTime(user.getCreateTime())
                .build();
    }

    @Override
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @Override
    public UserQuotaVO getQuota(HttpServletRequest request) {
        User user = refreshAndGetUser(request);
        int limit = UserRoleEnum.VIP.getValue().equals(user.getRole()) ? vipDailyLimit : dailyLimit;
        String key = quotaKey(user.getId());
        String usedStr = stringRedisTemplate.opsForValue().get(key);
        int used = usedStr == null ? 0 : Integer.parseInt(usedStr);
        int remaining = Math.max(limit - used, 0);
        return UserQuotaVO.builder()
                .dailyLimit(limit)
                .used(used)
                .remaining(remaining)
                .build();
    }

    private String quotaKey(Long userId) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "quota:" + userId + ":" + date;
    }

    /**
     * 创作成功后扣减配额
     */
    @Override
    public void deductQuota(User user) {
        refreshVipStatus(user);
        int limit = UserRoleEnum.VIP.getValue().equals(user.getRole()) ? vipDailyLimit : dailyLimit;
        String key = quotaKey(user.getId());
        Long used = stringRedisTemplate.opsForValue().increment(key);
        if (used != null && used == 1) {
            stringRedisTemplate.expire(key, 1, TimeUnit.DAYS);
        }
        if (used != null && used > limit) {
            stringRedisTemplate.opsForValue().decrement(key);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "今日创作次数已用完");
        }
    }

    @Override
    public void refreshVipStatus(User user) {
        if (UserRoleEnum.VIP.getValue().equals(user.getRole())
                && user.getVipExpireTime() != null
                && user.getVipExpireTime().isBefore(LocalDateTime.now())) {
            user.setRole(UserRoleEnum.USER.getValue());
            user.setVipExpireTime(null);
            userMapper.update(user);
        }
    }

    @Override
    public void upgradeToVip(Long userId, int durationDays) {
        User user = userMapper.selectOneById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.setRole(UserRoleEnum.VIP.getValue());
        user.setVipExpireTime(LocalDateTime.now().plusDays(durationDays));
        userMapper.update(user);
    }
}
