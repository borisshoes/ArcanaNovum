package net.borisshoes.arcananovum.dispenser;

import com.mojang.serialization.MapCodec;
import net.borisshoes.arcananovum.core.ArcanaItem;
import net.borisshoes.arcananovum.items.AquaticEversource;
import net.borisshoes.borislib.utils.SoundUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;

public class AquaticEversourceDispenseBehavior implements DispenseBehavior {
   public static final AquaticEversourceDispenseBehavior INSTANCE = new AquaticEversourceDispenseBehavior();
   public static final MapCodec<AquaticEversourceDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private AquaticEversourceDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      int mode = ArcanaItem.getIntProperty(stack, ArcanaItem.MODE_TAG); // 0 place, 1 remove
      BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
      Level world = pointer.level();
      BlockState blockState = world.getBlockState(blockPos);
      if(mode == 1){
         BucketPickup fluidDrainable;
         Block block = blockState.getBlock();
         if(block instanceof BucketPickup && !(fluidDrainable = (BucketPickup) block).pickupBlock(null, world, blockPos, blockState).isEmpty()){
            world.gameEvent(null, GameEvent.FLUID_PICKUP, blockPos);
            fluidDrainable.getPickupSound().ifPresent(sound -> SoundUtils.playSound(world, blockPos, sound, SoundSource.BLOCKS, 1, 1));
            return DispenseResult.success(stack);
         }else{
            return DispenseResult.failure();
         }
      }else if(mode == 0 || mode == 2){
         AquaticEversource.placeFluid(Fluids.WATER, null, world, blockPos, null, false, false);
         return DispenseResult.success(stack);
      }else{
         return DispenseResult.failure();
      }
   }
   
   @Override
   public MapCodec<AquaticEversourceDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
