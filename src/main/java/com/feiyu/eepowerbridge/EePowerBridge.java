package com.feiyu.eepowerbridge;

import com.feiyu.eepowerbridge.registry.ModBlockEntities;
import com.feiyu.eepowerbridge.registry.ModBlocks;
import com.feiyu.eepowerbridge.registry.ModCreativeTabs;
import com.feiyu.eepowerbridge.registry.ModDeviceTypes;
import com.feiyu.eepowerbridge.registry.ModItems;
import com.feiyu.eepowerbridge.registry.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EePowerBridge.MOD_ID)
public class EePowerBridge {

    public static final String MOD_ID = "ee_power_bridge";
    public static final Logger LOGGER = LoggerFactory.getLogger("ee_power_bridge");

    public EePowerBridge(IEventBus modBus) {
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModDeviceTypes.register(modBus);
        ModMenus.register(modBus);
        ModCreativeTabs.register(modBus);

        modBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.POWER_BRIDGE.get(),
                (be, side) -> be.energyStorage()
        );
    }
}
