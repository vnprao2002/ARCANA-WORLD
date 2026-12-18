package com.arcanaworld.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Client preferences only. Defaults leave the vanilla HUD untouched outside combat. */
final class ArcanaUiSettings {
    enum Option { SPELLS_ALWAYS, MINIMAP, COMPASS, JOURNAL }
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("arcanaworld-ui.properties");
    private static final Properties VALUES=new Properties();
    private ArcanaUiSettings(){}
    static void load(){
        if(!Files.isRegularFile(FILE))return;
        try(var in=Files.newInputStream(FILE)){VALUES.load(in);}
        catch(IOException|IllegalArgumentException e){com.arcanaworld.ArcanaWorld.LOGGER.warn("Cannot read Arcana UI preferences",e);}
    }
    static boolean enabled(Option option){return Boolean.parseBoolean(VALUES.getProperty(option.name(),option==Option.JOURNAL?"true":"false"));}
    static void toggle(Option option){
        VALUES.setProperty(option.name(),Boolean.toString(!enabled(option)));
        try{
            Files.createDirectories(FILE.getParent());
            try(var out=Files.newOutputStream(FILE)){VALUES.store(out,"ARCANA WORLD client interface");}
        }catch(IOException e){com.arcanaworld.ArcanaWorld.LOGGER.warn("Cannot save Arcana UI preferences",e);}
    }
}
