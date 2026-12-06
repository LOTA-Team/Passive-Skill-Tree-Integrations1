package com.lota.lotaguidepstcompat;

import com.lota.lotaguidepstcompat.network.NetworkHandler;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(LotaGuidePSTCompat.MOD_ID)
public class LotaGuidePSTCompat {
    public static final String MOD_ID = "lotaguide_pst_compat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LotaGuidePSTCompat() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(NetworkHandler::register);
    }
}
