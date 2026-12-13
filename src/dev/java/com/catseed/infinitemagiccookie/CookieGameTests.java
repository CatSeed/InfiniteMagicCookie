package com.catseed.infinitemagiccookie;

import static com.catseed.infinitemagiccookie.InfiniteMagicCookie.MOD_ID;
import static net.minecraft.core.component.DataComponents.CUSTOM_DATA;
import static net.minecraft.core.component.DataComponents.CUSTOM_NAME;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MOD_ID)
@PrefixGameTestTemplate(false)
public final class CookieGameTests {
    // Expected values from the original 1.0.2 item definitions.
    private static final int[] DURATIONS = {32, 29, 26, 23, 21, 19, 17, 15, 14, 12, 6};

    @GameTest(template = "empty")
    public static void creativeTab(GameTestHelper test) {
        var level = test.getLevel();
        var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getOptional(id("cookies")).orElseThrow();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()));
        var items = List.copyOf(tab.getDisplayItems());
        test.assertValueEqual(items.size(), DURATIONS.length, "creative tab size");
        test.assertTrue(tab.getIconItem().is(cookie(10)), "missing magic cookie icon");
        for (int i = 0; i < items.size(); i++) {
            var stack = items.get(i);
            test.assertTrue(stack.is(cookie(i)), "wrong tab order at LV" + i);
            test.assertValueEqual(stack.getMaxStackSize(), 1, "stack limit LV" + i);
            test.assertValueEqual(stack.hasFoil(), i == 10, "glint LV" + i);
            test.assertValueEqual(stack.getUseAnimation(), UseAnim.EAT, "animation LV" + i);
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void craftAllUpgrades(GameTestHelper test) {
        var level = test.getLevel();
        var cocoa = new ItemStack(Items.COCOA_BEANS);
        var gold = new ItemStack(Items.GOLD_INGOT);
        var center = new ItemStack(Items.COOKIE);
        for (int i = 0; i < DURATIONS.length; i++) {
            var input = CraftingInput.of(3, 3, List.of(cocoa, gold, cocoa, gold, center, gold, cocoa, gold, cocoa));
            var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
            test.assertValueEqual(match.id(), id("cookie_" + i + "_recipe"), "recipe LV" + i);
            test.assertTrue(match.value().getRemainingItems(input).stream().allMatch(ItemStack::isEmpty),
                    "upgrade returned ingredients at LV" + i);
            center = match.value().assemble(input, level.registryAccess());
            test.assertTrue(ItemStack.matches(center, new ItemStack(cookie(i))), "wrong output LV" + i);
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void survivalFoodAndTiming(GameTestHelper test) {
        var player = player(test, GameType.SURVIVAL);
        var food = player.getFoodData();
        for (int i = 0; i < DURATIONS.length; i++) {
            player.setItemInHand(MAIN_HAND, new ItemStack(cookie(i)));
            food.setFoodLevel(12);
            food.setSaturation(0);
            eat(test, player, MAIN_HAND, DURATIONS[i]);
            test.assertValueEqual(food.getFoodLevel(), 16, "hunger LV" + i);
            test.assertValueEqual(food.getSaturationLevel(), 6.4F, "saturation LV" + i);
            food.setFoodLevel(20);
            eat(test, player, MAIN_HAND, DURATIONS[i]);
            test.assertValueEqual(food.getSaturationLevel(), 12.8F, "full hunger saturation LV" + i);
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void offhandPreservesComponents(GameTestHelper test) {
        var player = player(test, GameType.SURVIVAL);
        var registries = test.getLevel().registryAccess();
        var stack = new ItemStack(cookie(9));
        stack.set(CUSTOM_NAME, Component.literal("猫的曲奇"));
        stack.enchant(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING), 1);
        CustomData.update(CUSTOM_DATA, stack, tag -> tag.putInt("custom_value", 0));
        var saved = stack.save(registries);
        player.setItemInHand(OFF_HAND, ItemStack.parse(registries, saved).orElseThrow());
        var held = new ItemStack(Items.APPLE, 3);
        player.setItemInHand(MAIN_HAND, held.copy());
        eat(test, player, OFF_HAND, DURATIONS[9]);
        test.assertValueEqual(player.getOffhandItem().save(registries), saved, "serialized components");
        test.assertTrue(ItemStack.matches(player.getMainHandItem(), held), "main hand changed");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void interruptedUse(GameTestHelper test) {
        var player = player(test, GameType.SURVIVAL);
        var food = player.getFoodData();
        food.setFoodLevel(10);
        var stack = new ItemStack(cookie(0));
        player.setItemInHand(MAIN_HAND, stack);
        stack.use(test.getLevel(), player, MAIN_HAND);
        player.tick();
        player.releaseUsingItem();
        test.assertTrue(ItemStack.matches(player.getMainHandItem(), new ItemStack(cookie(0))), "cancel ate cookie");
        stack.use(test.getLevel(), player, MAIN_HAND);
        player.getInventory().selected = 1;
        player.setItemInHand(MAIN_HAND, new ItemStack(Items.APPLE));
        for (int i = 0; i <= DURATIONS[0]; i++) {
            player.tick();
        }
        test.assertFalse(player.isUsingItem(), "switch did not cancel use");
        test.assertTrue(player.getMainHandItem().is(Items.APPLE), "new hand overwritten");
        test.assertValueEqual(player.getInventory().countItem(cookie(0)), 1, "cookie count after switching");
        test.assertValueEqual(food.getFoodLevel(), 10, "hunger after interruption");
        test.assertEntityNotPresent(EntityType.ITEM);
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void creativeDoesNotDuplicate(GameTestHelper test) {
        var player = player(test, GameType.CREATIVE);
        player.setItemInHand(MAIN_HAND, new ItemStack(cookie(10)));
        eat(test, player, MAIN_HAND, DURATIONS[10]);
        test.succeed();
    }

    private static void eat(GameTestHelper test, Player player, InteractionHand hand, int ticks) {
        var stack = player.getItemInHand(hand);
        var before = stack.copy();
        var food = player.getFoodData();
        int hunger = food.getFoodLevel();
        float saturation = food.getSaturationLevel();
        stack.use(test.getLevel(), player, hand);
        test.assertTrue(player.isUsingItem(), "cannot start eating " + stack);
        test.assertValueEqual(player.getUseItemRemainingTicks(), ticks, "use duration of " + stack);
        for (int i = 1; i < ticks; i++) {
            player.tick();
        }
        test.assertTrue(player.isUsingItem(), "finished early " + stack);
        test.assertValueEqual(food.getFoodLevel(), hunger, "early hunger change");
        test.assertValueEqual(food.getSaturationLevel(), saturation, "early saturation change");
        player.tick();
        test.assertFalse(player.isUsingItem(), "did not finish " + stack);
        test.assertTrue(player.getItemInHand(hand) == stack, "original stack was replaced " + before);
        test.assertTrue(ItemStack.matches(player.getItemInHand(hand), before), "held cookie changed " + before);
        test.assertValueEqual(player.getInventory().countItem(before.getItem()), 1, "cookie count");
        test.assertEntityNotPresent(EntityType.ITEM);
    }

    private static Player player(GameTestHelper test, GameType mode) {
        var player = test.makeMockPlayer(mode);
        mode.updatePlayerAbilities(player.getAbilities());
        player.setPos(test.absoluteVec(new Vec3(1.5, 0.5, 1.5)));
        player.setNoGravity(true);
        return player;
    }

    private static Item cookie(int level) {
        return BuiltInRegistries.ITEM.getOptional(id("cookie_" + level)).orElseThrow();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
