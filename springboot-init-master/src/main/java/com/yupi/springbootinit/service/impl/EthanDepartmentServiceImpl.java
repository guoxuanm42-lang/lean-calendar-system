package com.yupi.springbootinit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.mapper.EthanDepartmentMapper;
import com.yupi.springbootinit.model.entity.lean.EthanDepartment;
import com.yupi.springbootinit.model.vo.lean.EthanDepartmentVO;
import com.yupi.springbootinit.service.EthanDepartmentService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 部门服务实现
 *
 * @author Ethan
 */
@Service
public class EthanDepartmentServiceImpl extends ServiceImpl<EthanDepartmentMapper, EthanDepartment>
        implements EthanDepartmentService {

    @Override
    public List<EthanDepartmentVO> listDepartments() {
        QueryWrapper<EthanDepartment> wrapper = new QueryWrapper<>();
        wrapper.eq("is_delete", 0);
        wrapper.orderByAsc("id");
        List<EthanDepartment> list = this.list(wrapper);
        return list.stream().map(dept -> {
            EthanDepartmentVO vo = new EthanDepartmentVO();
            vo.setId(dept.getId() == null ? null : String.valueOf(dept.getId()));
            vo.setName(dept.getName());
            vo.setParentId(dept.getParentId() == null ? null : String.valueOf(dept.getParentId()));
            return vo;
        }).collect(Collectors.toList());
    }
}
