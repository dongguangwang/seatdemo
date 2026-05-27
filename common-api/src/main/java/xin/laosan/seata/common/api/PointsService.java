package xin.laosan.seata.common.api;

import xin.laosan.seata.common.dto.PointsChangeRequest;
import xin.laosan.seata.common.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 积分服务 Feign Client
 */
@FeignClient(name = "points-service", fallback = PointsServiceFallback.class)
public interface PointsService {

    /**
     * 增加积分
     *
     * @param request 积分变更请求
     * @return 处理结果
     */
    @PostMapping("/api/points/add")
    Result<Void> addPoints(@RequestBody PointsChangeRequest request);
}
