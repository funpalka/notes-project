package ru.yandex.notes_service.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class NoteServiceLoggingAspect {

    @Around("execution(* ru.yandex.notes_service.service.NoteService.*(..))")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {

        String traceId = MDC.get("traceId");
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();

        } finally {
            long end = System.nanoTime();
            long executionTime = (end - start)/1_000_000;
            log.info(
                    "Method: {}, execution time: {} ms, traceId: {}",
                    joinPoint.getSignature().getName(),
                    executionTime,
                    traceId
            );
        }
    }

}