package com.feiyu.eepowerbridge.compat.jade;

import com.feiyu.eepowerbridge.EePowerBridge;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PowerBridgeComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(EePowerBridge.MOD_ID, "power_bridge_info");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag tag = accessor.getServerData();
        if (!tag.contains("tier")) {
            return;
        }
        boolean source = tag.getBoolean("source");
        boolean running = tag.getBoolean("running");
        boolean full = tag.getBoolean("full");
        int cap = tag.getInt("capacity");
        int stored = tag.getInt("stored");

        tooltip.add(Component.literal("等级：" + tierName(tag.getString("tier"))).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("方向：" + (source ? "FE → EE（向外馈电）" : "EE → FE（从电网取电）"))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("运行：" + (running ? "运行中" : "已停止"))
                .withStyle(running ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("电压：" + tag.getInt("maxVoltage") + " V").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("正负极实测：" + String.format("%.1f", tag.getDouble("measured")) + " V")
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("缓冲：" + stored + " / " + cap + " FE")
                .withStyle(full ? ChatFormatting.GOLD : ChatFormatting.GREEN));
    }

    private static String tierName(String id) {
        return switch (id) {
            case "copper" -> "铜";
            case "iron" -> "铁";
            case "gold" -> "金";
            case "emerald" -> "绿宝石";
            case "diamond" -> "钻石";
            case "netherite" -> "下界合金";
            case "nether_star" -> "下界之星";
            default -> id;
        };
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
