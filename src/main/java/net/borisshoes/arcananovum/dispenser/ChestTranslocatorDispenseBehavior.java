package net.borisshoes.arcananovum.dispenser;

import com.mojang.serialization.MapCodec;
import net.borisshoes.arcananovum.core.ArcanaItem;
import net.borisshoes.arcananovum.items.ChestTranslocator;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.borisshoes.borislib.BorisLib;
import net.borisshoes.borislib.utils.SoundUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class ChestTranslocatorDispenseBehavior implements DispenseBehavior {
   public static final ChestTranslocatorDispenseBehavior INSTANCE = new ChestTranslocatorDispenseBehavior();
   public static final MapCodec<ChestTranslocatorDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private ChestTranslocatorDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      if(!(ArcanaItemUtils.identifyItem(stack) instanceof ChestTranslocator translocator)){
         return DispenseResult.failure();
      }
      
      Level world = pointer.level();
      BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
      BlockState state = world.getBlockState(blockPos);
      CompoundTag contents = ArcanaItem.getCompoundProperty(stack, ChestTranslocator.CONTENTS_TAG);
      CompoundTag stateTag = ArcanaItem.getCompoundProperty(stack, ChestTranslocator.STATE_TAG);
      Direction direction = pointer.state().getValue(DispenserBlock.FACING);
      
      if(contents.isEmpty()){
         if(state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST) || state.is(Blocks.BARREL)){
            BlockEntity be = world.getBlockEntity(blockPos);
            if(be == null){
               return DispenseResult.failure();
            }
            CompoundTag contentData = be.saveWithFullMetadata(BorisLib.SERVER.registryAccess());
            ArcanaItem.putProperty(stack, ChestTranslocator.CONTENTS_TAG, contentData);
            ArcanaItem.putProperty(stack, ChestTranslocator.STATE_TAG, NbtUtils.writeBlockState(state));
            if(be instanceof Clearable clearable) clearable.clearContent();
            world.setBlock(blockPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            SoundUtils.playSound(world, blockPos, SoundEvents.WOOD.breakSound().orElseThrow(), SoundSource.BLOCKS, 1, 1);
            return DispenseResult.success(stack);
         }else{
            return DispenseResult.failure();
         }
      }else{
         if(world.getBlockState(blockPos).isAir()){
            BlockState blockState = NbtUtils.readBlockState(world.holderLookup(Registries.BLOCK), stateTag);
            if(blockState.is(Blocks.CHEST) || blockState.is(Blocks.TRAPPED_CHEST)){
               FluidState fluidState = world.getFluidState(blockPos);
               if(direction.getAxis() == Direction.Axis.Y){
                  direction = Direction.NORTH;
               }
               blockState = blockState.getBlock().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction).setValue(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE).setValue(BlockStateProperties.WATERLOGGED, fluidState.getType() == Fluids.WATER);
            }else if(blockState.is(Blocks.BARREL)){
               blockState = blockState.getBlock().defaultBlockState().setValue(BlockStateProperties.FACING, direction);
            }
            world.setBlock(blockPos, blockState, Block.UPDATE_ALL);
            BlockEntity blockEntity = BlockEntity.loadStatic(blockPos, blockState, contents, world.registryAccess());
            if(blockEntity != null){
               world.setBlockEntity(blockEntity);
            }
            
            ArcanaItem.putProperty(stack, ChestTranslocator.CONTENTS_TAG, new CompoundTag());
            ArcanaItem.putProperty(stack, ChestTranslocator.STATE_TAG, new CompoundTag());
            SoundUtils.playSound(world, blockPos, SoundEvents.WOOD.placeSound().orElseThrow(), SoundSource.BLOCKS, 1, 1);
            
            return DispenseResult.success(stack);
         }else{
            return DispenseResult.failure();
         }
      }
   }
   
   @Override
   public MapCodec<ChestTranslocatorDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
