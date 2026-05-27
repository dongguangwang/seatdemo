package xin.laosan.seata.points.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分流水实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("points_record")
public class PointsRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 变更积分（正数表示增加，负数表示减少）
     */
    private Integer points;

    /**
     * 变更后余额
     */
    private Integer balanceAfterChange;

    /**
     * 变更类型：1-获得，2-消耗，3-冻结，4-解冻
     */
    private Integer changeType;

    /**
     * 变更原因
     */
    private String reason;

    /**
     * 业务流水号（用于幂等性控制）
     */
    private String bizSerialNo;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标志
     */
    @TableLogic
    private Integer deleted;
}
