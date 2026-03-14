package com.BankManagmentSystem.utils;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.BankManagmentSystem.controller..*(..))")
    public void logBefore(JoinPoint joinPoint) {

        logger.info("Method Started: {}",
                joinPoint.getSignature().toShortString());
    }

    @After("execution(* com.BankManagmentSystem.controller..*(..))")
    public void logAfter(JoinPoint joinPoint) {

        logger.info("Method Finished: {}",
                joinPoint.getSignature().toShortString());
    }
}