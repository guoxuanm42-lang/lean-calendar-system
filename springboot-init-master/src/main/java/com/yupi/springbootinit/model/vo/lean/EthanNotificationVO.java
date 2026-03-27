package com.yupi.springbootinit.model.vo.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 通知返回对象
 *
 * @author Ethan
 */
@Data
public class EthanNotificationVO implements Serializable {

    private String id;

    private String noticeId;

    private String title;

    private String content;

    private String type;

    private String eventId;

    private String senderId;

    private String receiverId;

    private Integer isRead;

    private String publishTime;

    private String readTime;

    private String createTime;

    private static final long serialVersionUID = 1L;
}
