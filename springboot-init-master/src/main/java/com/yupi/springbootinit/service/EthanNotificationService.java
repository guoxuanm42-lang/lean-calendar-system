package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.dto.lean.NotificationDeleteRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationPublishRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationPublishResponse;
import com.yupi.springbootinit.model.dto.lean.NotificationUpdateRequest;
import com.yupi.springbootinit.model.entity.lean.EthanNotification;
import com.yupi.springbootinit.model.vo.lean.EthanNotificationVO;
import java.util.List;

/**
 * 通知服务
 *
 * @author Ethan
 */
public interface EthanNotificationService extends IService<EthanNotification> {

    List<EthanNotificationVO> listNotifications(Long receiverId, Integer isRead);

    Boolean markRead(Long notificationId);

    Long getUnreadCount(Long receiverId);

    NotificationPublishResponse publish(NotificationPublishRequest publishRequest);

    Boolean updateByNoticeId(NotificationUpdateRequest updateRequest);

    Boolean deleteByNoticeId(NotificationDeleteRequest deleteRequest);
}
