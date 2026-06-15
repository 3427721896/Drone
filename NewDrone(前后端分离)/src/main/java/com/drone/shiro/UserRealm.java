package com.drone.shiro;
 //用于用户认证与授权。
import com.drone.entity.Role;
import com.drone.entity.User;
import com.drone.service.UserService;
import com.drone.util.MD5Util;
import org.apache.shiro.authc.*;
import org.apache.shiro.authc.credential.SimpleCredentialsMatcher;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Shiro用户Realm
 * 用于认证和授权
 */
@Component
public class UserRealm extends AuthorizingRealm {

    @Autowired
    private UserService userService;

    public UserRealm() {
        // 设置自定义密码匹配器，使用MD5验证
        setCredentialsMatcher(new SimpleCredentialsMatcher() {
            @Override
            public boolean doCredentialsMatch(AuthenticationToken token, AuthenticationInfo info) {
                String submittedPassword = new String((char[]) token.getCredentials());
                String storedPassword = (String) info.getCredentials();
                return MD5Util.verify(submittedPassword, storedPassword);
            }
        });
    }

    /**
     * 授权
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        String username = (String) principals.getPrimaryPrincipal();

        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();

        // 查询用户及其角色
        User user = userService.getByUsernameWithRoles(username);

        if (user != null && user.getRoles() != null) {
            Set<String> roles = new HashSet<>();
            for (Role role : user.getRoles()) {
                roles.add(role.getRoleCode());
            }
            authorizationInfo.setRoles(roles);
        }

        return authorizationInfo;
    }

    /**
     * 认证
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        String username = (String) token.getPrincipal();

        // 查询用户
        User user = userService.getByUsername(username);

        if (user == null) {
            throw new UnknownAccountException("用户名或密码错误");
        }

        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            throw new LockedAccountException("账号已被禁用");
        }

        // 构建认证信息（密码是数据库中已加密的密码）
        SimpleAuthenticationInfo authenticationInfo = new SimpleAuthenticationInfo(
                user.getUsername(),
                user.getPassword(),
                getName()
        );

        return authenticationInfo;
    }
}
