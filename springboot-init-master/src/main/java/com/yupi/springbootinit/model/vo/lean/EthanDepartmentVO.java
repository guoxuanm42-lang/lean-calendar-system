package com.yupi.springbootinit.model.vo.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 部门返回对象
 *
 * @author Ethan
 */
@Data
public class EthanDepartmentVO implements Serializable {

    private String id;

    private String name;

    private String parentId;

    private static final long serialVersionUID = 1L;
}
