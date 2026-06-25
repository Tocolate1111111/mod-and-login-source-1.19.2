package com.loginmod.data;

import com.loginmod.LoginMod;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class PlayerDataManager {

    // playerName (lowercase) -> hashed password
    private static final Map<String, String> passwordMap = new HashMap<>();
    // UUID set of currently authenticated players
    private static final Set<UUID> authenticatedPlayers = new HashSet<>();

    private static Path dataFile;

    public static void init() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        Path dir;
        if (server != null) {
            dir = server.getServerDirectory().toPath().resolve("loginmod");
        } else {
            dir = Paths.get("loginmod");
        }
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            LoginMod.LOGGER.error("Cannot create loginmod directory", e);
        }
        dataFile = dir.resolve("passwords.txt");
        load();
    }

    // ---- Persistence ----

    private static void load() {
        if (dataFile == null || !Files.exists(dataFile)) return;
        try (BufferedReader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    passwordMap.put(parts[0].toLowerCase(), parts[1]);
                }
            }
            LoginMod.LOGGER.info("[LoginMod] Loaded {} accounts.", passwordMap.size());
        } catch (IOException e) {
            LoginMod.LOGGER.error("Failed to load passwords", e);
        }
    }

    private static void save() {
        if (dataFile == null) return;
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : passwordMap.entrySet()) {
                writer.write(entry.getKey() + ":" + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            LoginMod.LOGGER.error("Failed to save passwords", e);
        }
    }

    // ---- Account Management ----

    public static boolean isRegistered(String playerName) {
        return passwordMap.containsKey(playerName.toLowerCase());
    }

    public static boolean register(String playerName, String password) {
        String key = playerName.toLowerCase();
        if (passwordMap.containsKey(key)) return false;
        passwordMap.put(key, hash(password));
        save();
        return true;
    }

    public static boolean checkPassword(String playerName, String password) {
        String key = playerName.toLowerCase();
        String stored = passwordMap.get(key);
        if (stored == null) return false;
        return stored.equals(hash(password));
    }

    // ---- Auth State ----

    public static void setAuthenticated(UUID uuid) {
        authenticatedPlayers.add(uuid);
    }

    public static void removeAuthenticated(UUID uuid) {
        authenticatedPlayers.remove(uuid);
    }

    public static boolean isAuthenticated(UUID uuid) {
        return authenticatedPlayers.contains(uuid);
    }

    // ---- Hashing (SHA-256) ----

    public static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    // Reload data from file (useful for /loginmod reload)
    public static void reload() {
        passwordMap.clear();
        load();
    }
}
