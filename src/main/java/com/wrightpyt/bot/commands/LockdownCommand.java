package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.PermissionOverride;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;

public class LockdownCommand extends Command {

    public LockdownCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "lockdown";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        Role role = WrightBot.getRoleByName(event.getGuild(), "Member");

        PermissionOverride override = event.getChannel().asTextChannel().getPermissionOverride(role);

        if (override == null) {
            event.getChannel().sendMessage("Created member permission override; run the command again if you'd like to continue.").queue();
            event.getChannel().asTextChannel().upsertPermissionOverride(role).queue();
            return;
        }

        if (override.getAllowed().contains(Permission.MESSAGE_SEND)) {
            override.getManager().deny(Permission.MESSAGE_SEND).queue();
            WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.RED, null, "Channel is now locked. Only staff have the ability to write messages.", null);
        } else {
            override.getManager().grant(Permission.MESSAGE_SEND).queue();
            WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.GREEN, null, "Channel is now unlocked. All members may write messages", null);
        }
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " toggled channel locking.";
    }
}
