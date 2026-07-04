package com.creator.passage.service.impl;

import com.creator.passage.mapper.AgentLogMapper;
import com.creator.passage.model.entity.AgentLog;
import com.creator.passage.service.AgentLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AgentLogServiceImpl implements AgentLogService {

    private final AgentLogMapper agentLogMapper;

    @Override
    public void save(AgentLog agentLog) {
        agentLogMapper.insert(agentLog);
    }
}
