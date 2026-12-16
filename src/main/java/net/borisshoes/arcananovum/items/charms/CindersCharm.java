package net.borisshoes.arcananovum.items.charms;

import com.mojang.datafixers.util.Pair;
import net.borisshoes.arcananovum.ArcanaConfig;
import net.borisshoes.arcananovum.ArcanaNovum;
import net.borisshoes.arcananovum.ArcanaRegistry;
import net.borisshoes.arcananovum.achievements.ArcanaAchievements;
import net.borisshoes.arcananovum.augments.ArcanaAugments;
import net.borisshoes.arcananovum.blocks.GeomanticStele;
import net.borisshoes.arcananovum.blocks.GeomanticSteleBlockEntity;
import net.borisshoes.arcananovum.core.ArcanaRarity;
import net.borisshoes.arcananovum.core.EnergyItem;
import net.borisshoes.arcananovum.core.LeftClickItem;
import net.borisshoes.arcananovum.core.polymer.ArcanaPolymerItem;
import net.borisshoes.arcananovum.gui.arcanetome.ArcaneTomeGui;
import net.borisshoes.arcananovum.research.ResearchTasks;
import net.borisshoes.arcananovum.utils.ArcanaEffectUtils;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.borisshoes.borislib.config.IConfigSetting;
import net.borisshoes.borislib.utils.SoundUtils;
import net.borisshoes.borislib.utils.TextUtils;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static net.borisshoes.arcananovum.ArcanaNovum.MOD_ID;

public class CindersCharm extends EnergyItem implements LeftClickItem, GeomanticStele.Interaction {
   public static final String ID = "cinders_charm";
   
