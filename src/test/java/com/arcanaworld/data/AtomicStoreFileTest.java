package com.arcanaworld.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class AtomicStoreFileTest {
    @TempDir Path dir;
    @Test void replacesWholeFileAndRetainsPreviousBackup() throws Exception {
        var file=dir.resolve("state.dat");AtomicStoreFile.write(file,new byte[]{1});AtomicStoreFile.write(file,new byte[]{2,3});
        assertArrayEquals(new byte[]{2,3},Files.readAllBytes(file));assertArrayEquals(new byte[]{1},Files.readAllBytes(dir.resolve("state.dat.bak")));
    }
    @Test void failedCommitPreservesCurrentBytesAndCleansPending() throws Exception {
        var file=dir.resolve("state.dat");AtomicStoreFile.write(file,new byte[]{1});
        assertThrows(IOException.class,()->AtomicStoreFile.write(file,new byte[]{2},prepared->{throw new IOException("injected disk failure");}));
        assertArrayEquals(new byte[]{1},Files.readAllBytes(file));try(var paths=Files.list(dir)){assertEquals(0,paths.filter(p->p.toString().contains("pending")).count());}
    }
    @Test void quarantineCopiesRatherThanRemovingCorruptOriginal() throws Exception {
        var file=dir.resolve("state.dat");Files.write(file,new byte[]{4,5});var copy=AtomicStoreFile.quarantineCopy(file);
        assertArrayEquals(Files.readAllBytes(file),Files.readAllBytes(copy));assertTrue(Files.exists(file));
    }
    @Test void realProcessCrashBeforeReplaceLeavesDurableCurrentAndBackup() throws Exception {
        var file=dir.resolve("state.dat");AtomicStoreFile.write(file,new byte[]{1});
        var javaExe=Path.of(System.getProperty("java.home"),"bin","java.exe");
        String classpath=Path.of(AtomicStoreFile.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                +java.io.File.pathSeparator+Path.of(CrashProbe.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var process=new ProcessBuilder(javaExe.toString(),"-cp",classpath,CrashProbe.class.getName(),file.toString()).redirectErrorStream(true).start();
        assertTrue(process.waitFor(20,java.util.concurrent.TimeUnit.SECONDS));assertEquals(73,process.exitValue());
        assertArrayEquals(new byte[]{1},Files.readAllBytes(file));assertArrayEquals(new byte[]{1},Files.readAllBytes(dir.resolve("state.dat.bak")));
        // A later process can safely commit again despite the orphan prepared by Runtime.halt.
        AtomicStoreFile.write(file,new byte[]{3});assertArrayEquals(new byte[]{3},Files.readAllBytes(file));
    }
    public static class CrashProbe {
        public static void main(String[] args) throws Exception {AtomicStoreFile.write(Path.of(args[0]),new byte[]{2},p->Runtime.getRuntime().halt(73));}
    }
}
