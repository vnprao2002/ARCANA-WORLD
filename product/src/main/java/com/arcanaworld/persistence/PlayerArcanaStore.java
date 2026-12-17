package com.arcanaworld.persistence;

import com.arcanaworld.player.PlayerArcana;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

/** One committed aggregate for mana/cooldowns AND Mastery receipts. Never opens legacy player files. */
public final class PlayerArcanaStore {
    private static final Gson JSON = new Gson();
    private final Path file;
    public PlayerArcanaStore(Path file) { this.file = file; }
    public PlayerArcana load() throws IOException {
        if (!Files.exists(file)) return PlayerArcana.unregistered();
        try {
            var envelope = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            String data = envelope.get("data").toString();
            if (!sha(data).equals(envelope.get("sha256").getAsString())) throw new IOException("Player checksum mismatch: " + file);
            return JSON.fromJson(data, PlayerArcana.class);
        } catch (RuntimeException error) { throw new IOException("Player state retained; no reset: " + file, error); }
    }
    public void save(PlayerArcana state) throws IOException {
        Files.createDirectories(file.getParent());
        String data = JSON.toJson(state);
        var envelope = new JsonObject(); envelope.addProperty("sha256", sha(data)); envelope.add("data", JsonParser.parseString(data));
        var bytes = ByteBuffer.wrap(envelope.toString().getBytes(StandardCharsets.UTF_8));
        Path temporary = file.resolveSibling(file.getFileName() + "." + UUID.randomUUID() + ".pending");
        try (var channel = FileChannel.open(temporary, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            while (bytes.hasRemaining()) channel.write(bytes);
            channel.force(true);
        }
        Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }
    private static String sha(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException error) { throw new IllegalStateException(error); }
    }
}
