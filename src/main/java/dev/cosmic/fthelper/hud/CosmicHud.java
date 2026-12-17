package dev.cosmic.fthelper.hud;

import dev.cosmic.fthelper.config.ModuleConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import java.util.Locale;

public final class CosmicHud {
    private static final int PANEL=0xD9101028, WHITE=0xFFF1EEFF, MUTED=0xFFB9B0D8, CYAN=0xFF65DDF2;
    private CosmicHud(){}
    public static void register(){HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ft_helper_cosmic","cosmic_hud"),CosmicHud::render);}
    private static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tick){
        if(!ModuleConfig.hud)return;
        Minecraft mc=Minecraft.getInstance(); if(mc.player==null||mc.level==null)return;
        int width=mc.getWindow().getGuiScaledWidth(), x=Math.max(4,(width-246)/2), y=7+ModuleConfig.hudYOffset;
        g.fill(x,y,x+246,y+25,PANEL); g.fill(x,y,x+246,y+2,ModuleConfig.accentColor()); g.fill(x,y+2,x+3,y+25,ModuleConfig.accentColor());
        String name=mc.player.getName().getString();
        String server=mc.getCurrentServer()==null?(mc.hasSingleplayerServer()?"Singleplayer":"Local"):mc.getCurrentServer().ip;
        g.drawString(mc.font,"FT",x+10,y+7,CYAN,false); g.drawString(mc.font,"HELPER",x+26,y+7,WHITE,false);
        g.drawString(mc.font,"FPS "+mc.getFps(),x+91,y+7,MUTED,false); g.drawString(mc.font,name,x+145,y+7,WHITE,false);
        String shortServer=server.length()>18?server.substring(0,18):server; g.drawString(mc.font,shortServer,x+10,y+16,MUTED,false);
        if(ModuleConfig.ping&&mc.player.connection!=null){var info=mc.player.connection.getPlayerInfo(mc.player.getUUID());if(info!=null){String s=info.getLatency()+" ms";g.drawString(mc.font,s,x+236-mc.font.width(s),y+16,CYAN,false);}}
        int line=y+31;
        if(ModuleConfig.coordinates){drawChip(g,x,line,String.format(Locale.ROOT,"XYZ %.1f / %.1f / %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ()));line+=19;}
        if(ModuleConfig.armor){drawChip(g,x,line,"ARMOR "+mc.player.getArmorValue());line+=19;}
        if(ModuleConfig.totems){drawChip(g,x,line,"TOTEMS "+mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING));line+=19;}
        if(ModuleConfig.pearl){int pct=Math.round(mc.player.getCooldowns().getCooldownPercent(Items.ENDER_PEARL.getDefaultInstance(),0F)*100F);drawChip(g,x,line,"PEARL "+(pct==0?"READY":pct+"%"));line+=19;}
        if(ModuleConfig.effects&&!mc.player.getActiveEffects().isEmpty()){var first=mc.player.getActiveEffects().iterator().next();drawChip(g,x,line,"EFFECTS "+mc.player.getActiveEffects().size()+" | "+Math.max(0,first.getDuration()/20)+"s left");}
    }
    private static void drawChip(GuiGraphics g,int x,int y,String text){int w=Math.min(190,Minecraft.getInstance().font.width(text)+14);g.fill(x,y,x+w,y+15,PANEL);g.fill(x,y,x+2,y+15,ModuleConfig.accentColor());g.drawString(Minecraft.getInstance().font,text,x+7,y+4,WHITE,false);}
}