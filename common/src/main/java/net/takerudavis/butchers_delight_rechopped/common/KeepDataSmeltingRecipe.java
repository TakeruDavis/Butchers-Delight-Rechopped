package net.takerudavis.butchers_delight_rechopped.common;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.common.dict.NameEffectDictionary;

import java.util.List;
import java.util.function.Supplier;

public class KeepDataSmeltingRecipe extends SmeltingRecipe {

    private static final List<String> KEPT_KEYS = List.of(AbstractCarcassBlock.HORNS_KEY, AbstractCarcassBlock.ADDONS_KEY);

    public static class Serializer implements RecipeSerializer<KeepDataSmeltingRecipe> {
        private static KeepDataSmeltingRecipe wrap(SmeltingRecipe r) {
            return new KeepDataSmeltingRecipe(r.getId(), r.getGroup(), r.category(), r.getIngredients().get(0),
                    r.getResultItem(RegistryAccess.EMPTY), r.getExperience(), r.getCookingTime());
        }

        @Override
        public KeepDataSmeltingRecipe fromJson(ResourceLocation resourceLocation, JsonObject jsonObject) {
            return wrap(SMELTING_RECIPE.fromJson(resourceLocation, jsonObject));
        }

        @Override
        public KeepDataSmeltingRecipe fromNetwork(ResourceLocation resourceLocation, FriendlyByteBuf friendlyByteBuf) {
            return wrap(SMELTING_RECIPE.fromNetwork(resourceLocation, friendlyByteBuf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf friendlyByteBuf, KeepDataSmeltingRecipe recipe) {
            SMELTING_RECIPE.toNetwork(friendlyByteBuf, recipe);
        }
    }

    public static Supplier<RecipeSerializer<?>> SERIALIZER;

    public KeepDataSmeltingRecipe(ResourceLocation resourceLocation, String string, CookingBookCategory cookingBookCategory, Ingredient ingredient, ItemStack itemStack, float f, int i) {
        super(resourceLocation, string, cookingBookCategory, ingredient, itemStack, f, i);
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack result = super.assemble(container, registryAccess);
        CompoundTag input = BlockItem.getBlockEntityData(container.getItem(0));
        if (input == null) return result;

        for (String key : KEPT_KEYS) {
            if (input.contains(key)) {
                result.getOrCreateTagElement("BlockEntityTag").put(key, input.get(key).copy());
            }
        }

        if (input.contains(AbstractCarcassBlock.NAME_EFFECT_KEY)
                && NameEffectDictionary.survives(input, NameEffectDictionary.Transition.SKULL))
            result.getOrCreateTagElement("BlockEntityTag")
                    .putString(AbstractCarcassBlock.NAME_EFFECT_KEY, input.getString(AbstractCarcassBlock.NAME_EFFECT_KEY));

        return result;
    }

    @Override
    public  RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }
}
