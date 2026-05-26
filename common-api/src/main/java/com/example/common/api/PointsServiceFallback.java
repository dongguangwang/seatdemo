package com.example.common.api;

import com.example.common.dto.PointsChangeRequest;
import com.example.common.dto.Result;
import org.springframework.stereotype.Component;

/**
 * 积分服务降级处理
 */
@Component
public class PointsServiceFallback implements PointsService {

    @Override
    public Result<Void> addPoints(PointsChangeRequest request) {
        return Result.fail("积分服务暂时不可用，请稍后重试");
    }
}
