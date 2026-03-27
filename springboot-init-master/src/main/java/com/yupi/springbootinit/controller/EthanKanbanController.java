package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.vo.lean.EthanKanbanVO;
import com.yupi.springbootinit.service.EthanEventService;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 精益日历看板接口
 *
 * @author Ethan
 */
@RestController
@RequestMapping("/kanban")
public class EthanKanbanController {

    @Resource
    private EthanEventService ethanEventService;

    @GetMapping
    public BaseResponse<EthanKanbanVO> getKanban(@RequestParam String month) {
        return ResultUtils.success(ethanEventService.getMonthKanban(month));
    }
}
