package com.msdoggirl.mekvamp;

import de.teamlapen.vampirism.api.VReference;
import de.teamlapen.vampirism.api.VampirismAPI;
import de.teamlapen.vampirism.core.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SunscreenModule implements ICustomModule<SunscreenModule> {
    @Override
    public void tickServer(IModule<SunscreenModule> module, IModuleContainer container, ItemStack stack, Player player) {
        if (VampirismAPI.factionRegistry().getFaction(player) == VReference.VAMPIRE_FACTION
                && VampirismAPI.sundamageRegistry().isGettingSundamage(player, player.level())
                && module.getContainerEnergy(stack) >= 50) {
            module.useEnergy(player, stack, 50, false);
            player.addEffect(new MobEffectInstance(ModEffects.SUNSCREEN, 60, 5, false, false));
        }
    }
}
