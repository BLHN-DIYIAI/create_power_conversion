package com.feiyu.eepowerbridge.core;

/** 七级核心：决定电压上限、功率上限、FE/V 倍率。 */
public enum PowerCoreTier {

    COPPER("copper", 500, 1024, 2),
    IRON("iron", 800, 2048, 3),
    GOLD("gold", 1200, 4096, 4),
    EMERALD("emerald", 2000, 8192, 5),
    DIAMOND("diamond", 3500, 16384, 6),
    NETHERITE("netherite", 6000, 32768, 8),
    NETHER_STAR("nether_star", 10000, 65536, 12);

    public final String id;
    public final int maxVoltage;
    public final int maxFePerTick;
    public final int fePerVolt;

    PowerCoreTier(String id, int maxVoltage, int maxFePerTick, int fePerVolt) {
        this.id = id;
        this.maxVoltage = maxVoltage;
        this.maxFePerTick = maxFePerTick;
        this.fePerVolt = fePerVolt;
    }

    public static PowerCoreTier byId(String id) {
        for (PowerCoreTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return COPPER;
    }
}
