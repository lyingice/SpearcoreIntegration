package com.spearcore.integration.forge.compat.jsonthings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.gigaherz.jsonthings.things.builders.ItemBuilder;
import dev.gigaherz.jsonthings.things.parsers.ThingParseException;
import dev.gigaherz.jsonthings.things.serializers.IItemFactory;
import net.minecraft.world.item.Item;

import com.spearcore.integration.SpearcoreIntegration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.math.BigDecimal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Strict schema for the {@code spearcore_integration:spear} Thing Pack item type.
 *
 * <p>Only the documented fields are accepted. Everything else is rejected with a
 * {@link ThingParseException}; Json Things catches it, logs the pack item ID and excludes
 * that item from registration. No field is silently ignored.</p>
 */
final class JsonSpearSchema {

    static final String TYPE_ID = "spearcore_integration:spear";
    static final int MAX_DAMAGE_MIN = 1;
    static final int MAX_DAMAGE_MAX = 1_000_000;
    static final double ATTACK_DAMAGE_BONUS_MIN = 0.0D;
    static final double ATTACK_DAMAGE_BONUS_MAX = 64.0D;
    static final double CHARGE_DAMAGE_MULTIPLIER_MIN = 0.0D;
    static final double CHARGE_DAMAGE_MULTIPLIER_MAX = 8.0D;

    private static final Set<String> TOP_LEVEL_FIELDS = Set.of(
            "type", "max_stack_size", "max_damage", "group", "spear"
    );
    private static final Set<String> SPEAR_FIELDS = Set.of(
            "attack_damage_bonus", "charge_damage_multiplier"
    );

    /** Registry names already constructed in this process; used to reject duplicate Thing Pack IDs. */
    private static final Set<ResourceLocation> CONSTRUCTED_IDS = ConcurrentHashMap.newKeySet();

    private JsonSpearSchema() {
    }

    record Config(int maxDamage, float attackDamageBonus, float chargeDamageMultiplier) {
    }

    static IItemFactory<JsonSpearItem> createFactory(JsonObject data) {
        Config config = parse(data);
        return new IItemFactory<>() {
            @Override
            public JsonSpearItem construct(Item.Properties properties, ItemBuilder builder) {
                ResourceLocation id = builder.getRegistryName();
                // Json Things allows pack items to override existing registry entries. Reject
                // collisions up front so a Thing Pack cannot replace vanilla, modded, or
                // SpearCore Integration's own items (and cannot register a duplicate twice).
                if (SpearcoreIntegration.MOD_ID.equals(id.getNamespace())) {
                    throw new ThingParseException("Item id '" + id + "' uses the reserved namespace '"
                            + SpearcoreIntegration.MOD_ID + "'");
                }
                if (CONSTRUCTED_IDS.contains(id) || BuiltInRegistries.ITEM.containsKey(id)) {
                    throw new ThingParseException("Duplicate item id '" + id
                            + "': an item with this registry name already exists; refusing to overwrite it");
                }
                CONSTRUCTED_IDS.add(id);
                try {
                    // Json Things has already applied the validated top-level max_damage and
                    // max_stack_size fields to properties; durability() also forces stack size 1.
                    // Re-applying stacksTo after durability would throw in Item.Properties.
                    return new JsonSpearItem(properties, config.maxDamage(), config.attackDamageBonus(),
                            config.chargeDamageMultiplier());
                } catch (RuntimeException e) {
                    CONSTRUCTED_IDS.remove(id);
                    throw e;
                }
            }
        };
    }

