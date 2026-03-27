package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 通知已读请求
 *
 * @author Ethan
 */
@Data
public class NotificationReadRequest implements Serializable {

    private Long notificationId;

    private static final long serialVersionUID = 1L;
}
