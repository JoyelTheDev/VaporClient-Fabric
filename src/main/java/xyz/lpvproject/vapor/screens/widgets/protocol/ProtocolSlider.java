package xyz.lpvproject.vapor.screens.widgets.protocol;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import xyz.lpvproject.vapor.Client;

public class ProtocolSlider extends AbstractSliderButton {
    List<ProtocolVersion> values;
    int protocolNumber;

    public ProtocolSlider(int pX, int pY, int pWidth, int pHeight) {
        super(pX, pY, pWidth, pHeight, Component.empty(), 0.0);

        this.values = ProtocolVersion.getProtocols().stream()
                .skip(2)
                .filter(v -> v.getVersion() != -1)
                .sorted(Comparator.comparingInt(ProtocolVersion::getVersion))
                .collect(Collectors.toList());
        this.protocolNumber = this.values.size();

        ProtocolVersion current = Client.INSTANCE.getProtocolManager().getCurrentProtocol();
        int idx = this.values.indexOf(current);
        this.value = (this.protocolNumber <= 1) ? 1.0
                : (double) Math.max(0, idx) / (double)(this.protocolNumber - 1);

        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        if (this.values == null || this.values.isEmpty()) return;
        int index = Math.min((int)(this.value * this.protocolNumber), this.protocolNumber - 1);
        this.setMessage(Component.literal("§c" + this.values.get(index).getName()));
    }

    @Override
    protected void applyValue() {
        if (this.protocolNumber == 0) return;
        int index = Math.min((int)(this.value * this.protocolNumber), this.protocolNumber - 1);
        Client.INSTANCE.getProtocolManager().reload(this.values.get(index));
    }
}
