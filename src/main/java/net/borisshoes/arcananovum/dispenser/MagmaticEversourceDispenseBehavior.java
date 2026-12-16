package net.borisshoes.arcananovum.dispenser;

import com.mojang.serialization.MapCodec;
import net.borisshoes.arcananovum.core.ArcanaItem;
import net.borisshoes.arcananovum.items.MagmaticEversource;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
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

public class MagmaticEversourceDispenseBehavior implements DispenseBehavior {
   public static final MagmaticEversourceDispenseBehavior INSTANCE = new MagmaticEversourceDispenseBehavior();
   public static final MapCodec<MagmaticEversourceDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private MagmaticEversourceDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      if(!(ArcanaItemUtils.identifyItem(stack) instanceof MagmaticEversource magmaticEversource)){
         return DispenseResult.failure();
      }
      int mode = ArcanaItem.getIntProperty(stack, ArcanaItem.MODE_TAG); // 0 place, 1 remove
      int charges = ArcanaItem.getIntProperty(stack, MagmaticEversource.USES_TAG);
      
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
      }else if(mode == 0 && charges >= 1){
         MagmaticEversource.placeFluid(Fluids.LAVA, null, world, blockPos, null, false);
         ArcanaItem.putProperty(stack, MagmaticEversource.USES_TAG, charges - 1);
         magmaticEversource.buildItemLore(stack, world.getServer());
         return DispenseResult.success(stack);
      }else{
         return DispenseResult.failure();
      }
   }
   
   @Override
   public MapCodec<MagmaticEversourceDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
