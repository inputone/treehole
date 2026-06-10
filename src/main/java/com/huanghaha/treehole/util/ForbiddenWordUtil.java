package com.huanghaha.treehole.util;

import com.github.houbb.sensitive.word.core.SensitiveWordHelper;
import com.huanghaha.treehole.common.BusinessException;
import org.springframework.stereotype.Component;

/**
 * 敏感词检测工具
 * 基于 sensitive-word 库实现，使用 DFA + AC 自动机算法，性能优秀 O(n)
 * 内置常用敏感词库，支持自定义词库扩展
 */
@Component
public class ForbiddenWordUtil {

    /**
     * 检测内容是否包含敏感词
     *
     * @param content 待检测内容
     * @throws BusinessException 内容包含敏感词时抛出
     */
    public void check(String content) {
        if (content == null || content.trim().isEmpty()) {
            return;
        }

        // 检测敏感词，使用内置词库（超过 6 万词）
        boolean hasSensitive = SensitiveWordHelper.contains(content);
        if (hasSensitive) {
            throw new BusinessException("内容包含敏感词，请修改后重试");
        }
    }
}
