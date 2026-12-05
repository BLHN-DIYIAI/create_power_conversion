package com.feiyu.eepowerbridge.block.entity;

import com.feiyu.eepowerbridge.block.PowerBridgeBlock;
import com.feiyu.eepowerbridge.core.PowerCoreTier;
import com.feiyu.eepowerbridge.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** 电力转化机本体：缓冲 FE、方向、运行开关、CEE 正负极两个节点的状态。 */
public class PowerBridgeBlockEntity extends BlockEntity implements ContainerData {

    public static final int BUFFER_PER_TIER = 1_000_000;

    private double storedFe = 0.0D;
    private boolean sourceMode = false;   // true = FE → EE，false = EE → FE
    private boolean running = true;
    private int dirtyTimer = 0;
    private double lastVoltage = 0.0D;
    private double lastCurrent = 0.0D;

    private final IEnergyStorage energy = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            double space = getCapacity() - storedFe;
            int accepted = (int) Math.min(maxReceive, Math.max(0.0D, space));
            if (!simulate && accepted > 0) {
                storedFe += accepted;
                setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int given = (int) Math.min(maxExtract, Math.max(0.0D, storedFe));
            if (!simulate && given > 0) {
                storedFe -= given;
                setChanged();
            }
            return given;
        }

        @Override
        public int getEnergyStored() {
            return (int) Math.min(Integer.MAX_VALUE, Math.max(0.0D, storedFe));
        }

        @Override
        public int getMaxEnergyStored() {
            return getCapacity();
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    };

    public PowerBridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_BRIDGE.get(), pos, state);
    }

    public PowerCoreTier tier() {
        return getBlockState().getBlock() instanceof PowerBridgeBlock block
                ? block.tier() : PowerCoreTier.COPPER;
    }

    public int maxVoltage() {
        return tier().maxVoltage;
    }

    public int maxFePerTick() {
        return tier().maxFePerTick;
    }

    public int getCapacity() {
        return BUFFER_PER_TIER;
    }

    public double getStoredEnergy() {
        return storedFe;
    }

    public boolean isFull() {
        return storedFe >= getCapacity() - 1.0D;
    }

    public boolean isSourceMode() {
        return sourceMode;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean value) {
        running = value;
        setChanged();
    }

    public void toggleMode() {
        sourceMode = !sourceMode;
        setChanged();
    }

    public double getLastVoltage() {
        return lastVoltage;
    }

    public double getLastCurrent() {
        return lastCurrent;
    }

    public void reportMeasurements(double voltage, double current) {
        lastVoltage = voltage;
        lastCurrent = current;
    }

    /** 每 tick 都会调用：只在累计够 20 tick 或有明显变化时标脏，避免频繁触发区块保存 */
    private void markDirtyThrottled() {
        if (++dirtyTimer >= 20) {
            dirtyTimer = 0;
            setChanged();
        }
    }

    public void produceFe(double amount) {
        if (amount <= 0) {
            return;
        }
        storedFe = Math.min(getCapacity(), storedFe + amount);
        markDirtyThrottled();
    }

    public void consumeFe(double amount) {
        if (amount <= 0) {
            return;
        }
        storedFe = Math.max(0.0D, storedFe - amount);
        markDirtyThrottled();
    }

    public IEnergyStorage energyStorage() {
        return energy;
    }

    // ContainerData：0 运行 / 1 模式 / 2 缓冲 / 3 电压 / 4 实测 / 5 容量
    @Override
    public int get(int index) {
        return switch (index) {
            case 0 -> running ? 1 : 0;
            case 1 -> sourceMode ? 1 : 0;
            case 2 -> (int) Math.min(Integer.MAX_VALUE, storedFe);
            case 3 -> maxVoltage();
            case 4 -> (int) lastVoltage;
            case 5 -> getCapacity();
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
    }

    @Override
    public int getCount() {
        return 6;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("Fe", storedFe);
        tag.putBoolean("SourceMode", sourceMode);
        tag.putBoolean("Running", running);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedFe = tag.getDouble("Fe");
        sourceMode = tag.getBoolean("SourceMode");
        running = !tag.contains("Running") || tag.getBoolean("Running");
    }
}
