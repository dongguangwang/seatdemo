package xin.laosan.seata.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import xin.laosan.seata.activity.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 活动 Mapper
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

    /**
     * 扣减活动库存（乐观锁）
     *
     * @param activityId 活动 ID
     * @param quantity   扣减数量
     * @return 影响行数
     */
    @Update("UPDATE activity SET remain_stock = remain_stock - #{quantity} " +
            "WHERE id = #{activityId} AND remain_stock >= #{quantity}")
    int decreaseStock(@Param("activityId") Long activityId, @Param("quantity") Integer quantity);
}
