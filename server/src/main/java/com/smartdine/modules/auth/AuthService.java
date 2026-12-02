package com.smartdine.modules.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartdine.common.BizException;
import com.smartdine.entity.Member;
import com.smartdine.modules.auth.dto.AuthDtos.LoginReq;
import com.smartdine.modules.auth.dto.AuthDtos.LoginResp;
import com.smartdine.modules.auth.dto.AuthDtos.RegisterReq;
import com.smartdine.modules.member.mapper.MemberMapper;
import com.smartdine.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final MemberMapper memberMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(MemberMapper memberMapper, JwtUtil jwtUtil) {
        this.memberMapper = memberMapper;
        this.jwtUtil = jwtUtil;
    }

    public void register(RegisterReq req) {
        Long exists = memberMapper.selectCount(
                new LambdaQueryWrapper<Member>().eq(Member::getPhone, req.phone()));
        if (exists > 0) {
            throw new BizException("该手机号已注册");
        }
        Member m = new Member();
        m.setPhone(req.phone());
        m.setPasswordHash(encoder.encode(req.password()));
        m.setNickname(req.nickname() == null || req.nickname().isBlank() ? "用户" + req.phone().substring(7) : req.nickname());
        m.setPointsBalance(java.math.BigDecimal.ZERO);
        m.setStatus(1);
        memberMapper.insert(m);
    }

    public LoginResp login(LoginReq req) {
        Member m = memberMapper.selectOne(
                new LambdaQueryWrapper<Member>().eq(Member::getPhone, req.phone()));
        if (m == null || !encoder.matches(req.password(), m.getPasswordHash())) {
            throw new BizException(40101, "手机号或密码错误");
        }
        if (m.getStatus() != 1) {
            throw new BizException(40301, "账号已被禁用");
        }
        String token = jwtUtil.generate(m.getId(), JwtUtil.ROLE_MEMBER);
        return new LoginResp(token, m.getId(), m.getNickname());
    }
}
