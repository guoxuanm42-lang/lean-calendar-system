package com.yupi.springbootinit.model.vo.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 月度活动统计返回对象
 *
 * @author Ethan
 */
@Data
public class EthanEventStatsVO implements Serializable {

    private Integer total;

    private Integer trainingCount;

    private Integer kaizenCount;

    private Integer auditCount;

    private Integer projectCount;

    private Integer deptCount;

    private static final long serialVersionUID = 1L;
}
