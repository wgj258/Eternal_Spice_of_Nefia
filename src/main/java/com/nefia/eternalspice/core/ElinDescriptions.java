package com.nefia.eternalspice.core;

/**
 * Elin-style morph descriptors. Index order is negative, Lv1-2, Lv3, Lv4, Lv5, Lv6, Lv7+.
 * For the six rows whose copied table had only six words, the final word is used for both
 * Lv6 and Lv7+; this keeps the explicitly requested example [Lv9 丝般口感] working.
 */
public final class ElinDescriptions {
    private static final String[][] WORDS = {
            // STRENGTH — 口味
            {"清淡", "味道独特", "奶油味", "醇厚", "浓郁", "丝般口感", "丝般口感"},
            // CONSTITUTION — 浓度
            {"低浓度", "稍浓", "浓", "非常浓", "特浓", "浓缩", "超特浓缩"},
            // DEXTERITY — 细腻度
            {"很粗糙", "粗糙", "细致", "细腻", "非常细腻", "极细腻", "极细腻"},
            // PERCEPTION — 色彩
            {"暗色", "淡色", "彩色", "鲜艳", "很鲜艳", "万色", "万色"},
            // LEARNING — 维生素
            {"有害物质", "微量维生素", "少量维生素", "中量维生素", "大量维生素", "丰富维生素", "维生素的宝库"},
            // WILLPOWER — 口感
            {"松软", "酥脆", "微脆", "爽脆", "嘎嘣脆", "硬又脆", "硬又脆"},
            // MAGIC — 刺激程度
            {"不刺激", "稍微刺激", "刺激", "很刺激", "特别刺激", "刺激到恐怖", "刺激到恐怖"},
            // CHARISMA — 光泽度
            {"磨砂", "光泽一般", "光滑", "光亮", "靓丽光泽", "迷人的光泽", "迷人的光泽"}
    };

    private ElinDescriptions() {
    }

    public static String forLevel(Nutrient nutrient, int level) {
        if (level == 0) return "";
        int index;
        if (level < 0) {
            index = 0;
        } else if (level <= 2) {
            index = 1;
        } else if (level <= 6) {
            index = level - 1;
        } else {
            index = 6;
        }
        return WORDS[nutrient.ordinal()][index];
    }
}
