package xin.laosan.seata.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import xin.laosan.seata.common.dto.PointsChangeRequest;
import xin.laosan.seata.common.dto.Result;
import xin.laosan.seata.points.entity.PointsRecord;
import xin.laosan.seata.points.entity.UserPoints;
import xin.laosan.seata.points.mapper.PointsRecordMapper;
import xin.laosan.seata.points.mapper.UserPointsMapper;
import xin.laosan.seata.points.service.PointsServiceInternal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 积分服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsServiceInternal {

    private final UserPointsMapper userPointsMapper;
    private final PointsRecordMapper pointsRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> addPoints(PointsChangeRequest request) {
        log.info("开始处理增加积分，request={}", request);

        // 1. 幂等性检查：如果该业务流水号已存在，直接返回成功
        PointsRecord existingRecord = pointsRecordMapper.findByBizSerialNo(request.getBizSerialNo());
        if (existingRecord != null) {
            log.info("该业务流水号已处理过，直接返回成功，bizSerialNo={}", request.getBizSerialNo());
            return Result.success();
        }

        // 2. 增加积分（如果用户不存在则创建账户）
        int affectedRows = userPointsMapper.addPointsOrCreate(request.getUserId(), request.getPoints());
        if (affectedRows == 0) {
            return Result.fail("增加积分失败");
        }

        // 3. 查询当前积分余额
        LambdaQueryWrapper<UserPoints> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPoints::getUserId, request.getUserId());
        UserPoints userPoints = userPointsMapper.selectOne(queryWrapper);
        Integer balanceAfterChange = userPoints != null ? userPoints.getAvailablePoints() : request.getPoints();

        // 4. 创建积分流水记录
        PointsRecord record = PointsRecord.builder()
                .userId(request.getUserId())
                .points(request.getPoints())
                .balanceAfterChange(balanceAfterChange)
                .changeType(1) // 1-获得
                .reason(request.getReason())
                .bizSerialNo(request.getBizSerialNo())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .deleted(0)
                .build();
        pointsRecordMapper.insert(record);
        log.info("积分流水记录创建成功，recordId={}", record.getId());

        log.info("增加积分处理完成，userId={}, points={}", request.getUserId(), request.getPoints());
        return Result.success();
    }
}
