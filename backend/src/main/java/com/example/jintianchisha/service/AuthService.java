package com.example.jintianchisha.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.jintianchisha.dto.AuthLoginRequest;
import com.example.jintianchisha.entity.SysUser;
import com.example.jintianchisha.exception.BizException;
import com.example.jintianchisha.mapper.SysUserMapper;
import com.example.jintianchisha.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Objects;

@Service
/**
 * 登录态和当前用户读取逻辑。
 *
 * <p>当前项目不使用 JWT，而是使用 HttpSession 保存登录用户 ID。
 * 这样实现更轻量，适合当前单体项目和本地演示场景。</p>
 */
public class AuthService {

    private static final String LOGIN_USER_ID = "LOGIN_USER_ID";

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(SysUserMapper sysUserMapper,
                       PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 账号密码登录，成功后把用户 ID 写入 Session。
     */
    public UserInfoVO login(AuthLoginRequest request, HttpServletRequest httpRequest) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.username())
                .last("limit 1"));
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (!Objects.equals(user.getStatus(), 1)) {
            throw new BizException("当前用户已被禁用");
        }
        return issueLogin(user, httpRequest);
    }

    /**
     * 把当前登录用户转换成前端可直接消费的用户信息。
     */
    public UserInfoVO getCurrentUserInfo(HttpServletRequest httpRequest) {
        return toUserInfo(requireCurrentUser(httpRequest));
    }

    /**
     * 从 Session 中取出当前用户，并校验用户是否仍然存在且处于启用状态。
     */
    public SysUser requireCurrentUser(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            throw new BizException("请先登录");
        }
        Object userIdValue = session.getAttribute(LOGIN_USER_ID);
        if (userIdValue == null) {
            throw new BizException("请先登录");
        }
        Long userId = Long.valueOf(String.valueOf(userIdValue));
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || !Objects.equals(user.getStatus(), 1)) {
            throw new BizException("当前用户不可用");
        }
        return user;
    }

    /**
     * 退出登录的本质就是销毁 Session。
     */
    public void logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * 创建或复用 Session，并写入登录用户 ID。
     */
    private UserInfoVO issueLogin(SysUser user, HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(LOGIN_USER_ID, user.getId());
        return toUserInfo(user);
    }

    /**
     * 对外隐藏密码等敏感字段，只暴露前端真正需要的用户信息。
     */
    private UserInfoVO toUserInfo(SysUser user) {
        return new UserInfoVO(user.getId(), user.getUsername(), user.getNickname(), user.getStatus());
    }
}
