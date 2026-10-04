package dev.circlestar.emihighlightsplus.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue SOPHISTICATED_STORAGE_ENABLED;
    public static final ForgeConfigSpec.BooleanValue SOPHISTICATED_BACKPACKS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue DEBUG;
    public static final ForgeConfigSpec.BooleanValue AE2_ENABLED;
    public static final ForgeConfigSpec.BooleanValue RS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue PROJECT_E_ENABLED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("client");
        ENABLED = builder
                .comment("Enables EMI Highlights Plus.")
                .define("enabled", true);
        SOPHISTICATED_STORAGE_ENABLED = builder
                .comment("Enables highlights in Sophisticated Storage screens.")
                .define("sophisticatedStorageEnabled", true);
        SOPHISTICATED_BACKPACKS_ENABLED = builder
                .comment("Enables highlights in Sophisticated Backpacks screens.")
                .define("sophisticatedBackpacksEnabled", true);
        DEBUG = builder
                .comment("Enables rate-limited compatibility debug logging.")
                .define("debug", false);
        AE2_ENABLED = builder
                .comment("Enables experimental AE2 15.4.9 terminal highlights.")
                .define("ae2Enabled", true);
        RS_ENABLED = builder
                .comment("Enables experimental Refined Storage 1.12.4 grid highlights.")
                .define("refinedStorageEnabled", true);
        PROJECT_E_ENABLED = builder
                .comment("Enables ProjectE PE1.0.1 Transmutation Table and Tablet highlights.")
                .define("projectEEnabled", true);
        builder.pop();

        SPEC = builder.build();
    }

    private ClientConfig() {
    }
}
