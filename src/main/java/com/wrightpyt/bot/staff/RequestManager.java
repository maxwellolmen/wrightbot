package com.wrightpyt.bot.staff;

import net.dv8tion.jda.api.entities.Member;

import java.util.ArrayList;
import java.util.List;

public class RequestManager {

    private List<KickRequest> kickReqs = new ArrayList<>();
    private List<BanRequest> banReqs = new ArrayList<>();

    public void removeKickRequest(KickRequest req) {
        kickReqs.remove(req);
    }

    public void removeBanRequest(BanRequest req) {
        banReqs.remove(req);
    }

    public BanRequest getBanRequest(Member member) {
        for (BanRequest req : banReqs) {
            if (req.getMember() == member) {
                return req;
            }
        }

        return null;
    }

    public boolean hasBanRequest(Member member) {
        return getBanRequest(member) != null;
    }

    public void putBanRequest(Member member, BanRequest req) {
        banReqs.add(req);
    }

    public KickRequest getKickRequest(Member member) {
        for (KickRequest req : kickReqs) {
            if (req.getMember() == member) {
                return req;
            }
        }

        return null;
    }

    public boolean hasKickRequest(Member member) {
        return getKickRequest(member) != null;
    }

    public void putKickRequest(Member member, KickRequest req) {
        kickReqs.add(req);
    }
}
