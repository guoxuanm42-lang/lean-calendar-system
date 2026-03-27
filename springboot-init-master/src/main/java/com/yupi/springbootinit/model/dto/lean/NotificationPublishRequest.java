package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 发布通知请求
 *
 * @author Ethan
 */
@Data
public class NotificationPublishRequest implements Serializable {

    private String title;

    private String content;

    private String type;

    private Long eventId;

    private Long senderId;

    private List<Long> receiverIds;

    private String publishTime;

    private static final long serialVersionUID = 1L;
}

