package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.dto.lean.NotificationDeleteRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationPublishRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationPublishResponse;
import com.yupi.springbootinit.model.dto.lean.NotificationReadRequest;
import com.yupi.springbootinit.model.dto.lean.NotificationUpdateRequest;
import com.yupi.springbootinit.model.vo.lean.EthanNotificationVO;
import com.yupi.springbootinit.service.EthanNotificationService;
import com.yupi.springbootinit.service.EthanOperationLogService;
import com.yupi.springbootinit.utils.NetUtils;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通知接口
 *
 * @author Ethan
 */
@RestController
@RequestMapping("/notifications")
public class EthanNotificationController {

    @Resource
    private EthanNotificationService ethanNotificationService;

    @Resource
    private EthanOperationLogService ethanOperationLogService;

    @GetMapping
    public BaseResponse<List<EthanNotificationVO>> listNotifications(@RequestParam(required = false) Long receiverId,
                                                                     @RequestParam(required = false) Integer isRead) {
        return ResultUtils.success(ethanNotificationService.listNotifications(receiverId, isRead));
    }

    /**
     * 获取未读通知数量。
     *
     * <p>用途：用于右上角通知红点展示。</p>
     *
     * @param receiverId 接收人用户 id
     * @return 统一返回结构，data 为未读通知数量
     */
    @GetMapping("/unread/count")
    public BaseResponse<Long> getUnreadCount(@RequestParam Long receiverId) {
        return ResultUtils.success(ethanNotificationService.getUnreadCount(receiverId));
    }

    /**
     * 发布通知（生成通知中心可见记录）。
     *
     * <p>用途：管理员手工新增通知，后端根据接收范围生成每个用户可见的通知记录。</p>
     *
     * @param publishRequest 发布通知请求体（标题、内容、类型、接收人等）
     * @param request Http 请求对象（用于获取请求方法、路径与客户端 IP 记录日志）
     * @return 统一返回结构，data 为发布结果（noticeId 与接收人数）
     */
    @PostMapping
    public BaseResponse<NotificationPublishResponse> publish(@RequestBody NotificationPublishRequest publishRequest,
                                                             HttpServletRequest request) {
        NotificationPublishResponse response = ethanNotificationService.publish(publishRequest);
        if (publishRequest != null && publishRequest.getSenderId() != null) {
            ethanOperationLogService.addLog(publishRequest.getSenderId(), "发布通知",
                    request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        }
        return ResultUtils.success(response);
    }

    /**
     * 更新通知（按 noticeId 批量生效）。
     *
     * <p>用途：管理员修改通知内容，后端对同一次发布的所有通知记录统一更新。</p>
     *
     * @param updateRequest 更新通知请求体（noticeId 与更新字段）
     * @param request Http 请求对象（用于获取请求方法、路径与客户端 IP 记录日志）
     * @return 统一返回结构，data 为是否更新成功
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> update(@RequestBody NotificationUpdateRequest updateRequest, HttpServletRequest request) {
        Boolean updated = ethanNotificationService.updateByNoticeId(updateRequest);
        ethanOperationLogService.addLog(null, "更新通知",
                request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        return ResultUtils.success(updated);
    }

    /**
     * 删除通知（按 noticeId 批量逻辑删除）。
     *
     * <p>用途：管理员撤回/删除通知，后端对同一次发布的所有通知记录统一逻辑删除。</p>
     *
     * @param deleteRequest 删除通知请求体（noticeId 与操作者 id）
     * @param request Http 请求对象（用于获取请求方法、路径与客户端 IP 记录日志）
     * @return 统一返回结构，data 为是否删除成功
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> delete(@RequestBody NotificationDeleteRequest deleteRequest, HttpServletRequest request) {
        Boolean deleted = ethanNotificationService.deleteByNoticeId(deleteRequest);
        if (deleteRequest != null && deleteRequest.getOperatorId() != null) {
            ethanOperationLogService.addLog(deleteRequest.getOperatorId(), "删除通知",
                    request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        }
        return ResultUtils.success(deleted);
    }

    @PostMapping("/read")
    public BaseResponse<Boolean> markRead(@RequestBody NotificationReadRequest readRequest, HttpServletRequest request) {
        if (readRequest == null || readRequest.getNotificationId() == null) {
            return ResultUtils.success(false);
        }
        Boolean updated = ethanNotificationService.markRead(readRequest.getNotificationId());
        if (readRequest != null && readRequest.getNotificationId() != null) {
            ethanOperationLogService.addLog(null, "标记通知已读",
                    request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        }
        return ResultUtils.success(updated);
    }
}
