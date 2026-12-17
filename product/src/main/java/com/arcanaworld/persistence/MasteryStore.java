package com.arcanaworld.persistence;

import com.arcanaworld.progression.MasteryAwards;
import com.arcanaworld.progression.SchoolMastery;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

/** Single-school atomic snapshot, including replay receipts and dummy budget. No inventory mutation. */
public final class MasteryStore {
    private static final Gson JSON = new Gson();
    private final Path path;
    public MasteryStore(Path path) { this.path = path.toAbsolutePath().normalize(); }

    public MasteryAwards.Snapshot load(SchoolMastery initial) throws IOException {
        if (!Files.exists(path)) return new MasteryAwards(initial).snapshot();
        try {
            JsonObject envelope = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
            if (envelope.get("schema_version").getAsInt() != 221) throw new IOException("Unsupported Mastery schema; no reset/migration performed");
            String payload = envelope.get("data").toString();
            if (!digest(payload).equals(envelope.get("sha256").getAsString())) throw new IOException("Mastery snapshot checksum mismatch");
            var snapshot = JSON.fromJson(payload, MasteryAwards.Snapshot.class);
            if (!snapshot.mastery().school().equals(initial.school())) throw new IOException("Mastery school mismatch");
            return snapshot;
        } catch (RuntimeException error) { throw new IOException("Unreadable Mastery snapshot; original retained: " + path, error); }
    }

    public void save(MasteryAwards.Snapshot snapshot) throws IOException {
        Files.createDirectories(path.getParent());
        String payload = JSON.toJson(snapshot);
        JsonObject envelope = new JsonObject();
        envelope.addProperty("schema_version", 221); envelope.addProperty("sha256", digest(payload));
        envelope.add("data", JsonParser.parseString(payload));
        byte[] bytes = envelope.toString().getBytes(StandardCharsets.UTF_8);
        Path temporary = path.resolveSibling(path.getFileName() + "." + UUID.randomUUID() + ".pending");
        try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            while (buffer.hasRemaining()) channel.write(buffer);
            channel.force(true);
        }
        // If atomic replace is unavailable, retain the old committed file and the pending candidate.
        Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }
    private static String digest(String text) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException error) { throw new IllegalStateException(error); }
    }
}
