package com.feiyu.eepowerbridge.ee;

import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import com.george_vi.electroenergetics.foundation.device.SimpleElectricalDevice;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.george_vi.electroenergetics.simulation.BridgeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * 负极接口：每 tick 把自身节点接到地（电势 = 0 V）。
 * 这样正极相对负极就是核心块的最高电压。
 */
public class CeeNegativeDevice extends SimpleElectricalDevice {

    private static final double GROUND_RESISTANCE = 0.001D;

    public CeeNegativeDevice(SimulatedDeviceType<?> type, Level level, BlockPos pos, DevicesSavedData sd) {
        super(level, pos, sd, type);
    }

    @Override
    public void preTick(BridgeCollector bc) {
        super.preTick(bc);
        bc.ground(new InWorldNode(0, pos), GROUND_RESISTANCE);
    }
}
