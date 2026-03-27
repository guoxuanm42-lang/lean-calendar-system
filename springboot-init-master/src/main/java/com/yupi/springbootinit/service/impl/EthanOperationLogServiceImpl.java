package com.yupi.springbootinit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.mapper.EthanOperationLogMapper;
import com.yupi.springbootinit.model.entity.lean.EthanOperationLog;
import com.yupi.springbootinit.service.EthanOperationLogService;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 *
 * @author Ethan
 */
@Service
public class EthanOperationLogServiceImpl extends ServiceImpl<EthanOperationLogMapper, EthanOperationLog>
        implements EthanOperationLogService {

    @Override
    public void addLog(Long userId, String operation, String method, String ip) {
        EthanOperationLog log = new EthanOperationLog();
        log.setUserId(userId == null ? 0L : userId);
        log.setOperation(operation);
        log.setMethod(method);
        log.setIp(ip);
        this.save(log);
    }
}