   public CindersCharm(){
      id = ID;
      name = "Charm of Cinders";
      initEnergy = 100;
      rarity = ArcanaRarity.SOVEREIGN;
      categories = new ArcaneTomeGui.TomeFilter[]{ArcanaRarity.getTomeFilter(rarity), ArcaneTomeGui.TomeFilter.CHARMS, ArcaneTomeGui.TomeFilter.ITEMS};
      itemVersion = 1;
      vanillaItem = Items.BLAZE_POWDER;
      item = new CindersCharmItem();
      displayName = Component.translatableWithFallback("item." + MOD_ID + "." + ID, name).withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD);
      researchTasks = new ResourceKey[]{ResearchTasks.OBTAIN_NETHERITE_INGOT, ResearchTasks.KILL_BLAZE, ResearchTasks.KILL_MAGMA_CUBE, ResearchTasks.EFFECT_FIRE_RESISTANCE, ResearchTasks.USE_FLINT_AND_STEEL, ResearchTasks.UNLOCK_STELLAR_CORE};
      attributions = new Pair[]{Pair.of(Component.translatable("credits_and_attribution.arcananovum.inspired_by"), Component.literal("sarhecker"))};
      relatedConfigs = new IConfigSetting[]{ArcanaConfig.CINDERS_CHARM_REGENERATION_RATE, ArcanaConfig.CINDERS_CHARM_FIREWEB_RANGE_PER_LVL, ArcanaConfig.CINDERS_CHARM_FIREWEB_DMG_PER_LVL, ArcanaConfig.CINDERS_CHARM_FIREWEB_CREATURES_PER_LVL, ArcanaConfig.CINDERS_CHARM_FLAME_CONE_DMG, ArcanaConfig.CINDERS_CHARM_FLAME_CONE_ANGLE, ArcanaConfig.CINDERS_CHARM_FLAME_CONE_RANGE, ArcanaConfig.CINDERS_CHARM_PYROBLAST_TARGET_RANGE, ArcanaConfig.CINDERS_CHARM_PYROBLAST_EXPLOSION_RANGE_PER_LVL, ArcanaConfig.CINDERS_CHARM_PYROBLAST_DMG_PER_LVL, ArcanaConfig.CINDERS_CHARM_CREMATION_MULTIPLIER, ArcanaConfig.CINDERS_CHARM_CREMATION_DAMAGE_PER_ENERGY, ArcanaConfig.CINDERS_CHARM_WILDFIRE_REGENERATION_PER_LVL, ArcanaConfig.CINDERS_CHARM_WILDFIRE_CINDERS_PER_LVL, ArcanaConfig.CINDERS_CHARM_SUPERSMELTER_MULTIPLIER};
   }
   
   @Override
   public ItemStack initializeArcanaTag(ItemStack stack){
      super.initializeArcanaTag(stack);
      putProperty(stack, ACTIVE_TAG, false);
      return stack;
   }
   
   @Override
   public List<Component> getItemLore(@Nullable ItemStack itemStack){
      List<MutableComponent> lore = new ArrayList<>();
      lore.add(Component.literal("")
            .append(Component.literal("The ").withStyle(ChatFormatting.RED))
            .append(Component.literal("charm ").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("burns ").withStyle(ChatFormatting.DARK_RED))
            .append(Component.literal("with ").withStyle(ChatFormatting.RED))
            .append(Component.literal("focused intensity").withStyle(ChatFormatting.DARK_RED))
            .append(Component.literal(".").withStyle(ChatFormatting.RED)));
      lore.add(Component.literal("")
            .append(Component.literal("Flames ").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("welcome you with a ").withStyle(ChatFormatting.RED))
            .append(Component.literal("warm embrace").withStyle(ChatFormatting.GOLD))
            .append(Component.literal(".").withStyle(ChatFormatting.RED)));
      lore.add(Component.literal("")
            .append(Component.literal("Left Click").withStyle(ChatFormatting.DARK_RED))
            .append(Component.literal(" a block or creature to set it ").withStyle(ChatFormatting.RED))
            .append(Component.literal("ablaze").withStyle(ChatFormatting.GOLD))
            .append(Component.literal(".").withStyle(ChatFormatting.RED)));
      lore.add(Component.literal("")
            .append(Component.literal("Hold Right Click").withStyle(ChatFormatting.DARK_RED))
            .append(Component.literal(" to ").withStyle(ChatFormatting.RED))
            .append(Component.literal("breathe ").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("a ").withStyle(ChatFormatting.RED))
            .append(Component.literal("cone of fire").withStyle(ChatFormatting.GOLD))
            .append(Component.literal(" in front of you.").withStyle(ChatFormatting.RED)));
      lore.add(Component.literal("")
            .append(Component.literal("Sneak Right Click").withStyle(ChatFormatting.DARK_RED))
            .append(Component.literal(" to toggle ").withStyle(ChatFormatting.RED))
            .append(Component.literal("auto-smelting").withStyle(ChatFormatting.GOLD))
            .append(Component.literal(" of picked up items.").withStyle(ChatFormatting.RED)));
      return lore.stream().map(TextUtils::removeItalics).collect(Collectors.toCollection(ArrayList::new));
   }
   
   public void sendEnergyMessage(ServerPlayer player, int energy, int max, ChatFormatting color){
      String message = "Cinders: ";
      for(int i = 1; i <= max / 20; i++){
         message += energy >= i * 20 ? "✦ " : "✧ ";
      }
      player.sendSystemMessage(Component.literal(message.toString()).withStyle(color), true);
   }
   
   @Override
   public boolean blocksHandInteractions(ItemStack item){
      return true;
   }
   
   @Override
   public boolean attackBlock(Player playerEntity, Level world, InteractionHand hand, BlockPos blockPos, Direction direction){
      if(!(playerEntity instanceof ServerPlayer player)) return false;
      ItemStack itemStack = playerEntity.getItemInHand(hand);
      BlockState blockState = world.getBlockState(blockPos);
      boolean cremation = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.CREMATION) >= 1;
      ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
      
      if(blockState.is(Blocks.FIRE) || blockState.is(Blocks.SOUL_FIRE)){
         player.connection.send(new ClientboundBlockUpdatePacket(blockPos, blockState));
         return false;
      }
      int cinderConsumption = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.FIRESTARTER) >= 1 ? 0 : 5;
      if(getEnergy(itemStack) < cinderConsumption){
         player.sendSystemMessage(Component.literal("The Charm has no Cinders").withStyle(color), true);
         return true;
      }
      
      if(!CampfireBlock.canLight(blockState) && !CandleBlock.canLight(blockState) && !CandleCakeBlock.canLight(blockState)){
         BlockPos blockPos2 = blockPos.relative(direction);
         if(blockState.is(Blocks.TNT)){
            TntBlock.prime(world, blockPos);
            world.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 11);
            
            addEnergy(itemStack, -cinderConsumption);
            sendEnergyMessage(player, getEnergy(itemStack), getMaxEnergy(itemStack), color);
            ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_IGNITE_TNT) * cinderConsumption); // Add xp
            return !playerEntity.isCreative();
         }else if(BaseFireBlock.canBePlacedAt(world, blockPos2, direction)){
            SoundUtils.playSound(world, blockPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.4F + 0.8F);
            BlockState blockState2 = BaseFireBlock.getState(world, blockPos2);
            world.setBlock(blockPos2, blockState2, 11);
            world.gameEvent(playerEntity, GameEvent.BLOCK_PLACE, blockPos);
            
            addEnergy(itemStack, -cinderConsumption);
            sendEnergyMessage(player, getEnergy(itemStack), getMaxEnergy(itemStack), color);
            ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_IGNITE_BLOCK) * cinderConsumption); // Add xp
            return !player.isCreative();
         }else{
            return !player.isCreative();
         }
      }else{
         if(CandleCakeBlock.canLight(blockState))
            ArcanaAchievements.grant(player, ArcanaAchievements.CAKE_DAY);
         SoundUtils.playSound(world, blockPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.4F + 0.8F);
         world.setBlock(blockPos, (BlockState) blockState.setValue(BlockStateProperties.LIT, true), 11);
         world.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);
         
         addEnergy(itemStack, -cinderConsumption);
         sendEnergyMessage(player, getEnergy(itemStack), getMaxEnergy(itemStack), color);
         ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_LIGHT_BLOCK) * cinderConsumption); // Add xp
         return !player.isCreative();
      }
   }
   
   public ItemStack smelt(ItemStack charm, Player playerEntity, ItemStack stack){
      if(!(playerEntity.level() instanceof ServerLevel serverWorld)) return null;
      if(!(playerEntity instanceof ServerPlayer player)) return null;
      try{
         boolean active = getBooleanProperty(charm, ACTIVE_TAG);
         boolean cremation = ArcanaAugments.getAugmentOnItem(charm, ArcanaAugments.CREMATION) >= 1;
         boolean smelter = ArcanaAugments.getAugmentOnItem(charm, ArcanaAugments.SUPERSMELTER) >= 1;
         double smelterModifier = ArcanaNovum.CONFIG.getDouble(ArcanaConfig.CINDERS_CHARM_SUPERSMELTER_MULTIPLIER);
         ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
         int energyToConsume = (int) Math.ceil(stack.getCount() / (smelter ? 2.0 * smelterModifier : 2.0));
         if(active && getEnergy(charm) >= energyToConsume){
            // Smelting registry and auto smelt
            
            RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> matchGetter = RecipeManager.createCheck(RecipeType.SMELTING);
            RecipeHolder<? extends AbstractCookingRecipe> recipeEntry = matchGetter.getRecipeFor(new SingleRecipeInput(stack), serverWorld).orElse(null);
            if(recipeEntry == null) return null;
            AbstractCookingRecipe recipe = recipeEntry.value();
            ItemStack recipeOutput = recipe.assemble(new SingleRecipeInput(stack));
            if(recipeOutput.isEmpty()) return null;
            Inventory inv = player.getInventory();
            ItemStack result = recipeOutput.copy();
            
            if(recipeOutput.getCount() * stack.getCount() <= recipeOutput.getItem().getDefaultMaxStackSize()){
               result.setCount(recipeOutput.getCount() * stack.getCount());
               if(inv.getSlotWithRemainingSpace(result) == -1 && inv.getFreeSlot() == -1) return null;
               
               player.giveExperiencePoints(Mth.floor(recipe.experience() * stack.getCount()));
               
               int oldEnergy = getEnergy(charm);
               addEnergy(charm, -energyToConsume);
               int newEnergy = getEnergy(charm);
               if(oldEnergy / 20 != newEnergy / 20){
                  sendEnergyMessage(player, newEnergy, getMaxEnergy(charm), color);
               }
               stack = result;
               
               if(player instanceof ServerPlayer serverPlayer){
                  ArcanaNovum.data(serverPlayer).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_SMELT_PER_CINDER) * energyToConsume); // Add xp
                  if(recipeOutput.is(Items.GLASS))
                     ArcanaAchievements.progress(serverPlayer, ArcanaAchievements.GLASSBLOWER, stack.getCount());
               }
               return stack;
            }
         }
      }catch(Exception e){
         e.printStackTrace();
      }
      return null;
   }
   
   private InteractionResult coneOfFlame(Player playerEntity, Level world, InteractionHand hand){
      if(!(playerEntity instanceof ServerPlayer player)) return InteractionResult.PASS;
      if(!(world instanceof ServerLevel serverWorld)) return InteractionResult.PASS;
      final double range = ArcanaNovum.CONFIG.getDouble(ArcanaConfig.CINDERS_CHARM_FLAME_CONE_RANGE);
      final double angle = Math.toRadians(ArcanaNovum.CONFIG.getDouble(ArcanaConfig.CINDERS_CHARM_FLAME_CONE_ANGLE));
      final double closeW = 2.5;
      // Delicious trigonometry at its finest
      final double farW = 2 * range * Math.tan(angle / 2.0) + closeW;
      final double ha = angle / 2;
      final double ri = closeW / (2 * Math.sin(ha)); // Cone characteristics from given parameters
      final double ro = farW / (2 * Math.sin(ha));
      
      final float dmg = ArcanaNovum.CONFIG.getFloat(ArcanaConfig.CINDERS_CHARM_FLAME_CONE_DMG);
      final float cremationMod = ArcanaNovum.CONFIG.getFloat(ArcanaConfig.CINDERS_CHARM_CREMATION_MULTIPLIER);
      ItemStack itemStack = player.getItemInHand(hand);
      
      int energy = getEnergy(itemStack);
      boolean cremation = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.CREMATION) >= 1;
      SimpleParticleType particleType = cremation ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
      ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
      
      if(energy < 12){
         player.sendSystemMessage(Component.literal("The Charm has no Cinders").withStyle(color), true);
         return InteractionResult.PASS;
      }
      addEnergy(itemStack, -3);
      
      if(energy / 20 != getEnergy(itemStack) / 20){
         sendEnergyMessage(player, getEnergy(itemStack), getMaxEnergy(itemStack), color);
      }
      
      double mul = 1.5 * range;
      Vec3 boxStart = playerEntity.position().subtract(mul, mul, mul);
      Vec3 boxEnd = playerEntity.position().add(mul, mul, mul);
      AABB rangeBox = new AABB(boxStart, boxEnd);
      
      SoundUtils.playSound(world, playerEntity.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6f, serverWorld.getRandom().nextFloat() * .5f + .5f);
      
      List<Entity> entities = serverWorld.getEntities(playerEntity, rangeBox, e -> e instanceof LivingEntity);
      int ignited = 0;
      for(Entity e : entities){
         if(!(e instanceof LivingEntity entity)) continue;
         if(inCone(playerEntity, e.getEyePosition(), ri, ro, ha)){
            if(!entity.fireImmune()){
               entity.igniteForSeconds((float) (2 * energy + 60) / 20);
               entity.hurtServer(serverWorld, new DamageSource(entity.damageSources().onFire().typeHolder(), playerEntity), cremation ? dmg * cremationMod : dmg);
               if(entity instanceof Mob) ignited++;
               
               if(playerEntity instanceof ServerPlayer serverPlayer){
                  ArcanaNovum.data(serverPlayer).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_CONE_PER_TARGET)); // Add xp
               }
            }
         }
      }
      if(playerEntity instanceof ServerPlayer serverPlayer && ignited >= 12){
         ArcanaAchievements.grant(serverPlayer, ArcanaAchievements.PYROMANIAC);
      }
      
      float yaw = playerEntity.getRotationVector().y;
      Vec3 rot = Vec3.directionFromRotation(0, yaw);
      double pC = Math.atan2(rot.z, rot.x);
      Vec3 rotVec = Vec3.directionFromRotation(60, yaw).cross(Vec3.directionFromRotation(0, yaw)).normalize();
      Vec3 origin = playerEntity.getEyePosition().add(playerEntity.getForward().scale(-ri * Math.cos(ha)));
      
      for(int i = 0; i < 40; i++){
         int tries = 0;
         Vec3 pos;
         do{
            double pD = (serverWorld.getRandom().nextDouble() * angle - angle / 2);
            Vec3 offset = new Vec3(Math.cos(pC + pD), 0, Math.sin(pC + pD)).scale(serverWorld.getRandom().nextDouble() * ro);
            
            float dT = (float) (Math.toRadians(-playerEntity.getRotationVector().x) + (serverWorld.getRandom().nextDouble() * angle - angle / 2));
            float a = (float) Math.cos(dT / 2.0);
            float b = (float) (-rotVec.x * Math.sin(dT / 2.0));
            float c = (float) (-rotVec.y * Math.sin(dT / 2.0));
            float d = (float) (-rotVec.z * Math.sin(dT / 2.0));
            float aa = a * a; // Euler-Rodrigues Formula for rotating a vector around an axis
            float bb = b * b;
            float cc = c * c;
            float dd = d * d;
            float bc = b * c;
            float ad = a * d;
            float ac = a * c;
            float ab = a * b;
            float bd = b * d;
            float cd = c * d;
            double nX = (aa + bb - cc - dd) * offset.x + (2 * (bc + ad)) * offset.y + (2 * (bd - ac)) * offset.z;
            double nY = (2 * (bc - ad)) * offset.x + (aa + cc - bb - dd) * offset.y + (2 * (cd + ab)) * offset.z;
            double nZ = (2 * (bd + ac)) * offset.x + (2 * (cd - ab)) * offset.y + (aa + dd - bb - cc) * offset.z;
            
            offset = new Vec3(nX, nY, nZ);
            pos = offset.add(origin);
            
            tries++;
         }while(!inCone(playerEntity, pos, ri, ro, ha) && tries < 12);
         
         serverWorld.sendParticles(particleType, pos.x(), pos.y(), pos.z(), 1, 0.1, 0.1, 0.1, 0);
      }
      return InteractionResult.SUCCESS_SERVER;
   }
   
   private InteractionResult pyroblast(Player playerEntity, Level world, ItemStack itemStack, int lvl){
      if(!(world instanceof ServerLevel serverWorld && playerEntity instanceof ServerPlayer player))
         return InteractionResult.PASS;
      
      int energy = getEnergy(itemStack);
      boolean cremation = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.CREMATION) >= 1;
      SimpleParticleType particleType = cremation ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
      ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
      double targetRange = ArcanaNovum.CONFIG.getDouble(ArcanaConfig.CINDERS_CHARM_PYROBLAST_TARGET_RANGE);
      double explosionRange = ArcanaNovum.CONFIG.getDoubleList(ArcanaConfig.CINDERS_CHARM_PYROBLAST_EXPLOSION_RANGE_PER_LVL).get(lvl);
      float damagePerCinder = ArcanaNovum.CONFIG.getFloatList(ArcanaConfig.CINDERS_CHARM_PYROBLAST_DMG_PER_LVL).get(lvl);
      float cremationMod = ArcanaNovum.CONFIG.getFloat(ArcanaConfig.CINDERS_CHARM_CREMATION_MULTIPLIER);
      
      if(energy < 50){
         player.sendSystemMessage(Component.literal("Not Enough Cinders").withStyle(color), true);
         return InteractionResult.PASS;
      }
      int consumedEnergy = energy;
      addEnergy(itemStack, -energy);
      
      if(energy / 20 != getEnergy(itemStack) / 20){
         sendEnergyMessage(player, getEnergy(itemStack), getMaxEnergy(itemStack), color);
      }
      
      Vec3 startPos = player.getEyePosition();
      Vec3 view = player.getForward();
      Vec3 rayEnd = startPos.add(view.scale(targetRange));
      BlockHitResult raycast = world.clip(new ClipContext(startPos, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
      Vec3 center = raycast.getLocation();
      AABB rangeBox = new AABB(center.x + targetRange * 2, center.y + targetRange * 2, center.z + targetRange * 2, center.x - targetRange * 2, center.y - targetRange * 2, center.z - targetRange * 2);
      List<Entity> entities = world.getEntities((Entity) null, rangeBox, e -> !e.isSpectator() && e.distanceToSqr(center) < 1.25 * explosionRange * explosionRange && e instanceof LivingEntity);
      
      SoundUtils.playSound(world, playerEntity.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6f, 1.7f);
      
      int ignited = 0;
      for(Entity e : entities){
         if(!(e instanceof LivingEntity entity)) continue;
         if(!entity.fireImmune()){
            float dmg = (float) (Math.max(0, (1.2 - (entity.position().distanceTo(center) / explosionRange))) * consumedEnergy * damagePerCinder);
            entity.igniteForSeconds((float) consumedEnergy / 10);
            entity.hurtServer(serverWorld, new DamageSource(entity.damageSources().onFire().typeHolder(), playerEntity), cremation ? cremationMod * dmg : dmg);
            ignited++;
            
            ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_PYROBLAST_PER_TARGET)); // Add xp
         }
      }
      
      if(ignited >= 12){
         ArcanaAchievements.grant(player, ArcanaAchievements.PYROMANIAC);
      }
      
      ArcanaEffectUtils.pyroblastExplosion(serverWorld, particleType, center, explosionRange, 0);
      ArcanaEffectUtils.line(serverWorld, null, startPos.subtract(0, .3, 0), center, particleType, (int) (center.distanceTo(startPos) * 4), 1, 0, 0);
      serverWorld.sendParticles(particleType, center.x(), center.y(), center.z(), 100, 0.1, 0.1, 0.1, 0.4);
      
      return InteractionResult.SUCCESS_SERVER;
   }
   
   private InteractionResult fireweb(Player playerEntity, Level world, ItemStack itemStack, int lvl){
      if(!(world instanceof ServerLevel serverWorld && playerEntity instanceof ServerPlayer player))
         return InteractionResult.PASS;
      
      int energy = getEnergy(itemStack);
      boolean cremation = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.CREMATION) >= 1;
      double effectRange = ArcanaNovum.CONFIG.getDoubleList(ArcanaConfig.CINDERS_CHARM_FIREWEB_RANGE_PER_LVL).get(lvl);
      float damagePerCinder = ArcanaNovum.CONFIG.getFloatList(ArcanaConfig.CINDERS_CHARM_FIREWEB_DMG_PER_LVL).get(lvl);
      int numTargets = ArcanaNovum.CONFIG.getIntList(ArcanaConfig.CINDERS_CHARM_FIREWEB_CREATURES_PER_LVL).get(lvl);
      float cremationMod = ArcanaNovum.CONFIG.getFloat(ArcanaConfig.CINDERS_CHARM_CREMATION_MULTIPLIER);
      
      SimpleParticleType particleType = cremation ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
      ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
      
      if(energy < 50){
         player.sendSystemMessage(Component.literal("Not Enough Cinders").withStyle(color), true);
         return InteractionResult.PASS;
      }
      int consumedEnergy = energy;
      
      Vec3 center = player.position();
      AABB rangeBox = new AABB(center.x + 12, center.y + 12, center.z + 12, center.x - 12, center.y - 12, center.z - 12);
      List<Entity> entities = world.getEntities(player, rangeBox, e -> !e.isSpectator() && e.distanceToSqr(center) < 1.25 * effectRange * effectRange && e instanceof LivingEntity);
      entities.sort(Comparator.comparingDouble(e -> e.distanceTo(player)));
      
      if(entities.isEmpty()){
         SoundUtils.playSongToPlayer(player, SoundEvents.FIRE_EXTINGUISH, .3f, .8f);
         player.sendSystemMessage(Component.literal("No Targets in Range").withStyle(color), true);
         return InteractionResult.PASS;
      }
      
      SoundUtils.playSound(world, playerEntity.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1f, 0.5f);
      
      List<LivingEntity> hits = new ArrayList<>();
      for(Entity e : entities){
         if(!(e instanceof LivingEntity entity)) continue;
         if(!entity.fireImmune()){
            float dmg = consumedEnergy * damagePerCinder;
            entity.igniteForSeconds((float) consumedEnergy / 10);
            entity.hurtServer(serverWorld, new DamageSource(entity.damageSources().onFire().typeHolder(), playerEntity), cremation ? cremationMod * dmg : dmg);
            
            ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_WEB_PER_TARGET)); // Add xp
            hits.add(entity);
         }
         if(hits.size() >= numTargets) break;
      }
      
      if(hits.size() >= 12){
         ArcanaAchievements.grant(player, ArcanaAchievements.PYROMANIAC);
      }
      
      ArcanaEffectUtils.webOfFireCast(serverWorld, particleType, player, hits, effectRange, 0);
      
      addEnergy(itemStack, -energy);
      
      if(energy / 20 != getEnergy(itemStack) / 20){
         sendEnergyMessage(player, getEnergy(itemStack), getMaxEnergy(itemStack), color);
      }
      
      return InteractionResult.SUCCESS_SERVER;
   }
   
   private InteractionResult toggleActive(ServerPlayer player, ItemStack item){
      boolean active = !getBooleanProperty(item, ACTIVE_TAG);
      boolean cremation = ArcanaAugments.getAugmentOnItem(item, ArcanaAugments.CREMATION) >= 1;
      ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
      putProperty(item, ACTIVE_TAG, active);
      if(active){
         player.sendSystemMessage(Component.literal("The Charm's Heat Intensifies").withStyle(color, ChatFormatting.ITALIC), true);
         SoundUtils.playSongToPlayer(player, SoundEvents.BLAZE_AMBIENT, .5f, 1f);
      }else{
         player.sendSystemMessage(Component.literal("The Charm's Heat Calms").withStyle(color, ChatFormatting.ITALIC), true);
         SoundUtils.playSongToPlayer(player, SoundEvents.FIRE_EXTINGUISH, .3f, .8f);
      }
      return InteractionResult.SUCCESS_SERVER;
   }
   
   private boolean inCone(Player user, Vec3 targetPos, double ri, double ro, double ha){
      // Delicious trigonometry and linear algebra at its finest
      Vec3 origin = user.getEyePosition().add(user.getForward().scale(-ri * Math.cos(ha)));
      Vec3 u = user.getEyePosition().subtract(origin).normalize(); // Linear algebra black magic stuff which
      Vec3 uvr = targetPos.subtract(origin).normalize();      // finds the angle between cone axis and target
      double targetAngle = Math.acos(uvr.dot(u));
      double dist = targetPos.distanceTo(origin);
      double scalProj = targetPos.subtract(user.getEyePosition()).dot(user.getForward().normalize()); // Scalar projection to see if target is in front of player
      boolean inAngle = targetAngle <= ha;
      boolean inRadius = dist <= ro;
      boolean inFront = scalProj > 0;
      
      return inAngle && inRadius && inFront;
   }
   
   @Override
   public int getMaxEnergy(ItemStack item){
      int wildfireLevel = ArcanaAugments.getAugmentOnItem(item, ArcanaAugments.WILDFIRE);
      int extra = ArcanaNovum.CONFIG.getIntList(ArcanaConfig.CINDERS_CHARM_WILDFIRE_CINDERS_PER_LVL).get(wildfireLevel);
      return 100 + extra;
   }
   
   @Override
   public ItemStack updateItem(ItemStack stack, MinecraftServer server){
      boolean active = getBooleanProperty(stack, ACTIVE_TAG);
      ItemStack newStack = super.updateItem(stack, server);
      putProperty(newStack, ACTIVE_TAG, active);
      return buildItemLore(newStack, server);
   }
   
   @Override
   public List<List<Component>> getBookLore(){
      List<List<Component>> list = new ArrayList<>();
      list.add(List.of(Component.literal(" Charm of Cinders").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), Component.literal("\nRarity: ").withStyle(ChatFormatting.BLACK).append(ArcanaRarity.getColoredLabel(getRarity(), false)), Component.literal("\nHaving spent much time in the Nether has given me ample opportunity to study the fire dwelling creatures. I believe I can replicate many of their abilities and make them my own.").withStyle(ChatFormatting.BLACK)));
      list.add(List.of(Component.literal(" Charm of Cinders").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), Component.literal("\nThis Charm grants a variety of skills from base fire immunity to a simple flint and steel, to flaming breath and even the precise heat to smelt items as I pick them up.\n\nPunching mimics a flint and steel and can ").withStyle(ChatFormatting.BLACK)));
      list.add(List.of(Component.literal(" Charm of Cinders").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), Component.literal("\neven set creatures ablaze.\n\nUsing the Charm sends a cone of flame out in a wide area, igniting creatures.\n\nSneak Using it toggles the auto-smelt ability for gathered items.\n").withStyle(ChatFormatting.BLACK)));
      return list;
   }
   
   @Override
   public Vec3 getBaseRange(){
      return new Vec3(20, 20, 20);
   }
   
   @Override
   public void steleTick(ServerLevel world, GeomanticSteleBlockEntity stele, ItemStack stack, Vec3 range){
      AABB box = new AABB(Vec3.atCenterOf(stele.getBlockPos()).subtract(range), Vec3.atCenterOf(stele.getBlockPos()).add(range));
      Vec3 stackPos = Vec3.atCenterOf(stele.getBlockPos()).add(0, 1, 0);
      
      boolean active = getBooleanProperty(stack, ACTIVE_TAG);
      boolean cremation = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.CREMATION) >= 1;
      SimpleParticleType particleType = cremation ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
      if(!cremation){
         List<LivingEntity> inRangeEntities = world.getEntitiesOfClass(LivingEntity.class, box);
         for(LivingEntity living : inRangeEntities){
            if(living.isSpectator()) continue;
            MobEffectInstance grace = new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 110, 0, false, false, true);
            living.addEffect(grace);
            if(living.isOnFire()) living.extinguishFire();
         }
      }
      
      if(active && world.getServer().getTickCount() % 5 == 0){
         boolean smelter = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.SUPERSMELTER) >= 1;
         double smelterModifier = ArcanaNovum.CONFIG.getDouble(ArcanaConfig.CINDERS_CHARM_SUPERSMELTER_MULTIPLIER);
         List<ItemEntity> items = world.getEntitiesOfClass(ItemEntity.class, box);
         for(ItemEntity item : items){
            ItemStack entityStack = item.getItem();
            if(entityStack.isEmpty()) continue;
            int energyToConsume = (int) Math.ceil(entityStack.getCount() / (smelter ? 2.0 * smelterModifier : 2.0));
            if(getEnergy(stack) >= energyToConsume){
               RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> matchGetter = RecipeManager.createCheck(RecipeType.SMELTING);
               RecipeHolder<? extends AbstractCookingRecipe> recipeEntry = matchGetter.getRecipeFor(new SingleRecipeInput(entityStack), world).orElse(null);
               if(recipeEntry == null) continue;
               AbstractCookingRecipe recipe = recipeEntry.value();
               ItemStack recipeOutput = recipe.assemble(new SingleRecipeInput(entityStack));
               if(recipeOutput.isEmpty()) continue;
               ItemStack result = recipeOutput.copy();
               
               if(recipeOutput.getCount() * entityStack.getCount() <= recipeOutput.getItem().getDefaultMaxStackSize()){
                  result.setCount(recipeOutput.getCount() * entityStack.getCount());
                  int xp = Mth.floor(recipe.experience() * entityStack.getCount());
                  world.addFreshEntity(new ExperienceOrb(world, item.getX(), item.getY(), item.getZ(), xp));
                  addEnergy(stack, -energyToConsume);
                  item.setItem(result);
                  stele.giveXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_SMELT_PER_CINDER) * energyToConsume);
                  world.sendParticles(particleType, item.getX(), item.getY(), item.getZ(), 5, 0.1, 0.1, 0.1, .025);
               }
            }
            if(world.getRandom().nextFloat() < 0.25) break;
         }
      }
      
      if(getEnergy(stack) < getMaxEnergy(stack) && world.getServer().getTickCount() % 15 == 0){
         int rechargeEnergy = ArcanaNovum.CONFIG.getInt(ArcanaConfig.CINDERS_CHARM_REGENERATION_RATE);
         int bonusEnergy = ArcanaNovum.CONFIG.getIntList(ArcanaConfig.CINDERS_CHARM_WILDFIRE_REGENERATION_PER_LVL).get(ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.WILDFIRE));
         addEnergy(stack, 3 * (rechargeEnergy + bonusEnergy));
      }
      
      if(world.getRandom().nextFloat() < 0.15){
         world.sendParticles(particleType, stackPos.x(), stackPos.y(), stackPos.z(), 5, 0.25, 0.25, 0.25, .02);
      }
      stele.setChanged();
   }
   
   public class CindersCharmItem extends ArcanaPolymerItem {
      public CindersCharmItem(){
         super(getThis(), dispensed(getArcanaItemComponents(), ArcanaRegistry.CINDERS_CHARM_DISPENSE_BEHAVIOR));
      }
      
      @Override
      public ItemStack getPolymerItemStack(ItemStack itemStack, TooltipFlag tooltipType, PacketContext context, HolderLookup.Provider lookup){
         ItemStack baseStack = super.getPolymerItemStack(itemStack, tooltipType, context, lookup);
         if(!ArcanaItemUtils.isArcane(itemStack)) return baseStack;
         boolean active = getBooleanProperty(itemStack, ACTIVE_TAG);
         boolean cremation = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.CREMATION) >= 1;
         
         List<String> stringList = new ArrayList<>();
         if(active){
            if(cremation){
               stringList.add("cremation_on");
            }else{
               stringList.add("on");
            }
         }else{
            if(cremation){
               stringList.add("cremation_off");
            }else{
               stringList.add("off");
            }
         }
         baseStack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(new ArrayList<>(), new ArrayList<>(), stringList, new ArrayList<>()));
         return baseStack;
      }
      
      @Override
      public InteractionResult use(Level world, Player playerEntity, InteractionHand hand){
         if(playerEntity.isShiftKeyDown()){
            return toggleActive((ServerPlayer) playerEntity, playerEntity.getItemInHand(hand));
         }else{
            ItemStack itemStack = playerEntity.getItemInHand(hand);
            int pyroblast = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.PYROBLAST);
            int fireweb = ArcanaAugments.getAugmentOnItem(itemStack, ArcanaAugments.WEB_OF_FIRE);
            if(pyroblast > 0){
               return pyroblast(playerEntity, world, itemStack, pyroblast);
            }else if(fireweb > 0){
               return fireweb(playerEntity, world, itemStack, fireweb);
            }else{
               return coneOfFlame(playerEntity, world, hand);
            }
         }
      }
      
      @Override
      public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker){
         if(!(attacker instanceof ServerPlayer player)) return;
         
         boolean cremation = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.CREMATION) >= 1;
         ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
         
         if(getEnergy(stack) < 5){
            player.sendSystemMessage(Component.literal("The Charm has no Cinders").withStyle(color), true);
            return;
         }
         
         if(target instanceof Creeper creeper){
            creeper.ignite();
            ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_IGNITE_CREEPER)); // Add xp
         }else{
            target.igniteForSeconds(5);
            ArcanaNovum.data(player).addXP(ArcanaNovum.CONFIG.getInt(ArcanaConfig.XP_CINDERS_CHARM_IGNITE_ENTITY)); // Add xp
         }
         
         SoundUtils.playSound(player.level(), target.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, player.level().getRandom().nextFloat() * 0.4F + 0.8F);
         addEnergy(stack, -5);
         sendEnergyMessage(player, getEnergy(stack), getMaxEnergy(stack), color);
         return;
      }
      
      @Override
      public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot){
         if(!ArcanaItemUtils.isArcane(stack)) return;
         if(!(entity instanceof ServerPlayer player)) return;
         boolean cremation = ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.CREMATION) >= 1;
         ChatFormatting color = cremation ? ChatFormatting.AQUA : ChatFormatting.RED;
         int oldEnergy = getEnergy(stack);
         int rechargeEnergy = ArcanaNovum.CONFIG.getInt(ArcanaConfig.CINDERS_CHARM_REGENERATION_RATE);
         int bonusEnergy = ArcanaNovum.CONFIG.getIntList(ArcanaConfig.CINDERS_CHARM_WILDFIRE_REGENERATION_PER_LVL).get(ArcanaAugments.getAugmentOnItem(stack, ArcanaAugments.WILDFIRE));
         if(oldEnergy < getMaxEnergy(stack) && world.getServer().getTickCount() % 15 == 0){
            addEnergy(stack, rechargeEnergy + bonusEnergy);
            int newEnergy = getEnergy(stack);
            
            if(oldEnergy / 20 != newEnergy / 20){
               sendEnergyMessage(player, getEnergy(stack), getMaxEnergy(stack), color);
            }
         }
         if(world.getServer().getTickCount() % 20 == 0 && !cremation){
            MobEffectInstance fireRes = new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, false, false, false);
            player.addEffect(fireRes);
            if(player.isOnFire()){
               player.clearFire();
            }
         }
      }
   }
}

