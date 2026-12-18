package com.example.levelingsword;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroups;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;

public class LevelingSwordMod implements ModInitializer {
    public static final String MOD_ID = "levelingsword";

    @Override
    public void onInitialize() {
        ModItems.register();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(ModItems.LEVELING_SWORD));

        // Срабатывает после того, как игрок реально получил урон.
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!(entity instanceof ServerPlayerEntity player)) return;
            if (blocked || damageTaken <= 0) return;

            // Меч прокачивается, пока он в основной или второй руке.
            for (Hand hand : Hand.values()) {
                var stack = player.getStackInHand(hand);
                if (stack.getItem() instanceof LevelingSwordItem) {
                    LevelingSwordItem.addDamageProgress(player, stack, damageTaken);
                }
            }
        });
    }
}
