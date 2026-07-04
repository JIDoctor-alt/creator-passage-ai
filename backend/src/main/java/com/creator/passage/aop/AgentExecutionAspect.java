package com.creator.passage.aop;

import com.creator.passage.annotation.AgentExecution;
import com.creator.passage.context.AgentLogContext;
import com.creator.passage.model.entity.AgentLog;
import com.creator.passage.model.enums.AgentLogStatusEnum;
import com.creator.passage.service.AgentLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AgentExecutionAspect {

    private static final int MAX_TEXT_LENGTH = 2000;

    private final AgentLogService agentLogService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(agentExecution)")
    public Object logExecution(ProceedingJoinPoint joinPoint, AgentExecution agentExecution) throws Throwable {
        String agentName = agentExecution.agentName();
        long start = System.currentTimeMillis();
        String input = serializeArgs(joinPoint.getArgs());

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;
            log.info("[Agent] {} completed in {}ms", agentName, duration);
            persistLog(agentName, input, serializeResult(result), duration, AgentLogStatusEnum.SUCCESS, null);
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("[Agent] {} failed in {}ms: {}", agentName, duration, ex.getMessage());
            persistLog(agentName, input, null, duration, AgentLogStatusEnum.FAILED, truncate(ex.getMessage(), 512));
            throw ex;
        }
    }

    private void persistLog(
            String agentName,
            String input,
            String output,
            long durationMs,
            AgentLogStatusEnum status,
            String errorMessage) {
        try {
            AgentLog agentLog = AgentLog.builder()
                    .articleId(AgentLogContext.getArticleId())
                    .agentName(agentName)
                    .input(input)
                    .output(output)
                    .durationMs(durationMs)
                    .status(status.getValue())
                    .errorMessage(errorMessage)
                    .createTime(LocalDateTime.now())
                    .build();
            agentLogService.save(agentLog);
        } catch (Exception e) {
            log.warn("Failed to persist agent log for {}: {}", agentName, e.getMessage());
        }
    }

    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        Object[] sanitized = Arrays.stream(args)
                .map(this::sanitizeArg)
                .toArray();
        try {
            return truncate(objectMapper.writeValueAsString(sanitized), MAX_TEXT_LENGTH);
        } catch (Exception e) {
            return truncate(Arrays.toString(sanitized), MAX_TEXT_LENGTH);
        }
    }

    private Object sanitizeArg(Object arg) {
        if (arg instanceof SseEmitter) {
            return "[SseEmitter]";
        }
        return arg;
    }

    private String serializeResult(Object result) {
        if (result == null) {
            return null;
        }
        try {
            return truncate(objectMapper.writeValueAsString(result), MAX_TEXT_LENGTH);
        } catch (Exception e) {
            return truncate(String.valueOf(result), MAX_TEXT_LENGTH);
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
}
