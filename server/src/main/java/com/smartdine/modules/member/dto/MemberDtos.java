package com.smartdine.modules.member.dto;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class MemberDtos {

    public record MemberProfile(Long id, String phone, String nickname,
                                String avatar, BigDecimal pointsBalance) {}

    public record UpdateProfileReq(
            @Size(max = 20, message = "昵称最长20个字符") String nickname,
            @Size(max = 255) String avatar,
            @Size(min = 6, max = 20, message = "新密码长度需为6-20位") String newPassword,
            String oldPassword) {}

    public record PointsLogVO(Long id, Integer changeType, BigDecimal points,
                              BigDecimal balanceAfter, String sourceType,
                              String remark, LocalDateTime createdAt) {}

    private MemberDtos() {}
}
