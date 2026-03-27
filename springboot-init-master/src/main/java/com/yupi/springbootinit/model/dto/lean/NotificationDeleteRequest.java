package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 删除通知请求
 *
 * @author Ethan
 */
@Data
public class NotificationDeleteRequest implements Serializable {

    private Long noticeId;

    private Long operatorId;

    private static final long serialVersionUID = 1L;
}

