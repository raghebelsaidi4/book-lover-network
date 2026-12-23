package com.ragheb.book.book.aop.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class BookLoggingAspect {

    @Around("execution(* com.ragheb.book.book.BookService.*(..))")
    public Object logBookServiceMethods(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        String methodName =
                joinPoint.getSignature().getName();

        log.info("Starting BookService method: {}", methodName);

        try {
            Object result = joinPoint.proceed();

            log.info("Successfully completed BookService method: {}",
                    methodName);

            return result;

        } catch (Throwable exception) {

            log.error(
                    "Exception occurred in BookService method {}: {}",
                    methodName,
                    exception.getMessage()
            );

            throw exception;
        }
    }
}
