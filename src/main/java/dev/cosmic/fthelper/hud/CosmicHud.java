package dev.cosmic.fthelper.hud;

import dev.cosmic.fthelper.config.ModuleConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import java.util.Locale;
import java.util.StringJoiner;

public final class CosmicHud {
    private static final int PANEL=0xE9162B43, WHITE=0xFFF0F7FF, MUTED=0xFFB5CDE2, CYAN=0xFF78C9F2;
    private CosmicHud(){}
    public static void register(){HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ft_helper_cosmic","cosmic_hud"),CosmicHud::render);}
    public static int x(int value,int fallback,int width){return value<0?fallback:Math.max(0,Math.min(width-20,value));}
    public static int mainX(int width){return x(ModuleConfig.mainX,(width-246)/2,width);}
    public static int coordinatesX(int width){return x(ModuleConfig.coordinatesX,10,width);}
    public static int armorX(int width){return x(ModuleConfig.armorX,10,width);}
    public static int totemsX(int width){return x(ModuleConfig.totemsX,10,width);}
    public static int pearlX(int width){return x(ModuleConfig.pearlX,10,width);}
    public static int effectsX(int width){return x(ModuleConfig.effectsX,10,width);}
    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tick){
        Minecraft mc=Minecraft.getInstance(); if(mc.player==null||mc.level==null)return;
        int width=mc.getWindow().getGuiScaledWidth();
        if(ModuleConfig.hud){
            int x=mainX(width), y=ModuleConfig.mainY;
            g.fill(x,y,x+246,y+25,PANEL); g.fill(x,y,x+246,y+2,ModuleConfig.accentColor()); g.fill(x,y+2,x+3,y+25,ModuleConfig.accentColor());
            String name=mc.player.getName().getString();
            String server=mc.getCurrentServer()==null?(mc.hasSingleplayerServer()?"Singleplayer":"Local"):mc.getCurrentServer().ip;
            g.drawString(mc.font,"FT",x+10,y+7,CYAN,false); g.drawString(mc.font,"HELPER",x+26,y+7,WHITE,false);
            g.drawString(mc.font,"FPS "+mc.getFps(),x+91,y+7,MUTED,false); g.drawString(mc.font,name,x+145,y+7,WHITE,false);
            String shortServer=server.length()>18?server.substring(0,18):server; g.drawString(mc.font,shortServer,x+10,y+16,MUTED,false);
            if(ModuleConfig.ping&&mc.player.connection!=null){var info=mc.player.connection.getPlayerInfo(mc.player.getUUID());if(info!=null){String s=info.getLatency()+" ms";g.drawString(mc.font,s,x+236-mc.font.width(s),y+16,CYAN,false);}}
        }
        if(ModuleConfig.coordinates)drawChip(g,coordinatesX(width),ModuleConfig.coordinatesY,String.format(Locale.ROOT,"XYZ %.1f / %.1f / %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ()));
        if(ModuleConfig.armor)drawChip(g,armorX(width),ModuleConfig.armorY,"ARMOR "+mc.player.getArmorValue());
        if(ModuleConfig.totems)drawChip(g,totemsX(width),ModuleConfig.totemsY,"TOTEMS "+mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING));
        if(ModuleConfig.pearl){int pct=Math.round(mc.player.getCooldowns().getCooldownPercent(Items.ENDER_PEARL.getDefaultInstance(),0F)*100F);drawChip(g,pearlX(width),ModuleConfig.pearlY,"PEARL "+(pct==0?"READY":pct+"%"));}
        if(ModuleConfig.effects&&!mc.player.getActiveEffects().isEmpty()){
            StringJoiner timers=new StringJoiner("  ");
            mc.player.getActiveEffects().stream().limit(4).forEach(effect->timers.add(Math.max(0,effect.getDuration()/20)+"s"));
            String label="POTIONS "+timers+(mc.player.getActiveEffects().size()>4?"  +"+(mc.player.getActiveEffects().size()-4):"");
            drawChip(g,effectsX(width),ModuleConfig.effectsY,label);
        }
    }
    private static void drawChip(GuiGraphics g,int x,int y,String text){int w=Math.min(220,Minecraft.getInstance().font.width(text)+14);g.fill(x,y,x+w,y+15,PANEL);g.fill(x,y,x+2,y+15,ModuleConfig.accentColor());g.drawString(Minecraft.getInstance().font,text,x+7,y+4,WHITE,false);}
}