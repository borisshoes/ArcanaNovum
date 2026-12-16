package net.borisshoes.arcananovum.dispenser;

import com.mojang.serialization.MapCodec;
import net.borisshoes.arcananovum.items.EverlastingRocket;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.ShootProjectileDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class EverlastingRocketDispenseBehavior implements DispenseBehavior {
   public static final EverlastingRocketDispenseBehavior INSTANCE = new EverlastingRocketDispenseBehavior();
   public static final MapCodec<EverlastingRocketDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
   private static final ShootProjectileDispenseBehavior FIREWORK_ROCKET = ShootProjectileDispenseBehavior.builder()
         .positionJustOutside()
         .uncertainty(1.0F)
         .power(0.5F)
         .sound(new ShootProjectileDispenseBehavior.DispenseSound(SoundEvents.FIREWORK_ROCKET_SHOOT, 1.0F, 1.2F))
         .build();
   
   private EverlastingRocketDispenseBehavior(){
   }
   
   @Override
   public DispenseResult execute(BlockSource pointer, ItemStack stack){
      if(!(ArcanaItemUtils.identifyItem(stack) instanceof EverlastingRocket rocket)){
         return DispenseResult.failure();
      }
      
      ServerLevel serverWorld = pointer.level();
      Direction direction = pointer.state().getValue(DispenserBlock.FACING);
      Position position = DispenserBlock.getDispensePosition(pointer, FIREWORK_ROCKET.scale(), FIREWORK_ROCKET.offset());
      Projectile.spawnProjectileUsingShoot(
            ((FireworkRocketItem) rocket.getFireworkStack(stack).getItem()).asProjectile(serverWorld, position, stack, direction),
            serverWorld,
            stack,
            (double) direction.getStepX(),
            (double) direction.getStepY(),
            (double) direction.getStepZ(),
            FIREWORK_ROCKET.power(),
            FIREWORK_ROCKET.uncertainty()
      );
      return DispenseResult.success(stack);
   }
   
   @Override
   public void playSuccessSound(BlockSource pointer){
      FIREWORK_ROCKET.playSuccessSound(pointer);
   }
   
   @Override
   public MapCodec<EverlastingRocketDispenseBehavior> codec(){
      return MAP_CODEC;
   }
}
