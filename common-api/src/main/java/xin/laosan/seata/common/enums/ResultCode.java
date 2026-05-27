package xin.laosan.seata.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "成功"),
    FAIL(500, "失败"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),
    INSUFFICIENT_STOCK(1001, "库存不足"),
    ACTIVITY_NOT_FOUND(1002, "活动不存在"),
    USER_NOT_FOUND(1003, "用户不存在"),
    POINTS_SERVICE_ERROR(1004, "积分服务异常");

    private final Integer code;
    private final String message;
}
