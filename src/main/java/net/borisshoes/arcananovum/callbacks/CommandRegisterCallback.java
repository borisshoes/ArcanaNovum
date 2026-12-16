package net.borisshoes.arcananovum.callbacks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.borisshoes.arcananovum.ArcanaCommands;
import net.borisshoes.arcananovum.ArcanaNovum;
import net.borisshoes.arcananovum.core.ArcanaItem;
import net.borisshoes.arcananovum.datastorage.ArcanaPlayerData;
import net.borisshoes.arcananovum.skins.ArcanaSkin;
import net.borisshoes.arcananovum.utils.ArcanaItemUtils;
import net.borisshoes.arcananovum.utils.ArcanaUtils;
import net.borisshoes.borislib.utils.MinecraftUtils;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

import static net.borisshoes.arcananovum.ArcanaNovum.DEV_MODE;
import static net.borisshoes.arcananovum.ArcanaNovum.MOD_ID;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.arguments.BooleanArgument.bool;
import static net.minecraft.commands.arguments.BooleanArgument.getBool;
import static net.minecraft.commands.arguments.DoubleArgument.doubleArg;
import static net.minecraft.commands.arguments.DoubleArgument.getDouble;
import static net.minecraft.commands.arguments.EntityArgument.*;
import static net.minecraft.commands.arguments.IdentifierArgument.id;
import static net.minecraft.commands.arguments.IntegerArgument.getInteger;
import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.arguments.StringArgument.*;

public class CommandRegisterCallback {
   
