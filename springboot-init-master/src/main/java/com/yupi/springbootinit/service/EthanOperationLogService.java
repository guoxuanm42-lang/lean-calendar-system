package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.entity.lean.EthanOperationLog;

/**
 * 操作日志服务
 *
 * @author Ethan
 */
public interface EthanOperationLogService extends IService<EthanOperationLog> {

    void addLog(Long userId, String operation, String method, String ip);
}
