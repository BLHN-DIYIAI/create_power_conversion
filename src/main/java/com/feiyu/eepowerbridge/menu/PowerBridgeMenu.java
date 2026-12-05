package com.feiyu.eepowerbridge.menu;

import com.feiyu.eepowerbridge.block.entity.PowerBridgeBlockEntity;
import com.feiyu.eepowerbridge.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** 电力转化机界面：停止/开始 + 切换方向。 */
public class PowerBridgeMenu extends AbstractContainerMenu {

    public static final int BUTTON_TOGGLE_RUNNING = 0;
    public static final int BUTTON_TOGGLE_MODE = 1;

    private final BlockPos pos;
    private final ContainerData data;

    public PowerBridgeMenu(int id, Inventory inventory, BlockPos pos, ContainerData data) {
        super(ModMenus.POWER_BRIDGE.get(), id);
        this.pos = pos;
        this.data = data;
        addDataSlots(data);
    }

    public PowerBridgeMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), new SimpleContainerData(6));
    }

    public ContainerData data() {
        return data;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (player.level().getBlockEntity(pos) instanceof PowerBridgeBlockEntity be) {
            switch (button) {
                case BUTTON_TOGGLE_RUNNING -> be.setRunning(!be.isRunning());
                case BUTTON_TOGGLE_MODE -> be.toggleMode();
                default -> {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) instanceof PowerBridgeBlockEntity;
    }
}
