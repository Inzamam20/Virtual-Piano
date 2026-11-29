package com.example.virtualpiano;

import java.io.File;
import java.sql.*;

/**
 * All database access for the app.
 *
 * Uses SQLite: the whole database is a single file (see {@link mySettings#databasePath}),
 * so no database server has to be installed. The file and its tables are created
 * automatically the first time the app talks to the database.
 */
public class SQL {

    private static boolean schemaReady = false;

    private static Connection connect() throws SQLException {
        File dbFile = new File(mySettings.databasePath);
        File parent = dbFile.getParentFile();
        if (parent != null) parent.mkdirs();

        Connection con = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
        if (!schemaReady) {
            createSchema(con);
            schemaReady = true;
        }
        return con;
    }

    /** Creates the tables (same columns and order as the old MySQL schema) and seeds the game songs. */
    private static void createSchema(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("create table if not exists virtualpiano (" +
                    "username text not null primary key, password text, lastlogin date, streak integer, darkmode integer)");
            st.executeUpdate("create table if not exists piano_settings (" +
                    "username text, button integer, code integer)");
            st.executeUpdate("create table if not exists game (" +
                    "id integer not null primary key, sequence text, name text)");
            st.executeUpdate("create table if not exists scores (" +
                    "game_id integer, score integer, username text)");
            st.executeUpdate("create table if not exists messages (" +
                    "username text, text text, sent timestamp default current_timestamp)");

            try (ResultSet rs = st.executeQuery("select count(*) from game")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate("insert into game values " +
                            "(1, 'etyy yuii iouu ytty etyy yuii iouu yty etyy yioo opPP popy', 'He is a Pirate (Demo)')," +
                            "(2, 'Ipsd s iooip psdfds pooioopi ipsd s iopoip psdfiopoiiiooii iiooii', 'See You Again')," +
                            "(3, 'tyt sao uyuyt', '14th')");
                }
            }
        }
    }

    private static void logError(SQLException e) {
        System.out.println(" Error while accessing the database. Exception code : " + e);
    }

    public static String EncryptDecrypt(String inp)
    {
        String key = "HUNDRED";
        StringBuilder ret = new StringBuilder();
        for(int i = 0 ; i < inp.length() ; i++)
        {
            ret.append((char) (inp.charAt(i) ^ key.charAt(i % key.length())));
        }
        return ret.toString();
    }

    public static boolean CheckUsernameAvailability(String UsernameToCheck)
    {
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from virtualpiano where username = ?")) {
            pStmt.setString(1, UsernameToCheck);
            try (ResultSet rs = pStmt.executeQuery()) {
                return !rs.next();
            }
        } catch (SQLException e) {
            logError(e);
        }
        return false;
    }

    public static void addUser(String UsernameToAdd, String PasswordToAdd)
    {
        try (Connection con = connect()) {
            try (PreparedStatement pStmt = con.prepareStatement("insert into virtualpiano values (?, ?, ?, ?, ?)")) {
                pStmt.setString(1, UsernameToAdd);
                pStmt.setString(2, EncryptDecrypt(PasswordToAdd));
                // setting the login date as day before and streak as 0 initially to avoid extra case handling
                pStmt.setDate(3, Date.valueOf(java.time.LocalDate.now().minusDays(1)));
                pStmt.setInt(4, 0);
                pStmt.setInt(5, 0);
                pStmt.executeUpdate();
            }

            // saving the default key bindings
            mySettings.revertKeysToDefault();
            insertKeybinds(con, UsernameToAdd);
        } catch (SQLException e) {
            logError(e);
        }
    }

    public static boolean checkPassword(String usernameToCheck, String passwordGiven)
    {
        String acquiredPass = "";
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from virtualpiano where username = ?")) {
            pStmt.setString(1, usernameToCheck);
            try (ResultSet rs = pStmt.executeQuery()) {
                while (rs.next())
                    acquiredPass = rs.getString(2);
            }
        } catch (SQLException e) {
            logError(e);
        }
        return passwordGiven.equals(EncryptDecrypt(acquiredPass));
    }

    public static void loadKeybinds(String User)
    {
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from piano_settings where username = ?")) {
            pStmt.setString(1, User);
            try (ResultSet rs = pStmt.executeQuery()) {
                while (rs.next()) {
                    int buttonSaved = rs.getInt(2);
                    int codeSaved = rs.getInt(3);
                    mySettings.buttonToCode[buttonSaved] = codeSaved;
                    mySettings.codeToButton[codeSaved] = buttonSaved;
                }
            }
        } catch (SQLException e) {
            logError(e);
        }
    }

    private static void insertKeybinds(Connection con, String User) throws SQLException {
        try (PreparedStatement pStmt = con.prepareStatement("insert into piano_settings values(?, ?, ?)")) {
            for (int i = 1; i <= 61; i++) {
                pStmt.setString(1, User);
                pStmt.setInt(2, i);
                pStmt.setInt(3, mySettings.buttonToCode[i]);
                pStmt.executeUpdate();
            }
        }
    }

    public static void saveKeybinds(String User)
    {
        try (Connection con = connect()) {
            try (PreparedStatement pStmt = con.prepareStatement("delete from piano_settings where username = ?")) {
                pStmt.setString(1, User);
                pStmt.executeUpdate();
            }
            insertKeybinds(con, User);
        } catch (SQLException e) {
            logError(e);
        }
    }

    public static void loadSettings(String User)
    {
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from virtualpiano where username = ?")) {
            pStmt.setString(1, User);
            try (ResultSet rs = pStmt.executeQuery()) {
                while (rs.next()) {
                    mySettings.darkMode = rs.getInt(5);
                    mySettings.lastLog = rs.getDate(3);
                    mySettings.streak = rs.getInt(4);
                    if (Date.valueOf(java.time.LocalDate.now().minusDays(1)) == mySettings.lastLog) {
                        mySettings.streak++;
                    } else if (mySettings.streak == 0) {
                        mySettings.streak++;
                    }
                }
            }
        } catch (SQLException e) {
            logError(e);
        }
        loadKeybinds(User);
    }

    public static void saveSettings(String User)
    {
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement(
                     "update virtualpiano set lastlogin = ?, streak = ?, darkmode = ?, password = ? where username = ?")) {
            pStmt.setDate(1, Date.valueOf(java.time.LocalDate.now()));
            pStmt.setInt(2, mySettings.streak);
            pStmt.setInt(3, mySettings.darkMode);
            pStmt.setString(4, EncryptDecrypt(mySettings.Password));
            pStmt.setString(5, User);
            pStmt.executeUpdate();
        } catch (SQLException e) {
            logError(e);
        }
        saveKeybinds(User);
    }

    /** Chat messages are stored locally, so the chat only shows messages from accounts on this computer. */
    public static void saveMessage(String User, String Message)
    {
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("insert into messages(username, text) values(?, ?)")) {
            pStmt.setString(1, User);
            pStmt.setString(2, Message);
            pStmt.executeUpdate();
        } catch (SQLException e) {
            logError(e);
        }
    }

    public static String getMessage()
    {
        String[] arr = new String[45];
        int index = 0;
        StringBuilder finalMessage = new StringBuilder();
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from messages order by sent desc, rowid desc limit 45");
             ResultSet rs = pStmt.executeQuery()) {
            while (rs.next()) {
                arr[index++] = rs.getString(1) + ": " + rs.getString(2);
            }
            for (int i = index - 1; i >= 0; i--) {
                finalMessage.append(arr[i]).append("\n");
            }
        } catch (SQLException e) {
            logError(e);
        }
        return finalMessage.toString();
    }

    public static String getGameSequence(int ID)
    {
        String sequence = "";
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from game where id = ?")) {
            pStmt.setInt(1, ID);
            try (ResultSet rs = pStmt.executeQuery()) {
                while (rs.next())
                    sequence = rs.getString(2);
            }
        } catch (SQLException e) {
            logError(e);
        }
        return sequence;
    }

    public static String getAllGames()
    {
        StringBuilder ret = new StringBuilder();
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from game order by id");
             ResultSet rs = pStmt.executeQuery()) {
            while (rs.next()) {
                ret.append(rs.getInt(1)).append(". ").append(rs.getString(3)).append("\n");
            }
        } catch (SQLException e) {
            logError(e);
        }
        return ret.toString();
    }

    /** Saves the score if it beats the player's personal best, and returns the personal best. */
    public static int insertScore(int id, int score)
    {
        int scoreObtained = 0;
        boolean flag = false;
        try (Connection con = connect()) {
            try (PreparedStatement pStmt = con.prepareStatement("select * from scores where game_id = ? and username = ?")) {
                pStmt.setInt(1, id);
                pStmt.setString(2, mySettings.Username);
                try (ResultSet rs = pStmt.executeQuery()) {
                    while (rs.next()) {
                        flag = true;
                        scoreObtained = rs.getInt(2);
                    }
                }
            }

            if (flag) {
                try (PreparedStatement pStmt = con.prepareStatement("update scores set score = ? where game_id = ? and username = ?")) {
                    pStmt.setInt(1, Integer.max(score, scoreObtained));
                    pStmt.setInt(2, id);
                    pStmt.setString(3, mySettings.Username);
                    pStmt.executeUpdate();
                }
            } else {
                try (PreparedStatement pStmt = con.prepareStatement("insert into scores values(?, ?, ?)")) {
                    pStmt.setInt(1, id);
                    pStmt.setInt(2, score);
                    pStmt.setString(3, mySettings.Username);
                    pStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            logError(e);
        }
        return Integer.max(score, scoreObtained);
    }

    /** Best score for a game across all accounts on this computer, as "score (username)". */
    public static String getGlobalMax(int id)
    {
        String ret = "--";
        try (Connection con = connect();
             PreparedStatement pStmt = con.prepareStatement("select * from scores where game_id = ? order by score desc limit 1")) {
            pStmt.setInt(1, id);
            try (ResultSet rs = pStmt.executeQuery()) {
                if (rs.next())
                    ret = rs.getInt(2) + " (" + rs.getString(3) + ")";
            }
        } catch (SQLException e) {
            logError(e);
        }
        return ret;
    }
}
