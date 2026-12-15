package com.spearcore.integration.neoforge;

import com.mojang.logging.LogUtils;
import com.spearcore.integration.IntegrationStatus;
import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.neoforge.registry.SpearcoreIntegrationItems;
import com.spearcore.integration.platform.IntegrationPlatform;
import net.minecraft.SharedConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * NeoForge 1.21.1 入口。
 *
 * <p>只负责把 NeoForge 侧能力适配成 {@link IntegrationPlatform}，实际共享逻辑在
 * {@link SpearcoreIntegration} 中。</p>
 */
@Mod(SpearcoreIntegration.MOD_ID)
public final class SpearcoreIntegrationNeoForge {

    private static final Logger LOGGER = LogUtils.getLogger();

    public SpearcoreIntegrationNeoForge(IEventBus modEventBus) {
        SpearcoreIntegrationItems.register(modEventBus);

        IntegrationStatus status = SpearcoreIntegration.initialize(new NeoForgePlatform());
        LOGGER.info("[{}] initialized: {}", SpearcoreIntegration.MOD_NAME, status.describe());
    }

    private static final class NeoForgePlatform implements IntegrationPlatform {

        @Override
        public String loaderName() {
            return "NeoForge";
        }

        @Override
        public String minecraftVersion() {
            return SharedConstants.getCurrentVersion().getName();
        }

        @Override
        public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
        }

        @Override
        public Optional<String> modVersion(String modId) {
            return ModList.get()
                    .getModContainerById(modId)
                    .map(container -> container.getModInfo().getVersion().toString());
        }
    }
}
