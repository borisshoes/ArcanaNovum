package net.borisshoes.arcananovum.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;

public class WildGrowthCharmDispenseBehavior implements DispenseBehavior {
   public static final WildGrowthCharmDispenseBehavior INSTANCE = new WildGrowthCharmDispenseBehavior();
   public static final MapCodec<WildGrowthCharmDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private WildGrowthCharmDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      Level world = pointer.level();
      BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
      if(!BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL, 64), world, blockPos) && !BoneMealItem.growWaterPlant(new ItemStack(Items.BONE_MEAL, 64), world, blockPos, null)){
         return DispenseResult.failure();
      }else if(!world.isClientSide()){
         world.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, blockPos, 15);
      }
      
      return DispenseResult.success(stack);
   }
   
   @Override
   public MapCodec<WildGrowthCharmDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
