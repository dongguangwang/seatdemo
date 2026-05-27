package xin.laosan.seata.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import xin.laosan.seata.points.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 积分流水 Mapper
 */
@Mapper
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {

    /**
     * 根据业务流水号查询记录（用于幂等性检查）
     *
     * @param bizSerialNo 业务流水号
     * @return 积分流水记录
     */
    @Select("SELECT * FROM points_record WHERE biz_serial_no = #{bizSerialNo} AND deleted = 0 LIMIT 1")
    PointsRecord findByBizSerialNo(String bizSerialNo);
}
