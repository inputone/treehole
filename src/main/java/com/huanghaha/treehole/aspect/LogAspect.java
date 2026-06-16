package com.huanghaha.treehole.aspect;

import com.huanghaha.treehole.annotation.LogAnno;
import org.aspectj.lang.reflect.MethodSignature;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 日志切面
 * <p>
 * 自动记录所有带 @LogAnno 注解的方法调用，包括：
 * </p>
 * <ul>
 * <li>方法执行前：记录调用者、参数</li>
 * <li>方法执行后：记录执行结果、耗时</li>
 * <li>方法异常时：记录异常信息</li>
 * </ul>
 */
@Aspect // 标注这是一个切面类
@Component // 交给 Spring 管理
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /**
     * 定义切入点：所有带 @LogAnno 注解的方法
     * <p>
     * 这个方法本身不需要写任何代码，它的作用是定义切入点的名称
     * </p>
     */
    @Pointcut("@annotation(com.huanghaha.treehole.annotation.LogAnno)")
    public void logPointcut() {
    }

    /**
     * 环绕通知：包围方法执行
     * <p>
     * 在方法执行前后都执行，可以控制是否继续执行目标方法
     * </p>
     *
     * @param joinPoint 连接点，可以获取方法信息
     * @return 方法返回值
     * @throws Throwable 方法执行过程中的异常
     */
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // ========== 执行前：记录开始信息 ==========

        // 获取类名和方法名
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        // 获取 @LogAnno 注解上的描述
        String desc = "未知操作";
        if (joinPoint.getSignature() instanceof MethodSignature) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            LogAnno logAnno = signature.getMethod().getAnnotation(LogAnno.class);
            if (logAnno != null) {
                desc = logAnno.value();
            }
        }

        // 获取参数（脱敏处理）
        Object[] args = joinPoint.getArgs();
        String argsStr = getArgsString(args);

        // 记录开始日志
        log.info("[{}] {}.{} - 开始 - 参数: {}", desc, className, methodName, argsStr);

        long startTime = System.currentTimeMillis();

        try {
            // ========== 执行目标方法 ==========
            // proceed() 会执行目标方法，返回方法返回值
            Object result = joinPoint.proceed();

            // ========== 执行后：记录成功信息 ==========
            long cost = System.currentTimeMillis() - startTime;
            log.info("[{}] {}.{} - 成功 - 耗时: {}ms", desc, className, methodName, cost);

            return result;

        } catch (Exception e) {
            // ========== 异常时：记录错误信息 ==========
            long cost = System.currentTimeMillis() - startTime;
            log.error("[{}] {}.{} - 失败: {} - 耗时: {}ms",
                    desc, className, methodName, e.getMessage(), cost);

            // 重新抛出异常，不改变原有的异常流程
            throw e;
        }
    }

    /**
     * 将参数数组转为字符串
     * <p>
     * 对敏感参数进行脱敏处理
     * </p>
     *
     * @param args 参数数组
     * @return 参数字符串
     */
    private String getArgsString(Object[] args) {
        if (args == null || args.length == 0) {
            return "无";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }

            Object arg = args[i];
            if (arg == null) {
                sb.append("null");
            } else if (arg instanceof String) {
                // 密码脱敏
                String str = (String) arg;
                if (str.length() > 6 && containsPasswordHint(str)) {
                    sb.append("***脱敏***");
                } else {
                    sb.append(str);
                }
            } else {
                sb.append(arg.toString());
            }
        }
        return sb.toString();
    }

    /**
     * 判断字符串是否可能包含密码
     */
    private boolean containsPasswordHint(String str) {
        return str.contains("password") ||
                str.contains("passwd") ||
                str.contains("pwd") ||
                str.length() < 20; // 一般密码不会太长
    }
}
