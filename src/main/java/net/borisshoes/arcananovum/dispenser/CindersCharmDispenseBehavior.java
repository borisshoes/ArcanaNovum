package net.borisshoes.arcananovum.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;

public class CindersCharmDispenseBehavior implements DispenseBehavior {
   public static final CindersCharmDispenseBehavior INSTANCE = new CindersCharmDispenseBehavior();
   public static final MapCodec<CindersCharmDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private CindersCharmDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      ServerLevel serverWorld = pointer.level();
      Direction direction = pointer.state().getValue(DispenserBlock.FACING);
      BlockPos blockPos = pointer.pos().relative(direction);
      BlockState blockState = serverWorld.getBlockState(blockPos);
      if(BaseFireBlock.canBePlacedAt(serverWorld, blockPos, direction)){
         serverWorld.setBlockAndUpdate(blockPos, BaseFireBlock.getState(serverWorld, blockPos));
         serverWorld.gameEvent(null, GameEvent.BLOCK_PLACE, blockPos);
      }else if(CampfireBlock.canLight(blockState) || CandleBlock.canLight(blockState) || CandleCakeBlock.canLight(blockState)){
         serverWorld.setBlockAndUpdate(blockPos, blockState.setValue(BlockStateProperties.LIT, Boolean.valueOf(true)));
         serverWorld.gameEvent(null, GameEvent.BLOCK_CHANGE, blockPos);
      }else if(blockState.getBlock() instanceof TntBlock){
         TntBlock.prime(serverWorld, blockPos);
         serverWorld.removeBlock(blockPos, false);
      }else{
         return DispenseResult.failure();
      }
      
      return DispenseResult.success(stack);
   }
   
   @Override
   public MapCodec<CindersCharmDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
