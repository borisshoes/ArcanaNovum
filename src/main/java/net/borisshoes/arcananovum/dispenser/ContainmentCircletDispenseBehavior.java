package net.borisshoes.arcananovum.dispenser;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.borisshoes.arcananovum.ArcanaRegistry;
import net.borisshoes.arcananovum.augments.ArcanaAugments;
import net.borisshoes.arcananovum.core.ArcanaItem;
import net.borisshoes.arcananovum.items.ContainmentCirclet;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

public class ContainmentCircletDispenseBehavior implements DispenseBehavior {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final ContainmentCircletDispenseBehavior INSTANCE = new ContainmentCircletDispenseBehavior();
   public static final MapCodec<ContainmentCircletDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private ContainmentCircletDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      if(!(ArcanaItemUtils.identifyItem(stack) instanceof ContainmentCirclet circlet)){
         return DispenseResult.failure();
      }
      BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
      CompoundTag contents = ArcanaItem.getCompoundProperty(stack, ContainmentCirclet.CONTENTS_TAG);
      boolean hostiles = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.CONFINEMENT) > 0;
      Direction direction = pointer.state().getValue(DispenserBlock.FACING);
      
      if(contents.isEmpty()){
         List<Mob> list = pointer.level()
               .getEntitiesOfClass(
                     Mob.class,
                     new AABB(blockPos),
                     entity -> !entity.is(ArcanaRegistry.CONTAINMENT_CIRCLET_DISALLOWED) && entity.isAlive() && (hostiles || (!(entity instanceof Enemy)))
               );
         if(!list.isEmpty()){
            Mob entity = list.getFirst();
            try(ProblemReporter.ScopedCollector logging = new ProblemReporter.ScopedCollector(pointer.blockEntity().problemPath(), LogUtils.getLogger())){
               TagValueOutput nbtWriteView = TagValueOutput.createWithContext(logging, pointer.level().registryAccess());
               entity.saveWithoutId(nbtWriteView);
               CompoundTag data = nbtWriteView.buildResult();
               data.putString("id", EntityType.getKey(entity.getType()).toString());
               ArcanaItem.putProperty(stack, ContainmentCirclet.CONTENTS_TAG, data);
               ArcanaItem.putProperty(stack, ContainmentCirclet.HP_TAG, entity.getHealth());
               ArcanaItem.putProperty(stack, ContainmentCirclet.MAX_HP_TAG, entity.getMaxHealth());
               entity.discard();
               circlet.buildItemLore(stack, pointer.level().getServer());
               return DispenseResult.success(stack);
            }
         }else{
            return DispenseResult.failure();
         }
      }else{
         try{
            try(ProblemReporter.ScopedCollector logging = new ProblemReporter.ScopedCollector(pointer.blockEntity().problemPath(), LogUtils.getLogger())){
               ValueInput newNbtReadView = TagValueInput.create(logging, pointer.level().registryAccess(), contents);
               Optional<Entity> optional = EntityType.create(newNbtReadView, pointer.level(), new EntitySpawnRequest(EntitySpawnReason.DISPENSER, true));
               Vec3 summonPos = Vec3.atBottomCenterOf(pointer.pos().relative(direction));
               
               if(optional.isPresent()){
                  Entity newEntity = optional.get();
                  newEntity.snapTo(summonPos.x(), summonPos.y(), summonPos.z(), newEntity.getYRot(), newEntity.getXRot());
                  
                  if(newEntity instanceof LivingEntity living){
                     float hp = ArcanaItem.getFloatProperty(stack, ContainmentCirclet.HP_TAG);
                     living.setHealth(hp);
                  }
                  
                  pointer.level().addFreshEntity(newEntity);
                  ArcanaItem.putProperty(stack, ContainmentCirclet.CONTENTS_TAG, new CompoundTag());
                  circlet.buildItemLore(stack, pointer.level().getServer());
                  return DispenseResult.success(stack);
               }
            }
            return DispenseResult.failure();
         }catch(Exception var6){
            LOGGER.error("Error while dispensing containment circlet from dispenser at {}", pointer.pos(), var6);
            return DispenseResult.failure();
         }
      }
   }
   
   @Override
   public MapCodec<ContainmentCircletDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
