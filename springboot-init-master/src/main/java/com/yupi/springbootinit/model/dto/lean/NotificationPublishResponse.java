package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 发布通知响应
 *
 * @author Ethan
 */
@Data
public class NotificationPublishResponse implements Serializable {

    private Long noticeId;

    private Integer totalReceivers;

    private static final long serialVersionUID = 1L;
}

