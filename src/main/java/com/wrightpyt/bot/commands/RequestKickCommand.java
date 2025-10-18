package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.staff.KickRequest;
import com.wrightpyt.bot.staff.RequestManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class RequestKickCommand extends Command {

    public RequestKickCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "requestkick";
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

        if (reqManager.hasKickRequest(member)) {
            event.getChannel().sendMessage("There's already an active kick request on that user. Use \"!approvekick " + member.getAsMention() + "\".").queue();
            return;
        }

        reqManager.putKickRequest(member, new KickRequest(event.getGuild(), reqManager, member, event.getMember()));
        event.getChannel().sendMessage("Opened a kick request for " + member.getAsMention() + ". Use \"!approvekick " + member.getAsMention() + "\" to approve this request.\n1 out of 2 request approvals received.").queue();
        if (event.getChannel() != WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests"))
            WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests").sendMessage(event.getMember().getAsMention()
                    + " has opened a kick request for " + member.getAsMention() + ". Use \"!approvekick " + member.getAsMention() + "\" to approve this request.").queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " requested a kick.";
    }
}