    static Config parse(JsonObject data) {
        for (String key : data.keySet()) {
            if (!TOP_LEVEL_FIELDS.contains(key)) {
                throw new ThingParseException("Unknown field '" + key + "' for item type " + TYPE_ID
                        + "; supported top-level fields: type, max_stack_size, max_damage, group, spear");
            }
        }
        JsonElement type = data.get("type");
        if (type == null || !type.isJsonPrimitive() || !type.getAsJsonPrimitive().isString()
                || !TYPE_ID.equals(type.getAsString())) {
            throw new ThingParseException("Field 'type' must be '" + TYPE_ID + "'");
        }
        if (data.has("max_stack_size")) {
            int stackSize = readInteger(data.get("max_stack_size"), "max_stack_size", 1, 1);
            if (stackSize != 1) {
                throw new ThingParseException("Field 'max_stack_size' must be 1 (got " + stackSize + ")");
            }
        }
        if (!data.has("max_damage")) {
            throw new ThingParseException("Missing required field 'max_damage' (expected a positive integer in "
                    + MAX_DAMAGE_MIN + ".." + MAX_DAMAGE_MAX + ")");
        }
        int maxDamage = readInteger(data.get("max_damage"), "max_damage", MAX_DAMAGE_MIN, MAX_DAMAGE_MAX);
        if (data.has("group") && (data.get("group") == null || !data.get("group").isJsonPrimitive()
                || !data.get("group").getAsJsonPrimitive().isString()
                || data.get("group").getAsString().isEmpty())) {
            throw new ThingParseException("Field 'group' must be a non-empty resource location string");
        }
        JsonElement spearElement = data.get("spear");
        if (spearElement == null || !spearElement.isJsonObject()) {
            throw new ThingParseException("Field 'spear' is required and must be an object");
        }
        JsonObject spear = spearElement.getAsJsonObject();
        for (String key : spear.keySet()) {
            if (!SPEAR_FIELDS.contains(key)) {
                throw new ThingParseException("Unknown field 'spear." + key + "' for item type " + TYPE_ID
                        + "; supported fields: attack_damage_bonus, charge_damage_multiplier");
            }
        }
        double attackBonus = readNumber(spear, "attack_damage_bonus",
                ATTACK_DAMAGE_BONUS_MIN, ATTACK_DAMAGE_BONUS_MAX);
        double chargeMultiplier = readNumber(spear, "charge_damage_multiplier",
                CHARGE_DAMAGE_MULTIPLIER_MIN, CHARGE_DAMAGE_MULTIPLIER_MAX);
        return new Config(maxDamage, (float) attackBonus, (float) chargeMultiplier);
    }

    private static int readInteger(JsonElement element, String field, int min, int max) {
        if (element == null || !element.isJsonPrimitive()) {
            throw new ThingParseException("Field '" + field + "' must be an integer in " + min + ".." + max);
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (!primitive.isNumber()) {
            throw new ThingParseException("Field '" + field + "' must be a JSON number (not a string or boolean)");
        }
        BigDecimal value;
        try {
            value = primitive.getAsBigDecimal();
        } catch (NumberFormatException ex) {
            throw new ThingParseException("Field '" + field + "' must be a finite integer in " + min + ".." + max, ex);
        }
        if (value.stripTrailingZeros().scale() > 0) {
            throw new ThingParseException("Field '" + field + "' must be an integer (got " + value.toPlainString() + ")");
        }
        if (value.compareTo(BigDecimal.valueOf(min)) < 0 || value.compareTo(BigDecimal.valueOf(max)) > 0) {
            throw new ThingParseException("Field '" + field + "' is out of range: expected " + min + ".." + max
                    + " (got " + value.toPlainString() + ")");
        }
        return value.intValueExact();
    }

    private static double readNumber(JsonObject obj, String field, double min, double max) {
        JsonElement element = obj.get(field);
        if (element == null || !element.isJsonPrimitive()) {
            throw new ThingParseException("Missing required numeric field 'spear." + field + "'");
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (!primitive.isNumber()) {
            throw new ThingParseException("Field 'spear." + field + "' must be a JSON number");
        }
        double value;
        try {
            value = primitive.getAsDouble();
        } catch (NumberFormatException ex) {
            throw new ThingParseException("Field 'spear." + field + "' must be a finite number", ex);
        }
        if (!Double.isFinite(value)) {
            throw new ThingParseException("Field 'spear." + field + "' must be finite");
        }
        if (value < min || value > max) {
            throw new ThingParseException("Field 'spear." + field + "' is out of range: expected " + min + ".." + max
                    + " (got " + value + ")");
        }
        return value;
    }
}
