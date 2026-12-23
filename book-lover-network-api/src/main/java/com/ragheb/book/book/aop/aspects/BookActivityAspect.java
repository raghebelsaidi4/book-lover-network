package com.ragheb.book.aop.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import com.ragheb.book.book.aop.annotations.TrackActivity;

@Aspect
@Component
@Slf4j
public class BookActivityAspect {

    @AfterReturning(
            pointcut = "@annotation(trackActivity)",
            returning = "result"
    )
    public void trackBookActivity(
            JoinPoint joinPoint,
            TrackActivity trackActivity,
            Object result
    ) {

        log.info(
                "Book Activity: {} | Method: {} | Result: {}",
                trackActivity.value(),
                joinPoint.getSignature().getName(),
                result
        );
    }
}
