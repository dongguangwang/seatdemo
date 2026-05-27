package xin.laosan.seata.activity.service;

import xin.laosan.seata.activity.entity.ActivitySignUp;

/**
 * 活动报名服务
 */
public interface ActivitySignUpService {

    /**
     * 用户报名参加活动（分布式事务）
     *
     * @param userId     用户 ID
     * @param activityId 活动 ID
     * @param userName   用户姓名
     * @param userPhone  用户手机号
     */
    void signUp(Long userId, Long activityId, String userName, String userPhone);
}
