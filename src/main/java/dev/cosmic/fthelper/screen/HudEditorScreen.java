package dev.cosmic.fthelper.screen;

import dev.cosmic.fthelper.config.ModuleConfig;
import dev.cosmic.fthelper.hud.CosmicHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private static final int PANEL=0xE9101028, TEXT=0xFFF5F0FF, MUTED=0xFFB9B0D8;
    private int selected=-1, grabX, grabY;

    public HudEditorScreen(){super(Component.literal("Cosmic HUD Editor"));}

    @Override
    public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        g.fill(0,0,width,height,0x99050812);
        g.drawCenteredString(font,"COSMIC HUD EDITOR",width/2,14,TEXT);
        g.drawCenteredString(font,"Right-click and drag a panel • Release to save",width/2,27,MUTED);
        int w=width;
        if(ModuleConfig.hud) panel(g,0,CosmicHud.mainX(w),ModuleConfig.mainY,246,25,"FT HELPER  •  FPS  •  PLAYER  •  SERVER");
        if(ModuleConfig.coordinates) panel(g,1,CosmicHud.coordinatesX(w),ModuleConfig.coordinatesY,150,15,"XYZ  COORDINATES");
        if(ModuleConfig.armor) panel(g,2,CosmicHud.armorX(w),ModuleConfig.armorY,110,15,"ARMOR STATUS");
        if(ModuleConfig.totems) panel(g,3,CosmicHud.totemsX(w),ModuleConfig.totemsY,110,15,"TOTEM COUNTER");
        if(ModuleConfig.pearl) panel(g,4,CosmicHud.pearlX(w),ModuleConfig.pearlY,110,15,"PEARL COOLDOWN");
        if(ModuleConfig.effects) panel(g,5,CosmicHud.effectsX(w),ModuleConfig.effectsY,150,15,"POTION TIMER");
        g.drawCenteredString(font,"ESC  •  BACK",width/2,height-18,MUTED);
    }

    private void panel(GuiGraphics g,int id,int x,int y,int panelWidth,int panelHeight,String label){
        int color=selected==id?0xFF49316F:PANEL;
        g.fill(x,y,x+panelWidth,y+panelHeight,color);
        g.fill(x,y,x+2,y+panelHeight,ModuleConfig.accentColor());
        g.drawString(font,label,x+7,y+Math.max(3,(panelHeight-8)/2),TEXT,false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event,boolean doubleClick){
        if(event.button()!=1)return super.mouseClicked(event,doubleClick);
        int mx=(int)event.x(),my=(int)event.y(),w=width;
        if(hit(mx,my,0,ModuleConfig.hud,CosmicHud.mainX(w),ModuleConfig.mainY,246,25)){selected=0;grabX=mx-CosmicHud.mainX(w);grabY=my-ModuleConfig.mainY;return true;}
        if(hit(mx,my,1,ModuleConfig.coordinates,CosmicHud.coordinatesX(w),ModuleConfig.coordinatesY,150,15)){selected=1;grabX=mx-CosmicHud.coordinatesX(w);grabY=my-ModuleConfig.coordinatesY;return true;}
        if(hit(mx,my,2,ModuleConfig.armor,CosmicHud.armorX(w),ModuleConfig.armorY,110,15)){selected=2;grabX=mx-CosmicHud.armorX(w);grabY=my-ModuleConfig.armorY;return true;}
        if(hit(mx,my,3,ModuleConfig.totems,CosmicHud.totemsX(w),ModuleConfig.totemsY,110,15)){selected=3;grabX=mx-CosmicHud.totemsX(w);grabY=my-ModuleConfig.totemsY;return true;}
        if(hit(mx,my,4,ModuleConfig.pearl,CosmicHud.pearlX(w),ModuleConfig.pearlY,110,15)){selected=4;grabX=mx-CosmicHud.pearlX(w);grabY=my-ModuleConfig.pearlY;return true;}
        if(hit(mx,my,5,ModuleConfig.effects,CosmicHud.effectsX(w),ModuleConfig.effectsY,150,15)){selected=5;grabX=mx-CosmicHud.effectsX(w);grabY=my-ModuleConfig.effectsY;return true;}
        return true;
    }

    private boolean hit(int mx,int my,int id,boolean enabled,int x,int y,int w,int h){
        return enabled&&mx>=x&&mx<=x+w&&my>=y&&my<=y+h;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event,double dragX,double dragY){
        if(selected<0||event.button()!=1)return super.mouseDragged(event,dragX,dragY);
        int x=Math.max(0,Math.min(width-20,(int)event.x()-grabX));
        int y=Math.max(0,Math.min(height-15,(int)event.y()-grabY));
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

    @Override
    public void onClose(){ModuleConfig.save();Minecraft.getInstance().setScreen(new CosmicScreen());}
    @Override
    public boolean isPauseScreen(){return false;}
}