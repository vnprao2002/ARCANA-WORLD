package com.arcanaworld.data;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.UUID;

/** One-file replacement boundary; not a transaction over Vanilla inventory/world files. */
public final class AtomicStoreFile {
    @FunctionalInterface public interface BeforeReplace { void run(Path prepared) throws IOException; }
    public static void write(Path target, byte[] data) throws IOException { write(target,data,p->{}); }
    public static void write(Path target, byte[] data, BeforeReplace before) throws IOException {
        long ioStart=System.nanoTime();
        target=target.toAbsolutePath();Files.createDirectories(target.getParent());
        Path prepared=target.resolveSibling(target.getFileName()+".pending-"+UUID.randomUUID());
        try {
            forceWrite(prepared,data);
            if(Files.exists(target)) {
                Path backup=target.resolveSibling(target.getFileName()+".bak");
                Path backupTemp=prepared.resolveSibling(prepared.getFileName()+".backup");
                try {forceWrite(backupTemp,Files.readAllBytes(target));replace(backupTemp,backup);}
                finally {Files.deleteIfExists(backupTemp);}
            }
            before.run(prepared);
            // Refuse unsupported atomic moves; never truncate the only current save.
            replace(prepared,target);
        } finally {try{Files.deleteIfExists(prepared);}finally{LatencyMetrics.record("atomic_file_io",System.nanoTime()-ioStart);}}
    }
    private static void forceWrite(Path path,byte[] bytes) throws IOException {
        try(var channel=FileChannel.open(path,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)) {
            var buffer=ByteBuffer.wrap(bytes);while(buffer.hasRemaining())channel.write(buffer);channel.force(true);
        }
    }
    private static void replace(Path from,Path to) throws IOException {
        Files.move(from,to,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
    }
    public static Path quarantineCopy(Path source) throws IOException {
        Path copy=source.resolveSibling(source.getFileName()+".quarantine-"+UUID.randomUUID());
        Files.copy(source,copy);return copy; // original remains in place; restart cannot silently create defaults
    }
    private AtomicStoreFile() {}
}
