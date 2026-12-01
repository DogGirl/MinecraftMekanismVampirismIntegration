package com.msdoggirl.mekvamp;


import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AutoFeedingModule implements ICustomModule<AutoFeedingModule> {
    @Override
    public void tickServer(IModule<AutoFeedingModule> module, IModuleContainer container, ItemStack stack, Player player) {
        AutofeederLogic.tick(player);
    }
}
