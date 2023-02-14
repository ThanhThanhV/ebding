package com.xdp.annotation;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

@Aspect
@Component
public class SwitchCompanyAspect {
    @Around(value = "@annotation(SwitchCompany)")
    public Object handle(ProceedingJoinPoint joinPoint) throws Throwable {
        Object obj = joinPoint.getThis(); // get the object
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod(); // get the origin method
//        Method target = obj.getClass().getMethod(delegate.value(), method.getParameterTypes()); // get the delegate method
//        return target.invoke(obj, joinPoint.getArgs()); // invoke the delegate method
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            if (args[0] instanceof Long) {
                args[0] = 1L;
            }
        }
//        return method.invoke(obj, args);
//        long start = System.currentTimeMillis();
        Object proceed = joinPoint.proceed();
//        long executionTime = System.currentTimeMillis() - start;
//        System.out.println(joinPoint.getSignature() + " executed in " + executionTime + "ms");
        return proceed;
    }
}
