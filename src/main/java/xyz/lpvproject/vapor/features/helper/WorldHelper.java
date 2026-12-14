package xyz.lpvproject.vapor.features.helper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public class WorldHelper {
   public static double getGroundY(Level level, BlockPos pos) {
      LevelChunk chunk = level.getChunkAt(pos);

      for(int i = pos.getY(); i > 0; --i) {
         if (chunk.getBlockState(pos = pos.below()).getMaterial().isSolid()) {
            return (double)(pos.getY() + 1);
         }
      }

      return (double)-1.0F;
   }

   public static Map<BlockPos, BlockEntity> getTileEntitiesInArea(BlockPos current, Level level, int chunkSquareLength, @Nullable Function<BlockEntity, Boolean> filter) {
      Map<BlockPos, BlockEntity> entitiesMap = new ConcurrentHashMap<>();
      if (chunkSquareLength % 2 == 0) {
         ++chunkSquareLength;
      }

      int halfLeg = (int)Math.floor((double)(chunkSquareLength / 2));

      for(int i = -halfLeg; i < halfLeg + 1; ++i) {
         BlockPos shiftedChunkX = current.offset(i * 16, 0, 0);

         for(int k = -halfLeg; k < halfLeg + 1; ++k) {
            BlockPos target = shiftedChunkX.offset(0, 0, k * 16);
            LevelChunk chunk = level.getChunkSource().getChunkNow(target.getX() >> 4, target.getZ() >> 4);
            if (chunk != null) {
               entitiesMap.putAll(chunk.getBlockEntities());
            }
         }
      }

      if (filter != null) {
         for(BlockPos posEntity : entitiesMap.keySet()) {
            BlockEntity entity = entitiesMap.get(posEntity);
            if (!Boolean.TRUE.equals(filter.apply(entity))) {
               entitiesMap.remove(posEntity);
            }
         }
      }

      return entitiesMap;
   }
}
