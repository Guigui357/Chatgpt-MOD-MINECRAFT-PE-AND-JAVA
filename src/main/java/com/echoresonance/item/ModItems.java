package com.echoresonance.item;

import com.echoresonance.EchoResonance;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {

    public static final Item RESONANT_WAND = Registry.register(
            Registries.ITEM,
            Identifier.of(EchoResonance.MOD_ID, "resonant_wand"),
            new ResonantWandItem(new Item.Settings().maxCount(1))
    );

    private ModItems() {
    }

    public static void initialize() {
        EchoResonance.LOGGER.info("Registrando itens do EchoResonance");
    }
}
