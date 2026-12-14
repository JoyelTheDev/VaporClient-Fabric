package xyz.lpvproject.vapor.screens.alt;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import xyz.lpvproject.vapor.Client;
import xyz.lpvproject.vapor.screens.AltScreen;
import xyz.lpvproject.vapor.screens.animation.Animate;
import xyz.lpvproject.vapor.screens.animation.Easing;
import xyz.lpvproject.vapor.screens.render.RenderHelper;
import xyz.lpvproject.vapor.screens.widgets.RedButton;
import xyz.lpvproject.vapor.screens.widgets.RedTextLabel;
import xyz.lpvproject.vapor.system.alt.microsoft.PremiumLogin;
import xyz.lpvproject.vapor.system.alt.types.CrackedAccount;
import xyz.lpvproject.vapor.system.enums.CustomFont;
import xyz.lpvproject.vapor.system.enums.StaticResource;
import xyz.lpvproject.vapor.system.font.FontShader;

public class AddAltSection extends Screen {
   static final FontShader logoFont;
   static final FontShader loginFont;
   static final FontShader labelFont;
   final Animate selectAnimation;
   final Selected typeSelected;
   final AltScreen parent;
   RedButton addButton;
   RedTextLabel usernameLabel;
   RedTextLabel passwordLabel;
   boolean overMicrosoft;
   boolean overCracked;
   Optional<String> available;
   static final ResourceLocation premium;
   static final ResourceLocation cracked;

   public AddAltSection(AltScreen parent, Selected selection) {
      super(Component.literal("Login"));
      this.selectAnimation = (new Animate()).setEase(Easing.LINEAR).setMax(3.0F).setMin(0.0F).setValue(0.0F).setSpeed(60.0F);
      this.addButton = null;
      this.usernameLabel = null;
      this.passwordLabel = null;
      this.parent = parent;
      this.typeSelected = selection;
   }

   public void init() {
      int buttonY = this.height / 2 + 75;
      int cancelOffset = this.typeSelected.equals(AddAltSection.Selected.CRACKED) ? 40 : -120;
      this.addRenderableWidget(new RedButton((this.width + cancelOffset) / 2, buttonY, 120, 20, Component.literal("Cancel"), labelFont, new Button.OnPress() {
         public void onPress(Button pButton) {
            AddAltSection.access$001(AddAltSection.this).setScreen(AddAltSection.this.parent);
         }
      }));
      int scaledHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
      int labelX = (this.width - 150) / 2;
      switch (this.typeSelected) {
         case CRACKED:
            this.addRenderableWidget(this.addButton = new RedButton((this.width - 300) / 2 + 10, buttonY, 120, 20, Component.literal("Add Alt"), labelFont, new Button.OnPress() {
               public void onPress(Button pButton) {
                  String name = AddAltSection.this.usernameLabel.getValue();
                  CrackedAccount account = new CrackedAccount(name);
                  Client.INSTANCE.getAltManager().addAlt(account);
                  AddAltSection.this.parent.addAlt(account);
                  AddAltSection.this.parent.updateStartIndex();
                  AddAltSection.access$101(AddAltSection.this).setScreen(AddAltSection.this.parent);
               }
            }, false));
            this.usernameLabel = new RedTextLabel(labelFont, labelX, scaledHeight / 2 - 28, 150, 15, Component.literal("Username:"));
            this.usernameLabel.setMaxLength(16);
            this.addRenderableWidget(this.usernameLabel);
            break;
         case MICROSOFT:
            this.addRenderableWidget(this.addButton = new RedButton((this.width - 140) / 2 + 10, this.height / 2 - 25, 120, 20, Component.literal("Microsoft login"), labelFont, new Button.OnPress() {
               public void onPress(Button pButton) {
                  (new PremiumLogin()).login();
               }
            }, false));
      }

   }

   public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
      Window window = super.minecraft.getWindow();
      RenderHelper.renderBackground(pPoseStack, window);
      int a = (this.width - 300) / 2;
      int b = this.height / 2 - 100;
      int c = a + 300;
      int d = b + 200;
      int e = a - 150;
      int f = e + 100;
      RenderHelper.fillBordered(pPoseStack, (float)a, (float)(b + 10), (float)c, (float)(d - 50), Integer.MIN_VALUE, 2.0F, -16777216);
      int microsoftXY = 46;
      int crackedXY = 46;
      int microsoftX = e + 27;
      int microsoftY = b + 30;
      int crackedX = f - 73;
      int crackedY = d - 71;
      this.overMicrosoft = pMouseX >= microsoftX & pMouseX <= microsoftX + microsoftXY & pMouseY >= microsoftY & pMouseY <= microsoftY + microsoftXY;
      this.overCracked = pMouseX >= crackedX & pMouseX <= crackedX + crackedXY & pMouseY >= crackedY & pMouseY <= crackedY + crackedXY;
      int animValue = (int)this.selectAnimation.getValue();
      this.selectAnimation.setReversed(!(this.overMicrosoft | this.overCracked));
      this.selectAnimation.update();
      if (this.overMicrosoft && this.typeSelected != AddAltSection.Selected.MICROSOFT) {
         microsoftXY += animValue;
         microsoftX -= animValue / 2;
         microsoftY -= animValue / 2;
      }

