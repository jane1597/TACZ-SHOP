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
    private static final String ZERO_CONTACT_AMMO = "net.zerocontact.item.ammo.GenerateAmmo";
    private ShopItems() {}

    public static List<Entry> entries(Category category) {
        List<Entry> result = new ArrayList<>();
        if (category == Category.GUNS) {
            TimelessAPI.getAllCommonGunIndex().stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().getSort()))
                .forEach(e -> add(result, "gun:" + e.getKey(), GunItemBuilder.create()
                    .setId(e.getKey()).setFireMode(e.getValue().getGunData().getFireModeSet().get(0)).build(), Category.GUNS));
            // Superb Warfare uses its own registered GunItem hierarchy, not TaCZ's gun index.
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id != null && isSuperbWarfareGun(item)) {
                    add(result, "item:" + id, item.getDefaultInstance(), Category.GUNS);
                }
            }
        } else if (category == Category.AMMO) {
            TimelessAPI.getAllCommonAmmoIndex().stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().getSort()))
                .forEach(e -> add(result, "ammo:" + e.getKey(), AmmoItemBuilder.create().setId(e.getKey()).build(), Category.AMMO));
            // ZeroContact cartridge variants are real registered items, not entries in TaCZ's ammo index.
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id != null && (isZeroContactAmmo(item) || isSuperbWarfareAmmo(item))) {
                    add(result, "item:" + id, item.getDefaultInstance(), Category.AMMO);
                }
            }
        } else if (category == Category.EQUIPMENT) {
            TimelessAPI.getAllCommonAttachmentIndex().stream()
                .sorted(Comparator.comparing(e -> e.getKey().toString()))
                .forEach(e -> add(result, "attachment:" + e.getKey(), AttachmentItemBuilder.create().setId(e.getKey()).build(), Category.EQUIPMENT));
        }
        if (category == Category.ARMOR || category == Category.EQUIPMENT || category == Category.OTHER) {
            for (Item item : ForgeRegistries.ITEMS.getValues()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id == null || id.getNamespace().equals("minecraft") || item == Items.AIR) continue;
                if (item instanceof IGun || item instanceof IAmmo || item instanceof IAttachment
                        || isZeroContactAmmo(item) || isSuperbWarfareGun(item) || isSuperbWarfareAmmo(item)) continue;
                Category found = registeredCategory(item);
                if (found == category) add(result, "item:" + id, item.getDefaultInstance(), category);
            }
        }
        result.sort(Comparator.comparingInt(Entry::price).thenComparing(e -> e.stack().getHoverName().getString(), String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    private static boolean isZeroContactAmmo(Item item) {
        return item.getClass().getName().equals(ZERO_CONTACT_AMMO);
    }

    // Keep this integration optional: identify Superb Warfare items by registry namespace
    // and class hierarchy so TaCZ Shop does not need to compile against Superb Warfare.
    private static boolean isSuperbWarfareItem(Item item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        return id != null && id.getNamespace().equals("superbwarfare");
    }

    private static boolean hasSuperbWarfareClass(Item item, String simpleName) {
        for (Class<?> type = item.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("com.atsuishio.superbwarfare.item.gun." + simpleName)
                    || type.getSimpleName().equals(simpleName)) return true;
        }
        return false;
    }

    private static boolean isSuperbWarfareGun(Item item) {
        if (!isSuperbWarfareItem(item)) return false;
        if (hasSuperbWarfareClass(item, "GunItem")) return true;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        String path = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
        return has(path, "rifle", "pistol", "shotgun", "sniper", "machine_gun",
                "submachine_gun", "launcher", "minigun", "revolver", "cannon");
    }

    private static boolean isSuperbWarfareAmmo(Item item) {
        if (!isSuperbWarfareItem(item) || isSuperbWarfareGun(item)) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        String path = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
        String className = item.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return has(path, "ammo", "bullet", "cartridge", "shell", "rocket", "missile", "cannonball")
                || has(className, "ammo", "bullet", "cartridge", "shell");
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
                return AmmoItemBuilder.create().setId(id).setCount(10).build();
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
                ItemStack stack = item.getDefaultInstance();
                if (isZeroContactAmmo(item) || isSuperbWarfareAmmo(item)) {
                    stack.setCount(Math.min(10, stack.getMaxStackSize()));
                }
                return stack;
            }
        } catch (Throwable ignored) {}
        return ItemStack.EMPTY;
    }

    // Ammo prices are for a 10-round purchase. Special cartridges cost more than standard ball ammo.
    public static int buyPrice(ItemStack stack, Category category) {
        int base = Math.max(1, ShopConfig.DEFAULT_BUY_PRICE.get());
        double factor = switch (category) {
            case GUNS -> 18.0;
            case AMMO -> 0.65 * ammoPriceMultiplier(stack);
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

    private static double ammoPriceMultiplier(ItemStack stack) {
        String id = "";
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId != null) id = itemId.toString().toLowerCase(Locale.ROOT);
        if (stack.getItem() instanceof IAmmo ammo) {
            ResourceLocation ammoId = ammo.getAmmoId(stack);
            if (ammoId != null) id += " " + ammoId.toString().toLowerCase(Locale.ROOT);
        }

        // Larger rifle and anti-materiel calibers cost more than common pistol rounds.
        double caliber = 1.0;
        if (has(id, "50bmg", "50_bmg", "338lm", "338", "40mm")) caliber = 2.5;
        else if (has(id, "308", "7.62x54", "762x54", "30_06", "30-06", "68x51", "6.8x51", "12g")) caliber = 1.5;
        else if (has(id, "556x45", "5.56", "545x39", "5.45", "762x39", "7.62x39", "57x28", "5.7x28")) caliber = 1.2;
        else if (has(id, "9mm", "9x19", "45acp", "45_acp", "22wmr", "22_wmr")) caliber = 0.8;
        else if (has(id, "50ae", "357mag", "500mag", "45_70")) caliber = 1.35;

        double special = 1.0;
        if (has(id, "incendiary", "dragon_breath", "dragon-breath", "explosive")) special = 2.5;
        else if (has(id, "ap", "armor_piercing", "armor-piercing", "m993", "m995", "bp", "bs", "api")) special = 1.9;
        else if (has(id, "flechette", "slug", "rip", "tac-x", "tac_x")) special = 1.6;
        else if (has(id, "tracer", "m856", "m856a1")) special = 1.25;
        else if (has(id, "hp", "hollow", "sp", "soft_point")) special = 1.15;
        else if (has(id, "smoke")) special = 1.8;
        return caliber * special;
    }

    public static int sellPrice(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Category category = categoryOf(stack);
        int buy = buyPrice(stack, category);
        if (category == Category.AMMO) buy = Math.max(1, buy / 10);
        int percent = Math.max(0, ShopConfig.DEFAULT_SELL_PRICE.get());
        return (int)((long)buy * percent / 100L);
    }

    public static Category categoryOf(ItemStack stack) {
        if (stack.getItem() instanceof IGun || isSuperbWarfareGun(stack.getItem())) return Category.GUNS;
        if (stack.getItem() instanceof IAmmo || isZeroContactAmmo(stack.getItem()) || isSuperbWarfareAmmo(stack.getItem())) return Category.AMMO;
        if (stack.getItem() instanceof IAttachment) return Category.EQUIPMENT;
        return registeredCategory(stack.getItem());
    }

    public static String modId(ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id == null ? "unknown" : id.getNamespace();
    }

    private static Category registeredCategory(Item item) {
        if (item instanceof ArmorItem || item instanceof ShieldItem) return Category.ARMOR;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        String p = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
        if (has(p, "scope", "sight", "grip", "suppressor", "attachment", "holster", "vest", "helmet", "backpack", "equipment", "magazine", "plate", "rig", "uniform", "mask", "nvg", "headset", "repair_kit")) return Category.EQUIPMENT;
        return Category.OTHER;
    }
    private static boolean has(String s, String... words) {
        for (String word : words) if (s.contains(word)) return true;
        return false;
    }
}
