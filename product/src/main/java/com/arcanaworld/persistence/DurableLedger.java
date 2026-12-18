package com.arcanaworld.persistence;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;

/**
 * Durable operation-state journal, not a claim of inventory atomicity.
 * Targets must persist their own operation receipt before markApplied.
 * Corrupt/truncated rows fail closed, retaining original bytes for recovery.
 */
public final class DurableLedger {
    public enum Phase { PREPARED, APPLIED }
    private final Path path;
    private final Map<UUID, Phase> operations = new HashMap<>();
    public DurableLedger(Path path) throws IOException {
        this.path = path;
        if (Files.exists(path)) {
            byte[] bytes = Files.readAllBytes(path);
            String body = new String(bytes, StandardCharsets.UTF_8);
            if (!body.isEmpty() && !body.endsWith("\n")) throw new IOException("Truncated operation journal");
            for (String line : body.split("\n")) {
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                try {
                    if (parts.length != 3 || !checksum(parts[0] + "|" + parts[1]).equals(parts[2]))
                        throw new IllegalArgumentException("Checksum mismatch");
                    UUID id = UUID.fromString(parts[0]);
                    Phase next = Phase.valueOf(parts[1]);
                    Phase old = operations.get(id);
                    if (next == Phase.APPLIED && old != Phase.PREPARED) throw new IllegalArgumentException("Invalid transition");
                    if (old == Phase.APPLIED || old == next) throw new IllegalArgumentException("Duplicate journal row");
                    operations.put(id, next);
                } catch (RuntimeException ex) { throw new IOException("Corrupt operation journal", ex); }
            }
        }
    }
    public synchronized boolean prepare(UUID id) throws IOException {
        Objects.requireNonNull(id);
        if (operations.containsKey(id)) return false;
        append(id, Phase.PREPARED); return true;
    }
    public synchronized void markApplied(UUID id) throws IOException {
        Objects.requireNonNull(id);
        if (operations.get(id) == Phase.APPLIED) return;
        if (operations.get(id) != Phase.PREPARED) throw new IllegalStateException("Operation not prepared");
        append(id, Phase.APPLIED);
    }
    public synchronized Set<UUID> pending() {
        Set<UUID> result = new HashSet<>();
        operations.forEach((id, phase) -> { if (phase == Phase.PREPARED) result.add(id); });
        return Set.copyOf(result);
    }
    private void append(UUID id, Phase phase) throws IOException {
        Files.createDirectories(path.toAbsolutePath().getParent());
        String payload = id + "|" + phase;
        byte[] data = (payload + "|" + checksum(payload) + "\n").getBytes(StandardCharsets.UTF_8);
        try (FileChannel file = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
            var buffer = java.nio.ByteBuffer.wrap(data);
            while (buffer.hasRemaining()) file.write(buffer);
            file.force(true);
        }
        operations.put(id, phase);
    }
    private static String checksum(String body) {
        CRC32 crc = new CRC32(); crc.update(body.getBytes(StandardCharsets.UTF_8));
        return Long.toHexString(crc.getValue());
    }
}
