package com.feiyu.eepowerbridge.registry;

import com.feiyu.eepowerbridge.EePowerBridge;
import com.feiyu.eepowerbridge.core.PowerCoreTier;
import com.feiyu.eepowerbridge.ee.PowerBridgeDevice;
import com.george_vi.electroenergetics.CEERegistries;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/** EE 设备类型：必须注册进 CEERegistries.SIMULATED_DEVICE_TYPE。 */
public final class ModDeviceTypes {

    public static final DeferredRegister<SimulatedDeviceType<?>> DEVICE_TYPES =
            DeferredRegister.create(CEERegistries.SIMULATED_DEVICE_TYPE, EePowerBridge.MOD_ID);

    public static final DeferredHolder<SimulatedDeviceType<?>, SimulatedDeviceType<PowerBridgeDevice>> POWER_BRIDGE =
            DEVICE_TYPES.register("power_bridge", () -> {
                List<Block> blocks = new ArrayList<>();
                for (PowerCoreTier tier : PowerCoreTier.values()) {
                    blocks.add(ModBlocks.BRIDGES.get(tier).get());
                }
                return new SimulatedDeviceType<>(
                        ResourceLocation.fromNamespaceAndPath(EePowerBridge.MOD_ID, "power_bridge"),
                        (type, level, pos, sd) -> new PowerBridgeDevice(type, level, pos, sd),
                        blocks);
            });

    private ModDeviceTypes() {
    }

    public static void register(IEventBus bus) {
        DEVICE_TYPES.register(bus);
    }
}
