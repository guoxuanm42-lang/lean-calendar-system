package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.vo.lean.EthanTimelineDayVO;
import com.yupi.springbootinit.service.EthanEventService;
import java.util.List;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 精益日历时间轴接口
 *
 * @author Ethan
 */
@RestController
@RequestMapping("/timeline")
public class EthanTimelineController {

    @Resource
    private EthanEventService ethanEventService;

    @GetMapping
    public BaseResponse<List<EthanTimelineDayVO>> getTimeline(@RequestParam String month) {
        return ResultUtils.success(ethanEventService.getMonthTimeline(month));
    }
}
