package com.jane1597.taczshop;
import com.jane1597.taczshop.client.ShopScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.function.Supplier;
public final class ShopNetwork {
 private static final String VERSION="1";
 private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(TaczShop.MODID,"main"),()->VERSION,VERSION::equals,VERSION::equals);
 private static int id=0; private ShopNetwork(){}
 public static void register(){
  CHANNEL.registerMessage(id++,Buy.class,Buy::encode,Buy::decode,Buy::handle);
  CHANNEL.registerMessage(id++,Sell.class,Sell::encode,Sell::decode,Sell::handle);
  CHANNEL.registerMessage(id++,Balance.class,Balance::encode,Balance::decode,Balance::handle);
  CHANNEL.registerMessage(id++,BalanceRequest.class,(m,b)->{},b->new BalanceRequest(),BalanceRequest::handle);
 }
 public static void buy(ResourceLocation item){CHANNEL.sendToServer(new Buy(item));}
 public static void sell(int slot){CHANNEL.sendToServer(new Sell(slot));}
 public static void requestBalance(){CHANNEL.sendToServer(new BalanceRequest());}
 public static void sendBalance(ServerPlayer p){CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Balance(ShopEconomy.get(p)));}
 public static class Buy {
  final ResourceLocation item; Buy(ResourceLocation i){item=i;}
  static void encode(Buy m,FriendlyByteBuf b){b.writeResourceLocation(m.item);}
  static Buy decode(FriendlyByteBuf b){return new Buy(b.readResourceLocation());}
  static void handle(Buy m,Supplier<NetworkEvent.Context> c){NetworkEvent.Context ctx=c.get();ctx.enqueueWork(()->{
   ServerPlayer p=ctx.getSender(); if(p==null)return; Item item=ForgeRegistries.ITEMS.getValue(m.item);
   if(item==null||item==net.minecraft.world.item.Items.AIR)return;
   int price=ShopItems.buyPrice(item); if(price<0||!ShopEconomy.spend(p,price))return;
   ItemStack stack=new ItemStack(item,1); if(!p.getInventory().add(stack))p.drop(stack,false); sendBalance(p);
  });ctx.setPacketHandled(true);}
 }
 public static class Sell {
  final int slot; Sell(int s){slot=s;}
  static void encode(Sell m,FriendlyByteBuf b){b.writeVarInt(m.slot);}
  static Sell decode(FriendlyByteBuf b){return new Sell(b.readVarInt());}
  static void handle(Sell m,Supplier<NetworkEvent.Context> c){NetworkEvent.Context ctx=c.get();ctx.enqueueWork(()->{
   ServerPlayer p=ctx.getSender(); if(p==null||m.slot<0||m.slot>=p.getInventory().getContainerSize())return;
   ItemStack stack=p.getInventory().getItem(m.slot); if(stack.isEmpty()||!ShopItems.isSellable(stack.getItem()))return;
   int price=ShopItems.sellPrice(stack.getItem()); if(price<=0)return;
   int count=stack.getCount(); stack.shrink(count); ShopEconomy.add(p,(long)price*count); sendBalance(p);
  });ctx.setPacketHandled(true);}
 }
 public static class BalanceRequest {
  static void handle(BalanceRequest m,Supplier<NetworkEvent.Context> c){NetworkEvent.Context ctx=c.get();ctx.enqueueWork(()->{ServerPlayer p=ctx.getSender();if(p!=null)sendBalance(p);});ctx.setPacketHandled(true);}
 }
 public static class Balance {
  final long points; Balance(long p){points=p;}
  static void encode(Balance m,FriendlyByteBuf b){b.writeVarLong(m.points);}
  static Balance decode(FriendlyByteBuf b){return new Balance(b.readVarLong());}
  static void handle(Balance m,Supplier<NetworkEvent.Context> c){NetworkEvent.Context ctx=c.get();ctx.enqueueWork(()->ShopScreen.setBalance(m.points));ctx.setPacketHandled(true);}
 }
}
