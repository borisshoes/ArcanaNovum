package net.borisshoes.arcananovum.test.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import eu.pb4.polymer.core.api.item.PolymerItemUtils;
import io.netty.channel.embedded.EmbeddedChannel;
import net.borisshoes.arcananovum.ArcanaConfig;
import net.borisshoes.arcananovum.ArcanaNovum;
import net.borisshoes.arcananovum.ArcanaRegistry;
import net.borisshoes.arcananovum.achievements.ArcanaAchievement;
import net.borisshoes.arcananovum.achievements.ArcanaAchievements;
import net.borisshoes.arcananovum.achievements.ConditionalsAchievement;
import net.borisshoes.arcananovum.achievements.TimedAchievement;
import net.borisshoes.arcananovum.areaeffects.AlchemicalArrowAreaEffectTracker;
import net.borisshoes.arcananovum.augments.ArcanaAugment;
import net.borisshoes.arcananovum.augments.ArcanaAugments;
import net.borisshoes.arcananovum.blocks.ContinuumAnchor;
import net.borisshoes.arcananovum.blocks.GeomanticSteleBlockEntity;
import net.borisshoes.arcananovum.blocks.altars.CelestialAltarBlockEntity;
import net.borisshoes.arcananovum.blocks.altars.TransmutationAltarBlockEntity;
import net.borisshoes.arcananovum.blocks.astralgateway.AstralGateway;
import net.borisshoes.arcananovum.blocks.astralgateway.AstralGatewayBlockEntity;
import net.borisshoes.arcananovum.blocks.astralgateway.AstralGatewayPortalBlockEntity;
import net.borisshoes.arcananovum.blocks.astralgateway.GatewayFrame;
import net.borisshoes.arcananovum.blocks.astralgateway.GatewayMode;
import net.borisshoes.arcananovum.blocks.astralgateway.GatewayState;
import net.borisshoes.arcananovum.blocks.forge.ArcaneSingularityBlockEntity;
import net.borisshoes.arcananovum.blocks.forge.MidnightEnchanterBlockEntity;
import net.borisshoes.arcananovum.callbacks.VengeanceTotemTimerCallback;
import net.borisshoes.arcananovum.core.ArcanaBlock;
import net.borisshoes.arcananovum.bosses.dragon.DragonBossFight;
import net.borisshoes.arcananovum.core.ArcanaItem;
import net.borisshoes.arcananovum.datastorage.BossFightData;
import net.borisshoes.arcananovum.entities.NulConstructEntity;
import net.borisshoes.borislib.datastorage.DataAccess;
import net.borisshoes.arcananovum.datastorage.ArcanaPlayerData;
import net.borisshoes.arcananovum.events.TetherFlightEvent;
import net.borisshoes.arcananovum.events.special.GaialtusEvent;
import net.borisshoes.arcananovum.events.special.ZeraiyaStartEvent;
import net.borisshoes.arcananovum.gui.WaystoneSlot;
import net.borisshoes.arcananovum.gui.astralgateway.AstralGatewayGui;
import net.borisshoes.arcananovum.gui.midnightenchanter.MidnightEnchanterGui;
import net.borisshoes.arcananovum.items.Soulstone;
import net.borisshoes.arcananovum.items.Waystone;
import net.borisshoes.arcananovum.items.charms.CindersCharm;
import net.borisshoes.arcananovum.items.arrows.ArcaneFlakArrows;
import net.borisshoes.arcananovum.items.arrows.TetherArrows;
import net.borisshoes.arcananovum.items.charms.WildGrowthCharm;
import net.borisshoes.arcananovum.recipes.RecipeManager;
import net.borisshoes.arcananovum.recipes.transmutation.AequalisSkillTransmutationRecipe;
import net.borisshoes.arcananovum.recipes.transmutation.CommutativeTransmutationRecipe;
import net.borisshoes.arcananovum.recipes.transmutation.TransmutationRecipe;
import net.borisshoes.arcananovum.research.ResearchTasks;
import net.borisshoes.arcananovum.utils.ArcanaEffectUtils;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.borisshoes.borislib.BorisLib;
import net.borisshoes.borislib.conditions.ConditionInstance;
import net.borisshoes.borislib.conditions.Conditions;
import net.borisshoes.borislib.config.ConfigValue;
import net.borisshoes.borislib.config.IConfigSetting;
import net.borisshoes.borislib.events.Event;
import net.borisshoes.borislib.utils.MinecraftUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.TagKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/** One test per fixed bug, so the same break is caught if a Minecraft update brings it back */
public class RegressionGameTests {
   
   // Bone Smasher was never granted because its hook sat on a call that 26.3 only makes for named mobs
   @GameTest
   @Covers("bone_smasher")
   @SuppressWarnings("removal")
   public void boneSmasherGrantedForOneHitWitherKill(GameTestHelper helper){
      ServerPlayer player = helper.makeMockServerPlayerInLevel();
      player.setItemInHand(InteractionHand.MAIN_HAND, ArcanaRegistry.GRAVITON_MAUL.getNewItem());
      WitherBoss wither = helper.spawn(EntityTypes.WITHER, new BlockPos(1, 2, 1));
      wither.setInvulnerableTicks(0);
      
      wither.hurtServer(helper.getLevel(), player.damageSources().playerAttack(player), 100_000f);
      
      helper.assertTrue(wither.isDeadOrDying(), "The wither survived the hit");
      ArcanaAchievement achievement = ArcanaNovum.data(player).getAchievement(ArcanaAchievements.BONE_SMASHER);
      helper.assertTrue(achievement != null && achievement.isAcquired(), "Bone Smasher was not granted");
      helper.succeed();
   }
   
   // #minecraft:boats includes chest boats, so the boats transmutation turned a plain boat into a chest boat for free
   // Bug: a client with Arcana installed crashed joining a server without it, because the delayed
   // DAMAGE_RESISTANT component threw when the arcana_item_immune_to damage type tag was not synced.
   // Since 26.4 the dispense behaviors are synced registry entries too, and such a server has none of Arcana's
   @GameTest
   public void componentInitializersSurviveMissingArcanaTags(GameTestHelper helper){
      HolderLookup.Provider registries = helper.getLevel().registryAccess();
      HolderLookup.Provider withoutArcanaTags = new HolderLookup.Provider(){
         @Override
         public java.util.stream.Stream<ResourceKey<? extends net.minecraft.core.Registry<?>>> listRegistryKeys(){
            return registries.listRegistryKeys();
         }

         @Override
         public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends net.minecraft.core.Registry<? extends T>> key){
            return registries.<T>lookup(key).map(parent -> new HolderLookup.RegistryLookup.Delegate<T>(){
               @Override
               public HolderLookup.RegistryLookup<T> parent(){
                  return parent;
               }

               @Override
               public Optional<HolderSet.Named<T>> get(TagKey<T> id){
                  return id.location().getNamespace().equals(ArcanaNovum.MOD_ID) ? Optional.empty() : parent.get(id);
               }

               // Such a server has none of Arcana's data-driven entries either (dispense behaviors, the Spear of Tenbrous's damage type).
               // Built-in registries like items still hold Arcana's entries, since they come from the client's own copy of the mod
               @Override
               public Optional<Holder.Reference<T>> get(ResourceKey<T> id){
                  boolean dataDriven = !BuiltInRegistries.REGISTRY.containsKey(id.registry());
                  return dataDriven && id.identifier().getNamespace().equals(ArcanaNovum.MOD_ID) ? Optional.empty() : parent.get(id);
               }

               @Override
               public java.util.stream.Stream<HolderSet.Named<T>> listTags(){
                  return parent.listTags().filter(tag -> !tag.key().location().getNamespace().equals(ArcanaNovum.MOD_ID));
               }
            });
         }
      };

