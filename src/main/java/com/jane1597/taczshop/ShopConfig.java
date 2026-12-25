package com.jane1597.taczshop;
import net.minecraftforge.common.ForgeConfigSpec;
public class ShopConfig {
 public static final ForgeConfigSpec SPEC;
 public static final ForgeConfigSpec.BooleanValue KILL_REWARDS;
 public static final ForgeConfigSpec.IntValue POINTS_PER_XP,DEFAULT_BUY_PRICE,DEFAULT_SELL_PRICE,MAX_STACK_PURCHASE;
 static {
  ForgeConfigSpec.Builder b=new ForgeConfigSpec.Builder();b.push("economy");
  KILL_REWARDS=b.comment("Award points when a player earns mob experience.").define("killRewards",true);
  POINTS_PER_XP=b.comment("Points awarded per experience point dropped by a mob. Lower this for a slower economy.").defineInRange("pointsPerXp",2,0,1000000);
  b.pop();b.push("shop");
  DEFAULT_BUY_PRICE=b.comment("Base price scaled by item category, rarity and item type.").defineInRange("defaultBuyPrice",100,1,100000000);
  DEFAULT_SELL_PRICE=b.comment("Percentage of the calculated purchase price paid when selling an item.").defineInRange("defaultSellPrice",20,0,100);
  MAX_STACK_PURCHASE=b.comment("Maximum number of items bought per transaction.").defineInRange("maxStackPurchase",64,1,64);
  b.pop();SPEC=b.build();
 }
}