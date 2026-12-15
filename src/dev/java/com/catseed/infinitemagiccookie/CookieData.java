package com.catseed.infinitemagiccookie;

import static com.catseed.infinitemagiccookie.InfiniteMagicCookie.COOKIES;
import static com.catseed.infinitemagiccookie.InfiniteMagicCookie.MOD_ID;
import static com.catseed.infinitemagiccookie.InfiniteMagicCookie.TAB_TITLE;

import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = MOD_ID)
public final class CookieData {
    @SubscribeEvent
    public static void gather(GatherDataEvent event) {
        var generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        generator.addProvider(event.includeServer(), new RecipeProvider(output, event.getLookupProvider()) {
            @Override
            protected void buildRecipes(RecipeOutput recipes) {
                ItemLike center = Items.COOKIE;
                for (var cookie : COOKIES) {
                    ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, cookie)
                            .define('C', Items.COCOA_BEANS)
                            .define('G', Items.GOLD_INGOT)
                            .define('X', center)
                            .pattern("CGC")
                            .pattern("GXG")
                            .pattern("CGC")
                            .unlockedBy("has_cookie", has(center))
                            .save(recipes, cookie.getId().withSuffix("_recipe"));
                    center = cookie;
                }
            }
        });
        generator.addProvider(event.includeClient(), new ItemModelProvider(output, MOD_ID, event.getExistingFileHelper()) {
            @Override
            protected void registerModels() {
                COOKIES.forEach(cookie -> basicItem(cookie.getId()));
            }
        });
        generator.addProvider(event.includeClient(), new DataProvider() {
            @Override
            public CompletableFuture<?> run(CachedOutput cache) {
                var paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures/item");
                JsonObject animation = new JsonObject();
                animation.addProperty("frametime", 2);
                JsonObject metadata = new JsonObject();
                metadata.add("animation", animation);
                return CompletableFuture.allOf(COOKIES.stream()
                        .map(cookie -> DataProvider.saveStable(cache, metadata, paths.file(cookie.getId(), "png.mcmeta")))
                        .toArray(CompletableFuture[]::new));
            }

            @Override public String getName() { return "Infinite Magic Cookie animations"; }
        });
        generator.addProvider(event.includeClient(), language(output, "zh_cn",
                "无限曲奇组件", "无限曲奇 LV", "无限魔法曲奇"));
        generator.addProvider(event.includeClient(), language(output, "en_us",
                "Infinite Cookies", "Infinite Cookie LV", "Infinite Magic Cookie"));
    }

    private static LanguageProvider language(PackOutput output, String locale, String title, String prefix, String magic) {
        return new LanguageProvider(output, MOD_ID, locale) {
            @Override
            protected void addTranslations() {
                add(TAB_TITLE, title);
                for (int level = 0; level < COOKIES.size() - 1; level++) {
                    add(COOKIES.get(level).get(), prefix + level);
                }
                add(COOKIES.getLast().get(), magic);
            }
        };
    }
}
