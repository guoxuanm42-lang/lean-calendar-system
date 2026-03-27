package com.yupi.springbootinit.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.ThrowUtils;
import com.yupi.springbootinit.mapper.EthanEventMapper;
import com.yupi.springbootinit.model.dto.lean.EventAddRequest;
import com.yupi.springbootinit.model.dto.lean.EventUpdateRequest;
import com.yupi.springbootinit.model.entity.lean.EthanEvent;
import com.yupi.springbootinit.model.vo.lean.EthanEventStatsVO;
import com.yupi.springbootinit.model.vo.lean.EthanEventVO;
import com.yupi.springbootinit.model.vo.lean.EthanKanbanVO;
import com.yupi.springbootinit.model.vo.lean.EthanTimelineDayVO;
import com.yupi.springbootinit.service.EthanEventService;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 精益日历活动服务实现
 *
 * @author Ethan
 */
@Service
public class EthanEventServiceImpl extends ServiceImpl<EthanEventMapper, EthanEvent> implements EthanEventService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final Set<String> TYPE_SET;
    private static final Set<String> PRIORITY_SET;
    private static final Set<String> STATUS_SET;

    static {
        Set<String> typeSet = new HashSet<>();
        typeSet.add("training");
        typeSet.add("kaizen");
        typeSet.add("audit");
        typeSet.add("project");
        TYPE_SET = Collections.unmodifiableSet(typeSet);

        Set<String> prioritySet = new HashSet<>();
        prioritySet.add("high");
        prioritySet.add("medium");
        prioritySet.add("low");
        PRIORITY_SET = Collections.unmodifiableSet(prioritySet);

        Set<String> statusSet = new HashSet<>();
        statusSet.add("planned");
        statusSet.add("ongoing");
        statusSet.add("review");
        statusSet.add("completed");
        STATUS_SET = Collections.unmodifiableSet(statusSet);
    }

    @Override
    public Long addEvent(EventAddRequest eventAddRequest) {
        ThrowUtils.throwIf(eventAddRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StringUtils.isBlank(eventAddRequest.getTitle()), ErrorCode.PARAMS_ERROR, "title 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(eventAddRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不能为空");
        ThrowUtils.throwIf(!TYPE_SET.contains(eventAddRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不合法");
        ThrowUtils.throwIf(StringUtils.isBlank(eventAddRequest.getStartDate()), ErrorCode.PARAMS_ERROR, "startDate 不能为空");
        if (StringUtils.isNotBlank(eventAddRequest.getEndDate())) {
            LocalDate start = parseDate(eventAddRequest.getStartDate());
            LocalDate end = parseDate(eventAddRequest.getEndDate());
            ThrowUtils.throwIf(end.isBefore(start), ErrorCode.PARAMS_ERROR, "endDate 不能早于 startDate");
        }
        if (StringUtils.isNotBlank(eventAddRequest.getPriority())) {
            ThrowUtils.throwIf(!PRIORITY_SET.contains(eventAddRequest.getPriority()), ErrorCode.PARAMS_ERROR, "priority 不合法");
        }
        if (StringUtils.isNotBlank(eventAddRequest.getStatus())) {
            ThrowUtils.throwIf(!STATUS_SET.contains(eventAddRequest.getStatus()), ErrorCode.PARAMS_ERROR, "status 不合法");
        }

        EthanEvent event = new EthanEvent();
        event.setTitle(eventAddRequest.getTitle());
        event.setType(eventAddRequest.getType());
        event.setDeptId(eventAddRequest.getDeptId());
        event.setStartDate(Date.valueOf(parseDate(eventAddRequest.getStartDate())));
        if (StringUtils.isNotBlank(eventAddRequest.getEndDate())) {
            event.setEndDate(Date.valueOf(parseDate(eventAddRequest.getEndDate())));
        }
        event.setPriority(StringUtils.defaultIfBlank(eventAddRequest.getPriority(), "medium"));
        event.setStatus(StringUtils.defaultIfBlank(eventAddRequest.getStatus(), "planned"));
        event.setDescription(eventAddRequest.getDescription());
        event.setParticipants(formatParticipants(eventAddRequest.getParticipants()));
        event.setCreatorId(eventAddRequest.getCreatorId());
        boolean saved = this.save(event);
        ThrowUtils.throwIf(!saved, ErrorCode.OPERATION_ERROR, "创建活动失败");
        return event.getId();
    }

    @Override
    public Boolean updateEvent(EventUpdateRequest eventUpdateRequest) {
        ThrowUtils.throwIf(eventUpdateRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(eventUpdateRequest.getId() == null, ErrorCode.PARAMS_ERROR, "id 不能为空");

        EthanEvent event = this.getById(eventUpdateRequest.getId());
        ThrowUtils.throwIf(event == null || (event.getIsDelete() != null && event.getIsDelete() == 1),
                ErrorCode.NOT_FOUND_ERROR, "活动不存在");

        ThrowUtils.throwIf(StringUtils.isBlank(eventUpdateRequest.getTitle()), ErrorCode.PARAMS_ERROR, "title 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(eventUpdateRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不能为空");
        ThrowUtils.throwIf(!TYPE_SET.contains(eventUpdateRequest.getType()), ErrorCode.PARAMS_ERROR, "type 不合法");
        ThrowUtils.throwIf(StringUtils.isBlank(eventUpdateRequest.getStartDate()), ErrorCode.PARAMS_ERROR, "startDate 不能为空");
        if (StringUtils.isNotBlank(eventUpdateRequest.getEndDate())) {
            LocalDate start = parseDate(eventUpdateRequest.getStartDate());
            LocalDate end = parseDate(eventUpdateRequest.getEndDate());
            ThrowUtils.throwIf(end.isBefore(start), ErrorCode.PARAMS_ERROR, "endDate 不能早于 startDate");
        }
        if (StringUtils.isNotBlank(eventUpdateRequest.getPriority())) {
            ThrowUtils.throwIf(!PRIORITY_SET.contains(eventUpdateRequest.getPriority()), ErrorCode.PARAMS_ERROR, "priority 不合法");
        }
        if (StringUtils.isNotBlank(eventUpdateRequest.getStatus())) {
            ThrowUtils.throwIf(!STATUS_SET.contains(eventUpdateRequest.getStatus()), ErrorCode.PARAMS_ERROR, "status 不合法");
        }

        event.setTitle(eventUpdateRequest.getTitle());
        event.setType(eventUpdateRequest.getType());
        event.setDeptId(eventUpdateRequest.getDeptId());
        event.setStartDate(Date.valueOf(parseDate(eventUpdateRequest.getStartDate())));
        if (StringUtils.isNotBlank(eventUpdateRequest.getEndDate())) {
            event.setEndDate(Date.valueOf(parseDate(eventUpdateRequest.getEndDate())));
        } else {
            event.setEndDate(null);
        }
        event.setPriority(StringUtils.defaultIfBlank(eventUpdateRequest.getPriority(), "medium"));
        event.setStatus(StringUtils.defaultIfBlank(eventUpdateRequest.getStatus(), "planned"));
        event.setDescription(eventUpdateRequest.getDescription());
        event.setParticipants(formatParticipants(eventUpdateRequest.getParticipants()));
        if (event.getCreatorId() == null && eventUpdateRequest.getCreatorId() != null) {
            event.setCreatorId(eventUpdateRequest.getCreatorId());
        }
        boolean updated = this.updateById(event);
        ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "更新活动失败");
        return true;
    }

    @Override
    public Boolean deleteEvent(Long eventId) {
        ThrowUtils.throwIf(eventId == null, ErrorCode.PARAMS_ERROR, "id 不能为空");
        EthanEvent event = this.getById(eventId);
        ThrowUtils.throwIf(event == null || (event.getIsDelete() != null && event.getIsDelete() == 1),
                ErrorCode.NOT_FOUND_ERROR, "活动不存在");
        boolean removed = this.removeById(eventId);
        ThrowUtils.throwIf(!removed, ErrorCode.OPERATION_ERROR, "删除活动失败");
        return true;
    }

    @Override
    public List<EthanEventVO> listEvents(String month, Long deptId, String type, String status, String priority) {
        List<EthanEvent> list = listEventEntities(month, deptId, type, status, priority);
        return list.stream().map(this::toEventVO).collect(Collectors.toList());
    }

    @Override
    public List<EthanEventVO> listEventsByRange(String rangeStart, String rangeEnd, Long deptId, List<String> type,
                                                List<String> status, List<String> priority) {
        ThrowUtils.throwIf(StringUtils.isBlank(rangeStart), ErrorCode.PARAMS_ERROR, "rangeStart 不能为空");
        ThrowUtils.throwIf(StringUtils.isBlank(rangeEnd), ErrorCode.PARAMS_ERROR, "rangeEnd 不能为空");
        LocalDate start = parseDate(rangeStart);
        LocalDate end = parseDate(rangeEnd);
        ThrowUtils.throwIf(end.isBefore(start), ErrorCode.PARAMS_ERROR, "rangeEnd 不能早于 rangeStart");
        List<EthanEvent> list = listEventEntitiesByRange(start, end, deptId, type, status, priority);
        return list.stream().map(this::toEventVO).collect(Collectors.toList());
    }

    @Override
    public EthanEventStatsVO getMonthStats(String month) {
        List<EthanEvent> list = listEventEntities(month, null, null, null, null);
        int training = 0;
        int kaizen = 0;
        int audit = 0;
        int project = 0;
        Set<Long> deptIdSet = new HashSet<>();
        for (EthanEvent event : list) {
            if (event.getDeptId() != null) {
                deptIdSet.add(event.getDeptId());
            }
            if ("training".equals(event.getType())) {
                training++;
            } else if ("kaizen".equals(event.getType())) {
                kaizen++;
            } else if ("audit".equals(event.getType())) {
                audit++;
            } else if ("project".equals(event.getType())) {
                project++;
            }
        }
        EthanEventStatsVO statsVO = new EthanEventStatsVO();
        statsVO.setTotal(list.size());
        statsVO.setTrainingCount(training);
        statsVO.setKaizenCount(kaizen);
        statsVO.setAuditCount(audit);
        statsVO.setProjectCount(project);
        statsVO.setDeptCount(deptIdSet.size());
        return statsVO;
    }

    @Override
    public EthanKanbanVO getMonthKanban(String month) {
        List<EthanEventVO> events = listEvents(month, null, null, null, null);
        Map<String, List<EthanEventVO>> grouped = new LinkedHashMap<>();
        grouped.put("planned", new ArrayList<>());
        grouped.put("ongoing", new ArrayList<>());
        grouped.put("review", new ArrayList<>());
        grouped.put("completed", new ArrayList<>());
        for (EthanEventVO event : events) {
            if (event.getStatus() != null && grouped.containsKey(event.getStatus())) {
                grouped.get(event.getStatus()).add(event);
            }
        }
        EthanKanbanVO vo = new EthanKanbanVO();
        vo.setPlanned(grouped.get("planned"));
        vo.setOngoing(grouped.get("ongoing"));
        vo.setReview(grouped.get("review"));
        vo.setCompleted(grouped.get("completed"));
        return vo;
    }

    @Override
    public List<EthanTimelineDayVO> getMonthTimeline(String month) {
        List<EthanEvent> list = listEventEntities(month, null, null, null, null);
        Map<String, List<EthanEventVO>> grouped = new TreeMap<>();
        for (EthanEvent event : list) {
            String date = formatDate(event.getStartDate());
            grouped.computeIfAbsent(date, k -> new ArrayList<>()).add(toEventVO(event));
        }
        List<EthanTimelineDayVO> result = new ArrayList<>();
        for (Map.Entry<String, List<EthanEventVO>> entry : grouped.entrySet()) {
            EthanTimelineDayVO dayVO = new EthanTimelineDayVO();
            dayVO.setDate(entry.getKey());
            dayVO.setEvents(entry.getValue());
            result.add(dayVO);
        }
        return result;
    }

    private List<EthanEvent> listEventEntities(String month, Long deptId, String type, String status, String priority) {
        ThrowUtils.throwIf(StringUtils.isBlank(month), ErrorCode.PARAMS_ERROR, "month 不能为空");
        YearMonth yearMonth = parseMonth(month);
        LocalDate monthStart = yearMonth.atDay(1);
        LocalDate monthEnd = yearMonth.atEndOfMonth();
        return listEventEntitiesByRange(monthStart, monthEnd, deptId,
                StringUtils.isBlank(type) ? null : Collections.singletonList(type),
                StringUtils.isBlank(status) ? null : Collections.singletonList(status),
                StringUtils.isBlank(priority) ? null : Collections.singletonList(priority));
    }

    private List<EthanEvent> listEventEntitiesByRange(LocalDate rangeStart, LocalDate rangeEnd, Long deptId,
                                                      List<String> type, List<String> status, List<String> priority) {
        Date startDate = Date.valueOf(rangeStart);
        Date endDate = Date.valueOf(rangeEnd);
        QueryWrapper<EthanEvent> wrapper = new QueryWrapper<>();
        wrapper.eq("is_delete", 0);
        wrapper.le("start_date", endDate);
        wrapper.and(w -> w.isNull("end_date").or().ge("end_date", startDate));
        if (deptId != null) {
            wrapper.eq("dept_id", deptId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.in("type", type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.in("status", status);
        }
        if (priority != null && !priority.isEmpty()) {
            wrapper.in("priority", priority);
        }
        wrapper.orderByAsc("start_date");
        return this.list(wrapper);
    }

    private EthanEventVO toEventVO(EthanEvent event) {
        EthanEventVO vo = new EthanEventVO();
        vo.setId(event.getId() == null ? null : String.valueOf(event.getId()));
        vo.setTitle(event.getTitle());
        vo.setType(event.getType());
        vo.setDeptId(event.getDeptId() == null ? null : String.valueOf(event.getDeptId()));
        vo.setStartDate(formatDate(event.getStartDate()));
        vo.setEndDate(formatDate(event.getEndDate()));
        vo.setPriority(event.getPriority());
        vo.setStatus(event.getStatus());
        vo.setDescription(event.getDescription());
        vo.setCreatorId(event.getCreatorId() == null ? null : String.valueOf(event.getCreatorId()));
        vo.setParticipants(parseParticipants(event.getParticipants()));
        return vo;
    }

    private static String formatParticipants(List<String> participants) {
        if (participants == null || participants.isEmpty()) {
            return null;
        }
        return JSONUtil.toJsonStr(participants);
    }

    private static List<String> parseParticipants(String participants) {
        if (StringUtils.isBlank(participants)) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.toList(participants, String.class);
        } catch (Exception e) {
            String[] items = participants.split(",");
            List<String> result = new ArrayList<>();
            for (String item : items) {
                if (StringUtils.isNotBlank(item)) {
                    result.add(item.trim());
                }
            }
            return result;
        }
    }

    private static YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (Exception e) {
            throw new com.yupi.springbootinit.exception.BusinessException(ErrorCode.PARAMS_ERROR, "month 格式必须为 YYYY-MM");
        }
    }

    private static LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date, DATE_FORMATTER);
        } catch (Exception e) {
            throw new com.yupi.springbootinit.exception.BusinessException(ErrorCode.PARAMS_ERROR, "日期格式必须为 YYYY-MM-DD");
        }
    }

    private static String formatDate(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(DATE_FORMATTER);
    }
}
