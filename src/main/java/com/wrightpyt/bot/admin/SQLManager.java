package com.wrightpyt.bot.admin;

import com.wrightpyt.bot.Warning;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class SQLManager {

    public static Connection connection;

    public static void openConnection() throws SQLException {
        String password;
        try (BufferedReader keyReader = new BufferedReader(new FileReader("/opt/wb/sql-password.txt"))) {
            password = keyReader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("COULD NOT FIND SQL PASSWORD FILE! EXITING!");
            System.exit(0);
            return;
        }

        connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/wrightbot?autoReconnect=true", "root", password);
    }

    public static void start() throws SQLException {
        openConnection();

        Statement st = connection.createStatement();

        st.execute("CREATE TABLE IF NOT EXISTS hashes (username varchar(32), hash varchar(10000), salt varchar(64));");
        st.execute("CREATE TABLE IF NOT EXISTS scores (id varchar(100), score int(16));");
        st.execute("CREATE TABLE IF NOT EXISTS messages (id varchar(100), author varchar(500), message varchar(10000));");
        st.execute("CREATE TABLE IF NOT EXISTS stringsettings (id varchar(32), setting varchar(500));");
        st.execute("CREATE TABLE IF NOT EXISTS warns (playerid varchar(100) NOT NULL, warnerid varchar(100) NOT NULL, reason varchar(1000) NOT NULL, stamp timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, id int(11) NOT NULL, status varchar(100));");

        st.close();
    }

    public static void close() throws SQLException {
        connection.close();
    }

    public static String loadValue(String username, String value) throws SQLException {
        if (connection.isClosed()) {
            openConnection();
        }

        PreparedStatement pst = connection.prepareStatement("SELECT * FROM hashes WHERE username=?;");
        pst.setString(1, username.toLowerCase());

        ResultSet rs = pst.executeQuery();

        String hash = null;
        if (rs.next()) {
            hash = rs.getString(value);
        }

        rs.close();

        return hash;
    }

    public static String loadHash(String username) throws SQLException {
        return loadValue(username.toLowerCase(), "hash");
    }

    public static String loadSalt(String username) throws SQLException {
        return loadValue(username.toLowerCase(), "salt");
    }

    public static int loadScore(String id) throws SQLException {
        if (connection.isClosed()) {
            openConnection();
        }

        PreparedStatement pst = connection.prepareStatement("SELECT * FROM scores WHERE id=?;");
        pst.setString(1, id);

        ResultSet rs = pst.executeQuery();

        int score;
        if (rs.next()) {
            score = rs.getInt("score");
        } else {
            return 0;
        }

        rs.close();
        pst.close();

        return score;
    }

    public static void insertScore(String id) throws SQLException {
        if (connection.isClosed()) {
            openConnection();
        }

        PreparedStatement pst = connection.prepareStatement("DELETE FROM scores WHERE id='" + id + "';");
        pst.execute();
        pst.close();

        pst = connection.prepareStatement("INSERT INTO scores (id, score) VALUES (?, ?);");
        pst.setString(1, id);
        pst.setInt(2, 1);
        pst.execute();
        pst.close();
    }

    public static void setScore(String id, int score) throws SQLException {
        if (connection.isClosed()) {
            openConnection();
        }

        PreparedStatement pst = connection.prepareStatement("UPDATE scores SET score=? WHERE id=?;");
        pst.setInt(1, score);
        pst.setString(2, id);
        pst.execute();
        pst.close();
    }

    public static void addScore(String id) throws SQLException {
        int score = loadScore(id);

        if (score == 0)
            insertScore(id);
        else
            setScore(id, score + 1);
    }

    public static void delete(String username) throws SQLException {
        if (connection.isClosed()) {
            openConnection();
        }

        PreparedStatement pst = connection.prepareStatement("DELETE FROM hashes WHERE username=?;");
        pst.setString(1, username.toLowerCase());
        pst.execute();
        pst.close();
    }

    public static void save(String username, String hash, String salt) throws SQLException {
        if (connection.isClosed()) {
            openConnection();
        }

        PreparedStatement pst = connection.prepareStatement("DELETE FROM hashes WHERE username=?;");
        pst.setString(1, username.toLowerCase());
        pst.execute();
        pst.close();

        pst = connection.prepareStatement("INSERT INTO hashes (username, hash, salt) VALUES (?, ?, ?);");
        pst.setString(1, username.toLowerCase());
        pst.setString(2, hash);
        pst.setString(3, salt);
        pst.execute();
        pst.close();
    }

    public static void deleteScorecard(String playerId) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement statement = connection.prepareStatement("DELETE FROM scores WHERE id=?");
            statement.setString(1, playerId);

            statement.execute();

            statement.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<String> getRankedList(Guild guild) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement statement = connection.prepareStatement("SELECT * FROM scores ORDER BY score DESC;");
            ResultSet result = statement.executeQuery();

            ArrayList<String> list = new ArrayList<>();

            while (result.next()) {
                String userId = result.getString("id");
                Member member = guild.retrieveMemberById(Long.parseLong(userId)).complete();

                if (member == null) {
                    deleteScorecard(userId);
                    continue;
                }

                if (!member.getUser().getId().equals("331857550649851905")) {
                    list.add(userId);
                }
            }

            return list;
        } catch (SQLException e) {
            e.printStackTrace();
        }


        return null;
    }

    public static void logMessage(Message message) {
        logMessage(message.getId(), message.getAuthor().getName() + "#" + message.getAuthor().getDiscriminator(), message.getContentDisplay());
    }

    public static void logMessage(String id, String author, String message) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            Statement st = connection.createStatement();
            st.execute("DELETE FROM messages WHERE id='" + id + "';");
            st.close();

            PreparedStatement pst = connection.prepareStatement("INSERT INTO messages (id, author, message) VALUES (?, ?, ?);");
            pst.setString(1, id);
            pst.setString(2, author);
            pst.setString(3, message);
            pst.execute();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static String getMessage(String id) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement pst = connection.prepareStatement("SELECT message FROM messages WHERE id='" + id + "';");

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String message = rs.getString("message");
                rs.close();
                return message;
            } else {
                rs.close();
                return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static String getAuthor(String id) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement pst = connection.prepareStatement("SELECT author FROM messages WHERE id='" + id + "';");

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String author = rs.getString("author");
                rs.close();
                return author;
            } else {
                rs.close();
                return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static String getStringSetting(String id) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement pst = connection.prepareStatement("SELECT setting FROM stringsettings WHERE id='" + id + "';");

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String setting = rs.getString("setting");
                rs.close();
                return setting;
            } else {
                rs.close();
                return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void saveStringSetting(String id, String setting) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            Statement st = connection.createStatement();
            st.execute("DELETE FROM stringsettings WHERE id='" + id + "';");
            st.close();

            if (setting != null) {
                PreparedStatement pst = connection.prepareStatement("INSERT INTO stringsettings (id, setting) VALUES (?, ?);");
                pst.setString(1, id);
                pst.setString(2, setting);
                pst.execute();
                pst.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void logWarning(Warning warning) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement statement = connection.prepareStatement("INSERT INTO warns (playerId, warnerId, reason, stamp, id, status) VALUES (?, ?, ?, ?, ?, ?);");
            statement.setString(1, warning.getPlayerId());
            statement.setString(2, warning.getWarnerId());
            statement.setString(3, warning.getReason());
            statement.setTimestamp(4, warning.getTimestamp());
            statement.setInt(5, warning.getId());
            statement.setString(6, warning.getStatus());

            statement.execute();

            statement.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Warning> getWarnings(String playerId) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement statement = connection.prepareStatement("SELECT * FROM warns WHERE playerId=?;");
            statement.setString(1, playerId);

            ResultSet result = statement.executeQuery();

            if (!result.next()) {
                return new ArrayList<>();
            }

            ArrayList<Warning> warnings = new ArrayList<>();

            do {
                String warnerId = result.getString("warnerid");
                String reason = result.getString("reason");
                Timestamp timestamp = result.getTimestamp("stamp");
                int id = result.getInt("id");
                String status = result.getString("status");

                warnings.add(new Warning(playerId, warnerId, reason, timestamp, id, status));
            } while (result.next());

            result.close();
            statement.close();

            return warnings;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static ArrayList<Warning> getActiveWarnings(String playerId) {
        try {
            if (connection.isClosed()) {
                openConnection();
            }

            PreparedStatement statement = connection.prepareStatement("SELECT * FROM warns WHERE playerId=? AND status='ACTIVE';");
            statement.setString(1, playerId);

            ResultSet result = statement.executeQuery();

            if (!result.next()) {
                return new ArrayList<>();
            }

            ArrayList<Warning> warnings = new ArrayList<>();

            do {
                String warnerId = result.getString("warnerid");
                String reason = result.getString("reason");
                Timestamp timestamp = result.getTimestamp("stamp");
                int id = result.getInt("id");

                warnings.add(new Warning(playerId, warnerId, reason, timestamp, id, "ACTIVE"));
            } while (result.next());

            result.close();
            statement.close();

            return warnings;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static boolean redactWarning(String playerId, int id) {
        boolean success = false;

        try {
            if (connection.isClosed()) {
                openConnection();
            }

            Statement st = connection.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM warns WHERE id='" + id + "' AND playerId='" + playerId + "' AND status='ACTIVE';");

            if (rs.next()) {
                st.execute("UPDATE warns SET status='REDACTED' WHERE playerId='" + playerId + "' AND id='" + rs.getInt("id") + "';");
                success = true;
            }

            rs.close();
            st.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return success;
    }
}
