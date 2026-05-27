package xin.laosan.seata.points.controller;

import xin.laosan.seata.common.dto.PointsChangeRequest;
import xin.laosan.seata.common.dto.Result;
import xin.laosan.seata.points.service.PointsServiceInternal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 积分控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsServiceInternal pointsService;

    /**
     * 增加积分
     *
     * @param request 积分变更请求
     * @return 处理结果
     */
    @PostMapping("/add")
    public Result<Void> addPoints(@RequestBody PointsChangeRequest request) {
        log.info("收到增加积分请求：{}", request);
        return pointsService.addPoints(request);
    }
}
