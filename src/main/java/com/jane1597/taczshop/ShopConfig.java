package com.jane1597.taczshop;
import net.minecraftforge.common.ForgeConfigSpec;
public class ShopConfig {
 public static final ForgeConfigSpec SPEC;
 public static final ForgeConfigSpec.BooleanValue KILL_REWARDS;
 public static final ForgeConfigSpec.IntValue POINTS_PER_XP,DEFAULT_BUY_PRICE,DEFAULT_SELL_PRICE,MAX_STACK_PURCHASE;
 static { ForgeConfigSpec.Builder b=new ForgeConfigSpec.Builder(); b.push("economy");
 KILL_REWARDS=b.comment("Award points when a player earns mob experience.").define("killRewards",true);
 POINTS_PER_XP=b.comment("Points awarded per experience point dropped by a mob.").defineInRange("pointsPerXp",5,0,1000000); b.pop(); b.push("shop");
 DEFAULT_BUY_PRICE=b.comment("Fallback purchase price for discovered shop items.").defineInRange("defaultBuyPrice",100,0,100000000);
 DEFAULT_SELL_PRICE=b.comment("Fallback sale price for eligible inventory items.").defineInRange("defaultSellPrice",25,0,100000000);
 MAX_STACK_PURCHASE=b.comment("Maximum number of items bought per transaction.").defineInRange("maxStackPurchase",64,1,64); b.pop(); SPEC=b.build(); }
}
