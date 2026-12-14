package xyz.lpvproject.vapor.features.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screens.Screen;
import xyz.lpvproject.vapor.features.Feature;
import xyz.lpvproject.vapor.system.enums.StaticScreen;
import xyz.lpvproject.vapor.system.event.VaporEvent;

public class FClickGUI extends Feature {
    public FClickGUI() {
        super("ClickGUI", "Opens the module management", Feature.Category.RENDER, false);
        this.bind(344);
    }

    protected void onEnable() {
        this.mc().setScreen(StaticScreen.CLICK_GUI_SCREEN.getScreen());
    }

    protected void onDisable() {
        RenderSystem.disableScissor();
        this.mc().setScreen((Screen) null);
    }

    public void onEvent(VaporEvent event) {
    }
}
