package com.spearcore.integration.platform;

import java.util.Optional;

/**
 * 加载器平台抽象：共享代码只能通过这个接口访问版本/加载器相关能力。
 *
 * <p>每个加载器模块提供一份实现，避免共享模块直接依赖 Forge 或 NeoForge。</p>
 */
public interface IntegrationPlatform {

    /** 加载器名称，用于日志与诊断。 */
    String loaderName();

    /** 当前 Minecraft 版本字符串。 */
    String minecraftVersion();

    /** 指定 mod id 是否已加载。 */
    boolean isModLoaded(String modId);

    /** 指定 mod 的版本；未加载时返回 {@link Optional#empty()}。 */
    Optional<String> modVersion(String modId);
}
