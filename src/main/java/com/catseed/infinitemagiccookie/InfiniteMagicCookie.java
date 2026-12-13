package com.catseed.infinitemagiccookie;

import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(InfiniteMagicCookie.MOD_ID)
public final class InfiniteMagicCookie {
    public static final String MOD_ID = "infinitemagiccookie";
    static final String TAB_TITLE = "itemGroup." + MOD_ID;
    private static final int[] EAT_TICKS = {32, 29, 26, 23, 21, 19, 17, 15, 14, 12, 6};
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    static final List<DeferredItem<InfiniteCookieItem>> COOKIES = IntStream.range(0, EAT_TICKS.length)
            .mapToObj(level -> ITEMS.register("cookie_" + level,
                    () -> new InfiniteCookieItem(EAT_TICKS[level], level == EAT_TICKS.length - 1)))
            .toList();

    public InfiniteMagicCookie(IEventBus modBus) {
        ITEMS.register(modBus);
        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
        tabs.register("cookies", () -> CreativeModeTab.builder()
                .title(Component.translatable(TAB_TITLE))
                .icon(COOKIES.getLast()::toStack)
                .displayItems(COOKIES)
                .build());
        tabs.register(modBus);
    }
}
