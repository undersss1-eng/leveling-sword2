package com.example.levelingsword;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Optional;

public class LevelingSwordItem extends SwordItem {

    /** Сколько урона нужно получить владельцу для +1 уровня остроты. */
    public static final float DAMAGE_PER_LEVEL = 40.0f;
    /** Максимальный уровень остроты, до которого меч может вырасти. */
    public static final int MAX_SHARPNESS = 10;

    private static final String KEY_PROGRESS = "LevelingDamage";

    public LevelingSwordItem(Item.Settings settings) {
        super(ToolMaterials.NETHERITE, settings.attributeModifiers(
                SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 3, -2.4f)));
    }

    /** Накопленный урон до следующего уровня. */
    public static float getProgress(ItemStack stack) {
        NbtComponent data = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        return data.copyNbt().getFloat(KEY_PROGRESS);
    }

    private static void setProgress(ItemStack stack, float value) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putFloat(KEY_PROGRESS, value));
    }

    public static void addDamageProgress(PlayerEntity player, ItemStack stack, float damage) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        Optional<RegistryEntry.Reference<Enchantment>> opt = world.getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.SHARPNESS);
        if (opt.isEmpty()) return;
        RegistryEntry<Enchantment> sharpness = opt.get();

        int level = EnchantmentHelper.getLevel(sharpness, stack);
        if (level >= MAX_SHARPNESS) return;

        float progress = getProgress(stack) + damage;
        boolean leveled = false;

        while (progress >= DAMAGE_PER_LEVEL && level < MAX_SHARPNESS) {
            progress -= DAMAGE_PER_LEVEL;
            level++;
            leveled = true;
        }
        if (level >= MAX_SHARPNESS) progress = 0;

        setProgress(stack, progress);

        if (leveled) {
            stack.addEnchantment(sharpness, level);
            player.sendMessage(Text.literal("Меч стал острее: Острота " + level)
                    .formatted(Formatting.RED), true);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_ANVIL_USE,
                    SoundCategory.PLAYERS, 0.6f, 1.4f);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.literal(String.format("Прогресс: %.1f / %.0f урона",
                getProgress(stack), DAMAGE_PER_LEVEL)).formatted(Formatting.DARK_RED));
    }
}
