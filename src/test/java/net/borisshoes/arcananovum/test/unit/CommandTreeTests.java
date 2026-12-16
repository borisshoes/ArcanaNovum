package net.borisshoes.arcananovum.test.unit;

import com.mojang.brigadier.CommandDispatcher;
import net.borisshoes.arcananovum.callbacks.CommandRegisterCallback;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Since 26.4 the server converts the whole command tree when it starts, and stops with an error on any node that still uses
 * a Brigadier argument type, a plain requires lambda or a suggestion provider not wrapped in SuggestionProviders.serverOnly
 */
public class CommandTreeTests {
   
   @BeforeAll
   public static void bootstrap(){
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }
   
   @Test
   public void arcanaCommandTreeConvertsLikeAtServerStart(){
      CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
      CommandRegisterCallback.registerCommands(dispatcher, Commands.createValidationContext(), Commands.CommandSelection.DEDICATED);
      assertNotNull(dispatcher.getRoot().getChild("arcana"), "The arcana command was not registered");
      assertNotNull(dispatcher.getRoot().getChild("arcana").getChild("config"), "The config command was not registered");
      
      assertDoesNotThrow(() -> SuggestionBox.fromFullTree(dispatcher), "Converting the suggestion tree failed");
      assertDoesNotThrow(() -> ParseBox.fromFullTree(dispatcher), "Converting the parse tree failed");
   }
}
