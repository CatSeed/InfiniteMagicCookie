package com.catseed.infinitemagiccookie;

import java.util.List;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class InfiniteCookieItem extends Item {
    private static final int NUTRITION = 4;

    InfiniteCookieItem(int eatTicks, boolean magic) {
        super(properties(eatTicks, magic));
    }

    private static Properties properties(int eatTicks, boolean magic) {
        float saturation = FoodConstants.saturationByModifier(NUTRITION, FoodConstants.FOOD_SATURATION_GOOD);
        float seconds = (float) eatTicks / SharedConstants.TICKS_PER_SECOND;
        FoodProperties food = new FoodProperties(NUTRITION, saturation, true, seconds, Optional.empty(), List.of());
        Properties properties = new Properties().stacksTo(1).food(food);
        if (magic) {
            properties.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
        return properties;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        if (eater instanceof Player && !eater.hasInfiniteMaterials()) {
            // Let vanilla consume a copy for hunger, stats and advancements. Keep the held stack intact.
            super.finishUsingItem(stack.copy(), level, eater);
            return stack;
        }
        return super.finishUsingItem(stack, level, eater);
    }
}
