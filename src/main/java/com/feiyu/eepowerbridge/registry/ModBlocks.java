package com.feiyu.eepowerbridge.registry;

import com.feiyu.eepowerbridge.EePowerBridge;
import com.feiyu.eepowerbridge.block.PowerBridgeBlock;
import com.feiyu.eepowerbridge.core.PowerCoreTier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EePowerBridge.MOD_ID);

    public static final Map<PowerCoreTier, DeferredBlock<Block>> BRIDGES = new LinkedHashMap<>();

    static {
        for (PowerCoreTier tier : PowerCoreTier.values()) {
            BRIDGES.put(tier, BLOCKS.register("power_bridge_" + tier.id,
                    () -> new PowerBridgeBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL).strength(5.0F, 10.0F)
                            .requiresCorrectToolForDrops().sound(SoundType.COPPER))));
        }
    }

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
