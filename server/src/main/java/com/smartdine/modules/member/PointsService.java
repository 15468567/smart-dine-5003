package com.smartdine.modules.member;

import com.smartdine.entity.Member;
import com.smartdine.entity.MemberPointsLog;
import com.smartdine.modules.member.mapper.MemberMapper;
import com.smartdine.modules.member.mapper.PointsLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 积分发放/扣减：流水 + 余额在同一事务内更新。
 * 被支付流程复用（REQUIRED 加入外层事务）。
 */
@Service
public class PointsService {

    private final MemberMapper memberMapper;
    private final PointsLogMapper pointsLogMapper;

    public PointsService(MemberMapper memberMapper, PointsLogMapper pointsLogMapper) {
        this.memberMapper = memberMapper;
        this.pointsLogMapper = pointsLogMapper;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void earn(Long userId, BigDecimal points, String sourceType, Long sourceId, String remark) {
        if (points == null || points.signum() <= 0) {
            return;
        }
        Member member = memberMapper.selectById(userId);
        BigDecimal balance = member.getPointsBalance().add(points);

        MemberPointsLog log = new MemberPointsLog();
        log.setUserId(userId);
        log.setChangeType(1);
        log.setPoints(points);
        log.setBalanceAfter(balance);
        log.setSourceType(sourceType);
        log.setSourceId(sourceId);
        log.setRemark(remark);
        pointsLogMapper.insert(log);

        member.setPointsBalance(balance);
        memberMapper.updateById(member);
    }
}
