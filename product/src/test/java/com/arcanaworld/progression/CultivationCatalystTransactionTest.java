package com.arcanaworld.progression;

import static com.arcanaworld.progression.CultivationCatalystTransaction.Result.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CultivationCatalystTransactionTest {
    @TempDir Path temp;
    private static final String SEAL="arcanaworld:fire_catalyst";
    private static final CultivationCatalystTransaction.Step STEP=new CultivationCatalystTransaction.Step("arcanaworld:fire",2,3);

    private static final class Native implements CultivationCatalystTransaction.NativePort {
        final Set<UUID> durable=new HashSet<>();
        int items=4, count=0;
        boolean stopBeforeCommit, stopAfterCommit, readFails;
        @Override public boolean hasItems(String item,int amount){return items>=amount;}
        @Override public void preserveInventory(UUID baseline){durable.add(baseline);}
        @Override public void consumeAndSave(String item,int amount,UUID receipt) throws IOException {
            count++;
            if(stopBeforeCommit)throw new IOException("crash before native save");
            items-=amount;
            durable.add(receipt);
            if(stopAfterCommit)throw new IOException("crash after native save but before observation");
        }
        @Override public boolean savedReceipt(UUID receipt) throws IOException {
            if(readFails)throw new IOException("native data unreadable");
            return durable.contains(receipt);
        }
    }
    private static final class Rank implements Function<CultivationCatalystTransaction.Step,Boolean> {
        int value=2, writes;
        @Override public Boolean apply(CultivationCatalystTransaction.Step step){
            if(value==step.afterRank())return true;
            if(value!=step.beforeRank())return false;
            value=step.afterRank();
            writes++;
            return true;
        }
    }

    @Test void normalCommitDebitsAndAdvancesExactlyOnce() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        assertEquals(COMMITTED,CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,STEP,rank));
        assertEquals(NONE,CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        assertEquals(2,nativeNbt.items);assertEquals(1,nativeNbt.count);
        assertEquals(3,rank.value);assertEquals(1,rank.writes);assertFalse(Files.exists(file));
    }

    @Test void preparedWithoutNativeReceiptAbortsWithoutDebitingOrWritingRank() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        nativeNbt.stopBeforeCommit=true;
        assertThrows(IOException.class,()->CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,STEP,rank));
        assertTrue(Files.exists(file));assertEquals(4,nativeNbt.items);assertEquals(2,rank.value);
        assertEquals(ABORTED,CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        assertEquals(NONE,CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        assertEquals(4,nativeNbt.items);assertEquals(0,rank.writes);
    }

    @Test void ambiguousNativeSaveReplaysOnlyAggregateWhenReceiptWasPersisted() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        nativeNbt.stopAfterCommit=true;
        assertThrows(IOException.class,()->CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,STEP,rank));
        assertTrue(Files.exists(file));
        assertEquals(FAILED,CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,STEP,rank));
        assertEquals(2,rank.value);
        assertEquals(COMMITTED,CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        assertEquals(2,nativeNbt.items);assertEquals(1,nativeNbt.count);assertEquals(1,rank.writes);
    }

    @Test void aggregateAlreadyAtAfterRankReplaysWithoutAnotherStateWrite() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        assertThrows(IllegalStateException.class,()->CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,STEP,step->{
            rank.apply(step);throw new IllegalStateException("crash after rank commit");
        }));
        assertTrue(Files.exists(file));assertEquals(3,rank.value);assertEquals(1,rank.writes);
        assertEquals(COMMITTED,CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        assertEquals(2,nativeNbt.items);assertEquals(1,nativeNbt.count);assertEquals(1,rank.writes);
    }

    @Test void conflictReadFailureAndTamperRetainTheJournalWithoutRefund() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        rank.value=4;
        assertEquals(FAILED,CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,STEP,rank));
        assertEquals(FAILED,CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        nativeNbt.readFails=true;
        assertThrows(IOException.class,()->CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        String valid=Files.readString(file);
        Files.writeString(file,valid.replace("fire_catalyst","void_catalyst"));
        assertThrows(IOException.class,()->CultivationCatalystTransaction.recover(file,player,nativeNbt,rank));
        assertEquals(2,nativeNbt.items);assertEquals(4,rank.value);assertTrue(Files.exists(file));assertEquals(1,nativeNbt.count);
    }

    @Test void coreAdvancementWithNullSchoolRoundTripsThroughRecovery() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        var core=new CultivationCatalystTransaction.Step(null,2,3);
        nativeNbt.stopAfterCommit=true;
        assertThrows(IOException.class,()->CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,2,core,rank));
        assertEquals(COMMITTED,CultivationCatalystTransaction.recover(file,player,nativeNbt,pending->{
            assertNull(pending.schoolId());
            assertEquals(core,pending);
            return rank.apply(pending);
        }));
        assertEquals(3,rank.value);assertEquals(1,rank.writes);
    }

    @Test void insufficientCatalystsProduceNoJournalAndNoNativeMutations() throws IOException {
        var player=UUID.randomUUID();var file=temp.resolve(player+".json");var nativeNbt=new Native();var rank=new Rank();
        assertEquals(INSUFFICIENT,CultivationCatalystTransaction.execute(file,player,nativeNbt,SEAL,5,STEP,rank));
        assertFalse(Files.exists(file));assertTrue(nativeNbt.durable.isEmpty());assertEquals(4,nativeNbt.items);assertEquals(0,rank.writes);
        assertThrows(IllegalArgumentException.class,()->new CultivationCatalystTransaction.Step(null,2,4));
    }
}