   public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandRegistryAccess, Commands.CommandSelection registrationEnvironment){
      dispatcher.register(literal("arcana")
            .then(literal("create").requires(arcanaPermission("create", PermissionLevel.GAMEMASTERS))
                  .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getItemSuggestions(ctx, builder)))
                        .executes(ctx -> ArcanaCommands.createItem(ctx, getString(ctx, "id")))
                        .then(argument("targets", players()).requires(arcanaPermission("create.others", PermissionLevel.GAMEMASTERS))
                              .executes(ctx -> ArcanaCommands.createItems(ctx, getString(ctx, "id"), getPlayers(ctx, "targets"))))))
            .then(literal("cache").requires(arcanaPermission("cache", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::cacheCommand))
            .then(literal("reload").requires(arcanaPermission("reload", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::reloadCommand))
            .then(literal("version").requires(arcanaPermission("version", PermissionLevel.ALL)).executes(ArcanaCommands::versionCommand))
            .then(literal("items").requires(arcanaPermission("items", PermissionLevel.ALL)).executes(ArcanaCommands::itemsCommand))
            .then(literal("help").requires(arcanaPermission("help", PermissionLevel.ALL)).executes(ArcanaCommands::openGuideBook))
            .then(literal("guide").requires(arcanaPermission("help", PermissionLevel.ALL)).executes(ArcanaCommands::openGuideBook))
            .then(literal("show").requires(arcanaPermission("show", PermissionLevel.ALL)).executes(ArcanaCommands::showItem))
            .then(literal("blocks").requires(arcanaPermission("blocks", PermissionLevel.ALL)).executes(ArcanaCommands::placedBlocks)
                  .then(argument("player", player()).requires(arcanaPermission("blocks.others", PermissionLevel.GAMEMASTERS))
                        .executes(context -> ArcanaCommands.placedBlocks(context, getPlayer(context, "player")))))
            .then(literal("uuids").requires(arcanaPermission("uuids", PermissionLevel.GAMEMASTERS))
                  .then(argument("player", player()).executes(context -> ArcanaCommands.uuidCommand(context, getPlayer(context, "player")))))
            .then(literal("infuse").requires(arcanaPermission("infuse", PermissionLevel.GAMEMASTERS))
                  .then((argument("percentage", doubleArg())
                        .executes(context -> ArcanaCommands.enhanceCommand(context, getDouble(context, "percentage"), null)))
                        .then(argument("target", player()).requires(arcanaPermission("infuse.others", PermissionLevel.GAMEMASTERS))
                              .executes(context -> ArcanaCommands.enhanceCommand(context, getDouble(context, "percentage"), getPlayer(context, "target"))))))
            .then(literal("xp").requires(arcanaPermission("xp", PermissionLevel.GAMEMASTERS))
                  .then(literal("add").requires(arcanaPermission("xp.add", PermissionLevel.GAMEMASTERS))
                        .then(argument("targets", players())
                              .then(((argument("amount", integer())
                                    .executes(context -> ArcanaCommands.xpCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), false, true)))
                                    .then(literal("points")
                                          .executes(context -> ArcanaCommands.xpCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), false, true))))
                                    .then(literal("levels")
                                          .executes(context -> ArcanaCommands.xpCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), false, false))))))
                  .then(literal("set").requires(arcanaPermission("xp.set", PermissionLevel.GAMEMASTERS))
                        .then(argument("targets", players()).then(((argument("amount", integer(0))
                              .executes(context -> ArcanaCommands.xpCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), true, true)))
                              .then(literal("points")
                                    .executes(context -> ArcanaCommands.xpCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), true, true))))
                              .then(literal("levels")
                                    .executes(context -> ArcanaCommands.xpCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), true, false))))))
                  .then(literal("query").requires(arcanaPermission("xp.query", PermissionLevel.GAMEMASTERS))
                        .then(argument("target", player())
                              .executes(context -> ArcanaCommands.xpCommandQuery(context, getPlayer(context, "target"))))))
            .then(literal("skillpoints").requires(arcanaPermission("skillpoints", PermissionLevel.GAMEMASTERS))
                  .then(literal("add").requires(arcanaPermission("skillpoints.add", PermissionLevel.GAMEMASTERS))
                        .then(argument("targets", players())
                              .then(argument("amount", integer())
                                    .executes(context -> ArcanaCommands.skillpointsCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), false)))))
                  .then(literal("set").requires(arcanaPermission("skillpoints.set", PermissionLevel.GAMEMASTERS))
                        .then(argument("targets", players()).then(argument("amount", integer())
                              .executes(context -> ArcanaCommands.skillpointsCommand(context, getPlayers(context, "targets"), getInteger(context, "amount"), true)))))
                  .then(literal("query").requires(arcanaPermission("skillpoints.query", PermissionLevel.GAMEMASTERS))
                        .then(argument("target", player())
                              .executes(context -> ArcanaCommands.skillpointsCommandQuery(context, getPlayer(context, "target"))))))
            .then(literal("achievement").requires(arcanaPermission("achievement", PermissionLevel.GAMEMASTERS))
                  .then(literal("grant").requires(arcanaPermission("achievement.grant", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getAchievementSuggestions(ctx, builder)))
                              .then(argument("targets", players())
                                    .executes(context -> ArcanaCommands.setAchievement(context, getString(context, "id"), true, getPlayers(context, "targets"))))))
                  .then(literal("revoke").requires(arcanaPermission("achievement.revoke", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getAchievementSuggestions(ctx, builder)))
                              .then(argument("targets", players())
                                    .executes(context -> ArcanaCommands.setAchievement(context, getString(context, "id"), false, getPlayers(context, "targets"))))))
                  .then(literal("query").requires(arcanaPermission("achievement.query", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getAchievementSuggestions(ctx, builder)))
                              .then(argument("target", player())
                                    .executes(context -> ArcanaCommands.getAchievement(context, getString(context, "id"), getPlayer(context, "target")))))))
            .then(literal("research").requires(arcanaPermission("research", PermissionLevel.GAMEMASTERS))
                  .then(literal("grant").requires(arcanaPermission("research.grant", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getResearchSuggestions(ctx, builder)))
                              .then(argument("targets", players())
                                    .executes(context -> ArcanaCommands.setResearch(context, getString(context, "id"), true, getPlayers(context, "targets"))))))
                  .then(literal("revoke").requires(arcanaPermission("research.revoke", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getResearchSuggestions(ctx, builder)))
                              .then(argument("targets", players())
                                    .executes(context -> ArcanaCommands.setResearch(context, getString(context, "id"), false, getPlayers(context, "targets"))))))
                  .then(literal("query").requires(arcanaPermission("research.query", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getResearchSuggestions(ctx, builder)))
                              .then(argument("target", player())
                                    .executes(context -> ArcanaCommands.getResearch(context, getString(context, "id"), getPlayer(context, "target")))))))
            .then(literal("augment").requires(arcanaPermission("augment", PermissionLevel.GAMEMASTERS))
                  .then(literal("apply").requires(arcanaPermission("augment.apply", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getAugmentSuggestions(ctx, builder)))
                              .then((argument("level", integer())
                                    .executes(context -> ArcanaCommands.applyAugment(context, getString(context, "id"), getInteger(context, "level"), null)))
                                    .then(argument("target", player()).requires(arcanaPermission("augment.apply.others", PermissionLevel.GAMEMASTERS))
                                          .executes(context -> ArcanaCommands.applyAugment(context, getString(context, "id"), getInteger(context, "level"), getPlayer(context, "target")))))))
                  .then(literal("setlevel").requires(arcanaPermission("augment.setlevel", PermissionLevel.GAMEMASTERS))
                        .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getAugmentSuggestions(ctx, builder)))
                              .then((argument("level", integer())
                                    .executes(context -> ArcanaCommands.setAugment(context, getString(context, "id"), getInteger(context, "level"), null)))
                                    .then(argument("target", player()).requires(arcanaPermission("augment.setlevel.others", PermissionLevel.GAMEMASTERS))
                                          .executes(context -> ArcanaCommands.setAugment(context, getString(context, "id"), getInteger(context, "level"), getPlayer(context, "target"))))))))
            .then(literal("changeCrafter").requires(arcanaPermission("changecrafter", PermissionLevel.GAMEMASTERS))
                  .then(argument("username", word()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> MinecraftUtils.getPlayerSuggestions(ctx, builder)))
                        .then(literal("crafted").executes(context -> ArcanaCommands.changeCrafter(context, getString(context, "username"), 0)))
                        .then(literal("synthesized").executes(context -> ArcanaCommands.changeCrafter(context, getString(context, "username"), 1)))
                        .then(literal("earned").executes(context -> ArcanaCommands.changeCrafter(context, getString(context, "username"), 3)))
                        .then(literal("found").executes(context -> ArcanaCommands.changeCrafter(context, getString(context, "username"), 2)))))
            .then(literal("changeSkin").requires(arcanaPermission("changeskin", PermissionLevel.GAMEMASTERS))
                  .then(argument("skin", id()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getSkinSuggestions(ctx, builder)))
                        .executes(context -> ArcanaCommands.changeSkin(context, String.valueOf(IdentifierArgument.getId(context, "skin"))))))
            .then(literal("setSkinPreference").requires(arcanaPermission("setskinpreference", PermissionLevel.ALL))
                  .then(argument("item", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getSkinnedItemSuggestions(ctx, builder)))
                        .then(argument("skin", id()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getPreferenceSkinSuggestions(ctx, builder)))
                              .executes(context -> ArcanaCommands.setSkinPreference(context, getString(context, "item"), String.valueOf(IdentifierArgument.getId(context, "skin")))))))
            .then(literal("fetchSkins").requires(arcanaPermission("fetchskins", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::fetchSkins))
            .then(literal("boss").requires(arcanaPermission("boss", PermissionLevel.ALL))
                  .then(literal("start").requires(arcanaPermission("boss.start", PermissionLevel.GAMEMASTERS))
                        .then(literal("dragon").executes(ArcanaCommands::startDragonBoss)))
                  .then(literal("resetAbilities").requires(arcanaPermission("boss.resetabilities", PermissionLevel.GAMEMASTERS))
                        .then(argument("doAbility", bool()).executes(context -> ArcanaCommands.bossResetAbilities(context, getBool(context, "doAbility")))))
                  .then(literal("forceLairAction").requires(arcanaPermission("boss.forcelairaction", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::bossForceLairAction))
                  .then(literal("abort").requires(arcanaPermission("boss.abort", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::abortBoss))
                  .then(literal("clean").requires(arcanaPermission("boss.clean", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::cleanBoss))
                  .then(literal("status").requires(arcanaPermission("boss.status", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::bossStatus))
                  .then(literal("forcePlayerCount").requires(arcanaPermission("boss.forceplayercount", PermissionLevel.GAMEMASTERS))
                        .then(argument("players", integer()).executes(ctx -> ArcanaCommands.bossForcePlayerCount(ctx, getInteger(ctx, "players")))))
                  .then(literal("announce").requires(arcanaPermission("boss.announce", PermissionLevel.GAMEMASTERS))
                        .then(argument("time", MessageArgument.message()).executes(ctx -> ArcanaCommands.announceBoss(ctx, MessageArgument.getMessage(ctx, "time").getString()))))
                  .then(literal("begin").requires(arcanaPermission("boss.begin", PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::beginBoss))
                  .then(literal("teleport").requires(arcanaPermission("boss.teleport", PermissionLevel.ALL))
                        .executes(context -> ArcanaCommands.bossTeleport(context, context.getSource().getPlayer(), false))
                        .then(argument("player", player()).requires(arcanaPermission("boss.teleport.others", PermissionLevel.GAMEMASTERS))
                              .executes(context -> ArcanaCommands.bossTeleport(context, getPlayer(context, "player"), false)))
                        .then(literal("all").requires(arcanaPermission("boss.teleport.all", PermissionLevel.GAMEMASTERS))
                              .executes(context -> ArcanaCommands.bossTeleport(context, context.getSource().getPlayer(), true)))))
            .then(literal("specialEvent").requires(arcanaPermission("specialevent", PermissionLevel.ALL))
                  .then(literal("check").requires(arcanaPermission("specialevent.check", PermissionLevel.GAMEMASTERS))
                        .then(argument("player", player())
                              .executes(context -> ArcanaCommands.checkSpecialEventConditions(context, getPlayer(context, "player")))))
                  .then(literal("trigger")
                        .then(argument("players", players())
                              .then(literal("gaialtus").requires(arcanaPermission("specialevent.trigger.gaialtus", PermissionLevel.GAMEMASTERS))
                                    .executes(context -> ArcanaCommands.forceGaialtusEvent(context, getPlayers(context, "players"))))
                              .then(literal("ceptyus").requires(arcanaPermission("specialevent.trigger.ceptyus", PermissionLevel.GAMEMASTERS))
                                    .executes(context -> ArcanaCommands.forceCeptyusEvent(context, getPlayers(context, "players"))))
                              .then(literal("zeraiya").requires(arcanaPermission("specialevent.trigger.zeraiya", PermissionLevel.GAMEMASTERS))
                                    .executes(context -> ArcanaCommands.forceZeraiyaEvent(context, getPlayers(context, "players"))))))
                  .then(literal("action").requires(arcanaPermission("specialevent.action", PermissionLevel.ALL))
                        .then(argument("choice", greedyString())
                              .executes(context -> ArcanaCommands.specialEventCommand(context, getString(context, "choice"))))))
      );
      
      dispatcher.register(ArcanaNovum.CONFIG.generateCommand("arcana", "config"));
      
      if(DEV_MODE){
         dispatcher.register(literal("arcana")
               .then(literal("test").requires(arcanaPermission(PermissionLevel.GAMEMASTERS))
                     .executes(ArcanaCommands::testCommand)
                     .then(argument("num", integer())
                           .executes(ctx -> ArcanaCommands.testCommand(ctx, getInteger(ctx, "num")))))
               .then(literal("getbookdata").requires(arcanaPermission(PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::getBookData))
               .then(literal("getitemdata").requires(arcanaPermission(PermissionLevel.GAMEMASTERS))
                     .then(argument("name", string()).executes(ctx -> ArcanaCommands.getItemData(ctx, getString(ctx, "name")))))
               .then(literal("makerecipe").requires(arcanaPermission(PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::makeCraftingRecipe))
               .then(literal("wikiexport").requires(arcanaPermission(PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::wikiExport))
               .then(literal("loaditemdata").requires(arcanaPermission(PermissionLevel.GAMEMASTERS))
                     .then(argument("id", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> ArcanaCommands.getItemSuggestions(ctx, builder)))
                           .executes(ctx -> ArcanaCommands.loadItemData(ctx, getString(ctx, "id")))))
               .then(literal("boss")
                     .then(literal("test").requires(arcanaPermission(PermissionLevel.GAMEMASTERS)).executes(ArcanaCommands::testBoss)))
               .then(literal("item").requires(arcanaPermission(PermissionLevel.GAMEMASTERS))
                     .then(literal("name")
                           .then(literal("set")
                                 .then(argument("name", greedyString()).executes(ctx -> ArcanaCommands.setItemName(ctx, getString(ctx, "name")))))
                           .then(literal("get").executes(ArcanaCommands::getItemName)))
                     .then(literal("lore")
                           .then(literal("set")
                                 .then(argument("index", integer(0))
                                       .then(argument("lore", greedyString()).executes(ctx -> ArcanaCommands.setItemLore(ctx, getInteger(ctx, "index"), getString(ctx, "lore"))))))
                           .then(literal("get")
                                 .then(argument("index", integer(0)).executes(ctx -> ArcanaCommands.getItemLore(ctx, getInteger(ctx, "index")))))
                           .then(literal("remove")
                                 .then(argument("index", integer(0)).executes(ctx -> ArcanaCommands.removeItemLore(ctx, getInteger(ctx, "index")))))
                           .then(literal("add")
                                 .then(argument("lore", greedyString()).executes(ctx -> ArcanaCommands.setItemLore(ctx, -1, getString(ctx, "lore")))))))
         );
      }
   }
   
   private static CompletableFuture<Suggestions> getSkinSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder){
      if(!(context.getSource().entity() instanceof ServerPlayer player)) return builder.buildFuture();
      
      ArcanaItem arcanaItem = ArcanaItemUtils.identifyItem(player.getMainHandItem());
      Set<String> suggestions = new HashSet<>();
      suggestions.add("none");
      if(arcanaItem != null){
         ArcanaPlayerData data = ArcanaNovum.data(player);
         for(ArcanaSkin skin : ArcanaSkin.getAllSkinsForItem(arcanaItem)){
            if(data.hasSkin(skin)){
               suggestions.add(skin.getSerializedName());
            }
         }
      }
      
      String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
      for(String suggestion : suggestions){
         if(suggestion.toLowerCase(Locale.ROOT).contains(remaining)){
            builder.suggest(suggestion);
         }
      }
      return builder.buildFuture();
   }
   
   private static CompletableFuture<Suggestions> getSkinnedItemSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder){
      if(!(context.getSource().entity() instanceof ServerPlayer player)) return builder.buildFuture();

      Set<String> suggestions = new TreeSet<>();
      for(ArcanaSkin skin : ArcanaNovum.data(player).getAllSkins()){
         suggestions.add(skin.getArcanaItem().getId());
      }

      String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
      for(String suggestion : suggestions){
         if(suggestion.contains(remaining)){
            builder.suggest(suggestion);
         }
      }
      return builder.buildFuture();
   }

   private static CompletableFuture<Suggestions> getPreferenceSkinSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder){
      if(!(context.getSource().entity() instanceof ServerPlayer player)) return builder.buildFuture();

      ArcanaItem arcanaItem = ArcanaItemUtils.getItemFromId(getString(context, "item"));
      Set<String> suggestions = new TreeSet<>();
      suggestions.add("none");
      if(arcanaItem != null){
         for(ArcanaSkin skin : ArcanaNovum.data(player).getSkinsForItem(arcanaItem)){
            suggestions.add(skin.getSerializedName());
         }
      }

      String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
      for(String suggestion : suggestions){
         if(suggestion.toLowerCase(Locale.ROOT).contains(remaining)){
            builder.suggest(suggestion);
         }
      }
      return builder.buildFuture();
   }

   private static boolean isSourceGodAccount(PermissionContext context){
      return context.get(PermissionContext.ENTITY) instanceof ServerPlayer player && ArcanaUtils.isGodAccount(player.getUUID());
   }
   
   private static Predicate<CommandSourceStack> arcanaPermission(String permission, PermissionLevel level){
      Identifier node = Identifier.fromNamespaceAndPath(MOD_ID, permission);
      return PermissionPredicates.custom(context -> isSourceGodAccount(context) || context.checkPermission(node, level), false);
   }
   
   private static Predicate<CommandSourceStack> arcanaPermission(PermissionLevel level){
      return PermissionPredicates.custom(context -> isSourceGodAccount(context) || context.permissionLevel().isEqualOrHigherThan(level), false);
   }
}
