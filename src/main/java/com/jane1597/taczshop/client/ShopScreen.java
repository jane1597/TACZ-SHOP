package com.jane1597.taczshop.client;
import com.jane1597.taczshop.ShopItems;
import com.jane1597.taczshop.ShopNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
public class ShopScreen extends Screen {
 private static long balance=0;
 public static void setBalance(long value){balance=value;}
 private ShopItems.Category category=ShopItems.Category.GUNS;
 private List<Item> items=List.of();
 private int scroll=0;
 private int left,top,width=310,height=220;
 public ShopScreen(){super(Component.literal("Survivor Supply"));ShopNetwork.requestBalance();}
 @Override protected void init(){left=(this.width-width)/2;top=(this.height-height)/2;refresh();}
 private void refresh(){
  List<Item> found=new ArrayList<>();
  for(Item item:ForgeRegistries.ITEMS.getValues())if(item!=net.minecraft.world.item.Items.AIR&&ShopItems.category(item)==category)found.add(item);
  found.sort((a,b)->ForgeRegistries.ITEMS.getKey(a).toString().compareTo(ForgeRegistries.ITEMS.getKey(b).toString()));
  items=found;scroll=0;
 }
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  renderBackground(g);g.fill(left,top,left+width,top+height,0xEE111923);g.fill(left,top,left+width,top+25,0xFF26384A);
  g.drawCenteredString(font,"SURVIVOR SUPPLY",left+width/2,top+8,0xFFFFFF);
  g.drawString(font,"Points: "+balance,left+12,top+34,0xFFFFD36A);
  int x=left+10;for(ShopItems.Category c:ShopItems.Category.values()){
   int w=font.width(c.name())+12;int color=c==category?0xFF557B9E:0xFF344555;
   g.fill(x,top+49,x+w,top+66,color);g.drawString(font,c.name(),x+6,top+54,0xFFFFFFFF);x+=w+4;
  }
  int y=top+77;int shown=0;
  for(int i=scroll;i<items.size()&&shown<6;i++,shown++){
   Item item=items.get(i);ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
   g.fill(left+10,y-3,left+width-10,y+17,0xFF202D39);
   g.renderItem(item.getDefaultInstance(),left+15,y-2);
   String name=item.getDescription().getString();if(name.length()>24)name=name.substring(0,21)+"...";
   g.drawString(font,name,left+39,y+2,0xFFFFFFFF);
   g.drawString(font,id.toString(),left+155,y+2,0xFF9EADBA);
   g.drawString(font,"BUY "+ShopItems.buyPrice(item),left+width-75,y+2,0xFFFFD36A);
   y+=22;
  }
  g.drawString(font,"Click an item to buy 1  |  Press F to close",left+12,top+height-31,0xFFB8C7D5);
  g.drawString(font,"Sell selected hotbar stack:",left+12,top+height-17,0xFFB8C7D5);
  g.drawString(font,"[SELL]",left+width-55,top+height-17,0xFFFFD36A);
  super.render(g,mx,my,partial);
 }
 @Override public boolean mouseClicked(double mx,double my,int button){
  if(button!=0)return super.mouseClicked(mx,my,button);
  int x=left+10;if(my>=top+49&&my<=top+67){for(ShopItems.Category c:ShopItems.Category.values()){int w=font.width(c.name())+12;if(mx>=x&&mx<=x+w){category=c;refresh();return true;}x+=w+4;}}
  if(my>=top+74&&my<top+74+6*22){int row=(int)((my-(top+74))/22);int idx=scroll+row;if(idx>=0&&idx<items.size()){ShopNetwork.buy(ForgeRegistries.ITEMS.getKey(items.get(idx)));return true;}}
  if(my>=top+height-21&&mx>=left+width-62){int selected=Minecraft.getInstance().player.getInventory().selected;ShopNetwork.sell(selected);return true;}
  return super.mouseClicked(mx,my,button);
 }
 @Override public boolean mouseScrolled(double mx,double my,double delta){scroll=Math.max(0,Math.min(Math.max(0,items.size()-6),scroll-(int)delta));return true;}
 @Override public boolean keyPressed(int key,int scan,int mods){if(key==256||ShopClient.OPEN_SHOP!=null&&ShopClient.OPEN_SHOP.matches(key,scan)){onClose();return true;}return super.keyPressed(key,scan,mods);}
 @Override public boolean isPauseScreen(){return false;}
}
