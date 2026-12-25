package com.jane1597.taczshop.client;
import com.jane1597.taczshop.TaczShop;
import com.jane1597.taczshop.ShopNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.glfw.GLFW;
@Mod.EventBusSubscriber(modid=TaczShop.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public class ShopClient {
 public static KeyMapping OPEN_SHOP;
 @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent e){OPEN_SHOP=new KeyMapping("key.taczshop.open",GLFW.GLFW_KEY_F,"key.categories.taczshop");e.register(OPEN_SHOP);}
 @SubscribeEvent public static void setup(FMLClientSetupEvent e){MinecraftForge.EVENT_BUS.register(ShopClient.class);}
 @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||OPEN_SHOP==null)return;
  while(OPEN_SHOP.consumeClick()){Minecraft mc=Minecraft.getInstance();if(mc.player!=null&&mc.screen==null)mc.setScreen(new ShopScreen());}
 }
}
