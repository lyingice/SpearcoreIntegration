package com.spearcore.integration;

/**
 * 一次初始化得到的运行时状态，纯数据、无加载器依赖。
 *
 * @param loaderName       加载器名称，例如 {@code Forge} / {@code NeoForge}
 * @param minecraftVersion 当前 Minecraft 版本
 * @param spearCoreLoaded  SpearCore 是否已加载
 * @param spearCoreVersion SpearCore 版本；未加载时为 {@code null}
 */
public record IntegrationStatus(
        String loaderName,
        String minecraftVersion,
        boolean spearCoreLoaded,
        String spearCoreVersion
) {

    private static final String SPEARCORE_PRESENT_PREFIX = "spearcore=";
    private static final String SPEARCORE_MISSING = "spearcore=missing";

    public String describe() {
        String target = spearCoreLoaded
                ? SPEARCORE_PRESENT_PREFIX + spearCoreVersion
                : SPEARCORE_MISSING;
        return "loader=" + loaderName
                + ", minecraft=" + minecraftVersion
                + ", " + target;
    }
}
