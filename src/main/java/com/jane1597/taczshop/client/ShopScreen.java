package com.jane1597.taczshop.client;

import com.jane1597.taczshop.ShopItems;
import com.jane1597.taczshop.ShopNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ShopScreen extends Screen {
    private static long balance = 0;
    public static void setBalance(long value) { balance = value; }
    private enum Mode { BUY, SELL }
    private enum SortMode { NAME, MOD }
    private Mode mode = Mode.BUY;
    private SortMode sortMode = SortMode.NAME;
    private ShopItems.Category category = ShopItems.Category.GUNS;
    private List<ShopItems.Entry> buyItems = List.of();
    private List<Integer> sellSlots = List.of();
    private int scroll = 0;
    private int left, top, width = 430, height = 278;
    public ShopScreen() { super(Component.literal("Survivor Supply")); ShopNetwork.requestBalance(); }
    @Override protected void init() { left=(this.width-width)/2; top=(this.height-height)/2; refresh(); }
    private void refresh() {
        if (mode == Mode.BUY) {
            buyItems = new ArrayList<>(ShopItems.entries(category));
            buyItems = buyItems.stream().sorted(buyComparator()).toList();
        } else {
            List<Integer> slots = new ArrayList<>();
            if (Minecraft.getInstance().player != null) {
                var inv = Minecraft.getInstance().player.getInventory();
                for (int i=0;i<inv.getContainerSize();i++) if (!inv.getItem(i).isEmpty()) slots.add(i);
                slots.sort(Comparator.comparing((Integer slot) -> sortMode == SortMode.MOD
                        ? ShopItems.modId(inv.getItem(slot)) : inv.getItem(slot).getHoverName().getString(), String.CASE_INSENSITIVE_ORDER));
                if (sortMode == SortMode.MOD) slots.sort(Comparator.comparing((Integer slot) -> ShopItems.modId(inv.getItem(slot)), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(slot -> inv.getItem(slot).getHoverName().getString(), String.CASE_INSENSITIVE_ORDER));
            }
            sellSlots = slots;
        }
        scroll = 0;
    }
    private Comparator<ShopItems.Entry> buyComparator() {
        if (sortMode == SortMode.MOD) return Comparator
                .comparing((ShopItems.Entry e) -> ShopItems.modId(e.stack()), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(e -> e.stack().getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);
        return Comparator.comparing(e -> e.stack().getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);
    }
    private String tabLabel(ShopItems.Category c) {
        return switch(c) { case GUNS->"GUNS"; case AMMO->"AMMO"; case ARMOR->"ARMOR"; case EQUIPMENT->"GEAR"; case OTHER->"OTHER"; };
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);
        g.fill(left,top,left+width,top+height,0xF0101822);
        g.fill(left,top,left+width,top+34,0xFF26384A);
        g.drawString(font,"SURVIVOR SUPPLY",left+14,top+12,0xFFFFFFFF);
        g.drawString(font,"BALANCE  " + String.format("%,d pts",balance),left+width-150,top+12,0xFFFFD36A);
        g.fill(left+12,top+43,left+width/2-3,top+67,mode==Mode.BUY?0xFF527B9E:0xFF2A3947);
        g.fill(left+width/2+3,top+43,left+width-12,top+67,mode==Mode.SELL?0xFF527B9E:0xFF2A3947);
        g.drawCenteredString(font,"BUY ITEMS",left+width/4,top+51,0xFFFFFFFF);
        g.drawCenteredString(font,"SELL ITEMS",left+width*3/4,top+51,0xFFFFFFFF);
        g.fill(left+width-112,top+76,left+width-12,top+97,0xFF344C60);
        g.drawCenteredString(font,"SORT: "+sortMode.name(),left+width-62,top+82,0xFFFFFFFF);
        if(mode==Mode.BUY) {
            int x=left+12;
            for(ShopItems.Category c:ShopItems.Category.values()) {
                String label=tabLabel(c); int w=font.width(label)+16;
                g.fill(x,top+76,x+w,top+96,c==category?0xFF557B9E:0xFF344555);
                g.drawCenteredString(font,label,x+w/2,top+82,0xFFFFFFFF); x+=w+5;
            }
        } else {
            g.drawString(font,"Sell inventory items for points. Vanilla items are sell-only.",left+16,top+82,0xFFB8C7D5);
        }
        int y=top+108, count=0, maxRows=6;
        if(mode==Mode.BUY) {
            for(int i=scroll;i<buyItems.size()&&count<maxRows;i++,count++,y+=25) {
                var entry=buyItems.get(i); ItemStack stack=entry.stack();
                g.fill(left+12,y-3,left+width-12,y+21,0xFF202D39);
                g.renderItem(stack,left+18,y-1);
                String name=stack.getHoverName().getString();
                while(font.width(name)>width-190&&!name.isEmpty()) name=name.substring(0,name.length()-1);
                if(font.width(stack.getHoverName().getString())>width-190&&name.length()>3) name=name.substring(0,name.length()-3)+"...";
                g.drawString(font,name,left+47,y+4,0xFFFFFFFF);
                g.drawString(font,String.format("%,d pts",entry.price()),left+width-105,y+4,0xFFFFD36A);
                g.fill(left+width-68,y-1,left+width-18,y+19,0xFF466F55);
                g.drawCenteredString(font,"BUY",left+width-43,y+5,0xFFFFFFFF);
            }
            if(buyItems.isEmpty()) g.drawCenteredString(font,"No items found in this category",left+width/2,top+158,0xFFB8C7D5);
            if(category==ShopItems.Category.AMMO) g.drawString(font,"Ammo price and quantity are per 10 rounds.",left+14,top+height-20,0xFFB8C7D5);
            else g.drawString(font,"Choose an item and press BUY.",left+14,top+height-20,0xFFB8C7D5);
        } else {
            for(int i=scroll;i<sellSlots.size()&&count<maxRows;i++,count++,y+=25) {
                int slot=sellSlots.get(i); ItemStack stack=Minecraft.getInstance().player.getInventory().getItem(slot);
                g.fill(left+12,y-3,left+width-12,y+21,0xFF202D39);
                g.renderItem(stack,left+18,y-1);
                String name=stack.getHoverName().getString()+" x"+stack.getCount();
                while(font.width(name)>width-190&&!name.isEmpty()) name=name.substring(0,name.length()-1);
                if(font.width(stack.getHoverName().getString()+" x"+stack.getCount())>width-190&&name.length()>3) name=name.substring(0,name.length()-3)+"...";
                int price=ShopItems.sellPrice(stack)*stack.getCount();
                g.drawString(font,name,left+47,y+4,0xFFFFFFFF);
                g.drawString(font,String.format("+%,d pts",price),left+width-112,y+4,0xFFFFD36A);
                g.fill(left+width-68,y-1,left+width-18,y+19,0xFF8A5148);
                g.drawCenteredString(font,"SELL",left+width-43,y+5,0xFFFFFFFF);
            }
            if(sellSlots.isEmpty()) g.drawCenteredString(font,"Your inventory is empty",left+width/2,top+158,0xFFB8C7D5);
            g.drawString(font,"Choose an item and press SELL.",left+14,top+height-20,0xFFB8C7D5);
        }
        super.render(g,mx,my,partial);
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(button!=0)return super.mouseClicked(mx,my,button);
        if(my>=top+43&&my<=top+68) {
            Mode next=mx<left+width/2?Mode.BUY:Mode.SELL;
            if(next!=mode){mode=next;refresh();} return true;
        }
        if(my>=top+76&&my<=top+97&&mx>=left+width-112) {
            sortMode=sortMode==SortMode.NAME?SortMode.MOD:SortMode.NAME; refresh(); return true;
        }
        if(mode==Mode.BUY&&my>=top+76&&my<=top+97) {
            int x=left+12;
            for(ShopItems.Category c:ShopItems.Category.values()) {
                int w=font.width(tabLabel(c))+16;
                if(mx>=x&&mx<=x+w){category=c;refresh();return true;} x+=w+5;
            }
        }
        if(my>=top+105&&my<top+105+6*25&&mx>=left+width-75) {
            int row=(int)((my-(top+105))/25), index=scroll+row;
            if(mode==Mode.BUY&&index<buyItems.size()) ShopNetwork.buy(buyItems.get(index).key());
            else if(mode==Mode.SELL&&index<sellSlots.size()) { ShopNetwork.sell(sellSlots.get(index)); refresh(); }
            return true;
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta) {
        int size=mode==Mode.BUY?buyItems.size():sellSlots.size();
        scroll=Math.max(0,Math.min(Math.max(0,size-6),scroll-(int)delta)); return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(key==256||ShopClient.OPEN_SHOP!=null&&ShopClient.OPEN_SHOP.matches(key,scan)){onClose();return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean isPauseScreen(){return false;}
}
