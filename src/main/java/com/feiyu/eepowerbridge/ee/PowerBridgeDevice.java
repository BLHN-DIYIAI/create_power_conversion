package com.feiyu.eepowerbridge.ee;

import com.feiyu.eepowerbridge.block.PowerBridgeBlock;
import com.feiyu.eepowerbridge.block.entity.PowerBridgeBlockEntity;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import com.george_vi.electroenergetics.foundation.device.SimpleElectricalDevice;
import com.george_vi.electroenergetics.simulation.BridgeCollector;
import com.george_vi.electroenergetics.simulation.SimulationResults;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 单方块上的 EE 设备（两节点模型）：
 *   node 0 = 正极面
 *   node 1 = 负极面
 *
 * FE → EE：energyLimitedSource(0, 1, 缓冲, 核心电压)，对外提供电势差
 * EE → FE：resistor(0, 1, V²/功率) 当负载，按电势差把 FE 存进缓冲
 */
public class PowerBridgeDevice extends SimpleElectricalDevice {

    private double measuredVoltage = 0.0D;
    private PowerBridgeBlockEntity cachedBe = null;   // 每 tick 只查一次

    public PowerBridgeDevice(SimulatedDeviceType<?> type, Level level, BlockPos pos, DevicesSavedData sd) {
        super(level, pos, sd, type);
    }

    /** preTick 里取一次，postTick 直接复用 */
    private PowerBridgeBlockEntity refreshBe() {
        cachedBe = level != null && level.getBlockEntity(pos) instanceof PowerBridgeBlockEntity entity
                ? entity : null;
        return cachedBe;
    }

    @Override
    public void preTick(BridgeCollector bc) {
        super.preTick(bc);

        PowerBridgeBlockEntity be = refreshBe();
        if (be == null || !be.isRunning()) {
            bc.builder(pos).resistor(0, 1, 1000.0D);
            return;
        }

        if (be.isSourceMode()) {
            // FE -> EE
            if (be.getStoredEnergy() > 1.0D) {
                bc.builder(pos).energyLimitedSource(0, 1, be.getStoredEnergy(), be.maxVoltage());
            } else {
                bc.builder(pos).resistor(0, 1, 1000.0D);
            }
        } else {
            // EE -> FE
            if (measuredVoltage >= 1.0D) {
                double watts = Math.max(1.0D, be.maxFePerTick());
                bc.builder(pos).resistor(0, 1, (measuredVoltage * measuredVoltage) / watts);
            } else {
                bc.builder(pos).resistor(0, 1, 1000.0D);
            }
        }
    }

    @Override
    public void postTick(SimulationResults results) {
        super.postTick(results);

        PowerBridgeBlockEntity be = cachedBe;
        if (be == null) {
            return;
        }

        double voltage = Math.abs(results.getVoltageAt(pos, 0, 1));
        double current = Math.abs(results.getCurrentThrough(pos, 0, 1));
        if (!Double.isFinite(voltage)) {
            return;
        }
        measuredVoltage = voltage;
        be.reportMeasurements(voltage, current);

        int maxRate = be.maxFePerTick();
        int maxV = Math.max(1, be.maxVoltage());

        if (be.isSourceMode()) {
            // 空载不扣 FE
            double power = Math.min(maxRate, current * voltage);
            if (power > 0.01D) {
                be.consumeFe(power);
            }
        } else {
            // 按电势差等比例产 FE
            double fe = maxRate * Math.min(1.0D, voltage / maxV);
            if (fe > 0.01D) {
                be.produceFe(fe);
            }
        }
    }

    @Override
    public boolean shouldRemove(BlockState oldState, BlockState newState) {
        return !(newState.getBlock() instanceof PowerBridgeBlock);
    }
}