      if (this.overCracked && this.typeSelected != AddAltSection.Selected.CRACKED) {
         crackedXY += animValue;
         crackedX -= animValue / 2;
         crackedY -= animValue / 2;
      }

      RenderHelper.fillBordered(pPoseStack, (float)e, (float)b, (float)f, (float)d, Integer.MIN_VALUE, 2.0F, -16777216);
      logoFont.drawString(pPoseStack, "Microsoft", (float)(e + 26), (float)(b + 12), -1, false);
      logoFont.drawString(pPoseStack, "Cracked", (float)(f - 72), (float)(d - 89), -1, false);
      String loginString = this.title.getString();
      loginFont.drawString(pPoseStack, loginString, (float)a + (300.0F - loginFont.width(loginString)) / 2.0F, (float)(b + loginFont.height()), -1, true);
      switch (this.typeSelected) {
         case CRACKED:
            crackedXY += 3;
            microsoftXY -= 4;
            microsoftX += 2;
            microsoftY += 2;
            --crackedX;
            --crackedY;
            String labelName = this.usernameLabel.getValue();
            int length = labelName.length();
            if (length == 0) {
               this.available = Optional.of("");
            } else if (length < 3) {
               this.available = Optional.of("Name too short!");
            } else {
               this.available = Optional.empty();
            }
            break;
         case MICROSOFT:
            microsoftXY += 3;
            crackedXY -= 4;
            crackedX += 2;
            crackedY += 2;
            --microsoftX;
            --microsoftY;
            this.available = Optional.empty();
      }

      if (this.available.isEmpty()) {
         this.addButton.setEnabled(true);
      } else {
         String reason = (String)this.available.get();
         if (!reason.isEmpty()) {
            labelFont.drawString(pPoseStack, reason, (float)a + (300.0F - labelFont.width(reason)) / 2.0F, (float)(this.height / 2 + 35 - labelFont.height()), -1, false);
         }

         this.addButton.setEnabled(false);
      }

      RenderSystem.enableBlend();
      RenderSystem.setShaderTexture(0, premium);
      blit(pPoseStack, microsoftX, microsoftY, 0.0F, 0.0F, microsoftXY, microsoftXY, microsoftXY, microsoftXY);
      RenderSystem.setShaderTexture(0, cracked);
      blit(pPoseStack, crackedX, crackedY, 0.0F, 0.0F, crackedXY, crackedXY, crackedXY, crackedXY);
      RenderSystem.disableBlend();
      super.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
   }

   public boolean mouseClicked(double pMouseX, double p_94696_, int pMouseY) {
      if (this.overMicrosoft && this.typeSelected != AddAltSection.Selected.MICROSOFT) {
         super.minecraft.setScreen(new AddAltSection(this.parent, AddAltSection.Selected.MICROSOFT));
      } else if (this.overCracked && this.typeSelected != AddAltSection.Selected.CRACKED) {
         super.minecraft.setScreen(new AddAltSection(this.parent, AddAltSection.Selected.CRACKED));
      }

      return super.mouseClicked(pMouseX, p_94696_, pMouseY);
   }

   // $FF: synthetic method
   static Minecraft access$001(AddAltSection x0) {
      return x0.minecraft;
   }

   // $FF: synthetic method
   static Minecraft access$101(AddAltSection x0) {
      return x0.minecraft;
   }

   static {
      logoFont = CustomFont.SF_REGULAR.S22;
      loginFont = CustomFont.SF_REGULAR.S24;
      labelFont = CustomFont.SF_REGULAR.S19;
      premium = StaticResource.MICROSOFT.getResource();
      cracked = StaticResource.CRACKED.getResource();
   }

   public static enum Selected {
      CRACKED,
      MICROSOFT;

      // $FF: synthetic method
      private static Selected[] $values() {
         return new Selected[]{CRACKED, MICROSOFT};
      }
   }
}
