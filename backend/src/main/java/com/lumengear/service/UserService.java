package com.lumengear.service;

import com.lumengear.domain.Role;
import com.lumengear.domain.UserAccount;
import com.lumengear.dto.ApiModels.CreateUserRequest;
import com.lumengear.dto.ApiModels.UpdateUserRequest;
import com.lumengear.dto.ApiModels.UserView;
import com.lumengear.repo.UserAccountRepository;
import com.lumengear.security.CurrentUser;
import com.lumengear.security.UserPrincipal;
import com.lumengear.support.BusinessException;
import com.lumengear.support.Texts;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final ViewMapper views;

    public UserService(UserAccountRepository users, PasswordEncoder passwordEncoder, ViewMapper views) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.views = views;
    }

    @Transactional(readOnly = true)
    public List<UserView> list() {
        return users.findAllByOrderByIdAsc().stream().map(views::user).toList();
    }

    @Transactional
    public UserView create(CreateUserRequest request) {
        String username = request.username().trim();
        if (users.existsByUsername(username)) {
            throw BusinessException.badRequest("用户名已存在");
        }
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName().trim());
        user.setRole(request.role());
        user.setPhone(Texts.blankToNull(request.phone()));
        user.setEnabled(true);
        return views.user(users.save(user));
    }

    @Transactional
    public UserView update(Long id, UpdateUserRequest request) {
        UserAccount user = users.findById(id).orElseThrow(() -> BusinessException.notFound("用户不存在"));
        UserPrincipal current = CurrentUser.require();
        if (user.getId().equals(current.getId()) && request.role() != Role.ADMIN) {
            throw BusinessException.badRequest("不能取消自己的管理员角色");
        }
        if (user.getId().equals(current.getId()) && !request.enabled()) {
            throw BusinessException.badRequest("不能停用自己的账号");
        }
        user.setDisplayName(request.displayName().trim());
        user.setPhone(Texts.blankToNull(request.phone()));
        user.setRole(request.role());
        user.setEnabled(request.enabled());
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return views.user(user);
    }
}
