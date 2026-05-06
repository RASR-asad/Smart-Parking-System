package com.utils;

import java.util.HashSet;
import java.util.Set;

/**
 * 敏感词工具类
 * 使用简单的包含匹配，实际生产中可以使用DFA算法
 */
public class SensitiveWordsUtil {

    private static Set<String> sensitiveWords = new HashSet<>();

    static {
        // 初始化敏感词库，这里可以从数据库或配置文件加载
        sensitiveWords.add("笨蛋");
        sensitiveWords.add("傻瓜");
        sensitiveWords.add("白痴");
        sensitiveWords.add("垃圾");
        sensitiveWords.add("骗子");
        sensitiveWords.add("暴力");
        sensitiveWords.add("色情");
        sensitiveWords.add("滚");
        sensitiveWords.add("去死");
        sensitiveWords.add("神经病");
        sensitiveWords.add("变态");
        sensitiveWords.add("弱智");
        sensitiveWords.add("脑残");
        sensitiveWords.add("智障");
        sensitiveWords.add("混蛋");
        sensitiveWords.add("畜生");
        sensitiveWords.add("王八蛋");
        sensitiveWords.add("操");
        sensitiveWords.add("靠");
        sensitiveWords.add("干");
        sensitiveWords.add("日");
        sensitiveWords.add("你妈");
        sensitiveWords.add("他妈");
        sensitiveWords.add("傻逼");
        sensitiveWords.add("SB");
        sensitiveWords.add("sb");
        sensitiveWords.add("死");
        sensitiveWords.add("杀");
        sensitiveWords.add("赌博");
        sensitiveWords.add("毒品");
        // 可以根据需要添加更多
    }

    /**
     * 检查是否包含敏感词
     * @param text 待检查文本
     * @return 如果包含返回true，否则返回false
     */
    public static boolean containsSensitiveWord(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        for (String word : sensitiveWords) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文本中包含的第一个敏感词
     * @param text 待检查文本
     * @return 返回找到的第一个敏感词，如果没有则返回null
     */
    public static String getSensitiveWord(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        for (String word : sensitiveWords) {
            if (text.contains(word)) {
                return word;
            }
        }
        return null;
    }
}
