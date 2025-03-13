package org.chris.cache;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 缓存类
 */
public class Cache {
    /**
     * 使用线程安全的set
     */
    public static Set<Long> STOP_TASK_ID_SET = new ConcurrentHashMap<>().newKeySet();

    /**
     * 所备份文件的总数量
     */
    public static AtomicLong FILE_TOTAL_NUM = new AtomicLong();
}
