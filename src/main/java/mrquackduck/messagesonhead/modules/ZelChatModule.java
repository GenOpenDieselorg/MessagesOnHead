package mrquackduck.messagesonhead.modules;

import it.pino.zelchat.api.message.ChatMessage;
import it.pino.zelchat.api.message.state.MessageState;
import it.pino.zelchat.api.module.ChatModule;
import it.pino.zelchat.api.module.annotation.ChatModuleSettings;
import it.pino.zelchat.api.module.priority.ModulePriority;
import mrquackduck.messagesonhead.services.MessageStackRepository;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@ChatModuleSettings(pluginOwner = "MessagesOnHead", priority = ModulePriority.NORMAL)
public class ZelChatModule implements ChatModule {
    private final MessageStackRepository messageStackRepository;

    public ZelChatModule(MessageStackRepository messageStackRepository) {
        this.messageStackRepository = messageStackRepository;
    }

    @Override
    public void handleChatMessage(final @NotNull ChatMessage chatMessage) {
        // Pobranie stanu wiadomości
        MessageState state = chatMessage.getState();

        // Sprawdzenie, czy wiadomość jest zablokowana (anulowana)
        if (state == MessageState.CANCELLED || state == MessageState.FILTERED_CANCELLED) {
            // Wiadomość zablokowana, nic nie rób.
            return;
        }

        // Kontynuuj, jeśli wiadomość nie jest zablokowana
        Player player = chatMessage.getBukkitPlayer();

        var messageStack = messageStackRepository.getMessageStack(player);
        // Surowa wiadomość z kodami kolorów - MessageStack sam je wyrenderuje albo usunie
        messageStack.pushMessage(chatMessage.getRawMessage());
    }
}
