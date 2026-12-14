package xyz.lpvproject.vapor.system.font;

import java.awt.Font;

public class FontFamily {
   final Font font;

   public FontFamily(Font font) {
      this.font = font;
   }

   public FontShader ofSize(float size) {
      return new FontShader(this.font.deriveFont(size));
   }
}
