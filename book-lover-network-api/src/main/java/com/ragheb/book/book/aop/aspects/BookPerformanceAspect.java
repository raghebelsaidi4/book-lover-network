package com.ragheb.book.book.aop.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class BookPerformanceAspect {

    private static final long SLOW_METHOD_THRESHOLD = 500;

    @Around("execution(* com.ragheb.book.book.BookService.*(..))")
    public Object measureExecutionTime(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        String methodName =
                joinPoint.getSignature().getName();

        long startTime = System.nanoTime();

        try {
            return joinPoint.proceed();

        } finally {

            long executionTime =
                    (System.nanoTime() - startTime) / 1_000_000;

            if (executionTime >= SLOW_METHOD_THRESHOLD) {

                log.warn(
                        "Slow BookService method detected: {} took {} ms",
                        methodName,
                        executionTime
                );

            } else {

                log.info(
                        "BookService method {} executed in {} ms",
                        methodName,
                        executionTime
                );
            }
        }
    }
}
