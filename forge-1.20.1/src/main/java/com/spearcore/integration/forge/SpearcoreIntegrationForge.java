package com.spearcore.integration.forge;

import com.mojang.logging.LogUtils;
import com.spearcore.integration.IntegrationStatus;
import com.spearcore.integration.SpearcoreIntegration;
import com.spearcore.integration.forge.registry.SpearcoreIntegrationItems;
import com.spearcore.integration.platform.IntegrationPlatform;
import net.minecraft.SharedConstants;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * Forge 1.20.1 入口。
 *
 * <p>只负责把 Forge 侧能力适配成 {@link IntegrationPlatform}，实际共享逻辑在
 * {@link SpearcoreIntegration} 中。</p>
 */
@Mod(SpearcoreIntegration.MOD_ID)
public final class SpearcoreIntegrationForge {

    private static final Logger LOGGER = LogUtils.getLogger();

    public SpearcoreIntegrationForge() {
        // Forge 1.20.1 只支持无参 @Mod 构造器，通过上下文拿模组事件总线
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        SpearcoreIntegrationItems.register(modEventBus);

        IntegrationStatus status = SpearcoreIntegration.initialize(new ForgePlatform());
        LOGGER.info("[{}] initialized: {}", SpearcoreIntegration.MOD_NAME, status.describe());
    }

    private static final class ForgePlatform implements IntegrationPlatform {

        @Override
        public String loaderName() {
            return "Forge";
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
