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
 * 精益日历活动实体
 *
 * @author Ethan
 */
@TableName(value = "Ethan_event")
@Data
public class EthanEvent implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String type;

    @TableField(value = "dept_id")
    private Long deptId;

    @TableField(value = "start_date")
    private Date startDate;

    @TableField(value = "end_date")
    private Date endDate;

    private String priority;

    private String status;

    private String description;

    private String participants;

    @TableField(value = "creator_id")
    private Long creatorId;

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
