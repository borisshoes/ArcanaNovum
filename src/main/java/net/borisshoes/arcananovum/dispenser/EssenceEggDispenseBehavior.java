package net.borisshoes.arcananovum.dispenser;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.borisshoes.arcananovum.augments.ArcanaAugments;
import net.borisshoes.arcananovum.items.EssenceEgg;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

import java.util.Optional;

public class EssenceEggDispenseBehavior implements DispenseBehavior {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final EssenceEggDispenseBehavior INSTANCE = new EssenceEggDispenseBehavior();
   public static final MapCodec<EssenceEggDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   
   private EssenceEggDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      if(!(ArcanaItemUtils.identifyItem(stack) instanceof EssenceEgg egg)){
         return DispenseResult.failure();
      }
      
      Identifier parsedId = Identifier.parse(EssenceEgg.getType(stack));
      Optional<Holder.Reference<EntityType<?>>> eType = BuiltInRegistries.ENTITY_TYPE.get(parsedId);
      if(eType.isEmpty()){
         return DispenseResult.failure();
      }
      
      EntityType<?> entityType = eType.get().value();
      Direction direction = pointer.state().getValue(DispenserBlock.FACING);
      
      try{
         int splitLevel = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.SOUL_SPLIT);
         int efficiencyLevel = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.DETERMINED_SPIRIT);
         if(EssenceEgg.getUses(stack) > 0){
            ServerLevel serverWorld = pointer.level();
            Vec3 summonPos = Vec3.atBottomCenterOf(pointer.pos().relative(direction));
            
            CompoundTag nbtCompound = new CompoundTag();
            nbtCompound.putString("id", EssenceEgg.getType(stack));
            int spawns = serverWorld.getRandom().nextDouble() >= 0.1 * splitLevel ? 1 : 2;
            
            for(int i = 0; i < spawns; i++){
               Entity newEntity = EntityType.loadEntityRecursive(entityType, nbtCompound, serverWorld, EntitySpawnReason.DISPENSER, entity -> {
                  entity.snapTo(summonPos.x(), summonPos.y(), summonPos.z(), entity.getYRot(), entity.getXRot());
                  return entity;
               });
               if(newEntity instanceof Mob mobEntity){
                  mobEntity.finalizeSpawn(serverWorld, serverWorld.getCurrentDifficultyAt(newEntity.blockPosition()), EntitySpawnReason.DISPENSER, null);
               }
               if(newEntity != null){
                  serverWorld.tryAddFreshEntityWithPassengers(newEntity);
                  if(stack.has(DataComponents.CUSTOM_NAME)){
                     newEntity.setCustomName(stack.getCustomName().plainCopy());
                  }
               }
            }
            
            if(serverWorld.getRandom().nextDouble() >= 0.1 * efficiencyLevel){
               EssenceEgg.addUses(stack, -1);
            }
         }
      }catch(Exception var6){
         LOGGER.error("Error while dispensing essence egg from dispenser at {}", pointer.pos(), var6);
         return DispenseResult.failure();
      }
      
      pointer.level().gameEvent(null, GameEvent.ENTITY_PLACE, pointer.pos());
      return DispenseResult.success(stack);
   }
   
   @Override
   public MapCodec<EssenceEggDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
