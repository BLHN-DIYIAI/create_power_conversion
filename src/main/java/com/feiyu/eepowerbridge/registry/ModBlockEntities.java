package com.feiyu.eepowerbridge.registry;

import com.feiyu.eepowerbridge.EePowerBridge;
import com.feiyu.eepowerbridge.block.entity.PowerBridgeBlockEntity;
import com.feiyu.eepowerbridge.core.PowerCoreTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EePowerBridge.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerBridgeBlockEntity>> POWER_BRIDGE =
            BLOCK_ENTITIES.register("power_bridge", () -> {
                List<Block> blocks = new ArrayList<>();
                for (PowerCoreTier tier : PowerCoreTier.values()) {
                    blocks.add(ModBlocks.BRIDGES.get(tier).get());
                }
                return BlockEntityType.Builder.of(PowerBridgeBlockEntity::new, blocks.toArray(Block[]::new)).build(null);
            });

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
