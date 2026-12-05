package com.feiyu.eepowerbridge.registry;

import com.feiyu.eepowerbridge.EePowerBridge;
import com.feiyu.eepowerbridge.menu.PowerBridgeMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, EePowerBridge.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<PowerBridgeMenu>> POWER_BRIDGE =
            MENUS.register("power_bridge", () -> IMenuTypeExtension.create(
                    (id, inv, buf) -> new PowerBridgeMenu(id, inv, buf)));

    private ModMenus() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
