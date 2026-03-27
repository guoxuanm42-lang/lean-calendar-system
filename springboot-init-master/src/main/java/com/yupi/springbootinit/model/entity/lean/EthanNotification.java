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
 * 通知实体
 *
 * @author Ethan
 */
@TableName(value = "Ethan_notification")
@Data
public class EthanNotification implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(value = "notice_id")
    private Long noticeId;

    private String title;

    private String content;

    private String type;

    @TableField(value = "event_id")
    private Long eventId;

    @TableField(value = "sender_id")
    private Long senderId;

    @TableField(value = "receiver_id")
    private Long receiverId;

    @TableField(value = "is_read")
    private Integer isRead;

    @TableField(value = "publish_time")
    private Date publishTime;

    @TableField(value = "read_time")
    private Date readTime;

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
