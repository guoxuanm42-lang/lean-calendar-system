package com.yupi.springbootinit.model.vo.lean;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 看板数据返回对象
 *
 * @author Ethan
 */
@Data
public class EthanKanbanVO implements Serializable {

    private List<EthanEventVO> planned;

    private List<EthanEventVO> ongoing;

    private List<EthanEventVO> review;

    private List<EthanEventVO> completed;

    private static final long serialVersionUID = 1L;
}
