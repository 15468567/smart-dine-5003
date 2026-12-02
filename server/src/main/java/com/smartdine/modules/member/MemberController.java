package com.smartdine.modules.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartdine.common.BizException;
import com.smartdine.common.Result;
import com.smartdine.entity.Member;
import com.smartdine.entity.MemberPointsLog;
import com.smartdine.modules.member.dto.MemberDtos.MemberProfile;
import com.smartdine.modules.member.dto.MemberDtos.PointsLogVO;
import com.smartdine.modules.member.dto.MemberDtos.UpdateProfileReq;
import com.smartdine.modules.member.mapper.MemberMapper;
import com.smartdine.modules.member.mapper.PointsLogMapper;
import com.smartdine.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Tag(name = "会员中心")
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberMapper memberMapper;
    private final PointsLogMapper pointsLogMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public MemberController(MemberMapper memberMapper, PointsLogMapper pointsLogMapper) {
        this.memberMapper = memberMapper;
        this.pointsLogMapper = pointsLogMapper;
    }

    private Member requireSelf() {
        Long id = UserContext.requireMemberId();
        Member m = memberMapper.selectById(id);
        if (m == null || m.getStatus() != 1) {
            throw BizException.unauthorized("账号不存在或已禁用");
        }
        return m;
    }

    @Operation(summary = "查询个人资料")
    @GetMapping("/me")
    public Result<MemberProfile> me() {
        Member m = requireSelf();
        return Result.ok(new MemberProfile(m.getId(), m.getPhone(), m.getNickname(),
                m.getAvatar(), m.getPointsBalance()));
    }

    @Operation(summary = "修改昵称/头像/密码")
    @PutMapping("/me")
    public Result<Void> update(@Valid @RequestBody UpdateProfileReq req) {
        Member m = requireSelf();
        if (req.nickname() != null && !req.nickname().isBlank()) {
            m.setNickname(req.nickname());
        }
        if (req.avatar() != null && !req.avatar().isBlank()) {
            m.setAvatar(req.avatar());
        }
        if (req.newPassword() != null && !req.newPassword().isBlank()) {
            if (req.oldPassword() == null || !encoder.matches(req.oldPassword(), m.getPasswordHash())) {
                throw new BizException("原密码错误");
            }
            m.setPasswordHash(encoder.encode(req.newPassword()));
        }
        memberMapper.updateById(m);
        return Result.ok();
    }

    @Operation(summary = "积分流水（分页）")
    @GetMapping("/me/points/logs")
    public Result<Page<PointsLogVO>> pointsLogs(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size) {
        Long id = UserContext.requireMemberId();
        Page<MemberPointsLog> p = pointsLogMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<MemberPointsLog>().eq(MemberPointsLog::getUserId, id)
                        .orderByDesc(MemberPointsLog::getId));
        Page<PointsLogVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream()
                .map(l -> new PointsLogVO(l.getId(), l.getChangeType(), l.getPoints(),
                        l.getBalanceAfter(), l.getSourceType(), l.getRemark(), l.getCreatedAt()))
                .toList());
        return Result.ok(vo);
    }
}
