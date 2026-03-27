package com.yupi.springbootinit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.ThrowUtils;
import com.yupi.springbootinit.mapper.EthanUserMapper;
import com.yupi.springbootinit.mapper.EthanNotificationMapper;
import com.yupi.springbootinit.model.dto.lean.NotificationDeleteRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationPublishRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationPublishResponse;
import com.yupi.springbootinit.model.dto.lean.NotificationUpdateRequest;
import com.yupi.springbootinit.model.entity.lean.EthanNotification;
import com.yupi.springbootinit.model.entity.lean.EthanUser;
import com.yupi.springbootinit.model.vo.lean.EthanNotificationVO;
import java.time.LocalDateTime;
import com.yupi.springbootinit.service.EthanNotificationService;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.List;
import javax.annotation.Resource;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 通知服务实现
 *
 * @author Ethan
 */
@Service
public class EthanNotificationServiceImpl extends ServiceImpl<EthanNotificationMapper, EthanNotification>
        implements EthanNotificationService {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> TYPE_SET;

    static {
        Set<String> typeSet = new HashSet<>();
        typeSet.add("training");
        typeSet.add("kaizen");
        typeSet.add("audit");
        typeSet.add("project");
        typeSet.add("notice");
        TYPE_SET = Collections.unmodifiableSet(typeSet);
    }

    @Resource
    private EthanUserMapper ethanUserMapper;

    @Override
    public List<EthanNotificationVO> listNotifications(Long receiverId, Integer isRead) {
        QueryWrapper<EthanNotification> wrapper = new QueryWrapper<>();
        wrapper.eq("is_delete", 0);
        if (receiverId != null) {
            wrapper.eq("receiver_id", receiverId);
        }
        if (isRead != null) {
            wrapper.eq("is_read", isRead);
        }
        wrapper.orderByDesc("publish_time").orderByDesc("create_time");
        List<EthanNotification> list = this.list(wrapper);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public Boolean markRead(Long notificationId) {
        ThrowUtils.throwIf(notificationId == null, ErrorCode.PARAMS_ERROR, "notificationId 不能为空");
        EthanNotification notification = this.getById(notificationId);
        ThrowUtils.throwIf(notification == null || (notification.getIsDelete() != null && notification.getIsDelete() == 1),
                ErrorCode.NOT_FOUND_ERROR, "通知不存在");
        notification.setIsRead(1);
        notification.setReadTime(java.util.Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        return this.updateById(notification);
    }

    @Override
    public Long getUnreadCount(Long receiverId) {
        ThrowUtils.throwIf(receiverId == null, ErrorCode.PARAMS_ERROR, "receiverId 不能为空");
        QueryWrapper<EthanNotification> wrapper = new QueryWrapper<>();
        wrapper.eq("is_delete", 0);
        wrapper.eq("receiver_id", receiverId);
        wrapper.eq("is_read", 0);
        return this.count(wrapper);
    }

    @Override
    public NotificationPublishResponse publish(NotificationPublishRequest publishRequest) {
        ThrowUtils.throwIf(publishRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StringUtils.isBlank(publishRequest.getTitle()), ErrorCode.PARAMS_ERROR, "title 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(publishRequest.getContent()), ErrorCode.PARAMS_ERROR, "content 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(publishRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不能为空");
        ThrowUtils.throwIf(!TYPE_SET.contains(publishRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不合法");

        List<Long> receiverIds = normalizeReceivers(publishRequest.getReceiverIds());
        ThrowUtils.throwIf(receiverIds.isEmpty(), ErrorCode.PARAMS_ERROR, "receiverIds 不能为空");

        long noticeId = generateNoticeId();
        java.util.Date publishTime = parsePublishTime(publishRequest.getPublishTime());

        List<EthanNotification> batch = new ArrayList<>();
        for (Long receiverId : receiverIds) {
            EthanNotification notification = new EthanNotification();
            notification.setNoticeId(noticeId);
            notification.setTitle(publishRequest.getTitle());
            notification.setContent(publishRequest.getContent());
            notification.setType(publishRequest.getType());
            notification.setEventId(publishRequest.getEventId());
            notification.setSenderId(publishRequest.getSenderId());
            notification.setReceiverId(receiverId);
            notification.setIsRead(0);
            notification.setPublishTime(publishTime);
            batch.add(notification);
        }
        boolean saved = this.saveBatch(batch);
        ThrowUtils.throwIf(!saved, ErrorCode.OPERATION_ERROR, "发布通知失败");

        NotificationPublishResponse response = new NotificationPublishResponse();
        response.setNoticeId(noticeId);
        response.setTotalReceivers(batch.size());
        return response;
    }

    @Override
    public Boolean updateByNoticeId(NotificationUpdateRequest updateRequest) {
        ThrowUtils.throwIf(updateRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(updateRequest.getNoticeId() == null, ErrorCode.PARAMS_ERROR, "noticeId 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(updateRequest.getTitle()), ErrorCode.PARAMS_ERROR, "title 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(updateRequest.getContent()), ErrorCode.PARAMS_ERROR, "content 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(updateRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不能为空");
        ThrowUtils.throwIf(!TYPE_SET.contains(updateRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不合法");

        UpdateWrapper<EthanNotification> wrapper = new UpdateWrapper<>();
        wrapper.eq("is_delete", 0);
        wrapper.eq("notice_id", updateRequest.getNoticeId());
        wrapper.set("title", updateRequest.getTitle());
        wrapper.set("content", updateRequest.getContent());
        wrapper.set("type", updateRequest.getType());
        wrapper.set("event_id", updateRequest.getEventId());
        wrapper.set("publish_time", parsePublishTime(updateRequest.getPublishTime()));
        boolean updated = this.update(wrapper);
        ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "更新通知失败");
        return true;
    }

    @Override
    public Boolean deleteByNoticeId(NotificationDeleteRequest deleteRequest) {
        ThrowUtils.throwIf(deleteRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(deleteRequest.getNoticeId() == null, ErrorCode.PARAMS_ERROR, "noticeId 不能为空");
        UpdateWrapper<EthanNotification> wrapper = new UpdateWrapper<>();
        wrapper.eq("is_delete", 0);
        wrapper.eq("notice_id", deleteRequest.getNoticeId());
        wrapper.set("is_delete", 1);
        boolean updated = this.update(wrapper);
        ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "删除通知失败");
        return true;
    }

    private EthanNotificationVO toVO(EthanNotification notification) {
        EthanNotificationVO vo = new EthanNotificationVO();
        vo.setId(notification.getId() == null ? null : String.valueOf(notification.getId()));
        vo.setNoticeId(notification.getNoticeId() == null ? null : String.valueOf(notification.getNoticeId()));
        vo.setTitle(notification.getTitle());
        vo.setContent(notification.getContent());
        vo.setType(notification.getType());
        vo.setEventId(notification.getEventId() == null ? null : String.valueOf(notification.getEventId()));
        vo.setSenderId(notification.getSenderId() == null ? null : String.valueOf(notification.getSenderId()));
        vo.setReceiverId(notification.getReceiverId() == null ? null : String.valueOf(notification.getReceiverId()));
        vo.setIsRead(notification.getIsRead());
        if (notification.getPublishTime() != null) {
            vo.setPublishTime(notification.getPublishTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                    .format(DATETIME_FORMATTER));
        }
        if (notification.getReadTime() != null) {
            vo.setReadTime(notification.getReadTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                    .format(DATETIME_FORMATTER));
        }
        if (notification.getCreateTime() != null) {
            vo.setCreateTime(notification.getCreateTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                    .format(DATETIME_FORMATTER));
        }
        return vo;
    }

    private List<Long> normalizeReceivers(List<Long> receiverIds) {
        if (receiverIds != null && !receiverIds.isEmpty()) {
            return receiverIds.stream().filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        }
        QueryWrapper<EthanUser> wrapper = new QueryWrapper<>();
        wrapper.eq("is_delete", 0);
        wrapper.eq("status", 1);
        wrapper.select("id");
        List<EthanUser> users = ethanUserMapper.selectList(wrapper);
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        return users.stream().map(EthanUser::getId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
    }

    private java.util.Date parsePublishTime(String publishTime) {
        LocalDateTime time;
        if (StringUtils.isBlank(publishTime)) {
            time = LocalDateTime.now();
        } else {
            try {
                time = LocalDateTime.parse(publishTime, DATETIME_FORMATTER);
            } catch (Exception e) {
                throw new com.yupi.springbootinit.exception.BusinessException(ErrorCode.PARAMS_ERROR, "publishTime 格式必须为 yyyy-MM-dd HH:mm:ss");
            }
        }
        return java.util.Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static long generateNoticeId() {
        long millis = System.currentTimeMillis();
        int salt = (int) (Math.random() * 1000);
        return millis * 1000 + salt;
    }
}
