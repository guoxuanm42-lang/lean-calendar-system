package com.yupi.springbootinit.model.entity.lean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 部门实体
 *
 * @author Ethan
 */
@TableName(value = "Ethan_department")
@Data
public class EthanDepartment implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    @TableField(value = "parent_id")
    private Long parentId;

    @TableField(value = "leader_id")
    private Long leaderId;

    @TableField(value = "create_time")
    private Date createTime;

    @TableField(value = "update_time")
    private Date updateTime;

    @TableLogic
    @TableField(value = "is_delete")
    private Integer isDelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
