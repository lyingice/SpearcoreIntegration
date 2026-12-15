package com.spearcore.integration;

import com.spearcore.integration.platform.IntegrationPlatform;

import java.util.Objects;

/**
 * 模组常量与版本无关的初始化逻辑。
 *
 * <p>这个类刻意不引用任何 Minecraft / Forge / NeoForge 类型，因此可以被
 * {@code forge-1.20.1} 和 {@code neoforge-1.21.1} 两个模块原样共享。加载器相关的
 * 能力通过 {@link IntegrationPlatform} 注入。</p>
 */
public final class SpearcoreIntegration {

    /** 本模组的 mod id（必须与元数据、资源命名空间一致）。 */
    public static final String MOD_ID = "spearcore_integration";

    /** 展示名称。 */
    public static final String MOD_NAME = "SpearCore Integration";

    /** 被集成的目标模组 id。 */
    public static final String SPEARCORE_MOD_ID = "spearcore";

    private SpearcoreIntegration() {
    }

    /**
     * 执行共享初始化：探测运行时环境，并返回可记录/可断言的状态。
     *
     * <p>后续与版本无关的集成逻辑（配置模型、数据驱动的行为表等）都应从这里进入。</p>
     */
    public static IntegrationStatus initialize(IntegrationPlatform platform) {
        Objects.requireNonNull(platform, "platform");

        boolean spearCoreLoaded = platform.isModLoaded(SPEARCORE_MOD_ID);
        String spearCoreVersion = spearCoreLoaded
                ? platform.modVersion(SPEARCORE_MOD_ID).orElse("unknown")
                : null;

        return new IntegrationStatus(
                platform.loaderName(),
                platform.minecraftVersion(),
                spearCoreLoaded,
                spearCoreVersion
        );
    }
}
