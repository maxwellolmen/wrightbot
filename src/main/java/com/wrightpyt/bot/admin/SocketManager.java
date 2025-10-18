package com.wrightpyt.bot.admin;


import com.wrightpyt.bot.admin.client.ChatClient;
import com.wrightpyt.bot.admin.client.InstructionType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SocketManager {

    private List<ChatClient> clientPool;

    public SocketManager() {
        clientPool = new ArrayList<>();
    }

    public void addClient(ChatClient client) {
        clientPool.add(client);
    }

    public void removeClient(ChatClient client) {
        if (!client.getSocket().isClosed()) {
            try {
                client.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        clientPool.remove(client);
    }

    public void removeUser(String username) {
        List<ChatClient> toRemove = new ArrayList<>();

        for (ChatClient client : clientPool) {
            if (client.getUsername() != null && client.getUsername().equalsIgnoreCase(username)) {
                toRemove.add(client);
            }
        }

        for (ChatClient client : toRemove) {
            removeClient(client);
        }
    }

    public void close() throws IOException {
        for (ChatClient client : clientPool) {
            client.close();
        }
    }
}