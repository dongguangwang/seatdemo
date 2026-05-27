package xin.laosan.seata.activity.controller;

import xin.laosan.seata.common.dto.ActivitySignUpRequest;
import xin.laosan.seata.common.dto.Result;
import xin.laosan.seata.activity.service.ActivitySignUpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 活动报名控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivitySignUpService activitySignUpService;

    /**
     * 用户报名参加活动
     *
     * @param request 报名请求
     * @return 处理结果
     */
    @PostMapping("/signup")
    public Result<Void> signUp(@RequestBody ActivitySignUpRequest request) {
        log.info("收到活动报名请求：{}", request);

        try {
            activitySignUpService.signUp(
                    request.getUserId(),
                    request.getActivityId(),
                    request.getUserName(),
                    request.getUserPhone()
            );
            return Result.success();
        } catch (Exception e) {
            log.error("活动报名失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
