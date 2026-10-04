package dev.circlestar.emihighlightsplus;

import com.mojang.logging.LogUtils;
import dev.circlestar.emihighlightsplus.client.ClientBootstrap;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.DistExecutor;
import org.slf4j.Logger;

@Mod(EmiHighlightsPlus.MOD_ID)
public final class EmiHighlightsPlus {
    public static final String MOD_ID = "emi_highlights_plus";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EmiHighlightsPlus() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientBootstrap::initialize);

        LOGGER.info("Loading EMI Highlights Plus Forge 1.20.1 (EMI loaded: {})", ModList.get().isLoaded("emi"));
    }
}
