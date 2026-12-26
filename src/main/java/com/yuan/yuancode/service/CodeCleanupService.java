package com.yuan.yuancode.service;

import com.yuan.yuancode.YuanCodePlugin;
import com.yuan.yuancode.code.CodeDefinition;
import com.yuan.yuancode.code.CodeManager;
import com.yuan.yuancode.config.ConfigManager;
import com.yuan.yuancode.config.PluginConfig;
import com.yuan.yuancode.storage.CodeStorage;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 过期兑换码自动清理。两种兑换码类型都内置了时效，过期后可按配置从
 * codes.yml 删除；历史领取流水和用量记录保留，不自动复用旧 code ID。
 */
public final class CodeCleanupService {

    private final YuanCodePlugin plugin;
    private final ConfigManager config;
    private final CodeManager codes;
    private final CodeStorage storage;
    private final AtomicBoolean running = new AtomicBoolean();

    public CodeCleanupService(YuanCodePlugin plugin, ConfigManager config, CodeManager codes,
                              CodeStorage storage) {
        this.plugin = plugin;
        this.config = config;
        this.codes = codes;
        this.storage = storage;
    }

    /** 由异步定时任务调用。 */
    public void tick() {
        PluginConfig.AutoDeleteCodes settings = config.get().settings().autoDeleteCodes();
        if (!settings.enabled() || !storage.isReady() || !running.compareAndSet(false, true)) {
            return;
        }
        try {
            cleanupNow();
        } finally {
            running.set(false);
        }
    }

    /** 扫描所有兑换码，删除已过期的定义。可在异步线程调用。 */
    public int cleanupNow() {
        PluginConfig.AutoDeleteCodes settings = config.get().settings().autoDeleteCodes();
        if (!settings.enabled() || !settings.deleteExpired() || !storage.isReady()) {
            return 0;
        }
        Instant now = Instant.now();
        List<String> candidates = new ArrayList<>();
        for (CodeDefinition code : codes.all()) {
            if (code.isExpired(now)) {
                candidates.add(code.id());
            }
        }
        if (candidates.isEmpty()) {
            return 0;
        }
        List<String> removed = codes.deleteMany(candidates);
        if (!removed.isEmpty()) {
            plugin.getLogger().info("已自动删除 " + removed.size() + " 个已过期的兑换码: "
                    + String.join(", ", removed));
        }
        return removed.size();
    }
}
