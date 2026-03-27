package com.yupi.springbootinit.model.vo.lean;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 活动返回对象
 *
 * @author Ethan
 */
@Data
public class EthanEventVO implements Serializable {

    private String id;

    private String title;

    private String type;

    private String deptId;

    private String startDate;

    private String endDate;

    private String priority;

    private String status;

    private String description;

    private String creatorId;

    private List<String> participants;

    private static final long serialVersionUID = 1L;
}
