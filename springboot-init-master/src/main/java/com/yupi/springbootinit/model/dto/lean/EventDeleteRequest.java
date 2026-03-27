package com.yupi.springbootinit.model.dto.lean;

import java.io.Serializable;
import lombok.Data;

/**
 * 删除活动请求
 *
 * @author Ethan
 */
@Data
public class EventDeleteRequest implements Serializable {

    private Long id;

    private Long operatorId;

    private static final long serialVersionUID = 1L;
}

