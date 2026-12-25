package com.jane1597.taczshop.client;
import com.jane1597.taczshop.ShopItems;
import com.jane1597.taczshop.ShopNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;
public class ShopScreen extends Screen {
 private static long balance=0;
 public static void setBalance(long value){balance=value;}
 private ShopItems.Category category=ShopItems.Category.GUNS;
 private List<Item> items=List.of();
 private int scroll=0;
 private int left,top,width=340,height=232;
 public ShopScreen(){super(Component.literal("Survivor Supply"));ShopNetwork.requestBalance();}
 @Override protected void init(){left=(this.width-width)/2;top=(this.height-height)/2;refresh();}
 private void refresh(){
  List<Item> found=new ArrayList<>();
  for(Item item:ForgeRegistries.ITEMS.getValues())if(ShopItems.isModded(item)&&ShopItems.category(item)==category)found.add(item);
  found.sort((a,b)->{int price=Integer.compare(ShopItems.buyPrice(a),ShopItems.buyPrice(b));return price!=0?price:a.getDescription().getString().compareToIgnoreCase(b.getDescription().getString());});
  items=found;scroll=0;
 }
 private String tabLabel(ShopItems.Category c){return switch(c){case GUNS->"GUNS";case AMMO->"AMMO";case ARMOR->"ARMOR";case EQUIPMENT->"GEAR";case OTHER->"OTHER";};}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  renderBackground(g);
  g.fill(left,top,left+width,top+height,0xF0111923);
  g.fill(left,top,left+width,top+30,0xFF26384A);
  g.drawCenteredString(font,"SURVIVOR SUPPLY",left+width/2,top+10,0xFFFFFFFF);
  g.drawString(font,"YOUR BALANCE",left+14,top+40,0xFF9EADBA);
  g.drawString(font,String.format("%,d pts",balance),left+14,top+52,0xFFFFD36A);
  int x=left+12;
  for(ShopItems.Category c:ShopItems.Category.values()){
   String label=tabLabel(c);int w=font.width(label)+18;
   g.fill(x,top+72,x+w,top+92,c==category?0xFF557B9E:0xFF344555);
   g.drawCenteredString(font,label,x+w/2,top+78,0xFFFFFFFF);x+=w+5;
  }
  int y=top+102,shown=0;
  for(int i=scroll;i<items.size()&&shown<5;i++,shown++){
   Item item=items.get(i);g.fill(left+12,y-3,left+width-12,y+20,0xFF202D39);
   g.renderItem(item.getDefaultInstance(),left+19,y-1);
   String name=item.getDescription().getString();int max=width-145;
   while(font.width(name)>max&&!name.isEmpty())name=name.substring(0,name.length()-1);
   if(!name.equals(item.getDescription().getString())&&name.length()>3)name=name.substring(0,name.length()-3)+"...";
   g.drawString(font,name,left+46,y+4,0xFFFFFFFF);
   g.drawString(font,String.format("%,d pts",ShopItems.buyPrice(item)),left+width-88,y+4,0xFFFFD36A);y+=25;
  }
  if(items.isEmpty())g.drawCenteredString(font,"No modded items in this category",left+width/2,top+133,0xFFB8C7D5);
  g.drawString(font,"Select an item to purchase",left+14,top+height-34,0xFFB8C7D5);
  g.drawString(font,"SELL HOTBAR ITEM",left+14,top+height-18,0xFFB8C7D5);
  g.drawString(font,"[ SELL ]",left+width-67,top+height-18,0xFFFFD36A);
  super.render(g,mx,my,partial);
 }
 @Override public boolean mouseClicked(double mx,double my,int button){
  if(button!=0)return super.mouseClicked(mx,my,button);
  int x=left+12;
  if(my>=top+72&&my<=top+93){for(ShopItems.Category c:ShopItems.Category.values()){String label=tabLabel(c);int w=font.width(label)+18;if(mx>=x&&mx<=x+w){category=c;refresh();return true;}x+=w+5;}}
  if(my>=top+99&&my<top+99+5*25){int row=(int)((my-(top+99))/25);int idx=scroll+row;if(idx>=0&&idx<items.size())ShopNetwork.buy(ForgeRegistries.ITEMS.getKey(items.get(idx)));return true;}
  if(my>=top+height-25&&mx>=left+width-78){Minecraft mc=Minecraft.getInstance();if(mc.player!=null)ShopNetwork.sell(mc.player.getInventory().selected);return true;}
  return super.mouseClicked(mx,my,button);
 }
 @Override public boolean mouseScrolled(double mx,double my,double delta){scroll=Math.max(0,Math.min(Math.max(0,items.size()-5),scroll-(int)delta));return true;}
 @Override public boolean keyPressed(int key,int scan,int mods){if(key==256||ShopClient.OPEN_SHOP!=null&&ShopClient.OPEN_SHOP.matches(key,scan)){onClose();return true;}return super.keyPressed(key,scan,mods);}
 @Override public boolean isPauseScreen(){return false;}
}