package com.wrightpyt.bot.admin.client;

import java.io.IOException;

public class ClientOutputHandler {

    private ChatClient client;

    public ClientOutputHandler(ChatClient client) {
        this.client = client;
    }

    public void sendData(byte[] data) throws IOException {
        client.getOutput().writeInt(data.length);
        client.getOutput().write(data);
    }

    public void sendString(String message) throws IOException {
        sendData(message.getBytes());
    }
}
