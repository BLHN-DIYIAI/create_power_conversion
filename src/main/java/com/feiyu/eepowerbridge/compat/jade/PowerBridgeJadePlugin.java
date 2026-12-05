package com.feiyu.eepowerbridge.compat.jade;

import com.feiyu.eepowerbridge.block.PowerBridgeBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class PowerBridgeJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(PowerBridgeDataProvider.INSTANCE, PowerBridgeBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(PowerBridgeComponentProvider.INSTANCE, PowerBridgeBlock.class);
    }
}
