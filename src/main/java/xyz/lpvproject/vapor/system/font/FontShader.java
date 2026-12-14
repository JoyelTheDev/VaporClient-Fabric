package xyz.lpvproject.vapor.system.font;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class FontShader extends GuiComponent {
   static final int TEXTURE_SIZE = 2048;
   static final short CHARS = 256;
   final CharData[] regularChars = new CharData[256];
   final Font font;
   DynamicTexture fontTexture;
   int fontHeight;

   public FontShader(Font font) {
      this.font = font;
      this.setupCharData();
   }

   void setupCharData() {
      BufferedImage scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = scratch.createGraphics();
      graphics.setFont(this.font);
      FontMetrics fontMetrics = graphics.getFontMetrics();
      int charHeight = 0;
      int positionX = 0;
      int positionY = 1;

      for(int i = 0; i < this.regularChars.length; ++i) {
         String ch = String.valueOf((char)i);
         CharData charData = new CharData();
         Rectangle2D dimensions = fontMetrics.getStringBounds(ch, graphics);
         Rectangle bounds = dimensions.getBounds();
         charData.width = bounds.width + 8;
         charData.height = bounds.height;
         if (positionX + charData.width >= 1024) {
            positionX = 0;
            positionY += charHeight;
            charHeight = 0;
         }

         if (charData.height > charHeight) {
            charHeight = charData.height;
         }

         charData.storedX = positionX;
         charData.storedY = positionY;
         this.regularChars[i] = charData;
         if (charData.height > this.fontHeight) {
            this.fontHeight = charData.height;
         }

         positionX += charData.width;
      }

      graphics.dispose();
   }

   synchronized void ensureTexture() {
      if (this.fontTexture != null) {
         return;
      }

      BufferedImage bufferedImage = new BufferedImage(2048, 2048, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = bufferedImage.createGraphics();
      graphics.setFont(this.font);
      graphics.setColor(new Color(255, 255, 255, 0));
      graphics.fillRect(0, 0, 2048, 2048);
      graphics.setColor(Color.WHITE);
      graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      FontMetrics fontMetrics = graphics.getFontMetrics();

      for(int i = 0; i < this.regularChars.length; ++i) {
         CharData charData = this.regularChars[i];
         graphics.drawString(String.valueOf((char)i), charData.storedX + 2, charData.storedY + fontMetrics.getAscent());
      }
      graphics.dispose();

      NativeImage image = new NativeImage(2048, 2048, true);
      int[] rgb = bufferedImage.getRGB(0, 0, 2048, 2048, null, 0, 2048);
      for(int y = 0; y < 2048; ++y) {
         int row = y * 2048;
         for(int x = 0; x < 2048; ++x) {
            image.setPixelRGBA(x, y, rgb[row + x]);
         }
      }

      this.fontTexture = new DynamicTexture(image);
   }

   public void drawString(PoseStack stack, CharSequence text, float x, float y, Color color1, Color color2, int speed, boolean shadow) {
      this.ensureTexture();
      RenderSystem.setShaderTexture(0, this.fontTexture.getId());
      RenderSystem.enableTexture();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      int i = 0;

      for(int size = text.length(); i < size; ++i) {
         char character = text.charAt(i);
         if (character < 256) {
            int gradient = getGradientOffset(color1, color2, (double)Math.abs(System.currentTimeMillis() / 10L) / (double)(100 - speed) + (double)(x / 100.0F)).getRGB();
            if (shadow) {
               this.drawChar(stack, this.regularChars, character, x + 0.5F, y + 0.5F, gradient, true);
            }

            this.drawChar(stack, this.regularChars, character, x, y, gradient, false);
            x += (float)this.regularChars[character].width / 2.0F - (float)((character == ' ' ? 8 : 9) / 2);
         }
      }

      GlStateManager._texParameter(3553, 10240, 9728);
      RenderSystem.disableTexture();
      RenderSystem.disableBlend();
   }

   public void drawString(PoseStack stack, CharSequence text, float x, float y, int color, boolean shadow) {
      this.ensureTexture();
      RenderSystem.setShaderTexture(0, this.fontTexture.getId());
      RenderSystem.enableBlend();
      int i = 0;

      for(int size = text.length(); i < size; ++i) {
         char character = text.charAt(i);
         if (character < 256) {
            if (shadow) {
               this.drawChar(stack, this.regularChars, character, x + 0.5F, y + 0.5F, color, true);
            }

            this.drawChar(stack, this.regularChars, character, x, y, color, false);
            x += (float)this.regularChars[character].width / 2.0F - (float)((character == ' ' ? 8 : 9) / 2);
         }
      }

      RenderSystem.disableBlend();
   }

   void drawChar(PoseStack stack, CharData[] chars, char c, float x, float y, int color, boolean shadow) {
      if (shadow) {
         color = (color & 16579836) >> 2 | color & -16777216;
      }

      RenderSystem.setShaderColor((float)(color >> 16 & 255) / 255.0F, (float)(color >> 8 & 255) / 255.0F, (float)(color & 255) / 255.0F, (float)(color >> 24 & 255) / 255.0F);
      this.drawQuad(stack, x, y, (float)chars[c].storedX, (float)chars[c].storedY, (float)chars[c].width, (float)chars[c].height);
   }

   void drawQuad(PoseStack stack, float x, float y, float srcX, float srcY, float srcWidth, float srcHeight) {
      blit(stack, (int)x, (int)y, srcX / 2.0F, srcY / 2.0F, (int)(srcWidth / 2.0F), (int)(srcHeight / 2.0F), 1024, 1024);
   }

   public float width(CharSequence text) {
      if (text == null) {
         return 0.0F;
      } else {
         float width = 0.0F;
         int i = 0;

         for(int size = text.length(); i < size; ++i) {
            char character = text.charAt(i);
            if (character < this.regularChars.length) {
               width += (float)this.regularChars[character].width / 2.0F - (float)((character == ' ' ? 8 : 9) / 2);
            }
         }

         return width;
      }
   }

   static Color getGradientOffset(Color color1, Color color2, double offset) {
      if (offset > 1.0F) {
         double left = offset % 1.0F;
         int off = (int)offset;
         offset = off % 2 == 0 ? left : 1.0F - left;
      }

      double inverse_percent = 1.0F - offset;
      int redPart = (int)((double)color1.getRed() * inverse_percent + (double)color2.getRed() * offset);
      int greenPart = (int)((double)color1.getGreen() * inverse_percent + (double)color2.getGreen() * offset);
      int bluePart = (int)((double)color1.getBlue() * inverse_percent + (double)color2.getBlue() * offset);
      return new Color(redPart, greenPart, bluePart);
   }

   public int height() {
      return this.fontHeight - 13;
   }

   static class CharData {
      int width;
      int height;
      int storedX;
      int storedY;
   }
}
