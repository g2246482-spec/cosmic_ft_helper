package dev.cosmic.fthelper.config;

import dev.cosmic.fthelper.FTHelperCosmic;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ModuleConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ft-helper-cosmic.properties");
    public static boolean hud=true, armor=true, totems=true, pearl=true, coordinates=false, ping=true, effects=true;
    public static int hudYOffset=0, theme=0;
    public static int mainX=-1, mainY=7, coordinatesX=-1, coordinatesY=40;
    public static int armorX=-1, armorY=59, totemsX=-1, totemsY=78;
    public static int pearlX=-1, pearlY=97, effectsX=-1, effectsY=116;
    private ModuleConfig() {}
    public static boolean anyModuleEnabled(){ return hud||armor||totems||pearl||coordinates||ping||effects; }
    public static void setAll(boolean enabled){ hud=armor=totems=pearl=coordinates=ping=effects=enabled; }
    public static void reset(){
        hud=armor=totems=pearl=ping=effects=true; coordinates=false; hudYOffset=0; theme=0;
        mainX=coordinatesX=armorX=totemsX=pearlX=effectsX=-1;
        mainY=7; coordinatesY=40; armorY=59; totemsY=78; pearlY=97; effectsY=116;
    }
    public static String themeName(){ return switch(theme){case 1->"NEBULA BLUE";case 2->"ICE BLUE";default->"COSMIC BLUE";};}
    public static void nextTheme(){theme=(theme+1)%3;}
    public static void resetHudPositions(){mainX=coordinatesX=armorX=totemsX=pearlX=effectsX=-1;mainY=7;coordinatesY=40;armorY=59;totemsY=78;pearlY=97;effectsY=116;}
    public static int accentColor(){return switch(theme){case 1->0xFF739FD6;case 2->0xFF62C8E6;default->0xFF69B6E5;};}
    public static void load(){
        if(!Files.exists(FILE)){save();return;}
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(FILE)){
            p.load(in); hud=Boolean.parseBoolean(p.getProperty("hud","true"));
            armor=Boolean.parseBoolean(p.getProperty("armor","true")); totems=Boolean.parseBoolean(p.getProperty("totems","true"));
            pearl=Boolean.parseBoolean(p.getProperty("pearl","true")); coordinates=Boolean.parseBoolean(p.getProperty("coordinates","false"));
            ping=Boolean.parseBoolean(p.getProperty("ping","true")); effects=Boolean.parseBoolean(p.getProperty("effects","true"));
            hudYOffset=Integer.parseInt(p.getProperty("hudYOffset","0"));
            theme=Math.floorMod(Integer.parseInt(p.getProperty("theme","0")),3);
            mainX=Integer.parseInt(p.getProperty("mainX","-1")); mainY=Integer.parseInt(p.getProperty("mainY","7"));
            coordinatesX=Integer.parseInt(p.getProperty("coordinatesX","-1")); coordinatesY=Integer.parseInt(p.getProperty("coordinatesY","40"));
            armorX=Integer.parseInt(p.getProperty("armorX","-1")); armorY=Integer.parseInt(p.getProperty("armorY","59"));
            totemsX=Integer.parseInt(p.getProperty("totemsX","-1")); totemsY=Integer.parseInt(p.getProperty("totemsY","78"));
            pearlX=Integer.parseInt(p.getProperty("pearlX","-1")); pearlY=Integer.parseInt(p.getProperty("pearlY","97"));
            effectsX=Integer.parseInt(p.getProperty("effectsX","-1")); effectsY=Integer.parseInt(p.getProperty("effectsY","116"));
        }catch(IOException|NumberFormatException e){FTHelperCosmic.LOGGER.error("Could not load Cosmic settings",e);}
    }
    public static void save(){
        Properties p=new Properties(); p.setProperty("hud",Boolean.toString(hud)); p.setProperty("armor",Boolean.toString(armor));
        p.setProperty("totems",Boolean.toString(totems)); p.setProperty("pearl",Boolean.toString(pearl));
        p.setProperty("coordinates",Boolean.toString(coordinates)); p.setProperty("ping",Boolean.toString(ping));
        p.setProperty("effects",Boolean.toString(effects)); p.setProperty("hudYOffset",Integer.toString(hudYOffset));
        p.setProperty("theme",Integer.toString(theme));
        p.setProperty("mainX",Integer.toString(mainX)); p.setProperty("mainY",Integer.toString(mainY));
        p.setProperty("coordinatesX",Integer.toString(coordinatesX)); p.setProperty("coordinatesY",Integer.toString(coordinatesY));
        p.setProperty("armorX",Integer.toString(armorX)); p.setProperty("armorY",Integer.toString(armorY));
        p.setProperty("totemsX",Integer.toString(totemsX)); p.setProperty("totemsY",Integer.toString(totemsY));
        p.setProperty("pearlX",Integer.toString(pearlX)); p.setProperty("pearlY",Integer.toString(pearlY));
        p.setProperty("effectsX",Integer.toString(effectsX)); p.setProperty("effectsY",Integer.toString(effectsY));
        try{Files.createDirectories(FILE.getParent());try(OutputStream out=Files.newOutputStream(FILE)){p.store(out,"FT Helper Cosmic settings");}}
        catch(IOException e){FTHelperCosmic.LOGGER.error("Could not save Cosmic settings",e);}
    }
}