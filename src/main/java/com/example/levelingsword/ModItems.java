package com.example.levelingsword;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item LEVELING_SWORD = Registry.register(
            Registries.ITEM,
            Identifier.of(LevelingSwordMod.MOD_ID, "leveling_sword"),
            new LevelingSwordItem(new Item.Settings().fireproof().maxCount(1)));

    public static void register() {
        // Вызов нужен, чтобы класс загрузился и предмет зарегистрировался.
    }
}
