package com.spearcore.integration.spear;

/**
 * 一把联动长矛的完整数值描述，数据来自 BetterEnd / BetterNether 26.4 的高版本源码：
 *
 * <ul>
 *   <li>BetterEnd：{@code EndToolMaterial} + {@code MetalMaterial} 的 {@code Properties.spear(...)} 参数</li>
 *   <li>BetterNether：1.21.1 的 {@code VanillaBackportSpears} 中的 {@code SpearItem(...)} 参数</li>
 * </ul>
 *
 * <p>时间类参数保留高版本的“秒”，由加载器模块换算成 tick；SpearCore 的条件结构是
 * {@code maxDurationTicks, minSpeed, minRelativeSpeed}。</p>
 *
 * @param id                物品注册名，例如 {@code aeternium_spear}
 * @param sourceMod         来源模组 id（{@code betterend} / {@code betternether}）
 * @param durability        耐久
 * @param attackDuration    蓄力时长倍率
 * @param damageMultiplier  伤害倍率
 * @param attackDamageBonus 基础攻击伤害加成
 * @param enchantmentValue  附魔能力
 * @param rarity            稀有度
 * @param fireResistant     是否防火
 * @param repairTag         修理标签名（对应 data/&lt;mod&gt;/tags/.../repair/&lt;name&gt;.json）
 * @param materialName      SpearCore 材质名（用于音效/下马速度映射：iron / diamond / netherite）
 * @param delaySeconds      举矛延迟（秒）
 * @param dismountTime      下马阶段时长（秒）
 * @param dismountThreshold 下马最低速度
 * @param knockbackTime     击退阶段时长（秒）
 * @param knockbackThreshold 击退最低速度
 * @param damageTime        伤害阶段时长（秒）
 * @param damageThreshold   伤害最低相对速度
 */
public record SpearMaterial(
        String id,
        String sourceMod,
        int durability,
        float attackDuration,
        float damageMultiplier,
        float attackDamageBonus,
        int enchantmentValue,
        SpearRarity rarity,
        boolean fireResistant,
        String repairTag,
        String materialName,
        float delaySeconds,
        float dismountTime,
        float dismountThreshold,
        float knockbackTime,
        float knockbackThreshold,
        float damageTime,
        float damageThreshold
) {

    public int delayTicks() {
        return ticks(delaySeconds);
    }

    public int dismountTicks() {
        return ticks(dismountTime);
    }

    public int knockbackTicks() {
        return ticks(knockbackTime);
    }

    public int damageTicks() {
        return ticks(damageTime);
    }

    private static int ticks(float seconds) {
        return Math.round(seconds * 20.0F);
    }
}
