package com.feiyu.eepowerbridge.compat.jade;

import com.feiyu.eepowerbridge.EePowerBridge;
import com.feiyu.eepowerbridge.block.entity.PowerBridgeBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum PowerBridgeDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(EePowerBridge.MOD_ID, "power_bridge_data");

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof PowerBridgeBlockEntity be)) {
            return;
        }
        tag.putBoolean("formed", true);
        tag.putBoolean("running", be.isRunning());
        tag.putBoolean("source", be.isSourceMode());
        tag.putBoolean("full", be.isFull());
        tag.putInt("maxVoltage", be.maxVoltage());
        tag.putInt("maxRate", be.maxFePerTick());
        tag.putInt("stored", (int) Math.min(Integer.MAX_VALUE, be.getStoredEnergy()));
        tag.putInt("capacity", be.getCapacity());
        tag.putDouble("measured", be.getLastVoltage());
        tag.putString("tier", be.tier().id);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
