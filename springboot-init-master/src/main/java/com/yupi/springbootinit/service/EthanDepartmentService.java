package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.entity.lean.EthanDepartment;
import com.yupi.springbootinit.model.vo.lean.EthanDepartmentVO;
import java.util.List;

/**
 * 部门服务
 *
 * @author Ethan
 */
public interface EthanDepartmentService extends IService<EthanDepartment> {

    List<EthanDepartmentVO> listDepartments();
}
