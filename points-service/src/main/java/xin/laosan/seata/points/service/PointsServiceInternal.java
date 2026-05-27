package xin.laosan.seata.points.service;

import xin.laosan.seata.common.dto.PointsChangeRequest;
import xin.laosan.seata.common.dto.Result;

/**
 * 积分服务接口
 */
public interface PointsServiceInternal {

    /**
     * 增加积分
     *
     * @param request 积分变更请求
     * @return 处理结果
     */
    Result<Void> addPoints(PointsChangeRequest request);
}
