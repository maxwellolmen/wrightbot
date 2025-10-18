package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class RoleCommand extends Command {

    @Override
    public String invoke() {
        return "role";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length == 0) {
            event.getChannel().sendMessage("Usage: !role <role>\n\nRoles: Creator, Self Titled, Regional At Best, Vessel, Blurryface, Trench, Scaled And Icy").queue();
            return;
        }

        StringBuilder builder = new StringBuilder(args[0]);

        for (int i = 1; i < args.length; i++) {
            builder.append(" ").append(args[i]);
        }

        String role = builder.toString();

        Member member = event.getMember();

        if (member.getRoles().contains(WrightBot.getRoleByName(event.getGuild(), "Admin")) && event.getMessage().getMentions().getMembers().size() > 0) {
            member = event.getGuild().getMemberById(event.getMessage().getMentions().getMembers().get(0).getId());
        }

        if (role.equalsIgnoreCase("none") || role.equalsIgnoreCase("clear")) {
            String[] names = {"Creator", "Self Titled", "Regional At Best", "Vessel", "Blurryface", "Trench", "Scaled And Icy"};

            for (String name : names) {
                event.getGuild().removeRoleFromMember(event.getMember(), WrightBot.getRoleByName(event.getGuild(), name)).queue();
            }

            event.getChannel().sendMessage("Removed all self-assigned roles from " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Creator")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Creator")).queue();
            event.getChannel().sendMessage("Creator role applied to " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Self Titled") || role.equalsIgnoreCase("Self-Titled")
                || role.equalsIgnoreCase("Selftitled")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Self Titled")).queue();
            event.getChannel().sendMessage("Self Titled role applied to " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Regional At Best") || role.equalsIgnoreCase("RAB")
                || role.equalsIgnoreCase("RegionalAtBest")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Regional At Best")).queue();
            event.getChannel().sendMessage("Regional At Best role applied to " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Vessel")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Vessel")).queue();
            event.getChannel().sendMessage("Vessel role applied to " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Blurryface") || role.equalsIgnoreCase("Blurry")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Blurryface")).queue();
            event.getChannel().sendMessage("Blurryface role applied to " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Trench")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Trench")).queue();
            event.getChannel().sendMessage("Trench role applied to " + member.getAsMention()).queue();
        } else if (role.equalsIgnoreCase("Scaled And Icy") || role.equalsIgnoreCase("SAI")
                || role.equalsIgnoreCase("ScaledAndIcy")) {
            event.getGuild().addRoleToMember(member, WrightBot.getRoleByName(event.getGuild(), "Scaled And Icy")).queue();
            event.getChannel().sendMessage("Scaled And Icy role applied to " + member.getAsMention()).queue();
        }
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " used the roles command.";
    }
}
