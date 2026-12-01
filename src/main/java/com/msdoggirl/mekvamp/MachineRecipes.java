package com.msdoggirl.mekvamp;

import de.teamlapen.vampirism.api.VampirismAPI;
import de.teamlapen.vampirism.util.VampireBookManager;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalBuilder;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.basic.BasicChemicalOxidizerRecipe;
import mekanism.api.recipes.basic.BasicNucleosynthesizingRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.common.recipe.serializer.MekanismRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

final class MachineRecipes {
    private static final DeferredRegister<Chemical> CHEMICALS =
            DeferredRegister.create(MekanismAPI.CHEMICAL_REGISTRY_NAME, MekVamp.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, MekVamp.MODID);
    private static final Supplier<RecipeSerializer<BasicNucleosynthesizingRecipe>> BOOK =
            SERIALIZERS.register("random_vampire_book", () -> MekanismRecipeSerializer.nucleosynthesizing(BookRecipe::new));
    private static final Supplier<RecipeSerializer<BasicChemicalOxidizerRecipe>> MEAT =
            SERIALIZERS.register("oxidizing_meat", () -> MekanismRecipeSerializer.itemToChemical(
                    MeatRecipe::new, ChemicalStack.MAP_CODEC, ChemicalStack.STREAM_CODEC));

    static void register(IEventBus bus) {
        CHEMICALS.register("gaseous_impure_blood", () -> new Chemical(ChemicalBuilder.builder().gaseous().tint(0x642727)));
        CHEMICALS.register("gaseous_blood", () -> new Chemical(ChemicalBuilder.builder().gaseous().tint(0xAA101D)));
        CHEMICALS.register(bus);
        SERIALIZERS.register(bus);
    }

    private static final class MeatRecipe extends BasicChemicalOxidizerRecipe {
        MeatRecipe(ItemStackIngredient input, ChemicalStack output) {
            super(input, output);
        }

        private int grinderYield(ItemStack stack) {
            return VampirismAPI.bloodConversionRegistry().getItemBlood(stack).blood();
        }

        @Override
        public boolean test(ItemStack stack) {
            return super.test(stack) && grinderYield(stack) > 0;
        }

        @Override
        public ChemicalStack getOutput(ItemStack stack) {
            return output.copyWithAmount(output.getAmount() * grinderYield(stack));
        }

        @Override
        public RecipeSerializer<BasicChemicalOxidizerRecipe> getSerializer() {
            return MEAT.get();
        }
    }

    private static final class BookRecipe extends BasicNucleosynthesizingRecipe {
        BookRecipe(ItemStackIngredient item, ChemicalStackIngredient chemical, ItemStack output, int duration, boolean perTick) {
            super(item, chemical, output, duration, perTick);
        }

        @Override
        public ItemStack getOutput(ItemStack item, ChemicalStack chemical) {
            return VampireBookManager.getInstance().getRandomBookItem(RandomSource.create());
        }

        @Override
        public RecipeSerializer<BasicNucleosynthesizingRecipe> getSerializer() {
            return BOOK.get();
        }
    }
}
