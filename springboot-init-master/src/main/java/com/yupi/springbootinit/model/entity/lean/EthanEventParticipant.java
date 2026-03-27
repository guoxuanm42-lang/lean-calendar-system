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
 * 活动参与人员实体
 *
 * @author Ethan
 */
@TableName(value = "Ethan_event_participant")
@Data
public class EthanEventParticipant implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "event_id")
    private Long eventId;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "join_time")
    private Date joinTime;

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
