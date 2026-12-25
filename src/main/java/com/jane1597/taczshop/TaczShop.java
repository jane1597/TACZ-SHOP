package com.jane1597.taczshop;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraft.server.level.ServerPlayer;
@Mod(TaczShop.MODID)
public class TaczShop {
 public static final String MODID="taczshop";
 public TaczShop(){ ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON,ShopConfig.SPEC); ShopNetwork.register(); MinecraftForge.EVENT_BUS.register(this); }
 @SubscribeEvent public void onExperienceDrop(LivingExperienceDropEvent event){
  if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel)) return;
  net.minecraft.world.entity.player.Player attacker=event.getAttackingPlayer();
  if(!(attacker instanceof ServerPlayer player)||!ShopConfig.KILL_REWARDS.get()) return;
  int xp=event.getDroppedExperience(); if(xp<=0)return;
  ShopEconomy.add(player,(long)xp*ShopConfig.POINTS_PER_XP.get()); ShopNetwork.sendBalance(player);
 }
}
