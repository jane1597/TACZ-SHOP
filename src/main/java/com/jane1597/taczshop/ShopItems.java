package com.jane1597.taczshop;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public final class ShopItems {
    public enum Category { GUNS, AMMO, ARMOR, EQUIPMENT, OTHER }
    public record Entry(String key, ItemStack stack, Category category, int price) {}
    private ShopItems() {}

    public static List<Entry> entries(Category category) {
        List<Entry> result = new ArrayList<>();
        if (category == Category.GUNS) {
            TimelessAPI.getAllCommonGunIndex().stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().getSort()))
                .forEach(e -> add(result, "gun:" + e.getKey(), GunItemBuilder.create()
                    .setId(e.getKey()).setFireMode(e.getValue().getGunData().getFireModeSet().get(0)).build(), Category.GUNS));
        } else if (category == Category.AMMO) {
            TimelessAPI.getAllCommonAmmoIndex().stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().getSort()))
                .forEach(e -> add(result, "ammo:" + e.getKey(), AmmoItemBuilder.create().setId(e.getKey()).build(), Category.AMMO));
        } else if (category == Category.EQUIPMENT) {
            TimelessAPI.getAllCommonAttachmentIndex().stream()
                .sorted(Comparator.comparing(e -> e.getKey().toString()))
                .forEach(e -> add(result, "attachment:" + e.getKey(), AttachmentItemBuilder.create().setId(e.getKey()).build(), Category.EQUIPMENT));
        }
        if (category == Category.ARMOR || category == Category.EQUIPMENT || category == Category.OTHER) {
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id == null || id.getNamespace().equals("minecraft") || item == Items.AIR) continue;
                if (item instanceof IGun || item instanceof IAmmo || item instanceof IAttachment) continue;
                Category found = registeredCategory(item);
                if (found == category) add(result, "item:" + id, item.getDefaultInstance(), category);
            }
        }
        result.sort(Comparator.comparingInt(Entry::price).thenComparing(e -> e.stack().getHoverName().getString(), String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    private static void add(List<Entry> list, String key, ItemStack stack, Category category) {
        if (stack != null && !stack.isEmpty()) list.add(new Entry(key, stack, category, buyPrice(stack, category)));
    }

    public static ItemStack createBuyStack(String key) {
        try {
            if (key.startsWith("gun:")) {
                ResourceLocation id = ResourceLocation.tryParse(key.substring(4));
                if (id == null || TimelessAPI.getCommonGunIndex(id).isEmpty()) return ItemStack.EMPTY;
                var index = TimelessAPI.getCommonGunIndex(id).orElseThrow();
                return GunItemBuilder.create().setId(id).setFireMode(index.getGunData().getFireModeSet().get(0)).build();
            }
            if (key.startsWith("ammo:")) {
                ResourceLocation id = ResourceLocation.tryParse(key.substring(5));
                if (id == null || TimelessAPI.getCommonAmmoIndex(id).isEmpty()) return ItemStack.EMPTY;
                return AmmoItemBuilder.create().setId(id).build();
            }
            if (key.startsWith("attachment:")) {
                ResourceLocation id = ResourceLocation.tryParse(key.substring(11));
                if (id == null || TimelessAPI.getCommonAttachmentIndex(id).isEmpty()) return ItemStack.EMPTY;
                return AttachmentItemBuilder.create().setId(id).build();
            }
            if (key.startsWith("item:")) {
                ResourceLocation id = ResourceLocation.tryParse(key.substring(5));
                Item item = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
                if (item == null || id.getNamespace().equals("minecraft") || item == Items.AIR) return ItemStack.EMPTY;
                return item.getDefaultInstance();
            }
        } catch (Throwable ignored) {}
        return ItemStack.EMPTY;
    }

    public static int buyPrice(ItemStack stack, Category category) {
        int base = Math.max(1, ShopConfig.DEFAULT_BUY_PRICE.get());
        double factor = switch (category) {
            case GUNS -> 18.0;
            case AMMO -> 0.65;
            case ARMOR -> 9.0;
            case EQUIPMENT -> 5.0;
            case OTHER -> 3.0;
        };
        Rarity rarity = stack.getRarity();
        if (rarity == Rarity.UNCOMMON) factor *= 1.25;
        else if (rarity == Rarity.RARE) factor *= 1.75;
        else if (rarity == Rarity.EPIC) factor *= 2.5;
        return (int)Math.max(1, Math.min(Integer.MAX_VALUE, Math.round(base * factor)));
    }

    public static int sellPrice(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Category category = categoryOf(stack);
        int buy = buyPrice(stack, category);
        int percent = Math.max(0, ShopConfig.DEFAULT_SELL_PRICE.get());
        return (int)Math.max(1, (long)buy * percent / 100L);
    }

    public static Category categoryOf(ItemStack stack) {
        if (stack.getItem() instanceof IGun) return Category.GUNS;
        if (stack.getItem() instanceof IAmmo) return Category.AMMO;
        if (stack.getItem() instanceof IAttachment) return Category.EQUIPMENT;
        return registeredCategory(stack.getItem());
    }

    private static Category registeredCategory(Item item) {
        if (item instanceof ArmorItem || item instanceof ShieldItem) return Category.ARMOR;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        String p = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
        if (has(p, "scope", "sight", "grip", "suppressor", "attachment", "holster", "vest", "helmet", "backpack", "equipment", "magazine")) return Category.EQUIPMENT;
        return Category.OTHER;
    }
    private static boolean has(String s, String... words) {
        for (String word : words) if (s.contains(word)) return true;
        return false;
    }
}
