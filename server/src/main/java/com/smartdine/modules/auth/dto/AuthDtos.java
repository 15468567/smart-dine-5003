package com.smartdine.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    public record RegisterReq(
            @NotBlank @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确") String phone,
            @NotBlank @Size(min = 6, max = 20, message = "密码长度需为6-20位") String password,
            @Size(max = 20, message = "昵称最长20个字符") String nickname) {}

    public record LoginReq(
            @NotBlank String phone,
            @NotBlank String password) {}

    public record LoginResp(String token, Long userId, String nickname) {}

    private AuthDtos() {}
}
