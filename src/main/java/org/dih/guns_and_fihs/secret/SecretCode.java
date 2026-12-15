package org.dih.guns_and_fihs.secret;

import net.minecraft.world.entity.player.Player;
import org.dih.guns_and_fihs.registry.ModAttachments;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;

// The code that unlocks secret Gun Forge recipes.
// Only a scrambled version (a salted hash) is in the mod, so reading the mod's files does not reveal the code.
// Change the code with set-secret-code.ps1. Everyone then has to enter the new one.
public class SecretCode {
    public static final int MAX_LENGTH = 64;
    private static final String FILE = "/guns_and_fihs_secret.properties";

    private static final Properties SETTINGS = loadSettings();
    private static final String HASH = SETTINGS.getProperty("hash", "");

    // What the server told this client. The server never trusts this, it checks its own saved data.
    private static boolean clientUnlocked = false;
    private static final List<Runnable> CLIENT_LISTENERS = new ArrayList<>();

    private static Properties loadSettings() {
        Properties settings = new Properties();
        try (InputStream file = SecretCode.class.getResourceAsStream(FILE)) {
            if (file != null) {
                settings.load(file);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + FILE, e);
        }
        return settings;
    }

    // Slow on purpose, so guessing is hard. Do not call this on the main thread.
    public static boolean isCorrect(String code) {
        if (HASH.isEmpty()) {
            return false;
        }
        try {
            byte[] salt = HexFormat.of().parseHex(SETTINGS.getProperty("salt"));
            int iterations = Integer.parseInt(SETTINGS.getProperty("iterations"));
            byte[] expected = HexFormat.of().parseHex(HASH);
            PBEKeySpec spec = new PBEKeySpec(code.trim().toCharArray(), salt, iterations, expected.length * 8);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(expected, actual);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isUnlocked(Player player) {
        if (player.level().isClientSide()) {
            return clientUnlocked;
        }
        return !HASH.isEmpty() && player.getData(ModAttachments.UNLOCKED_SECRET).equals(HASH);
    }

    // Saves which code was used, so changing the code locks the secret recipes again
    public static void unlock(Player player) {
        player.setData(ModAttachments.UNLOCKED_SECRET, HASH);
    }

    public static void setClientUnlocked(boolean unlocked) {
        clientUnlocked = unlocked;
        CLIENT_LISTENERS.forEach(Runnable::run);
    }

    public static void onClientChange(Runnable listener) {
        CLIENT_LISTENERS.add(listener);
    }
}
