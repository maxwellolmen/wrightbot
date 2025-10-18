package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.staff.BanRequest;
import com.wrightpyt.bot.staff.RequestManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class VetoBanCommand extends Command {

    public VetoBanCommand() {
        super("Owner");
    }

    @Override
    public String invoke() {
        return "vetoban";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("You have to mention somebody.").queue();
            return;
        }

        Member member = event.getMessage().getMentions().getMembers().get(0);
        String id = event.getGuild().getId();

        if (member.getRoles().contains(WrightBot.getRoleByName(event.getGuild(), "Staff"))) {
            event.getChannel().sendMessage("You can't open a request on a staff member.").queue();
            return;
        }

        if (!WrightBot.reqManagers.containsKey(id)) {
            WrightBot.reqManagers.put(id, new RequestManager());
        }

        RequestManager reqManager = WrightBot.reqManagers.get(id);

        if (!reqManager.hasBanRequest(member)) {
            event.getChannel().sendMessage("There isn't an active ban request on that user. Use !requestban " + member.getAsMention() + ".").queue();
            return;
        }

        BanRequest req = reqManager.getBanRequest(member);
        req.veto();
        event.getChannel().sendMessage("Veto'd " + req.getRequester().getAsMention() + "'s ban request on " + req.getMember().getAsMention()).queue();
        if (event.getChannel() != WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests"))
            WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests").sendMessage(event.getMember().getAsMention()
                    + " veto'd a ban request for " + member.getAsMention() + ".").queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " veto'd a ban.";
    }
}
