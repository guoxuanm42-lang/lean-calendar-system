package com.yupi.springbootinit.controller;

import com.alibaba.excel.EasyExcel;
import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.lean.EventAddRequest;
import com.yupi.springbootinit.model.dto.lean.EventDeleteRequest;
import com.yupi.springbootinit.model.dto.lean.EventUpdateRequest;
import com.yupi.springbootinit.model.entity.lean.EthanDepartment;
import com.yupi.springbootinit.model.vo.lean.EthanEventStatsVO;
import com.yupi.springbootinit.model.vo.lean.EthanEventVO;
import com.yupi.springbootinit.service.EthanDepartmentService;
import com.yupi.springbootinit.service.EthanEventService;
import com.yupi.springbootinit.service.EthanOperationLogService;
import com.yupi.springbootinit.utils.NetUtils;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 精益日历活动接口
 *
 * @author Ethan
 */
@RestController
@RequestMapping("/events")
public class EthanEventController {

    @Resource
    private EthanEventService ethanEventService;

    @Resource
    private EthanOperationLogService ethanOperationLogService;

    @Resource
    private EthanDepartmentService ethanDepartmentService;

    @GetMapping
    public BaseResponse<List<EthanEventVO>> listEvents(@RequestParam String month,
                                                       @RequestParam(required = false) Long deptId,
                                                       @RequestParam(required = false) String type,
                                                       @RequestParam(required = false) String status,
                                                       @RequestParam(required = false) String priority) {
        return ResultUtils.success(ethanEventService.listEvents(month, deptId, type, status, priority));
    }

