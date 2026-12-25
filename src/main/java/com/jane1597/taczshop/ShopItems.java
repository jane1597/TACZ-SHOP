package com.jane1597.taczshop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Locale;
public final class ShopItems {
 public enum Category { GUNS,AMMO,ARMOR,EQUIPMENT,OTHER } private ShopItems(){}
 public static Category category(Item item){
  ResourceLocation id=ForgeRegistries.ITEMS.getKey(item); if(item instanceof ArmorItem||item instanceof ShieldItem)return Category.ARMOR;
  String p=id==null?"":id.getPath().toLowerCase(Locale.ROOT);
  if(has(p,"ammo","bullet","cartridge","shell","magazine","mag"))return Category.AMMO;
  if(has(p,"gun","rifle","pistol","shotgun","sniper","revolver","firearm","smg","weapon"))return Category.GUNS;
  if(has(p,"scope","sight","grip","suppressor","attachment","holster","vest","helmet","backpack","equipment"))return Category.EQUIPMENT;
  return Category.OTHER;
 }
 private static boolean has(String s,String... words){for(String w:words)if(s.contains(w))return true;return false;}
 public static int buyPrice(Item i){return ShopConfig.DEFAULT_BUY_PRICE.get();}
 public static int sellPrice(Item i){return i==Items.AIR?0:ShopConfig.DEFAULT_SELL_PRICE.get();}
 public static boolean isSellable(Item i){return i!=Items.AIR;}
}
