package com.wrightpyt.bot.admin;

import com.wrightpyt.bot.admin.client.ChatClient;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class SocketHandler extends Thread {

    private int port;
    private ServerSocket serverSocket;

    private SocketManager socketManager;

    public SocketHandler(int port, SocketManager socketManager) throws Exception {
        this.port = port;

        this.socketManager = socketManager;

        init();
    }

    public void init() throws IOException {
        serverSocket = new ServerSocket(port);
    }

    public void maintain() {
        if (serverSocket.isClosed()) {
            try {
                init();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    public void close() throws IOException {
        interrupt();
        serverSocket.close();
        socketManager.close();
    }

    @Override
    public void run() {
        while (true) try {
            maintain();

            Socket clientSocket = serverSocket.accept();
            ChatClient client = null;
            try {
                client = new ChatClient(clientSocket);
            } catch (Exception e) {
                e.printStackTrace();
            }

            socketManager.addClient(client);
        } catch (IOException e) {
            System.out.println("Socket handler stopped.");
        }
    }
}
