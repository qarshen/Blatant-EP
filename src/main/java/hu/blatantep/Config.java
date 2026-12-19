package hu.blatantep;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static boolean enabled = true;
    public static AimPart aimPart = AimPart.BODY;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blatantep.json");

    private static class Data {
        boolean enabled = true;
        String aimPart = "BODY";
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                enabled = d.enabled;
                aimPart = AimPart.valueOf(d.aimPart);
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled;
            d.aimPart = aimPart.name();
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception ignored) {}
    }
}
