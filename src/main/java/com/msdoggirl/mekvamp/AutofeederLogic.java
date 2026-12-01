package com.msdoggirl.mekvamp;


import de.teamlapen.vampirism.api.VReference;
import de.teamlapen.vampirism.api.VampirismAPI;
import de.teamlapen.vampirism.api.entity.player.vampire.IBloodStats;
import de.teamlapen.vampirism.api.entity.player.vampire.IVampirePlayer;
import de.teamlapen.vampirism.entity.vampire.DrinkBloodContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;



public class AutofeederLogic {
    private static final int BLOOD_STEP = 100; // mB per feed step


    public static void tick(Player player) {
        // Server-side only
        if (player.level().isClientSide) return;

        // Only act on vampires
        if (VampirismAPI.factionRegistry().getFaction(player) != VReference.VAMPIRE_FACTION) return;

        CompoundTag data = player.getPersistentData();
        long currentTime = player.level().getGameTime();
        long lastFeed = data.getLong("mekvamp_last_feed");


        IVampirePlayer vampire = VampirismAPI.getVampirePlayer(player).orElse(null);
        if (vampire == null) return;

        IBloodStats stats = vampire.getBloodStats();
        if (stats == null) return;

        if (currentTime - lastFeed < 200) return;

        int current = stats.getBloodLevel();
        int max = stats.getMaxBlood();
        int missing = max - current;
        if (missing <= 0) return;

        int request = Math.min(BLOOD_STEP, missing) * 100;


        for (int slot = 0; slot < player.getInventory().items.size(); slot++) {
            ItemStack stack = player.getInventory().items.get(slot);
            if (stack.isEmpty()) continue;
            var handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
            if (handler == null) continue;

            FluidStack wanted = new FluidStack(VReference.BLOOD.get(), request);
            int available = handler.drain(wanted, IFluidHandler.FluidAction.SIMULATE).getAmount();
            int wholePoints = available / 100;
            if (wholePoints == 0) continue;

            DrinkBloodContext context = new DrinkBloodContext(stack.copy());
            wanted.setAmount(wholePoints * 100);
            int gained = handler.drain(wanted, IFluidHandler.FluidAction.EXECUTE).getAmount() / 100;
            player.getInventory().setItem(slot, handler.getContainer());
            if (gained > 0) {
                vampire.drinkBlood(gained, 0, context);
                data.putLong("mekvamp_last_feed", currentTime);
                return;
            }
        }
    }
}
