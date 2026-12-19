package com.arcanaworld.client;

import com.arcanaworld.presentation.InnateTimers;
import net.minecraft.text.Text;

/** Shared localized timer semantics across the equipped-skill book, Grimoire and HUD. */
final class InnateUi {
    private static final String BASE="ui.arcanaworld.innate.";
    private InnateUi(){}
    static InnateTimers timers(ClientArcanaState.SchoolView view){
        return InnateTimers.from(view.id(),view.passiveType(),view.passiveCooldown(),view.stanceCooldown());
    }
    static String mark(String kind){return Text.translatable(BASE+kind+"_mark").getString();}
    static Text track(String kind,long ticks){
        return Text.translatable(BASE+kind+"_cd",ticks<=0?Text.translatable(BASE+"ready"):Text.literal(ArcanaHudOverlay.formatCooldown(ticks)));
    }
    static String mixedSummary(InnateTimers t){
        return mark("switch")+InnateTimers.compactSeconds(t.primaryTicks())+" / "+mark("ambush")+InnateTimers.compactSeconds(t.procTicks());
    }
}
