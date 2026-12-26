package com.ragheb.book.aop.aspect;

import com.ragheb.book.aop.annotation.TrackExecutionTime;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ExecutionTimeAspect {

    @Around("@annotation(trackExecutionTime)")
    public Object trackExecutionTime(
            ProceedingJoinPoint joinPoint,
            TrackExecutionTime trackExecutionTime
    ) throws Throwable {

        long startTime = System.nanoTime();

        try {
            Object result = joinPoint.proceed();

            long executionTime = (System.nanoTime() - startTime) / 1_000_000;

            log.info(
                    "{} executed successfully in {} ms",
                    joinPoint.getSignature().toShortString(),
                    executionTime
            );

            return result;

        } catch (Throwable exception) {

            long executionTime = (System.nanoTime() - startTime) / 1_000_000;

            log.error(
                    "{} failed after {} ms",
                    joinPoint.getSignature().toShortString(),
                    executionTime,
                    exception
            );

            throw exception;
        }
    }
}