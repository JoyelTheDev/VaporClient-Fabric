package xyz.lpvproject.vapor.system;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.vialoadingbase.ViaLoadingBase;
import de.florianmichael.vialoadingbase.ViaLoadingBase.ViaLoadingBaseBuilder;
import java.io.File;
import net.minecraft.client.Minecraft;
import xyz.lpvproject.vapor.system.protocol.ProtocolPatch;

public class ProtocolManager {
    public static final ProtocolVersion NATIVE_VERSION;
    public static final String ENCODER_SIGNATURE = "via-encoder";
    public static final String DECODER_SIGNATURE = "via-decoder";
    final ViaLoadingBase api;

    public ProtocolManager() {
        Minecraft mc = Minecraft.getInstance();
        ViaLoadingBaseBuilder.create()
                .runDirectory(new File(mc.gameDirectory, "protocol"))
                .nativeVersion(NATIVE_VERSION.getVersion())
                .build();

        for (ProtocolPatch patch : ProtocolPatch.values()) {
            ViaLoadingBase.LOGGER.info("(Vapor client) Patching protocol "
                    + patch.getPatchedProtocol().getClass().getSimpleName() + "...");
            patch.register();
        }

        this.api = ViaLoadingBase.getInstance();
    }

    public void reload(ProtocolVersion version) {
        this.api.reload(version);
    }

    public ProtocolVersion getCurrentProtocol() {
        return this.api.getTargetVersion();
    }

    static {
        NATIVE_VERSION = ProtocolVersion.v1_19_1;
    }
}
