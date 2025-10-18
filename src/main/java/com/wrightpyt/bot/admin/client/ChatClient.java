package com.wrightpyt.bot.admin.client;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.auth.AccountManager;
import com.wrightpyt.bot.admin.encrypt.EncryptionManager;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ChatClient {

    private Socket socket;

    private DataOutputStream out;
    private DataInputStream in;

    private ClientInputHandler inputHandler;
    private ClientOutputHandler outputHandler;

    private ClientState state;

    private String username = null;
    private String channel = null;

    private EncryptionManager encryption;

    private boolean auth;

    private int attempts;

    public ChatClient(Socket socket) throws Exception {
        this.socket = socket;

        System.out.println("Accepting socket from " + getAddress());

        this.out = new DataOutputStream(socket.getOutputStream());
        this.in = new DataInputStream(socket.getInputStream());

        this.inputHandler = new ClientInputHandler(this);
        this.outputHandler = new ClientOutputHandler(this);

        this.state = null;
        this.auth = false;

        this.encryption = new EncryptionManager(this);

        boolean success = encryption.handshake();

        if (!success) {
            exit();
            return;
        }

        inputHandler.start();
    }

    public void exit() {
        inputHandler.interrupt();
        WrightBot.socketManager.removeClient(this);

        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public DataOutputStream getOutput() {
        return out;
    }

    public DataInputStream getInput() {
        return in;
    }

    public ClientOutputHandler getOutputHandler() {
        return outputHandler;
    }

    public ClientState getState() {
        return state;
    }

    public String getAddress() {
        return socket.getInetAddress().getHostAddress();
    }

    public void setState(ClientState state) {
        this.state = state;
    }

    public String getUsername() {
        return username;
    }

    public String getChannel() {
        return channel;
    }

    public Socket getSocket() {
        return socket;
    }

    public void setUsername(String username) {
        this.username = username.toLowerCase();
        System.out.println("Setting the username of client @ " + getAddress() + " to \"" + username + "\"");
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public EncryptionManager getEncryption() {
        return encryption;
    }

    public int authorize(String password) {
        attempts++;

        if (attempts >= 6) {
            return 3;
        }

        int result = AccountManager.login(username, password);

        if (result == 1) {
            if (attempts >= 5) {
                return 3;
            }
        }

        if (result == 2) {
            auth = true;
        }

        return result;
    }

    public void logout() {
        auth = false;
        username = null;
    }

    public void send(InstructionType type, String data) {
        try {
            encryption.sendEncryptedData(("INST_" + type.toString()).getBytes());
            encryption.sendEncryptedData(data.getBytes());
        } catch (Exception e) {
            exit();
        }
    }

    public boolean isAuthorized() {
        return auth;
    }

    public void setAuthorized(boolean auth) {
        this.auth = auth;
    }

    public void close() throws IOException {
        socket.close();
    }
}