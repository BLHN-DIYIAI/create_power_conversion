package com.feiyu.eepowerbridge.registry;

import com.feiyu.eepowerbridge.EePowerBridge;
import com.feiyu.eepowerbridge.core.PowerCoreTier;
import com.feiyu.eepowerbridge.item.ModBlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EePowerBridge.MOD_ID);

    public static final Map<PowerCoreTier, DeferredItem<ModBlockItem>> BRIDGES = new LinkedHashMap<>();

    static {
        for (PowerCoreTier tier : PowerCoreTier.values()) {
            BRIDGES.put(tier, ITEMS.register("power_bridge_" + tier.id,
                    () -> new ModBlockItem(ModBlocks.BRIDGES.get(tier).get(),
                            "tooltip.ee_power_bridge.power_bridge", new Item.Properties())));
        }
    }

    private ModItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
