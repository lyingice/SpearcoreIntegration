package com.spearcore.integration.forge.compat.jsonthings;

import com.mojang.logging.LogUtils;
import dev.gigaherz.jsonthings.things.serializers.FlexItemType;
import org.slf4j.Logger;

/**
 * Optional Json Things integration entry point. Referenced only after checking
 * {@code ModList.get().isLoaded("jsonthings")}, so no Json Things classes load otherwise.
 *
 * <p>The item type must be registered during mod construction, before Json Things starts
 * parsing Thing Packs, so a cold start can already resolve {@code spearcore_integration:spear}.</p>
 */
public final class JsonThingsCompat {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private JsonThingsCompat() {
    }

    public static synchronized void registerItemType() {
        if (registered) {
            return;
        }
        registered = true;
        FlexItemType.register(JsonSpearSchema.TYPE_ID, JsonSpearSchema::createFactory);
        LOGGER.info("[{}] registered Json Things item type {}", com.spearcore.integration.SpearcoreIntegration.MOD_NAME,
                JsonSpearSchema.TYPE_ID);
    }
}
