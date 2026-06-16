package com.huanghaha.treehole.annotation;

import java.lang.annotation.*;

/**
 * 自定义日志注解
 * 标记在方法上，自动记录操作日志
 * <p>
 * 使用方式：
 * </p>
 * <pre>
 * {@code
 * @LogAnno("用户注册")
 * public void register(String username, String password) {
 *     // 业务代码...
 * }
 * }
 * </pre>
 */
@Target(ElementType.METHOD)                       // 作用在方法上
@Retention(RetentionPolicy.RUNTIME)               // 运行时有，注解处理器能读取
@Documented                                      // 生成文档时包含此注解
public @interface LogAnno {

    /**
     * 操作描述
     */
    String value() default "";
}
