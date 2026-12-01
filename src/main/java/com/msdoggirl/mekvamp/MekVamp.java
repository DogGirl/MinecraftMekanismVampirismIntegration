package com.msdoggirl.mekvamp;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(MekVamp.MODID)
public class MekVamp {
    public static final String MODID = "mekvamp";

    public MekVamp(IEventBus modBus) {
        MachineRecipes.register(modBus);
        Items.ITEMS.register(modBus);
        Modules.MODULES.register(modBus);
        modBus.addListener(MekanismListener::onInterModeEnqueue);
        modBus.addListener(this::addToCreativeTabs);
    }

    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(Items.SUNSCREEN_MODULE.get());
            event.accept(Items.FEEDING_MODULE.get());
        }
    }
}
