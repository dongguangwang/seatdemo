package xin.laosan.seata.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 积分变更请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsChangeRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 变更积分数（正数表示增加，负数表示减少）
     */
    private Integer points;

    /**
     * 变更原因
     */
    private String reason;

    /**
     * 业务流水号（用于幂等性控制）
     */
    private String bizSerialNo;
}
