package xyz.lpvproject.vapor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VaporMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        new Client(new byte[0]);
    }
}
