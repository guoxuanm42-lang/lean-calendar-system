package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 更新通知请求
 *
 * @author Ethan
 */
@Data
public class NotificationUpdateRequest implements Serializable {

    private Long noticeId;

    private String title;

    private String content;

    private String type;

    private Long eventId;

    private String publishTime;

    private static final long serialVersionUID = 1L;
}

