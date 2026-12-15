package com.arcanaworld.transaction;

import com.arcanaworld.data.AtomicStoreFile;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TransactionJournalTest {
    @TempDir Path world;
    final UUID owner=UUID.fromString("20261215-0000-0000-0000-000000000001");
    String player(){return "playerdata/"+owner+".dat";}
    List<TransactionJournal.Mutation> changes(TransactionJournal journal) throws Exception {
        return List.of(journal.mutation(player(),new byte[]{2}),journal.mutation("data/arcanaworld_r2.dat",new byte[]{4}));
    }
    void baseline() throws Exception {AtomicStoreFile.write(world.resolve(player()),new byte[]{1});AtomicStoreFile.write(world.resolve("data/arcanaworld_r2.dat"),new byte[]{3});}
    @Test void everyCommitBoundaryRecoversToDefinedState() throws Exception {
        for(String boundary:List.of("BEFORE_PREPARE","JOURNAL_PREPARED_PRE_REPLACE","AFTER_PREPARE","BEFORE_COMMIT","JOURNAL_COMMITTED_PRE_REPLACE","AFTER_COMMIT","TARGET_0_PRE_REPLACE","AFTER_TARGET_0","TARGET_1_PRE_REPLACE","AFTER_TARGET_1","BEFORE_APPLIED","JOURNAL_APPLIED_PRE_REPLACE","AFTER_APPLIED")){
            Path scene=world.resolve(boundary);var journal=new TransactionJournal(scene);var p=scene.resolve(player());AtomicStoreFile.write(p,new byte[]{1});AtomicStoreFile.write(scene.resolve("data/arcanaworld_r2.dat"),new byte[]{3});
            journal.checkpoint((at,id)->{if(at.equals(boundary))throw new IOException("disk checkpoint "+at);});
            assertThrows(IOException.class,()->journal.execute(owner,"test",changes(journal),()->{}));assertTrue(journal.fenced());
            new TransactionJournal(scene).recover();new TransactionJournal(scene).recover();
            boolean committed=List.of("AFTER_COMMIT","TARGET_0_PRE_REPLACE","AFTER_TARGET_0","TARGET_1_PRE_REPLACE","AFTER_TARGET_1","BEFORE_APPLIED","JOURNAL_APPLIED_PRE_REPLACE","AFTER_APPLIED").contains(boundary);
            assertArrayEquals(new byte[]{(byte)(committed?2:1)},Files.readAllBytes(p),boundary);
            assertArrayEquals(new byte[]{(byte)(committed?4:3)},Files.readAllBytes(scene.resolve("data/arcanaworld_r2.dat")),boundary);
        }
    }
    @Test void recoveryCanBeInterruptedAndReplayedWithoutAnotherConsumption() throws Exception {
        baseline();var journal=new TransactionJournal(world);journal.checkpoint((at,id)->{if(at.equals("AFTER_COMMIT"))throw new IOException("crash");});
        assertThrows(IOException.class,()->journal.execute(owner,"test",changes(journal),()->{}));
        var recovery=new TransactionJournal(world);recovery.checkpoint((at,id)->{if(at.equals("RECOVERY_AFTER_TARGET_0"))throw new IOException("recovery disk failure");});
        assertThrows(IOException.class,recovery::recover);assertTrue(recovery.fenced());
        new TransactionJournal(world).recover();new TransactionJournal(world).recover();assertArrayEquals(new byte[]{2},Files.readAllBytes(world.resolve(player())));
    }
    @Test void ambiguousInventoryIsPreservedAndNoOtherParticipantIsPatched() throws Exception {
        baseline();var journal=new TransactionJournal(world);journal.checkpoint((at,id)->{if(at.equals("AFTER_COMMIT"))throw new IOException("crash");});
        assertThrows(IOException.class,()->journal.execute(owner,"test",changes(journal),()->{}));
        Files.write(world.resolve(player()),new byte[]{99});assertThrows(IOException.class,()->new TransactionJournal(world).recover());
        assertArrayEquals(new byte[]{99},Files.readAllBytes(world.resolve(player())));assertArrayEquals(new byte[]{3},Files.readAllBytes(world.resolve("data/arcanaworld_r2.dat")));
        try(var files=Files.list(world.resolve("data/transactions"))){assertTrue(files.anyMatch(p->p.toString().contains("quarantine")));}
    }
    @Test void completedReceiptNeverOverwritesLaterInventoryOrOtherPlayer() throws Exception {
        baseline();var journal=new TransactionJournal(world);journal.execute(owner,"test",changes(journal),()->{});
        Files.write(world.resolve(player()),new byte[]{77});new TransactionJournal(world).recover();assertArrayEquals(new byte[]{77},Files.readAllBytes(world.resolve(player())));
        UUID other=UUID.randomUUID();journal.execute(other,"test",List.of(journal.mutation("playerdata/"+other+".dat",new byte[]{5}),journal.mutation("data/arcanaworld_r2.dat",new byte[]{6})),()->{});
        new TransactionJournal(world).recover();assertArrayEquals(new byte[]{77},Files.readAllBytes(world.resolve(player())));assertArrayEquals(new byte[]{5},Files.readAllBytes(world.resolve("playerdata/"+other+".dat")));
    }
    @Test void corruptReceiptFailsClosedAndKeepsOriginal() throws Exception {
        baseline();var journal=new TransactionJournal(world);UUID id=journal.execute(owner,"test",changes(journal),()->{});Path file=world.resolve("data/transactions/"+id+".json");
        String bad=Files.readString(file).replace("phoenix_rescue","bad").replace("APPLIED","BROKEN");Files.writeString(file,bad);
        assertThrows(IOException.class,()->new TransactionJournal(world).recover());assertEquals(bad,Files.readString(file));
    }
    @Test void journalPathCannotEscapeWorld() throws Exception {
        var journal=new TransactionJournal(world);assertThrows(IOException.class,()->journal.mutation("../outside.dat",new byte[]{1}));
    }
    @Test void realFilesystemJournalFailureFencesAndPreservesParticipants() throws Exception {
        baseline();Files.write(world.resolve("data/transactions"),new byte[]{9});var journal=new TransactionJournal(world);
        assertThrows(IOException.class,()->journal.execute(owner,"test",changes(journal),()->{}));assertTrue(journal.fenced());
        assertArrayEquals(new byte[]{1},Files.readAllBytes(world.resolve(player())));assertArrayEquals(new byte[]{3},Files.readAllBytes(world.resolve("data/arcanaworld_r2.dat")));
    }
}