    /**
     * 新增活动接口。
     *
     * <p>用途：前端提交新建活动表单，后端校验并落库，返回新活动 id。</p>
     *
     * @param eventAddRequest 新建活动请求体（包含标题、类型、部门、日期、优先级、状态、描述等）
     * @param request Http 请求对象（用于获取请求方法、路径与客户端 IP 记录日志）
     * @return 统一返回结构，data 为新创建活动 id
     */
    @PostMapping
    public BaseResponse<Long> addEvent(@RequestBody EventAddRequest eventAddRequest, HttpServletRequest request) {
        Long id = ethanEventService.addEvent(eventAddRequest);
        if (eventAddRequest != null && eventAddRequest.getCreatorId() != null) {
            ethanOperationLogService.addLog(eventAddRequest.getCreatorId(), "创建活动",
                    request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        }
        return ResultUtils.success(id);
    }

    /**
     * 更新活动接口。
     *
     * <p>用途：前端提交编辑活动表单，后端校验并更新活动信息。</p>
     *
     * @param eventUpdateRequest 更新活动请求体（包含活动 id 及可编辑字段）
     * @param request Http 请求对象（用于获取请求方法、路径与客户端 IP 记录日志）
     * @return 统一返回结构，data 为是否更新成功
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> updateEvent(@RequestBody EventUpdateRequest eventUpdateRequest, HttpServletRequest request) {
        Boolean updated = ethanEventService.updateEvent(eventUpdateRequest);
        if (eventUpdateRequest != null && eventUpdateRequest.getCreatorId() != null) {
            ethanOperationLogService.addLog(eventUpdateRequest.getCreatorId(), "更新活动",
                    request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        }
        return ResultUtils.success(updated);
    }

    /**
     * 删除活动接口（逻辑删除）。
     *
     * <p>用途：前端触发删除按钮，后端将活动标记为已删除。</p>
     *
     * @param deleteRequest 删除请求体（包含活动 id 与操作者 id）
     * @param request Http 请求对象（用于获取请求方法、路径与客户端 IP 记录日志）
     * @return 统一返回结构，data 为是否删除成功
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteEvent(@RequestBody EventDeleteRequest deleteRequest, HttpServletRequest request) {
        Boolean deleted = ethanEventService.deleteEvent(deleteRequest == null ? null : deleteRequest.getId());
        if (deleteRequest != null && deleteRequest.getOperatorId() != null) {
            ethanOperationLogService.addLog(deleteRequest.getOperatorId(), "删除活动",
                    request.getMethod() + " " + request.getRequestURI(), NetUtils.getIpAddress(request));
        }
        return ResultUtils.success(deleted);
    }

    /**
     * 导出活动明细（Excel）。
     *
     * <p>用途：导出“用户当前看到/筛选出来”的活动明细清单，用于线下汇总、归档、流转审批。</p>
     *
     * <p>请求参数说明：rangeStart / rangeEnd 为导出时间范围（YYYY-MM-DD）；deptId、type、status、priority
     * 为可选筛选条件，可重复传参实现多选。</p>
     *
     * <p>返回结构说明：直接返回 Excel 文件（.xlsx）二进制流。</p>
     *
     * @param rangeStart 导出开始日期（YYYY-MM-DD）
     * @param rangeEnd 导出结束日期（YYYY-MM-DD）
     * @param deptId 部门 id（可选）
     * @param type 活动类型（可选，可重复）
     * @param status 活动状态（可选，可重复）
     * @param priority 活动优先级（可选，可重复）
     * @param response Http 响应对象（用于写入 Excel 文件流）
     * @throws IOException 写入响应流失败时抛出
     */
    @GetMapping("/export")
    public void exportEvents(@RequestParam String rangeStart,
                             @RequestParam String rangeEnd,
                             @RequestParam(required = false) Long deptId,
                             @RequestParam(required = false) List<String> type,
                             @RequestParam(required = false) List<String> status,
                             @RequestParam(required = false) List<String> priority,
                             HttpServletResponse response) throws IOException {
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(rangeStart);
            end = LocalDate.parse(rangeEnd);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "日期格式必须为 YYYY-MM-DD");
        }
        if (end.isBefore(start)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "rangeEnd 不能早于 rangeStart");
        }

        List<EthanEventVO> events = ethanEventService.listEventsByRange(rangeStart, rangeEnd, deptId, type, status, priority);
        Map<String, String> deptNameMap = buildDeptNameMap(events);

        List<List<String>> head = Arrays.asList(
                Arrays.asList("活动ID"),
                Arrays.asList("标题"),
                Arrays.asList("类型"),
                Arrays.asList("部门"),
                Arrays.asList("开始日期"),
                Arrays.asList("结束日期"),
                Arrays.asList("优先级"),
                Arrays.asList("状态"),
                Arrays.asList("描述"),
                Arrays.asList("参与人员"),
                Arrays.asList("创建人ID")
        );

        List<List<Object>> data = new ArrayList<>();
        for (EthanEventVO event : events) {
            List<Object> row = new ArrayList<>();
            row.add(event.getId());
            row.add(event.getTitle());
            row.add(event.getType());
            row.add(deptNameMap.getOrDefault(event.getDeptId(), event.getDeptId()));
            row.add(event.getStartDate());
            row.add(event.getEndDate());
            row.add(event.getPriority());
            row.add(event.getStatus());
            row.add(event.getDescription());
            row.add(event.getParticipants() == null ? "" : String.join(",", event.getParticipants()));
            row.add(event.getCreatorId());
            data.add(row);
        }

        String fileName = "精益日历_活动明细_" + rangeStart + "_" + rangeEnd + ".xlsx";
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
        EasyExcel.write(response.getOutputStream()).head(head).sheet("活动明细").doWrite(data);
    }

    @GetMapping("/stats")
    public BaseResponse<EthanEventStatsVO> getStats(@RequestParam String month) {
        return ResultUtils.success(ethanEventService.getMonthStats(month));
    }

    private Map<String, String> buildDeptNameMap(List<EthanEventVO> events) {
        Set<Long> deptIds = new HashSet<>();
        for (EthanEventVO event : events) {
            if (event.getDeptId() != null) {
                try {
                    deptIds.add(Long.parseLong(event.getDeptId()));
                } catch (Exception ignored) {
                }
            }
        }
        if (deptIds.isEmpty()) {
            return new HashMap<>();
        }
        List<EthanDepartment> depts = ethanDepartmentService.listByIds(deptIds);
        Map<String, String> map = new HashMap<>();
        for (EthanDepartment dept : depts) {
            if (dept != null && dept.getId() != null) {
                map.put(String.valueOf(dept.getId()), dept.getName());
            }
        }
        return map;
    }
}
