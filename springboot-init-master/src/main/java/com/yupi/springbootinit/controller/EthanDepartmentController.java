package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.vo.lean.EthanDepartmentVO;
import com.yupi.springbootinit.service.EthanDepartmentService;
import java.util.List;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 部门接口
 *
 * @author Ethan
 */
@RestController
@RequestMapping("/departments")
public class EthanDepartmentController {

    @Resource
    private EthanDepartmentService ethanDepartmentService;

    @GetMapping
    public BaseResponse<List<EthanDepartmentVO>> listDepartments() {
        return ResultUtils.success(ethanDepartmentService.listDepartments());
    }
}
