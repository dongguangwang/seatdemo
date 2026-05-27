package xin.laosan.seata.activity.service.impl;

import xin.laosan.seata.activity.entity.Activity;
import xin.laosan.seata.activity.entity.ActivitySignUp;
import xin.laosan.seata.activity.mapper.ActivityMapper;
import xin.laosan.seata.activity.mapper.ActivitySignUpMapper;
import xin.laosan.seata.activity.service.ActivitySignUpService;
import xin.laosan.seata.common.api.PointsService;
import xin.laosan.seata.common.dto.PointsChangeRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 活动报名服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivitySignUpServiceImpl implements ActivitySignUpService {

    private final ActivityMapper activityMapper;
    private final ActivitySignUpMapper activitySignUpMapper;
    private final PointsService pointsService;

    @Override
    @GlobalTransactional(name = "activity-signup-tx", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public void signUp(Long userId, Long activityId, String userName, String userPhone) {
        log.info("开始处理活动报名，userId={}, activityId={}", userId, activityId);

        // 1. 查询活动信息
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 2. 检查活动状态
        if (!"1".equals(String.valueOf(activity.getStatus()))) {
            throw new RuntimeException("活动不可报名");
        }

        // 3. 检查库存
        if (activity.getRemainStock() <= 0) {
            throw new RuntimeException("活动名额已满");
        }

        // 4. 扣减库存（使用乐观锁）
        int affectedRows = activityMapper.decreaseStock(activityId, 1);
        if (affectedRows == 0) {
            throw new RuntimeException("扣减库存失败，可能库存不足");
        }
        log.info("库存扣减成功，activityId={}", activityId);

        // 5. 创建报名记录
        String bizSerialNo = UUID.randomUUID().toString().replace("-", "");
        ActivitySignUp signUp = ActivitySignUp.builder()
                .activityId(activityId)
                .userId(userId)
                .userName(userName)
                .userPhone(userPhone)
                .rewardPoints(activity.getRewardPoints())
                .status(1) // 已确认
                .bizSerialNo(bizSerialNo)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .deleted(0)
                .build();
        activitySignUpMapper.insert(signUp);
        log.info("报名记录创建成功，signUpId={}", signUp.getId());

        // 6. 调用积分服务增加积分（远程 RPC）
        PointsChangeRequest pointsRequest = PointsChangeRequest.builder()
                .userId(userId)
                .points(activity.getRewardPoints())
                .reason("活动报名奖励：" + activity.getName())
                .bizSerialNo(bizSerialNo)
                .build();

        var result = pointsService.addPoints(pointsRequest);
        if (result.getCode() != 200) {
            throw new RuntimeException("积分发放失败：" + result.getMessage());
        }
        log.info("积分发放成功，userId={}, points={}", userId, activity.getRewardPoints());

        log.info("活动报名处理完成，userId={}, activityId={}", userId, activityId);
    }
}
