package com.msdoggirl.mekvamp;

import mekanism.api.MekanismIMC;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

public class MekanismListener {
    @SubscribeEvent
	public static void onInterModeEnqueue(InterModEnqueueEvent event)
	{
		MekanismIMC.addMekaSuitHelmetModules(Modules.SUNSCREEN_MODULE, Modules.FEEDING_MODULE);
	}
}

