package com.yupi.springbootinit.model.vo.lean;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 时间轴日期分组返回对象
 *
 * @author Ethan
 */
@Data
public class EthanTimelineDayVO implements Serializable {

    private String date;

    private List<EthanEventVO> events;

    private static final long serialVersionUID = 1L;
}
