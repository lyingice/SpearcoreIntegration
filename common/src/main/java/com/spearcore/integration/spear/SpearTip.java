package com.spearcore.integration.spear;

/**
 * BetterEnd 的矛头物品（合成材料）。
 *
 * @param id           物品注册名
 * @param sourceMod    来源模组 id
 * @param fireResistant 是否防火（Aeternium）
 */
public record SpearTip(String id, String sourceMod, boolean fireResistant) {
}
