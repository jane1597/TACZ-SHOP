package com.jane1597.taczshop;
import net.minecraft.server.level.ServerPlayer;
public final class ShopEconomy {
 private static final String KEY="taczshop_points"; private ShopEconomy(){}
 public static long get(ServerPlayer p){return p.getPersistentData().getLong(KEY);}
 public static void add(ServerPlayer p,long n){if(n>0)p.getPersistentData().putLong(KEY,Math.min(Long.MAX_VALUE,get(p)+n));}
 public static boolean spend(ServerPlayer p,long n){if(n<0||get(p)<n)return false;p.getPersistentData().putLong(KEY,get(p)-n);return true;}
}
