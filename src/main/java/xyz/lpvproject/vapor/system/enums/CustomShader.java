package xyz.lpvproject.vapor.system.enums;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;

public enum CustomShader {
   LOADING_SCREEN("loading_shader", DefaultVertexFormat.POSITION);

   final ShaderInstance handle;

   private CustomShader(String name, VertexFormat vertexFormat) {
      Minecraft minecraft = Minecraft.getInstance();
      ShaderInstance shader = null;
      try {
         shader = new ShaderInstance(minecraft.getClientPackSource().getVanillaPack().asProvider(), name, vertexFormat);
      } catch (Exception e) {
         throw new RuntimeException("Could not load custom shader: " + name, e);
      }
      this.handle = shader;
   }

   public ShaderInstance getHandle() {
      return this.handle;
   }

   // $FF: synthetic method
   private static CustomShader[] $values() {
      return new CustomShader[]{LOADING_SCREEN};
   }
}
