package com.feiyu.eepowerbridge.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** 所有方块物品都用它：默认显示一句话用途，按住 Shift 展开详细说明。 */
public class ModBlockItem extends BlockItem {

    private final String tipKey;

    public ModBlockItem(Block block, String tipKey, Item.Properties properties) {
        super(block, properties);
        this.tipKey = tipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tipKey).withStyle(ChatFormatting.GRAY));
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient() && Screen.hasShiftDown()) {
            for (int i = 1; ; i++) {
                String key = tipKey + "." + i;
                Component line = Component.translatable(key);
                if (line.getString().equals(key)) {
                    break;
                }
                tooltip.add(line.copy().withStyle(ChatFormatting.AQUA));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.ee_power_bridge.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
