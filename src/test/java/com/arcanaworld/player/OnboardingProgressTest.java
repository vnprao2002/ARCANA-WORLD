package com.arcanaworld.player;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class OnboardingProgressTest {
    @Test void oneLoanSurvivesFailuresAndNoSecondConcurrentEncounter(){
        var loan=UUID.randomUUID();var first=UUID.randomUUID();var second=UUID.randomUUID();
        var ready=OnboardingProgress.fresh().registered(loan);var active=ready.start(first);
        assertThrows(IllegalStateException.class,()->active.start(second));
        assertThrows(IllegalStateException.class,()->active.fail(second));
        var retry=active.fail(first).start(second);assertEquals(loan,retry.loan());assertNull(retry.reward());
        assertThrows(IllegalStateException.class,()->retry.registered(UUID.randomUUID()));
    }
    @Test void completionWithoutDropsOrClaimStillClosesTutorial(){
        var attempt=UUID.randomUUID();var receipt=new OnboardingProgress.RewardReceipt(UUID.randomUUID(),false,false,"");
        var done=OnboardingProgress.fresh().registered(UUID.randomUUID()).start(attempt).complete(attempt,receipt);
        assertEquals(25,done.reward().pendingNatureExperience());assertEquals(OnboardingProgress.Stage.COMPLETED,done.stage());
        assertThrows(IllegalStateException.class,()->done.start(UUID.randomUUID()));
        assertThrows(IllegalStateException.class,()->done.complete(attempt,receipt));
        assertThrows(IllegalStateException.class,done::cancel);
        var gson=new Gson();assertEquals(done,gson.fromJson(gson.toJson(done),OnboardingProgress.class));
    }
    @Test void receiptNeverCreditsFireOrUnawakenedSchoolAndClaimsOnce(){
        var receipt=new OnboardingProgress.RewardReceipt(UUID.randomUUID(),true,true,"");
        assertThrows(IllegalStateException.class,()->receipt.claim("arcanaworld:fire",Set.of("arcanaworld:fire")));
        assertThrows(IllegalStateException.class,()->receipt.claim("arcanaworld:plant",Set.of("arcanaworld:fire")));
        var claimed=receipt.claim("arcanaworld:plant",Set.of("arcanaworld:plant","arcanaworld:poison"));
        assertEquals(0,claimed.pendingNatureExperience());assertEquals(receipt.id(),claimed.id());
        assertThrows(IllegalStateException.class,()->claimed.claim("arcanaworld:poison",Set.of("arcanaworld:poison")));
    }
    @Test void cancellationIsTerminalAndCorruptStatesAreRejected(){
        var cancelled=OnboardingProgress.fresh().registered(UUID.randomUUID()).cancel();
        assertThrows(IllegalStateException.class,()->cancelled.registered(UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,()->new OnboardingProgress(OnboardingProgress.Stage.ACTIVE,UUID.randomUUID(),null,null));
        assertThrows(IllegalArgumentException.class,()->new OnboardingProgress.RewardReceipt(UUID.randomUUID(),false,false,"arcanaworld:fire"));
    }
    @Test void ledgerSurvivesStoreReloadAndRejectsDuplicateWriter(){
        var store=new PlayerStateStore();var owner=UUID.randomUUID();var before=store.onboarding(owner);
        var ready=before.registered(UUID.randomUUID());store.onboarding(owner,before,ready);
        assertThrows(IllegalStateException.class,()->store.onboarding(owner,before,ready));
        var restored=PlayerStateStore.load(store.save());assertEquals(ready,restored.onboarding(owner));
        var legacy=store.save();legacy.getAsJsonObject("players").getAsJsonObject(owner.toString()).remove("onboarding");
        assertEquals(OnboardingProgress.fresh(),PlayerStateStore.load(legacy).onboarding(owner));
        var corrupt=store.save();corrupt.getAsJsonObject("players").getAsJsonObject(owner.toString()).add("onboarding",com.google.gson.JsonNull.INSTANCE);
        assertThrows(IllegalArgumentException.class,()->PlayerStateStore.load(corrupt));
    }
}
