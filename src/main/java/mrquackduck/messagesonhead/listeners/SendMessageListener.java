package mrquackduck.messagesonhead.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import mrquackduck.messagesonhead.services.MessageStackRepository;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class SendMessageListener implements Listener {
    private final MessageStackRepository messageStackRepository;

    public SendMessageListener(MessageStackRepository messageStackRepository) {
        this.messageStackRepository = messageStackRepository;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMessageSent(AsyncChatEvent event) {
        Player player = event.getPlayer();

        var messageStack = messageStackRepository.getMessageStack(player);

        var plainMessage = PlainTextComponentSerializer.plainText().serialize(event.message());
        messageStack.pushMessage(plainMessage);
    }
}
