package com.smartdine.security;

/**
 * 当前登录用户上下文，由 AuthInterceptor 在请求线程内填充
 */
public final class UserContext {

    public record LoginUser(Long id, String role) {}

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {}

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static Long requireMemberId() {
        LoginUser u = get();
        if (u == null || !JwtUtil.ROLE_MEMBER.equals(u.role())) {
            throw com.smartdine.common.BizException.unauthorized("请先登录会员账号");
        }
        return u.id();
    }

    public static Long requireAdminId() {
        LoginUser u = get();
        if (u == null || !JwtUtil.ROLE_ADMIN.equals(u.role())) {
            throw com.smartdine.common.BizException.unauthorized("请先登录管理员账号");
        }
        return u.id();
    }
}
