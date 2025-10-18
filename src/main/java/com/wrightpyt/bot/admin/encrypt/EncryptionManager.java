package com.wrightpyt.bot.admin.encrypt;

import com.wrightpyt.bot.admin.client.ChatClient;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;

public class EncryptionManager {

    private ChatClient client;

    private SecretKeySpec secretKey;

    public EncryptionManager(ChatClient client) {
        this.client = client;
    }

    public boolean handshake() {
        try {
            KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("DH");
            keyPairGen.initialize(2048);

            KeyPair keyPair = keyPairGen.generateKeyPair();

            KeyAgreement keyAgreement = KeyAgreement.getInstance("DH");
            keyAgreement.init(keyPair.getPrivate());

            byte[] publicKeyEncoded = keyPair.getPublic().getEncoded();

            client.getOutput().writeInt(publicKeyEncoded.length);
            client.getOutput().write(publicKeyEncoded);

            // Client's turn

            int length = client.getInput().readInt();
            if (length <= 0) return false;

            byte[] clientKeyEncoded = new byte[length];
            client.getInput().readFully(clientKeyEncoded, 0, length);

            KeyFactory keyFactory = KeyFactory.getInstance("DH");
            X509EncodedKeySpec x509 = new X509EncodedKeySpec(clientKeyEncoded);
            PublicKey publicKey = keyFactory.generatePublic(x509);
            keyAgreement.doPhase(publicKey, true);

            byte[] sharedSecret = keyAgreement.generateSecret();
            int l = sharedSecret.length;

            client.getOutput().writeInt(l);

            secretKey = new SecretKeySpec(sharedSecret, 0, 16, "AES");

            System.out.println("Handshaking successful with client @ " + client.getAddress());
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public void sendEncryptedData(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        byte[] cipherData = cipher.doFinal(data);
        byte[] iv = cipher.getParameters().getEncoded();

        client.getOutputHandler().sendData(cipherData);
        client.getOutputHandler().sendData(iv);
    }

    public byte[] interpretEncryptedData(byte[] data, byte[] iv) throws Exception {
        AlgorithmParameters aesParams = AlgorithmParameters.getInstance("AES");
        aesParams.init(iv);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, aesParams);
        return cipher.doFinal(data);
    }
}