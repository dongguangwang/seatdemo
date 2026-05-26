package com.example.points.service;

import com.example.common.dto.PointsChangeRequest;
import com.example.common.dto.Result;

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
