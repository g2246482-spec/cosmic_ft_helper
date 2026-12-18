package dev.cosmic.fthelper.screen;

import dev.cosmic.fthelper.config.ModuleConfig;
import dev.cosmic.fthelper.hud.CosmicHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private static final int PANEL=0xE9162B43, TEXT=0xFFF0F7FF, MUTED=0xFFB5CDE2, SELECTED=0xFF315D7D;
    private int selected=-1, grabX, grabY;
    public HudEditorScreen(){super(Component.literal("Cosmic HUD Editor"));}

    @Override
    public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        g.fill(0,0,width,height,0x99040B14);
        g.drawCenteredString(font,"COSMIC HUD EDITOR",width/2,14,TEXT);
        g.drawCenteredString(font,"Click and drag any panel • Left or right mouse button",width/2,28,MUTED);
        int w=width;
        if(ModuleConfig.hud) panel(g,0,CosmicHud.mainX(w),ModuleConfig.mainY,246,25,"FT HELPER  •  FPS  •  PLAYER  •  SERVER");
        if(ModuleConfig.coordinates) panel(g,1,CosmicHud.coordinatesX(w),ModuleConfig.coordinatesY,150,15,"XYZ  COORDINATES");
        if(ModuleConfig.armor) panel(g,2,CosmicHud.armorX(w),ModuleConfig.armorY,110,15,"ARMOR STATUS");
        if(ModuleConfig.totems) panel(g,3,CosmicHud.totemsX(w),ModuleConfig.totemsY,110,15,"TOTEM COUNTER");
        if(ModuleConfig.pearl) panel(g,4,CosmicHud.pearlX(w),ModuleConfig.pearlY,110,15,"PEARL COOLDOWN");
        if(ModuleConfig.effects) panel(g,5,CosmicHud.effectsX(w),ModuleConfig.effectsY,170,15,"POTION TIMERS");
        g.fill(8,height-29,width-8,height-8,PANEL);
        g.drawCenteredString(font,"ESC  •  BACK     |     Release mouse to save position",width/2,height-22,MUTED);
    }

    private void panel(GuiGraphics g,int id,int x,int y,int panelWidth,int panelHeight,String label){
        int color=selected==id?SELECTED:PANEL;
        g.fill(x-2,y-2,x+panelWidth+2,y+panelHeight+2,selected==id?ModuleConfig.accentColor():0x885E7891);
        g.fill(x,y,x+panelWidth,y+panelHeight,color);
        g.fill(x,y,x+2,y+panelHeight,ModuleConfig.accentColor());
        g.drawString(font,label,x+7,y+Math.max(3,(panelHeight-8)/2),TEXT,false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event,boolean doubleClick){
        if(event.button()!=0&&event.button()!=1)return super.mouseClicked(event,doubleClick);
        int mx=(int)event.x(),my=(int)event.y(),w=width;
        if(hit(mx,my,ModuleConfig.hud,CosmicHud.mainX(w),ModuleConfig.mainY,246,25)){select(0,mx,my,CosmicHud.mainX(w),ModuleConfig.mainY);return true;}
        if(hit(mx,my,ModuleConfig.coordinates,CosmicHud.coordinatesX(w),ModuleConfig.coordinatesY,150,15)){select(1,mx,my,CosmicHud.coordinatesX(w),ModuleConfig.coordinatesY);return true;}
        if(hit(mx,my,ModuleConfig.armor,CosmicHud.armorX(w),ModuleConfig.armorY,110,15)){select(2,mx,my,CosmicHud.armorX(w),ModuleConfig.armorY);return true;}
        if(hit(mx,my,ModuleConfig.totems,CosmicHud.totemsX(w),ModuleConfig.totemsY,110,15)){select(3,mx,my,CosmicHud.totemsX(w),ModuleConfig.totemsY);return true;}
        if(hit(mx,my,ModuleConfig.pearl,CosmicHud.pearlX(w),ModuleConfig.pearlY,110,15)){select(4,mx,my,CosmicHud.pearlX(w),ModuleConfig.pearlY);return true;}
        if(hit(mx,my,ModuleConfig.effects,CosmicHud.effectsX(w),ModuleConfig.effectsY,170,15)){select(5,mx,my,CosmicHud.effectsX(w),ModuleConfig.effectsY);return true;}
        return true;
    }

    private void select(int id,int mx,int my,int x,int y){selected=id;grabX=mx-x;grabY=my-y;}
    private boolean hit(int mx,int my,boolean enabled,int x,int y,int w,int h){return enabled&&mx>=x-3&&mx<=x+w+3&&my>=y-3&&my<=y+h+3;}

    @Override
    public boolean mouseDragged(MouseButtonEvent event,double dragX,double dragY){
        if(selected<0||(event.button()!=0&&event.button()!=1))return super.mouseDragged(event,dragX,dragY);
        int panelHeight=selected==0?25:15;
        int x=Math.max(0,Math.min(width-20,(int)event.x()-grabX));
        int y=Math.max(0,Math.min(height-panelHeight,(int)event.y()-grabY));
        switch(selected){
            case 0->{ModuleConfig.mainX=x;ModuleConfig.mainY=y;}
            case 1->{ModuleConfig.coordinatesX=x;ModuleConfig.coordinatesY=y;}
            case 2->{ModuleConfig.armorX=x;ModuleConfig.armorY=y;}
            case 3->{ModuleConfig.totemsX=x;ModuleConfig.totemsY=y;}
            case 4->{ModuleConfig.pearlX=x;ModuleConfig.pearlY=y;}
            case 5->{ModuleConfig.effectsX=x;ModuleConfig.effectsY=y;}
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event){
        if(selected>=0){selected=-1;ModuleConfig.save();return true;}
        return super.mouseReleased(event);
    }
    @Override public void onClose(){ModuleConfig.save();Minecraft.getInstance().setScreen(new CosmicScreen());}
    @Override public boolean isPauseScreen(){return false;}
}