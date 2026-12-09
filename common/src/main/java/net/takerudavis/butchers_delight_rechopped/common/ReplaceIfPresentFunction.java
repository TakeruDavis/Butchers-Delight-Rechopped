package net.takerudavis.butchers_delight_rechopped.common;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ReplaceIfPresentFunction extends LootItemConditionalFunction {

    private final ResourceLocation item;

    public static Supplier<LootItemFunctionType> TYPE;

    public static class Serializer extends LootItemConditionalFunction.Serializer<ReplaceIfPresentFunction> {
        @Override
        public void serialize(JsonObject jsonObject, ReplaceIfPresentFunction lootItemConditionalFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, lootItemConditionalFunction, jsonSerializationContext);
            jsonObject.addProperty("item", lootItemConditionalFunction.item.toString());
        }

        @Override
        public ReplaceIfPresentFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(jsonObject, "item"));
            return new ReplaceIfPresentFunction(lootItemConditions, id);
        }
    }

    protected ReplaceIfPresentFunction(LootItemCondition[] lootItemConditions, ResourceLocation item) {
        super(lootItemConditions);
        this.item = item;
    }

    @Override
    public LootItemFunctionType getType() {
        return TYPE.get();
    }

    protected @NotNull ItemStack run(ItemStack stack, LootContext context) {
        if (!BuiltInRegistries.ITEM.containsKey(item)) return stack;

        ItemStack newStack = new ItemStack(BuiltInRegistries.ITEM.get(item));
        newStack.setCount(stack.getCount());
        return newStack;
    }

}
