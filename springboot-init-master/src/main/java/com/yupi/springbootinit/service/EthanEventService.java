package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.dto.lean.EventAddRequest;
import com.yupi.springbootinit.model.dto.lean.EventUpdateRequest;
import com.yupi.springbootinit.model.entity.lean.EthanEvent;
import com.yupi.springbootinit.model.vo.lean.EthanEventStatsVO;
import com.yupi.springbootinit.model.vo.lean.EthanEventVO;
import com.yupi.springbootinit.model.vo.lean.EthanKanbanVO;
import com.yupi.springbootinit.model.vo.lean.EthanTimelineDayVO;
import java.util.List;

/**
 * 精益日历活动服务
 *
 * @author Ethan
 */
public interface EthanEventService extends IService<EthanEvent> {

    Long addEvent(EventAddRequest eventAddRequest);

    Boolean updateEvent(EventUpdateRequest eventUpdateRequest);

    Boolean deleteEvent(Long eventId);

    List<EthanEventVO> listEvents(String month, Long deptId, String type, String status, String priority);

    List<EthanEventVO> listEventsByRange(String rangeStart, String rangeEnd, Long deptId, List<String> type,
                                         List<String> status, List<String> priority);

    EthanEventStatsVO getMonthStats(String month);

    EthanKanbanVO getMonthKanban(String month);

    List<EthanTimelineDayVO> getMonthTimeline(String month);
}