      try{
         BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(withoutArcanaTags);
      }catch(RuntimeException e){
         helper.fail("Building item components without Arcana's tags threw " + e);
      }
      helper.succeed();
   }

   // 26.4 made dispense behaviors data driven, so an Arcana item only dispenses through its JSON entry and the type it names
   @GameTest
   public void aquaticEversourceDispensesWater(GameTestHelper helper){
      BlockPos dispenserPos = new BlockPos(1, 2, 1);
      helper.setBlock(dispenserPos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
      DispenserBlockEntity dispenser = helper.getBlockEntity(dispenserPos, DispenserBlockEntity.class);
      dispenser.setItem(0, ArcanaRegistry.AQUATIC_EVERSOURCE.getNewItem());
      BlockPos absolute = helper.absolutePos(dispenserPos);
      helper.getLevel().getBlockState(absolute).tick(helper.getLevel(), absolute, helper.getLevel().getRandom());
      
      helper.assertBlockPresent(Blocks.WATER, dispenserPos.east());
      helper.assertTrue(ArcanaItemUtils.identifyItem(dispenser.getItem(0)) == ArcanaRegistry.AQUATIC_EVERSOURCE, "The Aquatic Eversource did not stay in the dispenser");
      helper.succeed();
   }
   
   // The dispense_behavior registry is sent to every client, and a vanilla client can't decode Arcana's behavior types
   @GameTest
   public void arcanaDispenseBehaviorsReachClientsAsVanillaTypes(GameTestHelper helper){
      RegistryAccess registries = helper.getLevel().registryAccess();
      Connection connection = new Connection(PacketFlow.SERVERBOUND);
      List<String> sent = new ArrayList<>();
      List<String> problems = new ArrayList<>();
      PacketContext.runWithContext(connection, () -> RegistrySynchronization.packRegistries(RegistryOps.create(NbtOps.INSTANCE, registries), registries, Set.of(), (key, entries) -> {
         if(!key.equals(Registries.DISPENSE_BEHAVIOR)) return;
         for(RegistrySynchronization.PackedRegistryEntry entry : entries){
            if(!entry.id().getNamespace().equals(ArcanaNovum.MOD_ID)) continue;
            String data = entry.data().map(Tag::toString).orElse("");
            sent.add(entry.id() + " " + data);
            if(data.contains(ArcanaNovum.MOD_ID)) problems.add(entry.id() + " is sent as " + data);
         }
      }));
      
      helper.assertFalse(sent.isEmpty(), "None of Arcana's dispense behaviors were sent");
      helper.assertTrue(problems.isEmpty(), "Dispense behaviors a vanilla client can't read:\n" + String.join("\n", problems));
      helper.succeed();
   }
   
   // 26.4 clients wrap long tooltip lines, but Arcana's lore has its own line breaks, so every Arcana item a vanilla
   // client is sent turns the wrapping off, also when the stack saved its own tooltip display before 26.4
   @GameTest
   public void arcanaItemLoreKeepsItsLineBreaksOnClients(GameTestHelper helper){
      RegistryAccess registries = helper.getLevel().registryAccess();
      Connection connection = new Connection(PacketFlow.SERVERBOUND);
      List<String> problems = new ArrayList<>();
      PacketContext.runWithContext(connection, () -> {
         for(ArcanaItem item : ArcanaRegistry.ARCANA_ITEMS){
            ItemStack stack = item.getNewItem();
            ItemStack client = PolymerItemUtils.getPolymerItemStack(stack, PacketContext.get(), registries);
            if(client.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).splitLines()) problems.add(item.getId());
         }
         ItemStack saved = ArcanaRegistry.AQUATIC_EVERSOURCE.getNewItem();
         saved.set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.ENCHANTMENTS, true));
         TooltipDisplay savedDisplay = PolymerItemUtils.getPolymerItemStack(saved, PacketContext.get(), registries).getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
         if(savedDisplay.splitLines()) problems.add("a stack with a saved tooltip display");
         if(savedDisplay.shows(DataComponents.ENCHANTMENTS)) problems.add("a stack lost the components it hides");
      });
      
      helper.assertTrue(problems.isEmpty(), "Lore would be wrapped on clients for: " + String.join(", ", problems));
      helper.succeed();
   }
   
   @GameTest
   public void boatsTransmutationExcludesChestBoats(GameTestHelper helper){
      boolean found = false;
      for(TransmutationRecipe recipe : RecipeManager.TRANSMUTATION_RECIPES){
         if(!(recipe instanceof CommutativeTransmutationRecipe commutative) || !commutative.validCommunalInput(new ItemStack(Items.OAK_BOAT))) continue;
         found = true;
         for(Item item : BuiltInRegistries.ITEM){
            ItemStack stack = item.getDefaultInstance();
            helper.assertFalse(stack.is(ItemTags.CHEST_BOATS) && commutative.validCommunalInput(stack),
                  recipe.getId() + " accepts both plain boats and " + BuiltInRegistries.ITEM.getKey(item));
         }
      }
      helper.assertTrue(found, "No commutative transmutation accepts oak boats");
      helper.succeed();
   }
   
   // A wood block crafts into more planks than a log, so logs and wood need separate transmutations.
   // #minecraft:logs holds both, so a new wood type that misses the c:natural_woods / c:stripped_woods tags would leak into logs.
   @GameTest
   public void logsAndWoodTransmuteSeparately(GameTestHelper helper){
      CommutativeTransmutationRecipe logs = commutative("logs");
      CommutativeTransmutationRecipe wood = commutative("wood");
      helper.assertTrue(logs != null && wood != null, "The logs and wood transmutations both need to exist");
      List<String> problems = new ArrayList<>();
      for(Item item : BuiltInRegistries.ITEM){
         ItemStack stack = item.getDefaultInstance();
         if(!stack.is(ItemTags.LOGS)) continue;
         String id = BuiltInRegistries.ITEM.getKey(item).getPath();
         boolean isWood = id.endsWith("_wood") || id.endsWith("_hyphae");
         CommutativeTransmutationRecipe expected = isWood ? wood : logs;
         CommutativeTransmutationRecipe other = isWood ? logs : wood;
         if(!expected.validCommunalInput(stack)) problems.add(id + " is missing from " + expected.getId());
         if(other.validCommunalInput(stack)) problems.add(id + " is also accepted by " + other.getId());
      }
      helper.assertTrue(problems.isEmpty(), String.join("\n", problems));
      helper.succeed();
   }
   
   private static CommutativeTransmutationRecipe commutative(String id){
      for(TransmutationRecipe recipe : RecipeManager.TRANSMUTATION_RECIPES){
         if(recipe instanceof CommutativeTransmutationRecipe commutative && commutative.getId().equals(id)) return commutative;
      }
      return null;
   }
   
   // The Charm of Wild Growth skipped bamboo unless it had Charm of Blooming
   @GameTest(skyAccess = true)
   public void wildGrowthGrowsBamboo(GameTestHelper helper){
      BlockPos sapling = new BlockPos(1, 2, 1);
      BlockPos stalk = new BlockPos(3, 2, 1);
      helper.setBlock(sapling.below(), Blocks.DIRT);
      helper.setBlock(stalk.below(), Blocks.DIRT);
      helper.setBlock(sapling, Blocks.BAMBOO_SAPLING);
      helper.setBlock(stalk, Blocks.BAMBOO);
      
      tickWildGrowth(helper, sapling);
      tickWildGrowth(helper, stalk);
      
      helper.assertBlockPresent(Blocks.BAMBOO, sapling.above());
      helper.assertBlockPresent(Blocks.BAMBOO, stalk.above());
      helper.succeed();
   }
   
   private static void tickWildGrowth(GameTestHelper helper, BlockPos relative){
      BlockPos pos = helper.absolutePos(relative);
      AABB range = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ()); // Only ever picks this block
      ItemStack charm = ArcanaRegistry.WILD_GROWTH_CHARM.getNewItem();
      try{
         Method passiveTick = WildGrowthCharm.class.getDeclaredMethod("passiveTick", ItemStack.class, ServerLevel.class, BlockPos.class, AABB.class, ServerPlayer.class, GeomanticSteleBlockEntity.class);
         passiveTick.setAccessible(true);
         for(int i = 0; i < 100 && helper.getLevel().getBlockState(pos.above()).isAir(); i++){
            passiveTick.invoke(ArcanaRegistry.WILD_GROWTH_CHARM, charm, helper.getLevel(), pos, range, null, null);
         }
      }catch(ReflectiveOperationException e){
         throw new RuntimeException("WildGrowthCharm.passiveTick changed signature, update this test", e);
      }
   }
   
   // Aequalis skill transfers could move skill points, throw, and skip taking the reagents, so Trade Agreement ran them again
   @GameTest(maxTicks = 100)
   @SuppressWarnings("removal")
   public void aequalisSkillTransferAlwaysConsumesReagents(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer player = helper.makeMockServerPlayerInLevel();
      ArcanaPlayerData profile = ArcanaNovum.data(player);
      profile.addResearchedItem(ArcanaRegistry.AEQUALIS_SCIENTIA.getId());
      
      // Two items with a few augments each, where no augment is linked to the other item (linked augments are never traded)
      ArcanaItem source = null;
      ArcanaItem destination = null;
      List<ArcanaItem> items = ArcanaRegistry.ARCANA_ITEMS.stream().filter(item -> ArcanaAugments.getAugmentsForItem(item).size() >= 3).toList();
      search:
      for(ArcanaItem a : items){
         for(ArcanaItem b : items){
            if(a != b && !linked(a, b) && !linked(b, a)){
               source = a;
               destination = b;
               break search;
            }
         }
      }
      helper.assertTrue(source != null, "Need two arcana items whose augments are not linked to each other");
      List<ArcanaAugment> augments = new ArrayList<>(ArcanaAugments.getAugmentsForItem(source));
      augments.addAll(ArcanaAugments.getAugmentsForItem(destination));
      
      BlockPos altarPos = helper.absolutePos(new BlockPos(2, 1, 2));
      TransmutationAltarBlockEntity altar = new TransmutationAltarBlockEntity(altarPos, ((ArcanaBlock) ArcanaRegistry.TRANSMUTATION_ALTAR).getBlock().defaultBlockState());
      altar.setLevel(level);
      altar.initialize(new TreeMap<>(), player.getStringUUID(), UUID.randomUUID().toString(), 0, null, null);
      AequalisSkillTransmutationRecipe recipe = new AequalisSkillTransmutationRecipe();
      Vec3 spot = Vec3.atCenterOf(altarPos.above());
      RandomSource random = level.getRandom();
      
      int transfers = 0;
      for(int run = 0; run < 50; run++){
         for(ArcanaAugment augment : augments) profile.setAugmentLevel(augment, random.nextInt(augment.getTiers().length + 1));
         Map<ArcanaAugment, Integer> before = levels(profile, augments);
         
         ItemStack aequalisStack = ArcanaRegistry.AEQUALIS_SCIENTIA.addCrafter(ArcanaRegistry.AEQUALIS_SCIENTIA.getNewItem(), player.getStringUUID(), 0, level.getServer());
         ItemEntity input1 = spawnItem(level, spot, source.getNewItem());
         ItemEntity input2 = spawnItem(level, spot, destination.getNewItem());
         ItemEntity reagent1 = spawnItem(level, spot, new ItemStack(ArcanaRegistry.STARDUST, 64));
         ItemEntity reagent2 = spawnItem(level, spot, new ItemStack(ArcanaRegistry.NEBULOUS_ESSENCE, 64));
         ItemEntity aequalis = spawnItem(level, spot, aequalisStack);
         
         recipe.doTransmutation(input1, input2, reagent1, reagent2, aequalis, altar, player);
         
         boolean changed = !before.equals(levels(profile, augments));
         if(changed) transfers++;
         helper.assertFalse(changed && !(reagent1.isRemoved() && reagent2.isRemoved()),
               "Run " + run + ": skill points moved from " + source.getId() + " to " + destination.getId() + " but the reagents were not consumed");
         for(ItemEntity entity : List.of(input1, input2, reagent1, reagent2, aequalis)) entity.discard();
      }
      helper.assertTrue(transfers > 0, "No skill transfer happened in 50 runs, so the test proved nothing");
      helper.succeed();
   }
   
   // The 26.3 port cancelled all of FarmlandBlock.fallOn, so a player carrying the charm took no fall damage on farmland
   @GameTest
   public void wildGrowthCharmStopsTrampleButNotFallDamage(GameTestHelper helper){
      BlockPos farmland = new BlockPos(1, 1, 1);
      helper.setBlock(farmland, Blocks.FARMLAND);
      ServerPlayer withoutCharm = survivalPlayer(helper, farmland.above());
      fallOn(helper, farmland, withoutCharm);
      helper.assertBlockPresent(Blocks.DIRT, farmland); // Makes sure this fall tramples at all
      
      helper.setBlock(farmland, Blocks.FARMLAND);
      ServerPlayer player = survivalPlayer(helper, farmland.above());
      player.getInventory().add(ArcanaRegistry.WILD_GROWTH_CHARM.getNewItem());
      fallOn(helper, farmland, player);
      helper.assertBlockPresent(Blocks.FARMLAND, farmland);
      helper.assertTrue(player.getHealth() < player.getMaxHealth(), "The fall onto farmland did no damage");
      finish(helper, withoutCharm, player);
   }
   
   private static void fallOn(GameTestHelper helper, BlockPos relative, ServerPlayer player){
      BlockPos pos = helper.absolutePos(relative);
      BlockState state = helper.getLevel().getBlockState(pos);
      state.getBlock().fallOn(helper.getLevel(), state, pos, player, 10.0);
   }
   
   // With active Greaves, pick-block for an item the Greaves don't hold returned an empty slot, so vanilla selected it
   @GameTest
   public void greavesPickBlockKeepsSlotWhenGreavesAreEmpty(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ItemStack greaves = ArcanaRegistry.GREAVES_OF_GAIALTUS.getNewItem();
      ArcanaItem.putProperty(greaves, ArcanaItem.ACTIVE_TAG, true);
      greaves.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.STONE, 64))));
      player.setItemSlot(EquipmentSlot.LEGS, greaves);
      player.getInventory().setItem(0, new ItemStack(Items.STICK));
      player.getInventory().setSelectedSlot(0);
      
      tryPickItem(player, new ItemStack(Items.DIRT));
      helper.assertTrue(player.getInventory().getSelectedSlot() == 0 && player.getMainHandItem().is(Items.STICK),
            "Picking an item the Greaves don't hold moved the selection to slot " + player.getInventory().getSelectedSlot());
      
      tryPickItem(player, new ItemStack(Items.STONE));
      helper.assertTrue(player.getMainHandItem().is(Items.STONE), "Picking an item the Greaves hold did not pull it out");
      finish(helper, player);
   }
   
   private static void tryPickItem(ServerPlayer player, ItemStack stack){
      try{
         Method tryPickItem = ServerGamePacketListenerImpl.class.getDeclaredMethod("tryPickItem", ItemStack.class);
         tryPickItem.setAccessible(true);
         tryPickItem.invoke(player.connection, stack);
      }catch(ReflectiveOperationException e){
         throw new RuntimeException("ServerGamePacketListenerImpl.tryPickItem changed signature, update this test", e);
      }
   }
   
   // The research hook moved to HEAD of modifyDamageProtection, which runs for every armor enchantment on every hit
   @GameTest
   public void featherFallingResearchNeedsAReducedFall(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ItemStack boots = new ItemStack(Items.DIAMOND_BOOTS);
      boots.enchant(MinecraftUtils.getEnchantment(Enchantments.FEATHER_FALLING), 4);
      player.setItemSlot(EquipmentSlot.FEET, boots);
      String taskId = ResearchTasks.RESEARCH_TASKS.getValue(ResearchTasks.FEATHER_FALL).getId();
      
      player.hurtServer(helper.getLevel(), player.damageSources().generic(), 2f);
      helper.assertFalse(ArcanaNovum.data(player).completedResearchTask(taskId), "A hit that Feather Falling does not reduce completed the research");
      
      player.damageCooldownTime = 0;
      player.hurtServer(helper.getLevel(), player.damageSources().fall(), 5f);
      helper.assertTrue(ArcanaNovum.data(player).completedResearchTask(taskId), "A fall reduced by Feather Falling did not complete the research");
      finish(helper, player);
   }
   
   // The altar read the overworld clock but changed its own dimension's clock, so in the End it jumped the End clock to the overworld's day
   @GameTest
   public void celestialAltarUsesItsOwnDimensionsClock(GameTestHelper helper){
      MinecraftServer server = helper.getLevel().getServer();
      ServerLevel end = server.getLevel(Level.END);
      helper.assertTrue(end != null, "The game test server has no End");
      Holder<WorldClock> endClock = end.dimensionType().defaultClock().orElse(null);
      Holder<WorldClock> overworldClock = server.overworld().dimensionType().defaultClock().orElseThrow();
      helper.assertTrue(endClock != null && !endClock.equals(overworldClock), "The End no longer has its own clock, so this test proves nothing");
      
      long overworldBefore = server.clockManager().getInstance(overworldClock).totalTicks();
      server.clockManager().setTotalTicks(overworldClock, 24000L * 10 + 1000);
      server.clockManager().setTotalTicks(endClock, 24000L * 3 + 15000);
      long endBefore = server.clockManager().getInstance(endClock).totalTicks();
      
      BlockPos pos = new BlockPos(200, 120, 200);
      end.setBlockAndUpdate(pos, ((ArcanaBlock) ArcanaRegistry.CELESTIAL_ALTAR).getBlock().defaultBlockState());
      try{
         CelestialAltarBlockEntity altar = (CelestialAltarBlockEntity) end.getBlockEntity(pos);
         altar.setMode(0);
         altar.setPhase(0);
         Method changeTime = CelestialAltarBlockEntity.class.getDeclaredMethod("changeTime", ServerPlayer.class);
         changeTime.setAccessible(true);
         changeTime.invoke(altar, (Object) null);
      }catch(ReflectiveOperationException e){
         throw new RuntimeException("CelestialAltarBlockEntity.changeTime changed signature, update this test", e);
      }finally{
         end.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
         server.clockManager().setTotalTicks(overworldClock, overworldBefore);
      }
      
      long endAfter = server.clockManager().getInstance(endClock).totalTicks();
      helper.assertTrue(endAfter % 24000 == CelestialAltarBlockEntity.TIMES[0], "The End clock was set to " + endAfter % 24000 + " instead of " + CelestialAltarBlockEntity.TIMES[0]);
      helper.assertTrue(endAfter - endBefore >= 0 && endAfter - endBefore < 24000, "The End clock moved by " + (endAfter - endBefore) + " ticks instead of to the next matching time");
      helper.succeed();
   }
   
   // Auto-smelt ran on every Inventory.add, and a pickup whose output only partly fit lost the rest
   @GameTest(maxTicks = 40)
   public void cindersCharmOnlySmeltsPickupsAndLosesNothing(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ItemStack charm = ArcanaRegistry.CINDERS_CHARM.getNewItem();
      ArcanaItem.putProperty(charm, ArcanaItem.ACTIVE_TAG, true);
      ((CindersCharm) ArcanaRegistry.CINDERS_CHARM).setEnergy(charm, ((CindersCharm) ArcanaRegistry.CINDERS_CHARM).getMaxEnergy(charm));
      Inventory inv = player.getInventory();
      inv.setItem(0, charm);
      
      inv.add(new ItemStack(Items.RAW_IRON, 4));
      helper.assertTrue(inv.countItem(Items.RAW_IRON) == 4 && inv.countItem(Items.IRON_INGOT) == 0, "Items added straight to the inventory were smelted");
      
      // Room for only 2 of the 8 ingots
      List<ItemStack> items = inv.getNonEquipmentItems();
      items.set(1, new ItemStack(Items.IRON_INGOT, 62));
      for(int i = 2; i < items.size(); i++) items.set(i, new ItemStack(Items.DIRT, 64));
      ItemEntity rawIron = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(Items.RAW_IRON, 8));
      level.addFreshEntity(rawIron);
      rawIron.setNoPickUpDelay();
      rawIron.playerTouch(player);
      helper.assertTrue(rawIron.isRemoved(), "The raw iron was not picked up and smelted");
      helper.assertTrue(inv.countItem(Items.IRON_INGOT) == 64, "Expected the ingots that fit to arrive right away, found " + inv.countItem(Items.IRON_INGOT));
      
      for(int i = 2; i < 10; i++) items.set(i, ItemStack.EMPTY);
      helper.runAfterDelay(5, () -> {
         helper.assertTrue(inv.countItem(Items.IRON_INGOT) == 70, "Ingots were lost: expected 70, found " + inv.countItem(Items.IRON_INGOT));
         finish(helper, player);
      });
   }
   
   // giveStacks used Inventory.add, which deletes whatever doesn't fit for a creative player instead of leaving it to be returned
   @GameTest(maxTicks = 80)
   public void giveStacksKeepsACreativePlayersOverflow(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      player.setGameMode(GameType.CREATIVE);
      List<ItemStack> items = player.getInventory().getNonEquipmentItems();
      for(int i = 0; i < items.size(); i++) items.set(i, new ItemStack(Items.DIRT, 64));
      items.set(0, ItemStack.EMPTY);
      
      ArcanaItemUtils.giveStacks(player, new ItemStack(Items.DIAMOND, 70));
      helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 64, "The free slot was not filled");
      
      helper.runAfterDelay(5, () -> {
         items.set(1, ItemStack.EMPTY);
         helper.runAfterDelay(30, () -> {
            helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 70, "A creative player lost the items that did not fit, got " + player.getInventory().countItem(Items.DIAMOND));
            finish(helper, player);
         });
      });
   }
   
   // BorisLib's returnItems only clears slot 0 of the source container, so the other slots kept their items
   @GameTest(maxTicks = 40)
   public void returnItemsEmptiesTheContainerAndWaitsForRoom(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      List<ItemStack> items = player.getInventory().getNonEquipmentItems();
      for(int i = 0; i < items.size(); i++) items.set(i, new ItemStack(Items.DIRT, 64));
      SimpleContainer container = new SimpleContainer(new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.EMERALD, 5));
      
      ArcanaItemUtils.returnItems(container, player);
      helper.assertTrue(container.isEmpty(), "The container still holds items after returning them");
      
      items.set(0, ItemStack.EMPTY);
      items.set(1, ItemStack.EMPTY);
      helper.runAfterDelay(5, () -> {
         helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 3 && player.getInventory().countItem(Items.EMERALD) == 5,
               "Items given to a full inventory were not delivered once there was room");
         finish(helper, player);
      });
   }
   
   // Loading a conditionals achievement replaced its condition list with the saved one, so conditions added later
   // (Tracking and Ensnarement Arrows for Overly Equipped Archer) were skipped, and the status display threw on them
   @GameTest
   public void conditionalsAchievementKeepsConditionsAddedAfterSaving(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ConditionalsAchievement base = (ConditionalsAchievement) ArcanaAchievements.OVERLY_EQUIPPED_ARCHER;
      String tracking = ArcanaRegistry.TRACKING_ARROWS.getNameString();
      String ensnarement = ArcanaRegistry.ENSNAREMENT_ARROWS.getNameString();
      String smoke = ArcanaRegistry.SMOKE_ARROWS.getNameString();
      
      // Saved before the two new arrows were added, with everything but Smoke Arrows crafted
      CompoundTag conditions = new CompoundTag();
      for(String condition : base.getConditions().keySet()){
         if(!condition.equals(tracking) && !condition.equals(ensnarement)) conditions.putBoolean(condition, !condition.equals(smoke));
      }
      CompoundTag saved = base.makeNew().toNbt();
      saved.put("conditions", conditions);
      ConditionalsAchievement loaded = base.fromNbt(base.id, saved);
      helper.assertTrue(loaded.getConditions().keySet().equals(base.getConditions().keySet()), "The loaded achievement does not have the current conditions");
      ArcanaPlayerData profile = ArcanaNovum.data(player);
      profile.setAchievement(loaded);
      
      MutableComponent[] status = base.getStatusDisplay(player); // Threw an NPE before the fix
      helper.assertTrue(Arrays.stream(status).anyMatch(line -> line.getString().equals(tracking)), "The status display does not list " + tracking + " as missing");
      
      ArcanaAchievements.setCondition(player, base, smoke, true);
      helper.assertFalse(profile.hasAcheivement(base), "Granted without " + tracking + " and " + ensnarement);
      ArcanaAchievements.setCondition(player, base, tracking, true);
      ArcanaAchievements.setCondition(player, base, ensnarement, true);
      helper.assertTrue(profile.hasAcheivement(base), "Not granted after crafting everything");
      finish(helper, player);
   }
   
   // An open timed window was saved and restored, but its reset timer lives in memory, so after a restart it never closed
   @GameTest(maxTicks = 60)
   public void timedAchievementWindowIsNotRestoredFromSave(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      TimedAchievement base = (TimedAchievement) ArcanaAchievements.OMAE_WA;
      CompoundTag saved = base.makeNew().toNbt();
      saved.putBoolean("active", true);
      helper.assertTrue(saved.getIntOr("type", -1) == 3, "Timed achievements should save type 3");
      
      TimedAchievement loaded = base.fromNbt(base.id, saved);
      helper.assertFalse(loaded.isActive(), "The saved window was restored without a timer to close it");
      ArcanaNovum.data(player).setAchievement(loaded);
      ArcanaAchievements.progress(player, base, 0);
      helper.assertTrue(ArcanaAchievements.isTimerActive(player, base), "A new window did not start after loading");
      helper.runAfterDelay(base.getTimeFrame() + 5, () -> {
         helper.assertFalse(ArcanaAchievements.isTimerActive(player, base), "The new window never closed");
         finish(helper, player);
      });
   }
   
   // Resetting a timed achievement left its old timer running, which then ended the next window early (Shackled)
   @GameTest(maxTicks = 80)
   public void timedAchievementResetIgnoresTheOldTimer(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      TimedAchievement achievement = (TimedAchievement) ArcanaAchievements.OMAE_WA;
      int timeFrame = achievement.getTimeFrame();
      ArcanaAchievements.progress(player, achievement, 0);
      ArcanaAchievements.reset(player, achievement);
      helper.runAfterDelay(timeFrame / 2, () -> ArcanaAchievements.progress(player, achievement, 0));
      helper.runAfterDelay(timeFrame + 3, () -> helper.assertTrue(ArcanaAchievements.isTimerActive(player, achievement), "The first window's timer ended the second window"));
      helper.runAfterDelay(timeFrame / 2 + timeFrame + 5, () -> {
         helper.assertFalse(ArcanaAchievements.isTimerActive(player, achievement), "The second window never closed");
         finish(helper, player);
      });
   }
   
   // The shield gave absorption for the whole hit even when nothing was blocked (hits from behind)
   @GameTest
   public void shieldOfFortitudeOnlyAbsorbsBlockedDamage(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      player.setYRot(0);
      player.setYHeadRot(0);
      player.setItemInHand(InteractionHand.MAIN_HAND, ArcanaRegistry.SHIELD_OF_FORTITUDE.getNewItem());
      player.startUsingItem(InteractionHand.MAIN_HAND);
      try{
         Field useItemRemaining = LivingEntity.class.getDeclaredField("useItemRemaining");
         useItemRemaining.setAccessible(true);
         useItemRemaining.setInt(player, player.getUseItem().getUseDuration(player) - 100); // Past the block delay
      }catch(ReflectiveOperationException e){
         throw new RuntimeException("LivingEntity.useItemRemaining was renamed, update this test", e);
      }
      helper.assertTrue(player.getItemBlockingWith() != null, "The player is not blocking");
      
      // Generic damage bypasses shields entirely, so use a mob behind the player to reach the unblocked path
      Pig behind = EntityTypes.PIG.create(level, EntitySpawnReason.TRIGGERED);
      behind.snapTo(player.getX(), player.getY(), player.getZ() - 2, 0, 0); // The player faces +Z
      level.addFreshEntity(behind);
      Optional<Float> blocked = player.applyItemBlocking(level, player.damageSources().mobAttack(behind), 10f);
      helper.assertTrue(blocked.isEmpty(), "A hit from behind was blocked");
      helper.assertTrue(player.getAbsorptionAmount() == 0, "Unblocked damage gave " + player.getAbsorptionAmount() + " absorption");
      
      Pig inFront = EntityTypes.PIG.create(level, EntitySpawnReason.TRIGGERED);
      inFront.snapTo(player.getX(), player.getY(), player.getZ() + 2, 0, 0);
      level.addFreshEntity(inFront);
      blocked = player.applyItemBlocking(level, player.damageSources().mobAttack(inFront), 10f);
      helper.assertTrue(blocked.isPresent() && blocked.get() > 0, "A hit from the front was not blocked");
      helper.assertTrue(player.getAbsorptionAmount() > 0, "Blocked damage gave no absorption");
      behind.discard();
      inFront.discard();
      finish(helper, player);
   }
   
   // ServerPlayer.die never calls LivingEntity.die, so killing a player who triggered a Totem of Vengeance did not count as avenged
   @GameTest
   public void vengeanceTotemAvengedByKillingAPlayer(GameTestHelper helper){
      ServerPlayer holder = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ServerPlayer attacker = survivalPlayer(helper, new BlockPos(3, 2, 1));
      VengeanceTotemTimerCallback timer = new VengeanceTotemTimerCallback(200, ArcanaRegistry.TOTEM_OF_VENGEANCE.getNewItem(), holder, attacker);
      BorisLib.addTickTimerCallback(timer);
      try{
         attacker.hurtServer(helper.getLevel(), holder.damageSources().playerAttack(holder), 1000f);
         helper.assertTrue(attacker.isDeadOrDying(), "The attacker survived");
         helper.assertTrue(timer.isAvenged(), "Killing the attacking player did not avenge the totem");
      }finally{
         BorisLib.SERVER_TIMER_CALLBACKS.remove(timer);
      }
      finish(helper, holder, attacker);
   }
   
   // Since 26.1 a mob in an anchored chunk was treated as just out of range even with a player right next to it, so it could randomly despawn
   @GameTest
   public void continuumAnchorKeepsVanillaDespawnNearPlayers(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      Cod cod = EntityTypes.COD.create(level, EntitySpawnReason.NATURAL);
      Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 1.5));
      cod.snapTo(pos.x, pos.y, pos.z, 0, 0);
      level.addFreshEntity(cod);
      ContinuumAnchor.addChunk(level, cod.chunkPosition());
      try{
         Field noActionTime = LivingEntity.class.getDeclaredField("noActionTime");
         noActionTime.setAccessible(true);
         // Each check has a 1 in 800 chance to despawn an idle mob that is out of range, so 4000 checks would almost surely despawn it
         for(int i = 0; i < 4000 && !cod.isRemoved(); i++){
            noActionTime.setInt(cod, 700);
            cod.checkDespawn();
         }
      }catch(ReflectiveOperationException e){
         throw new RuntimeException("LivingEntity.noActionTime was renamed, update this test", e);
      }
      helper.assertFalse(cod.isRemoved(), "A mob two blocks from a player despawned in an anchored chunk");
      cod.discard();
      finish(helper, player);
   }
   
   // Flak multipliers carried over between targets, so a player caught in a blast after 5 airborne phantoms took 9375 damage and lost a full set of netherite
   @GameTest
   public void arcaneFlakDamageDoesNotCompoundBetweenTargets(GameTestHelper helper){
      List<Phantom> phantoms = flakPhantoms(helper);
      ServerPlayer player = survivalPlayer(helper, new BlockPos(4, 4, 5));
      player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));

      ArcaneFlakArrows.detonate(flakArrow(helper, player), 4.0);

      ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
      helper.assertFalse(chestplate.isEmpty(), "The blast destroyed a netherite chestplate");
      helper.assertTrue(chestplate.getDamageValue() > 0 && chestplate.getDamageValue() <= 5, "The blast took " + chestplate.getDamageValue() + " durability, expected at most 5 on any difficulty");
      for(Phantom phantom : phantoms){
         helper.assertFalse(phantom.isDeadOrDying(), "One arrow killed a full health phantom, 15 damage should leave it alive");
         phantom.discard();
      }
      finish(helper, player);
   }

   // Aerial Bane is meant to take two arrows: the first leaves the phantoms low and the second kills them all
   @GameTest
   public void aerialBaneTakesTwoArcaneFlakArrows(GameTestHelper helper){
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      List<Phantom> phantoms = flakPhantoms(helper);

      ArcaneFlakArrows.detonate(flakArrow(helper, shooter), 4.0);
      ArcanaAchievement achievement = ArcanaNovum.data(shooter).getAchievement(ArcanaAchievements.AA_ARTILLERY);
      helper.assertFalse(achievement != null && achievement.isAcquired(), "Aerial Bane was granted after one arrow");
      for(Phantom phantom : phantoms){
         helper.assertFalse(phantom.isDeadOrDying(), "The first arrow killed a phantom");
         phantom.damageCooldownTime = 0; // The second arrow arrives after the hurt cooldown
      }

      ArcaneFlakArrows.detonate(flakArrow(helper, shooter), 4.0);
      for(Phantom phantom : phantoms){
         helper.assertTrue(phantom.isDeadOrDying(), "The second arrow did not kill a phantom");
         phantom.discard();
      }
      achievement = ArcanaNovum.data(shooter).getAchievement(ArcanaAchievements.AA_ARTILLERY);
      helper.assertTrue(achievement != null && achievement.isAcquired(), "Aerial Bane was not granted");
      finish(helper, shooter);
   }

   /** Five airborne phantoms around the point flakArrow detonates at */
   private static List<Phantom> flakPhantoms(GameTestHelper helper){
      List<Phantom> phantoms = new ArrayList<>();
      for(BlockPos pos : List.of(new BlockPos(4, 4, 4), new BlockPos(3, 4, 4), new BlockPos(5, 4, 4), new BlockPos(4, 4, 3), new BlockPos(4, 5, 4))){
         phantoms.add(helper.spawn(EntityTypes.PHANTOM, pos));
      }
      return phantoms;
   }

   private static Arrow flakArrow(GameTestHelper helper, ServerPlayer owner){
      Arrow arrow = EntityTypes.ARROW.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
      Vec3 pos = helper.absoluteVec(new Vec3(4.5, 4, 4.5));
      arrow.snapTo(pos.x, pos.y, pos.z, 0, 0);
      arrow.setOwner(owner);
      arrow.setDeltaMovement(0, 0, 3); // A fully drawn bow, which makes the arrow's damage percentage 1
      return arrow;
   }

   // Alchemical field Harming was unattributed magic damage, so its kills gave the shooter no kill credit (no XP, player loot or Arcana kill effects)
   @GameTest
   public void alchemicalFieldHarmingGivesTheShooterKillCredit(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      Pig pig = EntityTypes.PIG.create(level, EntitySpawnReason.TRIGGERED);
      Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
      pig.snapTo(pos.x, pos.y, pos.z, 0, 0);
      level.addFreshEntity(pig);
      
      harmingField(level, shooter, pos).applyEffect(level, pig, harming(3));
      helper.assertTrue(pig.isDeadOrDying(), "Harming IV from the field did not kill the pig");
      helper.assertTrue(pig.getKillCredit() == shooter, "The field kill was credited to " + pig.getKillCredit() + " instead of the shooter");
      pig.discard();
      finish(helper, shooter);
   }
   
   // Like a vanilla Harming potion, the field must not hurt players (the shooter included) while PvP is off
   @GameTest
   public void alchemicalFieldHarmingFollowsThePvpRule(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ServerPlayer pvpOffTarget = survivalPlayer(helper, new BlockPos(3, 2, 1));
      ServerPlayer pvpOnTarget = survivalPlayer(helper, new BlockPos(5, 2, 1));
      AlchemicalArrowAreaEffectTracker.AlchemicalArrowSource field = harmingField(level, shooter, pvpOffTarget.position());
      boolean pvp = level.getGameRules().get(GameRules.PVP);
      try{ // The gamerule is server wide, so it is set back within this tick before any other test runs
         level.getGameRules().set(GameRules.PVP, false, level.getServer());
         field.applyEffect(level, pvpOffTarget, harming(0));
         field.applyEffect(level, shooter, harming(0));
         helper.assertTrue(pvpOffTarget.getHealth() == pvpOffTarget.getMaxHealth(), "With PvP off the field hurt another player");
         helper.assertTrue(shooter.getHealth() == shooter.getMaxHealth(), "With PvP off the field hurt the shooter");
         
         level.getGameRules().set(GameRules.PVP, true, level.getServer());
         field.applyEffect(level, pvpOnTarget, harming(0));
         field.applyEffect(level, shooter, harming(0));
         helper.assertTrue(pvpOnTarget.getHealth() < pvpOnTarget.getMaxHealth(), "With PvP on the field did not hurt another player");
         helper.assertTrue(shooter.getHealth() < shooter.getMaxHealth(), "With PvP on and no team the field did not hurt the shooter");
      }finally{
         level.getGameRules().set(GameRules.PVP, pvp, level.getServer());
      }
      finish(helper, shooter, pvpOffTarget, pvpOnTarget);
   }
   
   // Like a vanilla Harming potion, the field must spare the shooter's team (the shooter included) when friendly fire is off
   @GameTest
   public void alchemicalFieldHarmingFollowsFriendlyFire(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      helper.assertTrue(level.getGameRules().get(GameRules.PVP), "PvP is off on the test server, so this test proves nothing");
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ServerPlayer teammate = survivalPlayer(helper, new BlockPos(3, 2, 1));
      ServerPlayer friendlyFireTeammate = survivalPlayer(helper, new BlockPos(5, 2, 1));
      ServerPlayer outsider = survivalPlayer(helper, new BlockPos(7, 2, 1));
      AlchemicalArrowAreaEffectTracker.AlchemicalArrowSource field = harmingField(level, shooter, teammate.position());
      Scoreboard scoreboard = level.getScoreboard();
      PlayerTeam team = scoreboard.addPlayerTeam("arcana-test-" + UUID.randomUUID().toString().substring(0, 8));
      try{
         for(ServerPlayer player : List.of(shooter, teammate, friendlyFireTeammate)) scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
         team.setAllowFriendlyFire(false);
         field.applyEffect(level, teammate, harming(0));
         field.applyEffect(level, shooter, harming(0));
         field.applyEffect(level, outsider, harming(0));
         helper.assertTrue(teammate.getHealth() == teammate.getMaxHealth(), "With friendly fire off the field hurt a teammate");
         helper.assertTrue(shooter.getHealth() == shooter.getMaxHealth(), "With friendly fire off the field hurt the shooter");
         helper.assertTrue(outsider.getHealth() < outsider.getMaxHealth(), "The field did not hurt a player outside the team");
         
         team.setAllowFriendlyFire(true);
         field.applyEffect(level, friendlyFireTeammate, harming(0));
         helper.assertTrue(friendlyFireTeammate.getHealth() < friendlyFireTeammate.getMaxHealth(), "With friendly fire on the field did not hurt a teammate");
      }finally{
         scoreboard.removePlayerTeam(team);
      }
      finish(helper, shooter, teammate, friendlyFireTeammate, outsider);
   }
   
   // Lingering field effects and conditions (Poison, Vulnerability) reached every player whatever the PvP rule, unlike the field's Harming
   @GameTest
   public void alchemicalFieldLingeringEffectsFollowThePvpRule(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ServerPlayer target = survivalPlayer(helper, new BlockPos(3, 2, 1));
      AlchemicalArrowAreaEffectTracker.AlchemicalArrowSource field = harmingField(level, shooter, target.position());
      boolean pvp = level.getGameRules().get(GameRules.PVP);
      try{ // The gamerule is server wide, so it is set back within this tick before any other test runs
         level.getGameRules().set(GameRules.PVP, false, level.getServer());
         applyHarmfulFieldEffects(level, field, target);
         applyHarmfulFieldEffects(level, field, shooter);
         assertNotHarmed(helper, target, "With PvP off, another player");
         assertNotHarmed(helper, shooter, "With PvP off, the shooter");
         field.applyEffect(level, target, new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
         helper.assertTrue(target.hasEffect(MobEffects.REGENERATION), "With PvP off a beneficial field effect no longer reached another player");
         
         level.getGameRules().set(GameRules.PVP, true, level.getServer());
         applyHarmfulFieldEffects(level, field, target);
         applyHarmfulFieldEffects(level, field, shooter);
         assertHarmed(helper, target, "With PvP on, another player");
         assertHarmed(helper, shooter, "With PvP on and no team, the shooter");
      }finally{
         level.getGameRules().set(GameRules.PVP, pvp, level.getServer());
      }
      finish(helper, shooter, target);
   }
   
   // Lingering field effects and conditions ignored friendly fire, unlike the field's Harming
   @GameTest
   public void alchemicalFieldLingeringEffectsFollowFriendlyFire(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      helper.assertTrue(level.getGameRules().get(GameRules.PVP), "PvP is off on the test server, so this test proves nothing");
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ServerPlayer teammate = survivalPlayer(helper, new BlockPos(3, 2, 1));
      ServerPlayer friendlyFireTeammate = survivalPlayer(helper, new BlockPos(5, 2, 1));
      ServerPlayer outsider = survivalPlayer(helper, new BlockPos(7, 2, 1));
      AlchemicalArrowAreaEffectTracker.AlchemicalArrowSource field = harmingField(level, shooter, teammate.position());
      Scoreboard scoreboard = level.getScoreboard();
      PlayerTeam team = scoreboard.addPlayerTeam("arcana-test-" + UUID.randomUUID().toString().substring(0, 8));
      try{
         for(ServerPlayer player : List.of(shooter, teammate, friendlyFireTeammate)) scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
         team.setAllowFriendlyFire(false);
         for(ServerPlayer player : List.of(teammate, shooter, outsider)) applyHarmfulFieldEffects(level, field, player);
         assertNotHarmed(helper, teammate, "With friendly fire off, a teammate");
         assertNotHarmed(helper, shooter, "With friendly fire off, the shooter");
         assertHarmed(helper, outsider, "A player outside the team");
         field.applyEffect(level, teammate, new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
         helper.assertTrue(teammate.hasEffect(MobEffects.REGENERATION), "With friendly fire off a beneficial field effect no longer reached a teammate");
         
         team.setAllowFriendlyFire(true);
         applyHarmfulFieldEffects(level, field, friendlyFireTeammate);
         assertHarmed(helper, friendlyFireTeammate, "With friendly fire on, a teammate");
      }finally{
         scoreboard.removePlayerTeam(team);
      }
      finish(helper, shooter, teammate, friendlyFireTeammate, outsider);
   }
   
   // Wither damage has no attacker, so a mob the field withered to death gave the shooter no kill credit
   @GameTest
   public void alchemicalFieldWitherKillGivesTheShooterKillCredit(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer shooter = survivalPlayer(helper, new BlockPos(1, 2, 1));
      Pig pig = EntityTypes.PIG.create(level, EntitySpawnReason.TRIGGERED);
      Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
      pig.snapTo(pos.x, pos.y, pos.z, 0, 0);
      level.addFreshEntity(pig);
      
      harmingField(level, shooter, pos).applyEffect(level, pig, new MobEffectInstance(MobEffects.WITHER, 200, 1));
      pig.hurtServer(level, pig.damageSources().wither(), 1000f); // What the Wither effect deals each tick
      helper.assertTrue(pig.isDeadOrDying(), "The pig survived");
      helper.assertTrue(pig.getKillCredit() == shooter, "The withered pig's kill was credited to " + pig.getKillCredit() + " instead of the shooter");
      pig.discard();
      finish(helper, shooter);
   }
   
   // The kill callback took the weapon from the main hand, so a kill from the Spear's offhand charge missed Eternal Cruelty's double souls
   @GameTest
   public void spearOffhandChargeKillGetsEternalCrueltySouls(GameTestHelper helper){
      ServerLevel level = helper.getLevel();
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ItemStack spear = ArcanaRegistry.SPEAR_OF_TENBROUS.getNewItem();
      ArcanaAugments.applyAugment(spear, ArcanaAugments.ETERNAL_CRUELTY, 1, false);
      player.setItemSlot(EquipmentSlot.OFFHAND, spear);
      spear.getItem().inventoryTick(spear, level, player, EquipmentSlot.OFFHAND); // Gives the offhand Spear its charge attack
      player.getInventory().setItem(1, Soulstone.setType(ArcanaRegistry.SOULSTONE.getNewItem(), EntityTypes.PIG));
      player.startUsingItem(InteractionHand.OFF_HAND);
      helper.assertTrue(player.isUsingItem() && player.getMainHandItem().isEmpty(), "The player is not charging the offhand Spear");

      Pig pig = EntityTypes.PIG.create(level, EntitySpawnReason.TRIGGERED);
      Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 1.5));
      pig.snapTo(pos.x, pos.y, pos.z, 0, 0);
      level.addFreshEntity(pig);
      player.stabAttack(EquipmentSlot.OFFHAND, pig, 1000f, true, false, false); // What the charge does to each entity it hits
      helper.assertTrue(pig.isDeadOrDying(), "The charge did not kill the pig");

      int expected = 2 * ArcanaNovum.CONFIG.getIntList(ArcanaConfig.SOULSTONE_SOULS_PER_LVL).get(0);
      int souls = Soulstone.getSouls(player.getInventory().getItem(1));
      helper.assertTrue(souls == expected, "The offhand charge kill gave " + souls + " souls instead of " + expected);
      pig.discard();
      finish(helper, player);
   }

   private static void applyHarmfulFieldEffects(ServerLevel level, AlchemicalArrowAreaEffectTracker.AlchemicalArrowSource field, ServerPlayer player){
      field.applyEffect(level, player, new MobEffectInstance(MobEffects.POISON, 200, 0));
      field.applyCondition(level, player, new ConditionInstance(Conditions.VULNERABILITY, ArcanaRegistry.arcanaId(ArcanaRegistry.ALCHEMICAL_ARBALEST.getId()), 200, 0.5f, true, true, true, AttributeModifier.Operation.ADD_VALUE, null));
   }
   
   private static void assertHarmed(GameTestHelper helper, ServerPlayer player, String who){
      helper.assertTrue(player.hasEffect(MobEffects.POISON), who + " was not poisoned by the field");
      helper.assertTrue(Conditions.getConditionValue(player, Conditions.VULNERABILITY) > 0, who + " did not get Vulnerability from the field");
   }
   
   private static void assertNotHarmed(GameTestHelper helper, ServerPlayer player, String who){
      helper.assertFalse(player.hasEffect(MobEffects.POISON), who + " was poisoned by the field");
      helper.assertFalse(Conditions.getConditionValue(player, Conditions.VULNERABILITY) > 0, who + " got Vulnerability from the field");
   }
   
   private static MobEffectInstance harming(int amplifier){
      return new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, amplifier);
   }
   
   private static AlchemicalArrowAreaEffectTracker.AlchemicalArrowSource harmingField(ServerLevel level, ServerPlayer shooter, Vec3 pos){
      Arrow arrow = EntityTypes.ARROW.create(level, EntitySpawnReason.TRIGGERED); // Stands in for the arbalest arrow the field came from
      arrow.snapTo(pos.x, pos.y, pos.z, 0, 0);
      return AlchemicalArrowAreaEffectTracker.source(shooter, arrow, BlockPos.containing(pos), level, 3, 0, List.of(Either.left(harming(0))));
   }
   
   // The Arcana click action ran any command it carried, not only the /arcana ones it is meant for
   @GameTest
   public void arcanaClickActionOnlyRunsArcanaCommands(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      MinecraftServer server = helper.getLevel().getServer();
      NameAndId nameAndId = new NameAndId(player.getGameProfile());
      server.getPlayerList().op(nameAndId, Optional.of(LevelBasedPermissionSet.OWNER), Optional.empty()); // Game test ops default to no permissions
      try{
         BlockPos target = new BlockPos(2, 2, 2);
         BlockPos abs = helper.absolutePos(target);
         String setblock = "/setblock " + abs.getX() + " " + abs.getY() + " " + abs.getZ() + " minecraft:gold_block";
         clickArcanaAction(player, setblock);
         helper.assertBlockNotPresent(Blocks.GOLD_BLOCK, target);
         
         int xp = ArcanaNovum.data(player).getXP();
         server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "/arcana xp add @s 1");
         helper.assertTrue(ArcanaNovum.data(player).getXP() == xp + 1, "The player can't run /arcana xp, so this test proves nothing");
         xp = ArcanaNovum.data(player).getXP();
         clickArcanaAction(player, "/arcana xp add @s 123");
         helper.assertTrue(ArcanaNovum.data(player).getXP() == xp + 123, "An /arcana click action did not run");
         
         server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), setblock);
         helper.assertBlockPresent(Blocks.GOLD_BLOCK, target); // The player could run it, so the click action was what refused it
      }finally{
         server.getPlayerList().deop(nameAndId);
      }
      finish(helper, player);
   }
   
   private static void clickArcanaAction(ServerPlayer player, String command){
      CompoundTag payload = new CompoundTag();
      payload.putString(ArcanaNovum.ARCANA_CLICK_KEY, command);
      player.connection.handleCustomClickAction(new ServerboundCustomClickActionPacket(ArcanaNovum.ARCANA_CLICK_ACTION_ID, Optional.of(payload)));
   }
   
   // Tether Arrows missed by several blocks: the launch was solved with the wrong drag and separate flight times for height and distance.
   // These pigs fly through vanilla's own movement code: pulled across the ground, grappled onto a pillar, and pulled with Slow Falling and low gravity
   @GameTest(maxTicks = 120)
   public void tetherArrowsLandOnTheirTarget(GameTestHelper helper){
      for(int x = 0; x < 8; x++){
         for(int z = 0; z < 8; z++) helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
      }
      for(int y = 2; y <= 4; y++) helper.setBlock(new BlockPos(6, y, 6), Blocks.STONE);
      
      // One lane each, so they can't bump into each other
      Pig pulled = tetherPig(helper, new Vec3(6.5, 2, 0.5));
      Pig floaty = tetherPig(helper, new Vec3(7.5, 2, 3));
      floaty.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
      floaty.getAttribute(Attributes.GRAVITY).setBaseValue(0.04);
      Pig grappler = tetherPig(helper, new Vec3(1.5, 2, 6.5));
      Map<Pig, ArmorStand> shooters = Map.of(
            pulled, helper.spawn(EntityTypes.ARMOR_STAND, new Vec3(0.5, 2, 0.5)),
            floaty, helper.spawn(EntityTypes.ARMOR_STAND, new Vec3(0.5, 2, 3)));
      
      Map<Pig, Vec3> targets = new HashMap<>();
      Map<Pig, Vec3> landings = new HashMap<>();
      Set<Pig> flying = new HashSet<>();
      helper.runAfterDelay(10, () -> { // Settled on the ground, so the first tick has ground friction
         for(Pig pig : List.of(pulled, floaty, grappler)) helper.assertTrue(pig.onGround(), "A pig is not on the ground before its launch");
         
         shooters.forEach((pig, shooter) -> {
            double gap = (pig.getBbWidth() + shooter.getBbWidth()) / 2 + TetherArrows.PULL_GAP;
            targets.put(pig, helper.relativeVec(shooter.position()).add(gap, 0, 0));
            TetherArrows.launch(pig, inRange(helper, TetherArrows.pull(pig, shooter)));
         });
         
         BlockHitResult hit = new BlockHitResult(helper.absoluteVec(new Vec3(6, 3.5, 6.5)), Direction.WEST, helper.absolutePos(new BlockPos(6, 3, 6)), false);
         Vec3 spot = TetherArrows.landingSpot(grappler, hit);
         helper.assertTrue(spot != null && helper.relativeVec(spot).distanceTo(new Vec3(6.5, 5, 6.5)) < 1.0E-6, "The landing spot is not the top of the pillar: " + spot);
         targets.put(grappler, new Vec3(6.5, 5, 6.5));
         TetherArrows.launch(grappler, inRange(helper, TetherArrows.grapple(grappler, hit)));
      });
      helper.onEachTick(() -> {
         for(Pig pig : targets.keySet()){
            if(!pig.onGround()){
               flying.add(pig);
            }else if(flying.contains(pig)){
               landings.putIfAbsent(pig, helper.relativeVec(pig.position()));
            }
         }
      });
      helper.succeedWhen(() -> {
         helper.assertTrue(targets.size() == 3, "Not launched yet");
         targets.forEach((pig, target) -> {
            Vec3 landing = landings.get(pig);
            helper.assertTrue(landing != null, "A pig has not landed yet");
            double miss = landing.subtract(target).horizontalDistance();
            helper.assertTrue(miss < 0.3 && Math.abs(landing.y - target.y) < 0.1, "A pig aimed at " + target + " landed at " + landing + ", " + miss + " blocks away");
         });
      });
   }
   
   private static TetherArrows.Tether inRange(GameTestHelper helper, TetherArrows.Tether tether){
      helper.assertTrue(tether != null, "A short tether shot failed as out of range");
      return tether;
   }
   
   // An arrow held still (in a cobweb, say) while its shooter walked far away flung the shooter or the hit mob across the map
   @GameTest
   public void tetherArrowsFailOutOfRangeAndCapTheirSpeed(GameTestHelper helper){
      helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
      Pig pig = tetherPig(helper, new Vec3(1.5, 2, 1.5));
      ArmorStand shooter = EntityTypes.ARMOR_STAND.create(helper.getLevel(), EntitySpawnReason.TRIGGERED); // Never added, so its far away chunk stays unloaded
      helper.runAfterDelay(10, () -> helper.assertTrue(pig.onGround(), "The pig is not on the ground")); // Where long shots need the most speed
      // Pinned, since the test server's config file keeps whatever values it was first written with
      helper.runAfterDelay(11, () -> withConfig(ArcanaConfig.TETHER_ARROW_MAX_RANGE, 256.0, () -> withConfig(ArcanaConfig.TETHER_ARROW_MAX_SPEED, 15.0, () -> checkTetherReach(helper, pig, shooter, 256.0, 15.0))));
   }
   
   // Runs with a config value set, then puts the old one back
   @SuppressWarnings("unchecked")
   private static void withConfig(IConfigSetting<?> setting, Object value, Runnable action){
      ConfigValue<Object> config = (ConfigValue<Object>) ArcanaNovum.CONFIG.values.stream().filter(v -> v.getName().equals(setting.getName())).findFirst().orElseThrow();
      Object old = ArcanaNovum.CONFIG.getValue(setting);
      config.setValue(value);
      try{
         action.run();
      }finally{
         config.setValue(old);
      }
   }
   
   private static void checkTetherReach(GameTestHelper helper, Pig pig, ArmorStand shooter, double range, double maxSpeed){
      Vec3 start = pig.position();
      
      shooter.snapTo(start.x + range + 10, start.y, start.z, 0, 0);
      helper.assertTrue(TetherArrows.pull(pig, shooter) == null, "A pull from past tetherArrowMaxRange went ahead");
      shooter.snapTo(start.x + range * 0.8, start.y, start.z, 0, 0); // In range, but needs far more than the speed cap from the ground
      TetherArrows.Tether far = TetherArrows.pull(pig, shooter);
      helper.assertTrue(far != null && Math.abs(far.velocity().length() - maxSpeed) < 1.0E-6, "A long pull was not slowed to tetherArrowMaxSpeed: " + far);
      shooter.snapTo(start.x + 8, start.y, start.z, 0, 0);
      TetherArrows.Tether near = TetherArrows.pull(pig, shooter);
      helper.assertTrue(near != null && near.velocity().length() < maxSpeed, "A short pull failed or was capped: " + near);
      helper.succeed();
   }
   
   // Long tether shots rubber banded players: vanilla's "moved too quickly" check rejected the flight the server had launched
   @GameTest
   public void tetherFlightPassesTheMoveCheck(GameTestHelper helper){
      ServerPlayer flung = survivalPlayer(helper, new BlockPos(1, 2, 1));
      ServerPlayer walker = survivalPlayer(helper, new BlockPos(3, 2, 1));
      ServerPlayer strafer = survivalPlayer(helper, new BlockPos(5, 2, 1));
      Vec3 launch = new Vec3(0, 12, 0); // Straight up, so the accepted moves stay clear of the neighbouring tests
      TetherFlightEvent.start(flung, launch, 20);
      TetherFlightEvent.start(strafer, launch, 20);
      
      Vec3 up = new Vec3(0, 12.5, 0); // Over 10 blocks in one tick, which vanilla rejects
      helper.assertTrue(movePlayer(flung, up), "A move along the tether launch was rejected");
      helper.assertFalse(movePlayer(walker, up), "A fast move with no tether flight got past the check, so this test proves nothing");
      helper.assertFalse(movePlayer(strafer, new Vec3(9, 8, 0)), "A fast move across the tether launch got past the check");
      finish(helper, flung, walker, strafer);
   }
   
   // Sends one move packet as a client would. True when the server took the new position, false when it sent the player back
   private static boolean movePlayer(ServerPlayer player, Vec3 move){
      try{
         Field awaiting = ServerGamePacketListenerImpl.class.getDeclaredField("awaitingPositionFromClient");
         awaiting.setAccessible(true);
         awaiting.set(player.connection, null); // As if the client confirmed its spawn teleport
      }catch(ReflectiveOperationException e){
         throw new RuntimeException("ServerGamePacketListenerImpl.awaitingPositionFromClient changed, update this test", e);
      }
      player.setDeltaMovement(Vec3.ZERO); // The server's copy of the velocity has decayed by the time a fast packet arrives
      Vec3 start = player.position();
      Vec3 target = start.add(move);
      player.connection.handleMovePlayer(new ServerboundMovePlayerPacket.Pos(target, false, false));
      if(player.position().distanceTo(target) < 1.0E-6) return true;
      if(player.position().distanceTo(start) < 1.0E-6) return false;
      throw new AssertionError("The move ended somewhere else: " + player.position());
   }
   
   private static Pig tetherPig(GameTestHelper helper, Vec3 pos){
      Pig pig = helper.spawn(EntityTypes.PIG, pos);
      pig.removeFreeWill(); // Nothing steers it in the air
      return pig;
   }
   
   // Arcana item lore only listed enchantments in #minecraft:tooltip_order, so datapack ones (NeoEnchant+) were missing.
   // The names were also flattened to the server's English text instead of staying translatable.
   @GameTest
   public void arcanaLoreListsEnchantmentsOutsideTooltipOrder(GameTestHelper helper){
      Holder<Enchantment> sharpness = enchantment(helper, Enchantments.SHARPNESS);
      Holder<Enchantment> untagged = testEnchantment(helper, "untagged_one");
      ItemStack stack = ArcanaRegistry.GRAVITON_MAUL.getNewItem();
      stack.enchant(untagged, 2);
      stack.enchant(sharpness, 3);
      ArcanaRegistry.GRAVITON_MAUL.buildItemLore(stack, helper.getLevel().getServer());
      
      ItemLore lore = stack.get(DataComponents.LORE);
      helper.assertTrue(lore != null, "The item has no lore");
      int untaggedLine = loreLineWithKey(lore.lines(), "enchantment.arcananovum-test.untagged_one");
      int sharpnessLine = loreLineWithKey(lore.lines(), "enchantment.minecraft.sharpness");
      helper.assertTrue(untaggedLine >= 0, "No translatable lore line for the enchantment outside tooltip_order");
      helper.assertTrue(sharpnessLine >= 0, "No translatable lore line for Sharpness");
      helper.assertTrue(sharpnessLine < untaggedLine, "Enchantments in tooltip_order should be listed before the rest");
      helper.succeed();
   }
   
   // With two or more enchantments and none in #minecraft:tooltip_order, precision disenchanting
   // left the item as it was and handed back a book with no enchantments
   @GameTest
   @SuppressWarnings("removal")
   public void midnightEnchanterRemovesTopEnchantOutsideTooltipOrder(GameTestHelper helper){
      ServerPlayer player = helper.makeMockServerPlayerInLevel();
      BlockPos pos = new BlockPos(1, 1, 1);
      helper.setBlock(pos, ((ArcanaBlock) ArcanaRegistry.MIDNIGHT_ENCHANTER).getBlock());
      MidnightEnchanterBlockEntity enchanter = (MidnightEnchanterBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
      MidnightEnchanterGui gui = new MidnightEnchanterGui(player, enchanter);
      
      ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
      sword.enchant(testEnchantment(helper, "untagged_one"), 1);
      sword.enchant(testEnchantment(helper, "untagged_two"), 2);
      gui.setItem(sword);
      
      try{
         Method removeTopEnchant = MidnightEnchanterGui.class.getDeclaredMethod("removeTopEnchant");
         removeTopEnchant.setAccessible(true);
         Method getStack = MidnightEnchanterGui.class.getDeclaredMethod("getStack");
         getStack.setAccessible(true);
         
         @SuppressWarnings("unchecked")
         Pair<Holder<Enchantment>, Integer> removed = (Pair<Holder<Enchantment>, Integer>) removeTopEnchant.invoke(gui);
         ItemStack after = (ItemStack) getStack.invoke(gui);
         helper.assertTrue(removed.getFirst() != null, "No enchantment was picked to move to the book");
         helper.assertValueEqual(removed.getSecond(), sword.getEnchantments().getLevel(removed.getFirst()), "Level moved to the book");
         helper.assertValueEqual(after.getEnchantments().size(), 1, "Enchantments left on the item");
         helper.assertValueEqual(after.getEnchantments().getLevel(removed.getFirst()), 0, "Level of the moved enchantment left on the item");
      }catch(ReflectiveOperationException e){
         throw new RuntimeException(e);
      }
      helper.succeed();
   }
   
   // Splitting a book in the Singularity takes off the top enchantment in tooltip order: tagged ones first, then the rest
   @GameTest
   public void arcaneSingularitySplitsOffTheTopEnchantInTooltipOrder(GameTestHelper helper){
      BlockPos pos = new BlockPos(1, 1, 1);
      helper.setBlock(pos, ((ArcanaBlock) ArcanaRegistry.ARCANE_SINGULARITY).getBlock());
      ArcaneSingularityBlockEntity singularity = (ArcaneSingularityBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
      Holder<Enchantment> sharpness = enchantment(helper, Enchantments.SHARPNESS);
      Holder<Enchantment> untagged = testEnchantment(helper, "untagged_one");
      
      ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
      EnchantmentHelper.updateEnchantments(book, enchants -> {
         enchants.set(untagged, 2);
         enchants.set(sharpness, 3);
      });
      singularity.addBook(book);
      helper.assertValueEqual(singularity.splitBook(singularity.getBooks().getFirst()), ArcaneSingularityBlockEntity.SingularityResult.SUCCESS, "Split result");
      
      List<ItemEnchantments> books = singularity.getBooks().stream().map(EnchantmentHelper::getEnchantmentsForCrafting).toList();
      helper.assertValueEqual(books.size(), 2, "Books after the split");
      helper.assertTrue(books.stream().anyMatch(enchants -> enchants.size() == 1 && enchants.getLevel(sharpness) == 3), "Sharpness was not split off on its own");
      helper.assertTrue(books.stream().anyMatch(enchants -> enchants.size() == 1 && enchants.getLevel(untagged) == 2), "The enchantment outside tooltip_order was not left on the other book");
      helper.succeed();
   }
   
   private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key){
      return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
   }
   
   /** An enchantment from the test data pack, which (like most datapack enchantments) is not in #minecraft:tooltip_order */
   private static Holder<Enchantment> testEnchantment(GameTestHelper helper, String path){
      return enchantment(helper, ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("arcananovum-test", path)));
   }
   
   /** The index of the first lore line holding a translatable with this key, or -1 */
   private static int loreLineWithKey(List<Component> lines, String key){
      for(int i = 0; i < lines.size(); i++){
         if(hasTranslationKey(lines.get(i), key)) return i;
      }
      return -1;
   }
   
   private static boolean hasTranslationKey(Component component, String key){
      if(component.getContents() instanceof TranslatableContents translatable && translatable.getKey().equals(key)) return true;
      for(Component sibling : component.getSiblings()){
         if(hasTranslationKey(sibling, key)) return true;
      }
      return false;
   }
   
   /** A connected player in survival, unlike makeMockServerPlayerInLevel which is always creative */
   static ServerPlayer survivalPlayer(GameTestHelper helper, BlockPos relative){
      return survivalPlayer(helper, relative, UUID.randomUUID());
   }
   
   static ServerPlayer survivalPlayer(GameTestHelper helper, BlockPos relative, UUID uuid){
      ServerLevel level = helper.getLevel();
      // Unique names, since scoreboard teams match players by name
      CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(uuid, "mock-" + uuid.toString().substring(0, 8)), false);
      ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
      Connection connection = new Connection(PacketFlow.SERVERBOUND);
      new EmbeddedChannel(connection);
      level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
      player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket()); // Players are invulnerable until their client has loaded
      player.setGameMode(GameType.SURVIVAL);
      Vec3 pos = helper.absoluteVec(Vec3.atBottomCenterOf(relative));
      player.teleportTo(level, pos.x, pos.y, pos.z, Set.of(), 0, 0, true);
      return player;
   }
   
   /** Removes the test's players so they can't be the nearest player in later tests, then passes the test */
   static void finish(GameTestHelper helper, ServerPlayer... players){
      for(ServerPlayer player : players) helper.getLevel().getServer().getPlayerList().remove(player);
      helper.succeed();
   }
   
   // The Gaialtus event kept its 10 minute lifespan during the credits, so a player who watched them clicked [Look Around] and nothing happened
   @GameTest(maxTicks = 200)
   public void gaialtusLookAroundOutlastsTheEventLifespan(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      GaialtusEvent event = gaialtusEvent(player, 2);
      ArcanaPlayerData data = ArcanaNovum.data(player);
      data.specialEventResponse(player, "g_universe");
      helper.assertTrue(event.getStage() == 3, "The Universe did not start the credits");
      for(int i = 0; i <= event.lifespan; i++) event.tick();
      helper.assertFalse(event.isExpired(), "The event expired while the player watched the credits");
      helper.runAfterDelay(65, () -> data.specialEventResponse(player, "g_wake")); // After the link was sent
      helper.runAfterDelay(110, () -> {
         helper.assertTrue(data.completedGaialtus(), "[Look Around] did not finish the event");
         helper.assertTrue(event.isExpired(), "[Look Around] did not end the event");
         helper.assertTrue(player.getInventory().hasAnyMatching(stack -> ArcanaItemUtils.identifyItem(stack) == ArcanaRegistry.GREAVES_OF_GAIALTUS), "[Look Around] did not give the pants");
         finish(helper, player);
      });
   }
   
   // Once the credits have started only [Look Around] is left, so it no longer cares where the player is
   @GameTest(maxTicks = 100)
   public void gaialtusLookAroundWorksInAnotherDimension(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      gaialtusEvent(player, 3);
      player.teleportTo(helper.getLevel().getServer().getLevel(Level.NETHER), 0.5, 100, 0.5, Set.of(), 0, 0, true);
      ArcanaPlayerData data = ArcanaNovum.data(player);
      data.specialEventResponse(player, "g_wake");
      helper.runAfterDelay(45, () -> {
         helper.assertTrue(data.completedGaialtus(), "[Look Around] did nothing outside the overworld");
         finish(helper, player);
      });
   }
   
   // The stage check ran once for each branch of the response chain, so one click sent the message four times
   @GameTest
   public void gaialtusLeavingTheOverworldFadesOncePerClick(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      GaialtusEvent event = gaialtusEvent(player, 2);
      player.teleportTo(helper.getLevel().getServer().getLevel(Level.NETHER), 0.5, 100, 0.5, Set.of(), 0, 0, true);
      sentMessages(player); // Everything from joining the server
      ArcanaNovum.data(player).specialEventResponse(player, "g_universe");
      long fades = sentMessages(player).stream().filter(message -> message.contains("The breeze fades")).count();
      helper.assertTrue(fades == 1, "One click outside the overworld sent the message " + fades + " times");
      helper.assertTrue(event.isExpired(), "Leaving the overworld did not end the conversation");
      helper.assertTrue(event.getStage() == 2, "The credits started outside the overworld");
      finish(helper, player);
   }
   
   // Every special event click ran the Gaialtus dimension check, so clicking another event's link outside the overworld ended the conversation
   @GameTest
   public void gaialtusIgnoresOtherEventClicksOutsideTheOverworld(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      GaialtusEvent event = gaialtusEvent(player, 1);
      player.teleportTo(helper.getLevel().getServer().getLevel(Level.NETHER), 0.5, 100, 0.5, Set.of(), 0, 0, true);
      sentMessages(player); // Everything from joining the server
      ArcanaNovum.data(player).specialEventResponse(player, "z_no");
      helper.assertFalse(event.isExpired(), "Another event's click ended the Gaialtus conversation");
      helper.assertFalse(sentMessages(player).stream().anyMatch(message -> message.contains("The breeze fades")), "Another event's click sent the Gaialtus message");
      finish(helper, player);
   }
   
   // A Gaialtus conversation waiting on its first answer returned early on any other choice, so other events' links did nothing
   @GameTest
   public void gaialtusLetsOtherEventClicksThrough(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      gaialtusEvent(player, 0);
      Event.addEvent(new ZeraiyaStartEvent(player));
      ArcanaNovum.data(player).specialEventResponse(player, "z_no");
      helper.assertFalse(Event.getEventsOfType(ZeraiyaStartEvent.class).stream().anyMatch(event -> event.getPlayer().equals(player)), "The Zeraiya answer never got past the Gaialtus conversation");
      finish(helper, player);
   }
   
   // A login gets a new entity id, which orphaned the event: the action command did nothing for the same player after a relog
   @GameTest(maxTicks = 100)
   public void gaialtusActionCommandWorksAfterARelog(GameTestHelper helper){
      UUID uuid = UUID.randomUUID();
      ServerPlayer first = survivalPlayer(helper, new BlockPos(1, 2, 1), uuid);
      gaialtusEvent(first, 3);
      helper.getLevel().getServer().getPlayerList().remove(first);
      ServerPlayer second = survivalPlayer(helper, new BlockPos(1, 2, 1), uuid);
      helper.assertTrue(first.getId() != second.getId(), "The new login kept its entity id, so this test proves nothing");
      ArcanaPlayerData data = ArcanaNovum.data(second);
      data.specialEventResponse(second, "g_wake");
      helper.runAfterDelay(45, () -> {
         helper.assertTrue(data.completedGaialtus(), "The action command did nothing after a relog");
         finish(helper, second);
      });
   }
   
   // An event waiting on [Look Around] no longer expires, so a new attempt has to replace it or the new conversation's clicks go to the old event
   @GameTest
   public void gaialtusNewAttemptReplacesAWaitingEvent(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(1, 2, 1));
      GaialtusEvent waiting = gaialtusEvent(player, 3);
      ArcanaPlayerData data = ArcanaNovum.data(player);
      data.startGaialtus(player);
      data.specialEventResponse(player, "g_hungry");
      List<GaialtusEvent> events = Event.getEventsOfType(GaialtusEvent.class).stream().filter(event -> event.getPlayer().equals(player)).toList();
      helper.assertTrue(events.size() == 1 && events.getFirst() != waiting, "The waiting event was not replaced");
      helper.assertTrue(events.getFirst().getStage() == 1, "The new conversation ignored its first answer");
      finish(helper, player);
   }
   
   private static GaialtusEvent gaialtusEvent(ServerPlayer player, int stage){
      GaialtusEvent event = new GaialtusEvent(player);
      event.setStage(stage);
      Event.addEvent(event);
      return event;
   }
   
   // The system messages sent to a test player since the last call
   private static List<String> sentMessages(ServerPlayer player){
      EmbeddedChannel channel = (EmbeddedChannel) TestKit.field(TestKit.field(player.connection, "connection"), "channel");
      List<String> messages = new ArrayList<>();
      for(Object packet = channel.readOutbound(); packet != null; packet = channel.readOutbound()){
         if(packet instanceof ClientboundSystemChatPacket chat) messages.add(chat.content().getString());
      }
      return messages;
   }
   
   // A frame break on a powered gateway redialled in the middle of the teardown, then lost its frame. It broke again next tick and kept going, restarting the warmup sound every tick
   @GameTest(maxTicks = 800)
   public void astralGatewayFrameBreakRedialsOnlyOnce(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      helper.startSequence()
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.OPEN))
            .thenExecute(() -> helper.setBlock(GATEWAY_PORTAL, Blocks.AIR))
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.WARMUP))
            .thenExecuteAfter(30, () -> {
               assertGatewayState(helper, gateway, GatewayState.WARMUP);
               helper.assertTrue((int) TestKit.field(gateway, "stateTime") >= 25, "The warmup keeps restarting");
               helper.assertTrue(gateway.getFrame() != null, "The gateway redialled with no frame");
            })
            .thenWaitUntil(() -> {
               assertGatewayState(helper, gateway, GatewayState.OPEN);
               helper.assertBlockPresent(ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK, GATEWAY_PORTAL);
            })
            .thenSucceed();
   }
   
   // A powered gateway with no frame ran a new frame search on every neighbor or inventory update, each up to 100000 iterations on the server thread
   @GameTest(maxTicks = 60)
   public void astralGatewayLimitsFrameSearchesWhileDialling(GameTestHelper helper){
      BlockPos frameBlock = new BlockPos(1, 4, 2);
      AstralGatewayBlockEntity gateway = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 1)), 1, gatewayAugments());
      AstralGatewayBlockEntity other = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 6)), -1, gatewayAugments());
      helper.setBlock(frameBlock, Blocks.AIR);
      gateway.getInventory().setItem(0, gatewayStone(other));
      helper.setBlock(GATEWAY_POWER, Blocks.REDSTONE_BLOCK);
      helper.assertTrue(gateway.getFrame() == null, "The gateway found a frame with a block missing");
      helper.setBlock(frameBlock, Blocks.GOLD_BLOCK);
      gateway.evaluateForOpenOrClose();
      helper.assertTrue(gateway.getFrame() == null, "The gateway searched again in the same tick");
      assertGatewayState(helper, gateway, GatewayState.CLOSED);
      helper.startSequence()
            .thenExecuteAfter(2, () -> helper.assertTrue(gateway.getFrame() == null, "The closed tick searched inside the limit"))
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.WARMUP)) // The search the closed tick still owes finds the finished frame
            .thenSucceed();
   }
   
   // Without a redstone signal a frame break stays closed
   @GameTest(maxTicks = 400)
   public void astralGatewayFrameBreakStaysClosedWithoutSignal(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      AstralGatewayBlockEntity other = gateway.getSyncedGateway();
      helper.startSequence()
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.OPEN))
            .thenExecute(() -> {
               helper.setBlock(GATEWAY_POWER, Blocks.AIR);
               gateway.frameBreak();
            })
            .thenExecuteAfter(20, () -> {
               assertGatewayState(helper, gateway, GatewayState.CLOSED);
               assertGatewayState(helper, other, GatewayState.CLOSED);
               helper.assertTrue(gateway.getFrame() != null, "The gateway did not find its intact frame again");
            })
            .thenSucceed();
   }
   
   // A frame break during warmup left closeAsap set, which shut the next opening straight away, and the scheduled portal blocks still appeared in the closed frame
   @GameTest(maxTicks = 300)
   public void astralGatewayFrameBreakDuringWarmupLeavesNothingBehind(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      AstralGatewayBlockEntity other = gateway.getSyncedGateway();
      helper.startSequence()
            .thenExecuteAfter(5, () -> {
               helper.setBlock(GATEWAY_POWER, Blocks.AIR);
               helper.assertTrue((boolean) TestKit.field(gateway, "closeAsap"), "Losing the signal during warmup should close the gateway once it opens");
               gateway.frameBreak();
               helper.assertFalse((boolean) TestKit.field(gateway, "closeAsap"), "closeAsap survived the frame break");
            })
            .thenExecuteAfter(150, () -> {
               assertGatewayState(helper, gateway, GatewayState.CLOSED);
               assertGatewayState(helper, other, GatewayState.CLOSED);
               helper.assertBlockNotPresent(ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK, GATEWAY_PORTAL);
               helper.assertBlockNotPresent(ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK, GATEWAY_PORTAL.offset(0, 0, 3));
            })
            .thenSucceed();
   }
   
   // Redialling as the cooldown ended skipped the warmup's first tick, so that side opened with no portal blocks and broke
   @GameTest(maxTicks = 800)
   public void astralGatewayRedialAfterCooldownBuildsPortal(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      AstralGatewayBlockEntity other = gateway.getSyncedGateway();
      helper.startSequence()
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.OPEN))
            .thenExecute(() -> {
               gateway.setState(GatewayState.COOLDOWN);
               other.setState(GatewayState.CLOSED);
            })
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.WARMUP))
            .thenExecute(() -> helper.assertTrue((boolean) TestKit.field(gateway, "dialler"), "Closing wiped the dialler flag of the redial, so losing redstone could not close it"))
            .thenWaitUntil(() -> {
               assertGatewayState(helper, gateway, GatewayState.OPEN);
               helper.assertBlockPresent(ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK, GATEWAY_PORTAL);
            })
            .thenExecuteAfter(5, () -> assertGatewayState(helper, gateway, GatewayState.OPEN))
            .thenSucceed();
   }
   
   // Portal blocks expired if their chunk started ticking before the gateway's chunk, and the gateway then read the missing block as a broken frame
   @GameTest(maxTicks = 400)
   public void astralGatewayPortalWaitsForOpenGateway(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      helper.startSequence()
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.OPEN))
            .thenExecute(() -> {
               AstralGatewayPortalBlockEntity portal = (AstralGatewayPortalBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(GATEWAY_PORTAL));
               portal.refreshKeepAlive(0);
               for(int i = 0; i < 5; i++) TestKit.call(portal, "tick");
               helper.assertBlockPresent(ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK, GATEWAY_PORTAL);
               helper.setBlock(GATEWAY_POWER, Blocks.AIR);
            })
            .thenWaitUntil(() -> {
               assertGatewayState(helper, gateway, GatewayState.CLOSED);
               helper.assertBlockNotPresent(ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK, GATEWAY_PORTAL);
            })
            .thenSucceed();
   }
   
   // Closing the other side of a frame break also cleared its link afterwards, even if closing had just let it dial a third gateway of its own
   @GameTest
   public void astralGatewayFrameBreakKeepsTheOtherSidesNewLink(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      AstralGatewayBlockEntity other = gateway.getSyncedGateway();
      AstralGatewayBlockEntity third = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 13, 1)), 1, gatewayAugments());
      other.getInventory().setItem(0, gatewayStone(third));
      helper.setBlock(new BlockPos(1, 3, 6), Blocks.REDSTONE_BLOCK);
      
      gateway.frameBreak();
      
      assertGatewayState(helper, gateway, GatewayState.CLOSED);
      assertGatewayState(helper, other, GatewayState.WARMUP);
      helper.assertTrue(other.getSyncedGateway() == third, "The other side lost the link it dialled while closing");
      helper.getLevel().setBlockAndUpdate(third.getBlockPos(), Blocks.AIR.defaultBlockState());
      helper.succeed();
   }
   
   // After a chunk reload both the synced gateway and the portal blocks kept using the old block entity, which no longer follows the block's state
   @GameTest
   public void astralGatewayFollowsReloadedBlockEntities(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      AstralGatewayBlockEntity other = gateway.getSyncedGateway();
      AstralGatewayBlockEntity staleOther = new AstralGatewayBlockEntity(other.getBlockPos(), other.getBlockState());
      staleOther.setLevel(helper.getLevel());
      staleOther.setRemoved();
      TestKit.setField(gateway, "syncedGateway", staleOther);
      helper.assertTrue(gateway.getSyncedGateway() == other, "The gateway kept the unloaded block entity of the other side");
      
      AstralGatewayBlockEntity staleGateway = new AstralGatewayBlockEntity(gateway.getBlockPos(), gateway.getBlockState());
      staleGateway.setLevel(helper.getLevel());
      staleGateway.setRemoved();
      helper.setBlock(GATEWAY_PORTAL, ArcanaRegistry.ASTRAL_GATEWAY_PORTAL_BLOCK);
      AstralGatewayPortalBlockEntity portal = (AstralGatewayPortalBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(GATEWAY_PORTAL));
      portal.initialize(gateway.getBlockPos(), 1000);
      TestKit.setField(portal, "gateway", staleGateway);
      helper.assertTrue(portal.getGateway() == gateway, "The portal kept the unloaded block entity of its gateway");
      helper.succeed();
   }
   
   // The portal timers of a warmup don't survive an unload, so a warmup that carried on from where it was opened with no portal blocks and broke
   @GameTest
   public void astralGatewayWarmupRestartsAfterReload(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      TestKit.setField(gateway, "stateTime", 30);
      
      TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
      TestKit.call(gateway, "saveAdditional", output);
      gateway.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()));
      
      helper.assertTrue((int) TestKit.field(gateway, "stateTime") == 0, "The warmup did not start over");
      helper.assertTrue(gateway.getFrame() != null && gateway.getFrame().finishedAndValid(), "The frame did not survive the reload");
      helper.succeed();
   }
   
   // Swapping the waystone for one with another target left the gateway open to the old target
   @GameTest(maxTicks = 400)
   public void astralGatewayClosesWhenWaystoneTargetChanges(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      AstralGatewayBlockEntity third = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 13, 1)), 1, gatewayAugments());
      helper.startSequence()
            .thenWaitUntil(() -> assertGatewayState(helper, gateway, GatewayState.OPEN))
            .thenExecute(() -> {
               gateway.getInventory().setItem(0, gatewayStone(third));
               assertGatewayState(helper, gateway, GatewayState.COOLDOWN);
               helper.getLevel().setBlockAndUpdate(third.getBlockPos(), Blocks.AIR.defaultBlockState());
            })
            .thenSucceed();
   }
   
   // Gateways at the same coordinates in two dimensions counted as one gateway and as overlapping portals, so they could not dial each other
   @GameTest
   @Covers({"astral_stargate", "dialing_hell", "fancier_stargate"})
   public void astralGatewayDialsSameCoordinatesInAnotherDimension(GameTestHelper helper){
      ServerPlayer player = TestKit.player(helper);
      ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
      BlockPos pos = helper.absolutePos(new BlockPos(2, 3, 1));
      for(BlockPos air : BlockPos.betweenClosed(pos.offset(-3, -2, -2), pos.offset(3, 4, 3))){
         nether.setBlock(air, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
      }
      AstralGatewayBlockEntity gateway = placeGateway(helper.getLevel(), pos, 1, new TreeMap<>(Map.of(ArcanaAugments.STARLIGHT_RECYCLERS, 6, ArcanaAugments.ASTRAL_STARGATE, 1)));
      AstralGatewayBlockEntity other = placeGateway(nether, pos, 1, gatewayAugments());
      ItemStack stone = gatewayStone(other);
      
      helper.assertTrue(new WaystoneSlot(gateway.getInventory(), 0, 0, 0).withForGateway(pos, helper.getLevel().dimension()).mayPlace(stone), "The slot read the other dimension's gateway as this one");
      helper.assertFalse(new WaystoneSlot(gateway.getInventory(), 0, 0, 0).withForGateway(pos, helper.getLevel().dimension()).mayPlace(gatewayStone(gateway)), "The slot accepted a waystone for this gateway");
      
      gateway.getInventory().setItem(0, stone);
      helper.setBlock(GATEWAY_POWER, Blocks.REDSTONE_BLOCK);
      
      assertGatewayState(helper, gateway, GatewayState.WARMUP);
      assertGatewayState(helper, other, GatewayState.WARMUP);
      TestKit.assertAchieved(helper, player, ArcanaAchievements.DIALING_HELL);
      TestKit.assertAchieved(helper, player, ArcanaAchievements.FANCIER_STARGATE);
      nether.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      helper.getLevel().getServer().getPlayerList().remove(player);
      helper.succeed();
   }
   
   // On Your Left looked for the player at the source gateway's coordinates in the destination's level, so it missed the player next to the arrival
   @GameTest
   @Covers("on_your_left")
   public void astralGatewayOnYourLeftChecksTheArrivalPoint(GameTestHelper helper){
      ServerPlayer player = survivalPlayer(helper, new BlockPos(2, 104, 3));
      AstralGatewayBlockEntity gateway = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 1)), 1, gatewayAugments());
      AstralGatewayBlockEntity other = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 103, 1)), 1, gatewayAugments());
      gateway.getInventory().setItem(0, gatewayStone(other));
      helper.setBlock(GATEWAY_POWER, Blocks.REDSTONE_BLOCK);
      assertGatewayState(helper, other, GatewayState.WARMUP);
      
      BlockState active = ((ArcanaBlock) ArcanaRegistry.ASTRAL_GATEWAY).getBlock().defaultBlockState().setValue(AstralGateway.AstralGatewayBlock.STATE, GatewayState.OPEN);
      List<BlockPos> extras = List.of(new BlockPos(1, 103, 3), new BlockPos(3, 103, 3));
      for(BlockPos extra : extras) helper.setBlock(extra, active);
      
      helper.assertTrue(gateway.getPortalDestination(helper.getLevel(), player, helper.absolutePos(GATEWAY_PORTAL)) != null, "The portal has no destination");
      TestKit.assertAchieved(helper, player, ArcanaAchievements.ON_YOUR_LEFT);
      
      for(BlockPos extra : extras) helper.setBlock(extra, Blocks.AIR);
      helper.setBlock(new BlockPos(2, 103, 1), Blocks.AIR);
      helper.getLevel().getServer().getPlayerList().remove(player);
      helper.succeed();
   }
   
   // U follows a world axis, so some facing pairs swapped the entity's left and right across the portal. Entering on the first cell of a 3 wide portal
   @GameTest
   public void astralGatewayKeepsLeftAndRightOnAParallelPortal(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 3, 1)), Direction.SOUTH, 3, 1);
      AstralGatewayBlockEntity other = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 103, 1)), Direction.SOUTH, 3, 1);
      dialWideGateway(helper, gateway, other);
      Entity pig = EntityTypes.PIG.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
      BlockPos entry = new BlockPos(2, 4, 2);
      BlockPos first = new BlockPos(2, 104, 2);
      BlockPos last = new BlockPos(4, 104, 2);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.SOUTH, pig, entry, first);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.NORTH, pig, entry, last);
      assertArrival(helper, gateway, other, Direction.NORTH, Direction.NORTH, pig, entry, first);
      assertArrival(helper, gateway, other, Direction.NORTH, Direction.SOUTH, pig, entry, last);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.EAST, pig, entry, first); // A facing along the frame has no left or right
      assertArrival(helper, gateway, other, Direction.EAST, Direction.NORTH, pig, entry, first);
      helper.setBlock(new BlockPos(3, 103, 1), Blocks.AIR);
      helper.succeed();
   }
   
   // Same as above for frames 90 degrees apart. Which of these swap follows the rotation getPortalDestination applies, so they change if that rotation does
   @GameTest
   public void astralGatewayKeepsLeftAndRightOnAPerpendicularPortal(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 3, 1)), Direction.SOUTH, 3, 1);
      AstralGatewayBlockEntity other = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 103, 3)), Direction.EAST, 3, 1);
      dialWideGateway(helper, gateway, other);
      Entity pig = EntityTypes.PIG.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
      BlockPos entry = new BlockPos(2, 4, 2);
      BlockPos first = new BlockPos(4, 104, 2);
      BlockPos last = new BlockPos(4, 104, 4);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.EAST, pig, entry, first);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.WEST, pig, entry, last);
      assertArrival(helper, gateway, other, Direction.NORTH, Direction.WEST, pig, entry, first);
      assertArrival(helper, gateway, other, Direction.NORTH, Direction.EAST, pig, entry, last);
      helper.setBlock(new BlockPos(3, 103, 3), Blocks.AIR);
      helper.succeed();
   }
   
   // Arrival ignored the entity's size, so anything wider than a block could land inside the frame
   @GameTest
   public void astralGatewayMovesLargeEntitiesToACellTheyFitIn(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 3, 1)), Direction.SOUTH, 3, 1);
      AstralGatewayBlockEntity other = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 103, 3)), Direction.SOUTH, 3, 3);
      dialWideGateway(helper, gateway, other);
      Entity golem = EntityTypes.IRON_GOLEM.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
      Entity pig = EntityTypes.PIG.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
      BlockPos entry = new BlockPos(2, 4, 2);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.SOUTH, golem, entry, new BlockPos(3, 104, 4));
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.SOUTH, pig, entry, new BlockPos(2, 104, 4)); // Anything that fits stays on its mapped cell
      helper.setBlock(new BlockPos(3, 103, 3), Blocks.AIR);
      helper.succeed();
   }
   
   // An entity too large for every cell still arrives, on its mapped cell
   @GameTest
   public void astralGatewayLandsOnTheMappedCellWhenNothingFits(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 3, 1)), Direction.SOUTH, 3, 1);
      AstralGatewayBlockEntity other = wideGateway(helper.getLevel(), helper.absolutePos(new BlockPos(3, 103, 1)), Direction.SOUTH, 3, 1);
      dialWideGateway(helper, gateway, other);
      Entity golem = EntityTypes.IRON_GOLEM.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
      assertArrival(helper, gateway, other, Direction.SOUTH, Direction.SOUTH, golem, new BlockPos(2, 4, 2), new BlockPos(2, 104, 2));
      helper.setBlock(new BlockPos(3, 103, 1), Blocks.AIR);
      helper.succeed();
   }
   
   // Breaking a gateway mid-warmup kept the effect running on the removed block entity, which threw on its cleared frame every tick
   @GameTest
   public void astralGatewayWarmupEffectStopsWhenBroken(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = gatewayPair(helper);
      helper.setBlock(new BlockPos(2, 3, 1), Blocks.AIR);
      ArcanaEffectUtils.astralGatewayWarmup(gateway, helper.getLevel(), List.of(), 40, 100, 25);
      helper.succeed();
   }
   
   // A shape the frame search rejected left its fill behind, and a later shape with no interior of its own could pass with those blocks as its portal
   @GameTest
   public void gatewayFrameDoesNotKeepEnclosedBlocksOfARejectedShape(GameTestHelper helper){
      BlockPos core = helper.absolutePos(new BlockPos(2, 3, 2));
      helper.setBlock(new BlockPos(2, 3, 2), Blocks.GOLD_BLOCK);
      GatewayFrame frame = new GatewayFrame(core, Blocks.GOLD_BLOCK, Direction.Axis.Z, 8, false, false);
      frame.getEnclosed().add(core.above());
      
      frame.validateEnding(helper.getLevel());
      
      helper.assertTrue(frame.getEnclosed().isEmpty(), "The old enclosed blocks were kept");
      helper.assertFalse((boolean) TestKit.field(frame, "valid"), "A shape with no interior passed");
      helper.succeed();
   }
   
   // Stardust is stored as a long, but placing the item read it back as an int and lost anything past the int range
   @GameTest
   public void astralGatewayKeepsLargeStardustWhenPlaced(GameTestHelper helper){
      ServerPlayer player = TestKit.player(helper);
      BlockPos pos = new BlockPos(2, 3, 1);
      BlockState state = ((ArcanaBlock) ArcanaRegistry.ASTRAL_GATEWAY).getBlock().defaultBlockState().setValue(AstralGateway.AstralGatewayBlock.STATE, GatewayState.CLOSED);
      helper.setBlock(pos, state);
      ItemStack stack = ArcanaRegistry.ASTRAL_GATEWAY.getNewItem();
      ArcanaItem.putProperty(stack, AstralGateway.STARDUST_TAG, 3_000_000_000L);
      
      state.getBlock().setPlacedBy(helper.getLevel(), helper.absolutePos(pos), state, player, stack);
      
      AstralGatewayBlockEntity gateway = (AstralGatewayBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
      helper.assertTrue(gateway.getStardust() == 3_000_000_000L, "Placed with " + gateway.getStardust() + " stardust");
      helper.getLevel().getServer().getPlayerList().remove(player);
      helper.succeed();
   }
   
   // The GUI asked a Receive Only gateway for a waystone and redstone that it can never use
   @GameTest
   @SuppressWarnings("unchecked")
   public void astralGatewayGuiShowsReceiveOnlyAsReady(GameTestHelper helper){
      ServerPlayer player = TestKit.player(helper);
      AstralGatewayBlockEntity gateway = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 1)), 1, gatewayAugments());
      TestKit.call(gateway, "validateOrFindGateway", helper.getLevel());
      helper.getLevel().setBlockAndUpdate(gateway.getBlockPos(), gateway.getBlockState().setValue(AstralGateway.AstralGatewayBlock.MODE, GatewayMode.RECEIVE_ONLY));
      
      AstralGatewayGui gui = new AstralGatewayGui(player, gateway);
      Pair<Component, Integer> info = (Pair<Component, Integer>) TestKit.call(gui, "getStateInfo");
      gui.close();
      
      helper.assertTrue(info.getFirst().getString().equals("Ready to Receive"), "The GUI shows " + info.getFirst().getString());
      helper.getLevel().getServer().getPlayerList().remove(player);
      helper.succeed();
   }
   
   // 26.4 made canBeAffected final, so lingering clouds stopped skipping the Nul Construct: Healing hurt it and Harming healed it
   @GameTest(maxTicks = 60)
   public void lingeringPotionsDoNotAffectTheNulConstruct(GameTestHelper helper){
      NulConstructEntity construct = ArcanaRegistry.NUL_CONSTRUCT_ENTITY.create(helper.getLevel(), EntitySpawnReason.COMMAND);
      Vec3 pos = helper.absoluteVec(new Vec3(4, 2, 4));
      construct.snapTo(pos.x, pos.y, pos.z, 0, 0);
      construct.setNoAi(true);
      helper.getLevel().addFreshEntity(construct);
      float constructHealth = construct.getHealth();
      // Undead too, so it shows the cloud really reached the spot
      Zombie zombie = TestKit.mob(helper, EntityTypes.ZOMBIE, 5, 2, 4);
      float zombieHealth = zombie.getHealth();
      
      AreaEffectCloud cloud = new AreaEffectCloud(helper.getLevel(), pos.x, pos.y, pos.z);
      cloud.setPotionContents(new PotionContents(Potions.HEALING));
      cloud.setRadius(3);
      cloud.setWaitTime(0);
      helper.getLevel().addFreshEntity(cloud);
      
      helper.runAfterDelay(30, () -> {
         helper.assertTrue(zombie.getHealth() < zombieHealth || zombie.isDeadOrDying(), "The cloud never reached the zombie, so this test proves nothing");
         helper.assertTrue(construct.isAlive() && construct.getHealth() == constructHealth, "A lingering Potion of Healing changed the construct's health from " + constructHealth + " to " + construct.getHealth());
         construct.discard();
         cloud.discard();
         helper.succeed();
      });
   }
   
   // Relentless Onslaught swung at getTarget() for every mob in its arc, which crashed the tick when the construct had no target
   @GameTest
   public void nulConstructOnslaughtHitsMobsInItsArc(GameTestHelper helper){
      NulConstructEntity construct = ArcanaRegistry.NUL_CONSTRUCT_ENTITY.create(helper.getLevel(), EntitySpawnReason.COMMAND);
      Vec3 pos = helper.absoluteVec(new Vec3(4, 2, 3));
      construct.snapTo(pos.x, pos.y, pos.z, 0, 0);
      helper.assertTrue(construct.getTarget() == null, "The construct already has a target, so this test proves nothing");
      Pig pig = TestKit.mob(helper, EntityTypes.PIG, 4, 2, 4);
      float before = pig.getHealth();

      Object onslaught = null;
      for(Object spell : ((Map<?, ?>) TestKit.field(construct, "spells")).values()){
         if(((Enum<?>) TestKit.field(spell, "spellType")).name().equals("RELENTLESS_ONSLAUGHT")) onslaught = spell;
      }
      helper.assertTrue(onslaught != null, "The construct has no Relentless Onslaught spell, update this test");
      TestKit.setField(onslaught, "tick", 16); // tick() counts down to 15, the swing tick
      TestKit.call(construct, "tickSpell", onslaught);

      helper.assertTrue(pig.getHealth() < before || pig.isDeadOrDying(), "Relentless Onslaught did not hit the pig in front of it");
      construct.discard();
      helper.succeed();
   }

   // The countdown after /arcana boss begin still fired after the fight was aborted or cleaned, spawned the guardians and crashed on the missing fight data
   @GameTest(maxTicks = 200)
   public void dragonFightCountdownStopsWhenFightIsGone(GameTestHelper helper){
      MinecraftServer server = helper.getLevel().getServer();
      helper.assertTrue(DataAccess.getWorld(Level.END, BossFightData.KEY).getBossFight() == null, "A boss fight is running on the test server");
      DragonBossFight.States.updateState(DragonBossFight.States.PHASE_ONE, server); // Used to throw with no fight

      CompoundTag fightData = new CompoundTag();
      fightData.putString("State", DragonBossFight.States.WAITING_ONE.name());
      DragonBossFight.resetVariables();
      DragonBossFight.tick(server, fightData); // Starts the countdown, while the fight data is already gone
      helper.runAfterDelay(110, () -> {
         Object phantoms;
         try{
            Field field = DragonBossFight.class.getDeclaredField("guardianPhantoms");
            field.setAccessible(true);
            phantoms = field.get(null);
         }catch(ReflectiveOperationException e){
            throw new RuntimeException("DragonBossFight.guardianPhantoms is gone, update this test", e);
         }finally{
            DragonBossFight.resetVariables();
         }
         helper.assertTrue(phantoms == null, "The countdown spawned guardian phantoms for a fight that no longer exists");
         helper.succeed();
      });
   }

   private static final BlockPos GATEWAY_PORTAL = new BlockPos(2, 4, 2);
   private static final BlockPos GATEWAY_POWER = new BlockPos(1, 3, 1);
   private static Map<ArcanaAugment, Integer> gatewayAugments(){
      return Map.of(ArcanaAugments.STARLIGHT_RECYCLERS, 6);
   }
   
   /** Two gateways with Starlight Recyclers 6 in separate frames. The returned one has been dialled with a redstone block next to it */
   private static AstralGatewayBlockEntity gatewayPair(GameTestHelper helper){
      AstralGatewayBlockEntity gateway = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 1)), 1, gatewayAugments());
      AstralGatewayBlockEntity other = placeGateway(helper.getLevel(), helper.absolutePos(new BlockPos(2, 3, 6)), -1, gatewayAugments());
      gateway.getInventory().setItem(0, gatewayStone(other));
      helper.setBlock(GATEWAY_POWER, Blocks.REDSTONE_BLOCK);
      assertGatewayState(helper, gateway, GatewayState.WARMUP);
      helper.assertTrue(gateway.getSyncedGateway() == other, "The gateway did not dial the other one");
      return gateway;
   }
   
   /** A gateway with a 3x3 gold frame next to it along Z (frameZ is +1 or -1), which leaves one block of portal one above and beside the gateway */
   private static AstralGatewayBlockEntity placeGateway(ServerLevel level, BlockPos pos, int frameZ, Map<ArcanaAugment, Integer> augments){
      for(int x = -1; x <= 1; x++){
         for(int y = 0; y <= 2; y++){
            if(x != 0 || y != 1) level.setBlockAndUpdate(pos.offset(x, y, frameZ), Blocks.GOLD_BLOCK.defaultBlockState());
         }
      }
      level.setBlockAndUpdate(pos, ((ArcanaBlock) ArcanaRegistry.ASTRAL_GATEWAY).getBlock().defaultBlockState()
            .setValue(AstralGateway.AstralGatewayBlock.STATE, GatewayState.CLOSED)
            .setValue(AstralGateway.AstralGatewayBlock.MODE, GatewayMode.BOTH));
      AstralGatewayBlockEntity gateway = (AstralGatewayBlockEntity) level.getBlockEntity(pos);
      gateway.initialize(new TreeMap<>(augments), "", UUID.randomUUID().toString(), 0, "", null);
      return gateway;
   }
   
   /** A gateway with a gold frame on the given side and an interior of width x height, starting one above the gateway. The width must be odd */
   private static AstralGatewayBlockEntity wideGateway(ServerLevel level, BlockPos pos, Direction side, int width, int height){
      Direction right = side.getClockWise();
      int reach = width / 2 + 1;
      for(int across = -reach; across <= reach; across++){
         for(int up = 0; up <= height + 1; up++){
            if(Math.abs(across) == reach || up == 0 || up == height + 1){
               level.setBlockAndUpdate(pos.relative(side).relative(right, across).above(up), Blocks.GOLD_BLOCK.defaultBlockState());
            }
         }
      }
      level.setBlockAndUpdate(pos, ((ArcanaBlock) ArcanaRegistry.ASTRAL_GATEWAY).getBlock().defaultBlockState()
            .setValue(AstralGateway.AstralGatewayBlock.STATE, GatewayState.CLOSED)
            .setValue(AstralGateway.AstralGatewayBlock.MODE, GatewayMode.BOTH));
      AstralGatewayBlockEntity gateway = (AstralGatewayBlockEntity) level.getBlockEntity(pos);
      gateway.initialize(new TreeMap<>(gatewayAugments()), "", UUID.randomUUID().toString(), 0, "", null);
      return gateway;
   }
   
   /** Links a gateway placed at (3, 3, 1) with a redstone block next to it */
   private static void dialWideGateway(GameTestHelper helper, AstralGatewayBlockEntity gateway, AstralGatewayBlockEntity other){
      gateway.getInventory().setItem(0, gatewayStone(other));
      helper.setBlock(new BlockPos(2, 3, 1), Blocks.REDSTONE_BLOCK);
      assertGatewayState(helper, other, GatewayState.WARMUP);
   }
   
   private static void assertArrival(GameTestHelper helper, AstralGatewayBlockEntity gateway, AstralGatewayBlockEntity other, Direction facing, Direction otherFacing, Entity entity, BlockPos entry, BlockPos cell){
      helper.getLevel().setBlockAndUpdate(gateway.getBlockPos(), gateway.getBlockState().setValue(AstralGateway.AstralGatewayBlock.HORIZONTAL_FACING, facing));
      helper.getLevel().setBlockAndUpdate(other.getBlockPos(), other.getBlockState().setValue(AstralGateway.AstralGatewayBlock.HORIZONTAL_FACING, otherFacing));
      Vec3 expected = Vec3.atBottomCenterOf(helper.absolutePos(cell));
      Vec3 actual = gateway.getPortalDestination(helper.getLevel(), entity, helper.absolutePos(entry)).position();
      helper.assertTrue(actual.equals(expected), facing + " to " + otherFacing + ": a " + entity.getType().toShortString() + " arrived at " + actual + ", expected " + expected);
   }
   
   private static ItemStack gatewayStone(AstralGatewayBlockEntity target){
      ItemStack waystone = ArcanaRegistry.WAYSTONE.getNewItem();
      Waystone.saveTarget(waystone, new Waystone.WaystoneTarget(target.getLevel().dimension(), Vec3.atCenterOf(target.getBlockPos()), 0, 0));
      Waystone.setForGateway(waystone);
      return waystone;
   }
   
   private static void assertGatewayState(GameTestHelper helper, AstralGatewayBlockEntity gateway, GatewayState state){
      GatewayState actual = gateway.getBlockState().getValue(AstralGateway.AstralGatewayBlock.STATE);
      helper.assertTrue(actual == state, "Gateway at " + gateway.getBlockPos() + " is " + actual + ", expected " + state);
   }
   
   private static boolean linked(ArcanaItem item, ArcanaItem other){
      for(ArcanaAugment augment : ArcanaAugments.getAugmentsForItem(item)){
         for(ArcanaAugment link : ArcanaAugments.getLinkedAugments(augment)){
            if(link.getArcanaItem().getId().equals(other.getId())) return true;
         }
      }
      return false;
   }
   
   private static Map<ArcanaAugment, Integer> levels(ArcanaPlayerData profile, List<ArcanaAugment> augments){
      Map<ArcanaAugment, Integer> map = new HashMap<>();
      for(ArcanaAugment augment : augments) map.put(augment, profile.getAugmentLevel(augment));
      return map;
   }
   
   private static ItemEntity spawnItem(ServerLevel level, Vec3 pos, ItemStack stack){
      ItemEntity entity = new ItemEntity(level, pos.x, pos.y, pos.z, stack, 0, 0, 0);
      level.addFreshEntity(entity);
      return entity;
   }
}
