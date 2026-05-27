package xin.laosan.seata.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import xin.laosan.seata.points.entity.UserPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户积分 Mapper
 */
@Mapper
public interface UserPointsMapper extends BaseMapper<UserPoints> {

    /**
     * 增加积分
     *
     * @param userId 用户 ID
     * @param points 积分数
     * @return 影响行数
     */
    @Update("UPDATE user_points SET available_points = available_points + #{points}, " +
            "total_earned_points = total_earned_points + #{points} " +
            "WHERE user_id = #{userId}")
    int addPoints(@Param("userId") Long userId, @Param("points") Integer points);

    /**
     * 如果用户不存在则创建账户并增加积分
     *
     * @param userId 用户 ID
     * @param points 积分数
     * @return 影响行数
     */
    @Update("INSERT INTO user_points (user_id, available_points, frozen_points, " +
            "total_earned_points, total_spent_points, version, deleted, create_time, update_time) " +
            "VALUES (#{userId}, #{points}, 0, #{points}, 0, 0, 0, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE " +
            "available_points = available_points + #{points}, " +
            "total_earned_points = total_earned_points + #{points}")
    int addPointsOrCreate(@Param("userId") Long userId, @Param("points") Integer points);
}
