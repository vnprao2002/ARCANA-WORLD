package com.arcanaworld.magic.yinyang;

import java.util.List;
import java.util.Objects;

/** Supplemental domain rules; intentionally separate from the canonical 17-school catalog. */
public final class YinYangRules {
    public static final String ID="arcanaworld:yin_yang";
    public static final int SWITCH_TICKS=160;
    public enum Form { YIN, YANG; public Form other(){return this==YIN?YANG:YIN;} }
    public enum Shape { RAY, PATCH, RETREAT, WELL, CLEAVE, CONE, ADVANCE, BURST_CONE }
    public enum Denial { NONE, INACTIVE, STALE_FORM, BUSY, HARD_CONTROLLED, COOLDOWN, LOCKED, INVALID_TARGET, NO_MANA }

    /** Server tick deadlines; slot order matters, forms never have separate deadline arrays. */
    public record State(Form form,long toggleReadyAt,List<Long> readyAt){
        public State {
            Objects.requireNonNull(form);
            readyAt=List.copyOf(readyAt);
            if(toggleReadyAt<0||readyAt.size()!=4||readyAt.stream().anyMatch(n->n<0))
                throw new IllegalArgumentException("Invalid Yin/Yang clock state");
        }
        public static State fresh(){return new State(Form.YIN,0,List.of(0L,0L,0L,0L));}
        public long slotReadyAt(int slot){return readyAt.get(checkSlot(slot)-1);}
        State starting(int slot,long deadline){
            var entries=new java.util.ArrayList<>(readyAt);
            entries.set(checkSlot(slot)-1,deadline);
            return new State(form,toggleReadyAt,entries);
        }
        /** School exit/death resets the form, but cannot refund V/slot cooldowns. */
        public State resetForm(){return new State(Form.YIN,toggleReadyAt,readyAt);}
    }
    public record Context(boolean selected,boolean alive,boolean spectator,boolean alreadyCasting,boolean hardControlled){}
    /** Damage in HP; range/width in metres, angle is full cone aperture in degrees. */
    public record Skill(String id,String nameVi,Form form,int slot,Shape shape,int windup,int mana,int cooldown,
                        double range,double width,double angle,double damage,int cap){
        public boolean ultimate(){return slot==4;}
        public boolean available(int coreRealm,int elementalRealm){
            return coreRealm>=1&&coreRealm<=6&&elementalRealm>=1&&elementalRealm<=4
                &&coreRealm>=Math.min(slot,3)&&elementalRealm>=slot;
        }
    }
    private static final List<Skill> YIN=List.of(
        kit("nguyet_cham","Nguyệt Châm",Form.YIN,1,Shape.RAY,6,16,40,12,.40,0,6,1),
        kit("man_khuyet","Màn Khuyết",Form.YIN,2,Shape.PATCH,10,44,160,10,5,0,4,4),
        kit("hoi_nguyet","Hồi Nguyệt",Form.YIN,3,Shape.RETREAT,12,70,300,5,0,0,0,0),
        kit("tang_nguyet","Tàng Nguyệt",Form.YIN,4,Shape.WELL,28,165,1100,12,11,0,28,8)
    );
    private static final List<Skill> YANG=List.of(
        kit("duong_phach","Dương Phách",Form.YANG,1,Shape.CLEAVE,6,16,40,10,.80,0,8,1),
        kit("trieu_duong","Triều Dương",Form.YANG,2,Shape.CONE,10,44,160,6.5,0,80,13,4),
        kit("xuyen_nhat","Xuyên Nhật",Form.YANG,3,Shape.ADVANCE,12,70,300,5,1.40,0,17,3),
        kit("nhat_mon","Nhật Môn",Form.YANG,4,Shape.BURST_CONE,28,165,1100,9,0,66,46,8)
    );
    private YinYangRules(){}
    private static Skill kit(String path,String name,Form form,int slot,Shape shape,int windup,int mana,int cd,double range,
                             double width,double angle,double damage,int cap){
        return new Skill(ID+"_"+path,name,form,slot,shape,windup,mana,cd,range,width,angle,damage,cap);
    }
    private static int checkSlot(int slot){if(slot<1||slot>4)throw new IllegalArgumentException("slot");return slot;}
    private static void checkClock(long now){if(now<0)throw new IllegalArgumentException("clock");}
    public static Skill skill(Form f,int slot){return skills(f).get(checkSlot(slot)-1);}
    public static List<Skill> skills(Form f){return Objects.requireNonNull(f)==Form.YIN?YIN:YANG;}

    public static java.util.Optional<Skill> find(String id){
        return java.util.stream.Stream.concat(YIN.stream(),YANG.stream()).filter(s->s.id.equals(id)).findFirst();
    }

    /** Save keys do not depend on either form's spell ID. */
    public static String deadlineKey(int slot){return switch(checkSlot(slot)){
        case 1->ID+"_slot_one";case 2->ID+"_slot_two";case 3->ID+"_slot_three";default->ID+"_ultimate";
    };}
    public record Shift(State state,Denial denial){ public boolean accepted(){return denial==Denial.NONE;} }
    public static Shift toggle(State state,Context player,long now){
        checkClock(now);
        var failure=gate(player);
        if(failure!=Denial.NONE)return new Shift(state,failure);
        if(now<state.toggleReadyAt)return new Shift(state,Denial.COOLDOWN);
        return new Shift(new State(state.form.other(),Math.addExact(now,SWITCH_TICKS),state.readyAt),Denial.NONE);
    }

    /** Carry this commitment through release; resolve the form exactly once at admission. */
    public record Commitment(Skill spec,int manaCost,long startedAt,long releaseAt,long readyAt){}
    public record Start(State state,Denial denial,Commitment commitment){ public boolean accepted(){return denial==Denial.NONE;} }

    /** A proposal. The adapter must persist Mana and deadline together before starting emission. */
    public static Start admit(State state,Context player,Form clientObservedForm,int slot,long now,
                              int coreRealm,int elementalRealm,boolean targetValid,double mana,int serverEffectiveCost){
        checkClock(now);
        if(!Double.isFinite(mana)||mana<0)throw new IllegalArgumentException("mana");
        var spec=skill(state.form,slot);
        if(serverEffectiveCost<0||serverEffectiveCost>spec.mana)throw new IllegalArgumentException("effective mana cost");
        var failure=gate(player);
        if(failure!=Denial.NONE)return denied(state,failure);
        if(clientObservedForm!=state.form)return denied(state,Denial.STALE_FORM);
        if(!spec.available(coreRealm,elementalRealm))return denied(state,Denial.LOCKED);
        if(now<state.slotReadyAt(slot))return denied(state,Denial.COOLDOWN);
        if(!targetValid)return denied(state,Denial.INVALID_TARGET);
        if(mana<serverEffectiveCost)return denied(state,Denial.NO_MANA);
        long deadline=Math.addExact(now,spec.cooldown),release=Math.addExact(now,spec.windup);
        return new Start(state.starting(slot,deadline),Denial.NONE,new Commitment(spec,serverEffectiveCost,now,release,deadline));
    }
    private static Start denied(State state,Denial why){return new Start(state,why,null);}
    private static Denial gate(Context c){
        if(!c.selected||!c.alive||c.spectator)return Denial.INACTIVE;
        if(c.hardControlled)return Denial.HARD_CONTROLLED;
        if(c.alreadyCasting)return Denial.BUSY;
        return Denial.NONE;
    }
}
