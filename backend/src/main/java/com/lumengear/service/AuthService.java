package com.lumengear.service;

import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.LoginRequest;
import com.lumengear.dto.ApiModels.LoginResponse;
import com.lumengear.dto.ApiModels.UserView;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.security.JwtService;
import com.lumengear.security.UserPrincipal;
import com.lumengear.support.BusinessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ViewMapper views;

    public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder, JwtService jwtService, ViewMapper views) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        UserAccount user = users.findByUsername(request.username().trim())
                .orElseThrow(() -> BusinessException.badRequest("用户名或密码错误"));
        if (!user.isEnabled()) {
            throw BusinessException.badRequest("账号已停用");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }
        UserPrincipal principal = UserPrincipal.from(user);
        return new LoginResponse(jwtService.create(principal), views.user(user));
    }

    @Transactional(readOnly = true)
    public UserView me() {
        UserPrincipal principal = CurrentUser.require();
        UserAccount user = users.findById(principal.getId())
                .orElseThrow(() -> BusinessException.unauthorized("请先登录"));
        return views.user(user);
    }
}
