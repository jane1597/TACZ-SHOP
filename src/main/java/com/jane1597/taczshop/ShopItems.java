package com.jane1597.taczshop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Locale;
public final class ShopItems {
 public enum Category { GUNS, AMMO, ARMOR, EQUIPMENT, OTHER }
 private ShopItems(){}
 public static boolean isModded(Item item){
  ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
  return id!=null && !"minecraft".equals(id.getNamespace()) && item!=Items.AIR;
 }
 public static Category category(Item item){
  ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
  if(item instanceof ArmorItem || item instanceof ShieldItem)return Category.ARMOR;
  String p=id==null?"":id.getPath().toLowerCase(Locale.ROOT);
  if(has(p,"ammo","bullet","cartridge","shell","magazine","mag"))return Category.AMMO;
  if(has(p,"gun","rifle","pistol","shotgun","sniper","revolver","firearm","smg","weapon"))return Category.GUNS;
  if(has(p,"scope","sight","grip","suppressor","attachment","holster","vest","helmet","backpack","equipment"))return Category.EQUIPMENT;
  return Category.OTHER;
 }
 private static boolean has(String s,String... words){for(String w:words)if(s.contains(w))return true;return false;}
 public static int buyPrice(Item item){
  int base=Math.max(1,ShopConfig.DEFAULT_BUY_PRICE.get());
  Category category=category(item);
  double multiplier=switch(category){case GUNS->15.0;case AMMO->0.25;case ARMOR->8.0;case EQUIPMENT->5.0;case OTHER->2.0;};
  String path=ForgeRegistries.ITEMS.getKey(item)==null?"":ForgeRegistries.ITEMS.getKey(item).getPath().toLowerCase(Locale.ROOT);
  if(item.getRarity(new ItemStack(item))==Rarity.UNCOMMON)multiplier*=1.25;
  else if(item.getRarity(new ItemStack(item))==Rarity.RARE)multiplier*=1.75;
  else if(item.getRarity(new ItemStack(item))==Rarity.EPIC)multiplier*=2.5;
  if(category==Category.GUNS){
   if(has(path,"sniper","anti_materiel","railgun","minigun"))multiplier*=1.8;
   else if(has(path,"shotgun","rifle","assault"))multiplier*=1.3;
   else if(has(path,"pistol"))multiplier*=0.8;
  }else if(category==Category.AMMO){
   if(has(path,"explosive","incendiary","armor_piercing","ap_","50bmg"))multiplier*=2.0;
   else if(has(path,"shotgun","shell"))multiplier*=1.25;
  }else if(category==Category.EQUIPMENT&&has(path,"scope","thermal","night_vision","laser"))multiplier*=1.5;
  return (int)Math.max(1,Math.min(Integer.MAX_VALUE,Math.round(base*multiplier)));
 }
 public static int sellPrice(Item item){
  if(!isSellable(item))return 0;
  return Math.max(1,(int)((long)buyPrice(item)*ShopConfig.DEFAULT_SELL_PRICE.get()/100L));
 }
 public static boolean isSellable(Item item){return isModded(item);}
}