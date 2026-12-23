package com.misterd.vpu.compat.jade;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.world.level.block.SpawnerBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(Vanillaplusutils.MOD_ID)
public class VPUJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(SpawnerUpgradeProvider.INSTANCE, SpawnerBlock.class);
    }
}