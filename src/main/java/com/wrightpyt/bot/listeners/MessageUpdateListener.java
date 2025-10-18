package com.wrightpyt.bot.listeners;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;

public class MessageUpdateListener extends ListenerAdapter {

    @Override
    public void onMessageDelete(MessageDeleteEvent event) {
        if (SQLManager.getMessage(event.getMessageId()) == null/* || event.getTextChannel().getName().equals("message-updates")*/) {
            return;
        }

        String botName = WrightBot.jda.getSelfUser().getName() + "#" + WrightBot.jda.getSelfUser().getDiscriminator();
        String message = SQLManager.getMessage(event.getMessageId());
        String author = SQLManager.getAuthor(event.getMessageId());

        if (author.equals(botName)) {
            return;
        }

        WrightBot.sendEmbed(WrightBot.getTextChannelByName(event.getGuild(), "message-updates"), Color.decode("#FCE300"), "A message by @" + author + " has been deleted.",
                "Message: " + message, null);
    }

    @Override
    public void onMessageUpdate(MessageUpdateEvent event) {
        if (SQLManager.getMessage(event.getMessageId()) == null) {
            return;
        }

        // Message message = MessageUpdateListener.messageMap.get(event.getMessageId());
        String botName = WrightBot.jda.getSelfUser().getName() + "#" + WrightBot.jda.getSelfUser().getDiscriminator();
        String message = SQLManager.getMessage(event.getMessageId());
        String author = SQLManager.getAuthor(event.getMessageId());

        if (author.equals(botName)) {
            return;
        }

        WrightBot.sendEmbed(WrightBot.getTextChannelByName(event.getGuild(), "message-updates"), Color.decode("#FCE300"), "A message by @" + author + " has been edited.",
                "Original Message: " + message + "\n" + "Edited Message: " + event.getMessage().getContentDisplay(), null);

        SQLManager.logMessage(event.getMessageId(), author, event.getMessage().getContentDisplay());
    }
}