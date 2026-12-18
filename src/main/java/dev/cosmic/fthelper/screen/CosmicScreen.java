package dev.cosmic.fthelper.screen;

import dev.cosmic.fthelper.config.ModuleConfig;
import dev.cosmic.fthelper.screen.HudEditorScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CosmicScreen extends Screen {
    private static final float GUI_SCALE=0.65F;
    private static final int BG=0xBFEAF6FF, PANEL=0xEAFBFDFF, CARD=0xDDF0F8FF, HOVER=0xF0D7F0FF, TEXT=0xFF18334D, MUTED=0xFF54718A, GREEN=0xFF168B78, RED=0xFFD45B72;
    private enum Page { HOME("HOME"), HUD("HUD"), PLAYER("PLAYER"), STYLE("STYLE"), ABOUT("ABOUT"); final String label; Page(String s){label=s;} }
    private Page page=Page.HOME;
    public CosmicScreen(){super(Component.literal("FT Helper Cosmic"));}
    @Override protected void init(){}
    private int left(){return 12;} private int right(){return width-12;} private int bottom(){return height-18;}
    private int side(){return Math.min(104,Math.max(76,width/4));}
    private int cx(){return left()+side()+18;} private int cw(){return Math.max(80,right()-cx()-14);}
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        float offsetX=width*(1-GUI_SCALE)/2F, offsetY=height*(1-GUI_SCALE)/2F;
        mx=(int)((mx-offsetX)/GUI_SCALE); my=(int)((my-offsetY)/GUI_SCALE);
        g.fill(0,0,width,height,BG);
        g.pose().pushPose(); g.pose().translate(offsetX,offsetY,0); g.pose().scale(GUI_SCALE,GUI_SCALE,1);
        for(int i=0;i<34;i++){int x=Math.floorMod(i*97+31,Math.max(1,width)),y=Math.floorMod(i*53+17,Math.max(1,height));g.fill(x,y,x+1,y+1,0x557D6CBA);}
        g.fill(left(),18,right(),bottom(),PANEL);g.fill(left(),18,right(),21,ModuleConfig.accentColor());
        g.drawString(font,"COSMIC",left()+14,30,TEXT);g.drawString(font,"VISUAL CONTROL",left()+14,43,MUTED);g.drawString(font,"FT HELPER  •  0.4.0",right()-112,34,MUTED);
        int nx=left()+8,ny=68,nw=side()-12;
        for(Page p:Page.values()){boolean selected=p==page,hover=inside(mx,my,nx,ny,nw,25);g.fill(nx,ny,nx+nw,ny+25,selected?0xFFB9E7FA:hover?HOVER:0xDDEAF6FF);if(selected)g.fill(nx,ny,nx+3,ny+25,ModuleConfig.accentColor());g.drawString(font,p.label,nx+9,ny+9,selected?0xFF174B70:MUTED);ny+=31;}
        int x=cx(),y=76;g.drawString(font,title(),x,58,TEXT);
        if(page==Page.HOME){info(g,x,y,cw(),54,"COSMIC iOS EDITION","Cosmic winter interface and compact visual tools.");info(g,x,y+64,cw(),48,"ACTIVE MODULES",enabled()+" modules enabled.");info(g,x,y+122,cw(),48,"OPEN MENU","Press RIGHT SHIFT to open Cosmic controls.");}
        else if(page==Page.ABOUT){info(g,x,y,cw(),48,"FT HELPER COSMIC","Version 0.4.0");info(g,x,y+58,cw(),48,"GAME","Minecraft Java 1.21.11");info(g,x,y+116,cw(),48,"PLATFORM","Fabric • Java 21");}
        else if(page==Page.STYLE){action(g,x,y,cw(),42,"COLOR THEME",ModuleConfig.themeName(),mx,my);action(g,x,y+51,cw(),42,"EDIT HUD LAYOUT","Right-click and drag panels",mx,my);action(g,x,y+102,cw(),42,"RESET HUD POSITIONS","Restore default layout",mx,my);action(g,x,y+153,cw(),42,"SAVE SETTINGS","Save now",mx,my);}
        else drawModules(g,x,y,mx,my);
        g.drawString(font,"RIGHT SHIFT  •  MENU",left()+14,bottom()-13,MUTED);g.drawString(font,"SETTINGS AUTO-SAVE",right()-126,bottom()-13,MUTED);
        g.pose().popPose();
    }
    private String title(){return switch(page){case HOME->"WELCOME TO COSMIC";case HUD->"HUD MODULES";case PLAYER->"PLAYER INFO";case STYLE->"APPEARANCE";case ABOUT->"ABOUT THE MOD";};}
    private void drawModules(GuiGraphics g,int x,int y,int mx,int my){int n=count(),gap=8,cols=cw()>=250?2:1,w=(cw()-gap*(cols-1))/cols;for(int i=0;i<n;i++){int xx=x+(i%cols)*(w+gap),yy=y+(i/cols)*54;boolean on=enabled(i);g.fill(xx,yy,xx+w,yy+46,inside(mx,my,xx,yy,w,46)?HOVER:CARD);g.fill(xx,yy,xx+3,yy+46,on?ModuleConfig.accentColor():0xFFB8C9D8);g.drawString(font,name(i),xx+10,yy+8,TEXT);g.drawString(font,on?"ON":"OFF",xx+10,yy+25,on?GREEN:RED);}}
    private int count(){return switch(page){case HUD->4;case PLAYER->3;default->0;};}
    private String name(int i){return switch(page){case HUD->new String[]{"Cosmic HUD","Armor Status","Potion Timer","Ping Display"}[i];case PLAYER->new String[]{"Totem Counter","Pearl Cooldown","Coordinates"}[i];default->"";};}
    private boolean enabled(int i){return switch(page){case HUD->i==0?ModuleConfig.hud:i==1?ModuleConfig.armor:i==2?ModuleConfig.effects:ModuleConfig.ping;case PLAYER->i==0?ModuleConfig.totems:i==1?ModuleConfig.pearl:ModuleConfig.coordinates;default->false;};}
    private int enabled(){int n=0;boolean[] b={ModuleConfig.hud,ModuleConfig.armor,ModuleConfig.effects,ModuleConfig.ping,ModuleConfig.totems,ModuleConfig.pearl,ModuleConfig.coordinates};for(boolean v:b)if(v)n++;return n;}
    private void toggle(int i){switch(page){case HUD->{if(i==0)ModuleConfig.hud=!ModuleConfig.hud;else if(i==1)ModuleConfig.armor=!ModuleConfig.armor;else if(i==2)ModuleConfig.effects=!ModuleConfig.effects;else ModuleConfig.ping=!ModuleConfig.ping;}case PLAYER->{if(i==0)ModuleConfig.totems=!ModuleConfig.totems;else if(i==1)ModuleConfig.pearl=!ModuleConfig.pearl;else ModuleConfig.coordinates=!ModuleConfig.coordinates;}default->{}}ModuleConfig.save();}
    private void info(GuiGraphics g,int x,int y,int w,int h,String a,String b){g.fill(x,y,x+w,y+h,CARD);g.fill(x,y,x+3,y+h,ModuleConfig.accentColor());g.drawString(font,a,x+11,y+9,TEXT);g.drawString(font,b,x+11,y+25,MUTED);}
    private void action(GuiGraphics g,int x,int y,int w,int h,String a,String b,int mx,int my){g.fill(x,y,x+w,y+h,inside(mx,my,x,y,w,h)?HOVER:CARD);g.fill(x,y,x+3,y+h,ModuleConfig.accentColor());g.drawString(font,a,x+10,y+7,TEXT);g.drawString(font,b,x+10,y+23,MUTED);}
    private boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick){double mx=(event.x()-width*(1-GUI_SCALE)/2F)/GUI_SCALE,my=(event.y()-height*(1-GUI_SCALE)/2F)/GUI_SCALE;int button=event.button();if(button!=0)return super.mouseClicked(event,doubleClick);int nx=left()+8,ny=68,nw=side()-12;Page[] ps=Page.values();for(int i=0;i<ps.length;i++)if(inside(mx,my,nx,ny+i*31,nw,25)){page=ps[i];return true;}int x=cx(),y=76,w=cw();if(page==Page.HUD||page==Page.PLAYER){int n=count(),cols=w>=250?2:1,cw=(w-8*(cols-1))/cols;for(int i=0;i<n;i++)if(inside(mx,my,x+(i%cols)*(cw+8),y+(i/cols)*54,cw,46)){toggle(i);return true;}}if(page==Page.STYLE){if(inside(mx,my,x,y,w,42))ModuleConfig.nextTheme();else if(inside(mx,my,x,y+51,w,42)){minecraft.setScreen(new HudEditorScreen());return true;}else if(inside(mx,my,x,y+102,w,42))ModuleConfig.resetHudPositions();else if(!inside(mx,my,x,y+153,w,42))return super.mouseClicked(event,doubleClick);ModuleConfig.save();return true;}return super.mouseClicked(event,doubleClick);}
    @Override public void onClose(){ModuleConfig.save();super.onClose();}
    @Override public boolean isPauseScreen(){return false;}
}