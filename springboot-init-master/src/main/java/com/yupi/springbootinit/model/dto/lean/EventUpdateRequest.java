package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 更新活动请求
 *
 * @author Ethan
 */
@Data
public class EventUpdateRequest implements Serializable {

    private Long id;

    private String title;

    private String type;

    private Long deptId;

    private String startDate;

    private String endDate;

    private String priority;

    private String status;

    private String description;

    private Long creatorId;

    private List<String> participants;

    private static final long serialVersionUID = 1L;
}

