package com.hk.common.core.utils.concurrent;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 支持冷启动预热的平滑令牌桶。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class TokenBucket {

    /**
     * 默认冷启动因子。
     */
    private static final double DEFAULT_COLD_FACTOR = 3.0D;

    /**
     * 同步锁。
     */
    private final Object lock = new Object();

    /**
     * 预热周期微秒数。
     */
    private final long warmupPeriodMicros;

    /**
     * 冷启动因子。
     */
    private final double coldFactor;

    /**
     * 计时起点纳秒值。
     */
    private final long startNanos = System.nanoTime();

    /**
     * 已存储许可数。
     */
    private double storedPermits;

    /**
     * 最大许可数。
     */
    private double maxPermits;

    /**
     * 稳定状态下单个许可的间隔微秒数。
     */
    private double stableIntervalMicros;

    /**
     * 超过稳定阈值后的等待时间斜率。
     */
    private double slope;

    /**
     * 稳定许可阈值。
     */
    private double thresholdPermits;

    /**
     * 下一个许可可用时间。
     */
    private long nextFreeTicketMicros;

    /**
     * 初始化平滑预热令牌桶。
     *
     * @param permitsPerSecond   每秒许可数
     * @param warmupPeriodMicros 预热周期微秒数
     * @param coldFactor         冷启动因子
     */
    private TokenBucket(double permitsPerSecond, long warmupPeriodMicros, double coldFactor) {
        if (!(permitsPerSecond > 0.0D)) {
            throw new IllegalArgumentException("每秒许可数必须大于零");
        }
        this.warmupPeriodMicros = warmupPeriodMicros;
        this.coldFactor = coldFactor;
        this.stableIntervalMicros = TimeUnit.SECONDS.toMicros(1L) / permitsPerSecond;
        initializeRate();
    }

    /**
     * 创建平滑预热令牌桶。
     *
     * @param permitsPerSecond 每秒许可数
     * @param warmupPeriod     预热周期
     * @return 令牌桶
     */
    public static TokenBucket create(double permitsPerSecond, Duration warmupPeriod) {
        if (warmupPeriod == null || warmupPeriod.isNegative()) {
            throw new IllegalArgumentException("预热周期不能为空且不能为负数");
        }
        return new TokenBucket(permitsPerSecond, durationToMicros(warmupPeriod), DEFAULT_COLD_FACTOR);
    }

    /**
     * 将 Duration 安全转换为微秒数。
     *
     * @param duration 时间长度
     * @return 微秒数
     */
    private static long durationToMicros(Duration duration) {
        try {
            return TimeUnit.NANOSECONDS.toMicros(duration.toNanos());
        } catch (ArithmeticException exception) {
            return Long.MAX_VALUE;
        }
    }

    /**
     * 执行饱和加法，溢出时返回长整型边界值。
     *
     * @param left  左操作数
     * @param right 右操作数
     * @return 相加结果
     */
    private static long saturatedAdd(long left, long right) {
        long result = left + right;
        if (((left ^ result) & (right ^ result)) < 0) {
            return result < 0 ? Long.MAX_VALUE : Long.MIN_VALUE;
        }
        return result;
    }

    /**
     * 在指定时间内尝试获取许可。
     *
     * @param permits 许可数量
     * @param timeout 最大等待时间
     * @return 是否成功获取许可
     */
    public boolean tryAcquire(int permits, Duration timeout) {
        if (permits <= 0) {
            throw new IllegalArgumentException("许可数量必须大于零");
        }
        if (timeout == null || timeout.isNegative()) {
            throw new IllegalArgumentException("等待时间不能为空且不能为负数");
        }
        long waitMicros;
        long nowMicros = elapsedMicros();
        long timeoutMicros = durationToMicros(timeout);
        synchronized (lock) {
            if (nextFreeTicketMicros > saturatedAdd(nowMicros, timeoutMicros)) {
                return false;
            }
            waitMicros = reserveAndGetWaitLength(permits, nowMicros);
        }
        sleepUninterruptibly(waitMicros);
        return true;
    }

    /**
     * 初始化预热曲线参数，令牌桶以冷启动状态开始。
     */
    private void initializeRate() {
        double coldIntervalMicros = stableIntervalMicros * coldFactor;
        thresholdPermits = 0.5D * warmupPeriodMicros / stableIntervalMicros;
        maxPermits = thresholdPermits
                + 2.0D * warmupPeriodMicros / (stableIntervalMicros + coldIntervalMicros);
        slope = maxPermits == thresholdPermits
                ? 0.0D
                : (coldIntervalMicros - stableIntervalMicros) / (maxPermits - thresholdPermits);
        storedPermits = maxPermits;
    }

    /**
     * 预留许可并计算当前调用需要等待的时间。
     *
     * @param permits   许可数量
     * @param nowMicros 当前时间微秒值
     * @return 等待微秒数
     */
    private long reserveAndGetWaitLength(int permits, long nowMicros) {
        resync(nowMicros);
        long availableAt = nextFreeTicketMicros;
        double storedPermitsToSpend = Math.min(permits, storedPermits);
        double freshPermits = permits - storedPermitsToSpend;
        long waitMicros = storedPermitsToWaitTime(storedPermitsToSpend)
                + (long) (freshPermits * stableIntervalMicros);
        nextFreeTicketMicros = saturatedAdd(nextFreeTicketMicros, waitMicros);
        storedPermits -= storedPermitsToSpend;
        return Math.max(availableAt - nowMicros, 0L);
    }

    /**
     * 根据空闲时间补充存储许可。
     *
     * @param nowMicros 当前时间微秒值
     */
    private void resync(long nowMicros) {
        if (nowMicros > nextFreeTicketMicros) {
            double coolDownIntervalMicros = maxPermits == 0.0D
                    ? Double.POSITIVE_INFINITY
                    : warmupPeriodMicros / maxPermits;
            double newPermits = (nowMicros - nextFreeTicketMicros) / coolDownIntervalMicros;
            storedPermits = Math.min(maxPermits, storedPermits + newPermits);
            nextFreeTicketMicros = nowMicros;
        }
    }

    /**
     * 计算消耗存储许可引入的预热等待时间。
     *
     * @param permitsToTake 使用的存储许可数
     * @return 等待微秒数
     */
    private long storedPermitsToWaitTime(double permitsToTake) {
        double availableAboveThreshold = storedPermits - thresholdPermits;
        long waitMicros = 0L;
        if (availableAboveThreshold > 0.0D) {
            double aboveThresholdToTake = Math.min(availableAboveThreshold, permitsToTake);
            double intervalSum = permitsToTime(availableAboveThreshold)
                    + permitsToTime(availableAboveThreshold - aboveThresholdToTake);
            waitMicros = (long) (aboveThresholdToTake * intervalSum / 2.0D);
            permitsToTake -= aboveThresholdToTake;
        }
        return waitMicros + (long) (stableIntervalMicros * permitsToTake);
    }

    /**
     * 将阈值以上的许可数映射为对应间隔。
     *
     * @param permits 阈值以上的许可数
     * @return 间隔微秒数
     */
    private double permitsToTime(double permits) {
        return stableIntervalMicros + permits * slope;
    }

    /**
     * 获取自创建以来的单调时钟微秒数。
     *
     * @return 微秒数
     */
    private long elapsedMicros() {
        return TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - startNanos);
    }

    /**
     * 不响应中断地等待指定微秒数，并在结束后恢复中断标记。
     *
     * @param waitMicros 等待微秒数
     */
    private void sleepUninterruptibly(long waitMicros) {
        if (waitMicros <= 0L) {
            return;
        }
        boolean interrupted = false;
        long deadline = saturatedAdd(System.nanoTime(), TimeUnit.MICROSECONDS.toNanos(waitMicros));
        long remainingNanos = TimeUnit.MICROSECONDS.toNanos(waitMicros);
        try {
            while (remainingNanos > 0L) {
                try {
                    TimeUnit.NANOSECONDS.sleep(remainingNanos);
                    return;
                } catch (InterruptedException exception) {
                    interrupted = true;
                    remainingNanos = deadline - System.nanoTime();
                }
            }
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
