package com.arcanaworld.player;

import com.arcanaworld.progression.MasteryAwards;
import com.arcanaworld.progression.CultivationRules;
import com.arcanaworld.progression.CultivationAuraRules;
import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.progression.SchoolMastery;
import java.util.*;

/** The three progression axes are separate; an unregistered player has no school. */
public record PlayerArcana(int schema_version, boolean fixture, int coreRealm,
        Map<String, School> schools, String activeSchool, double mana, Map<String, Long> cooldowns,
        long lastCombatTick, long regenBlockedUntil, Map<java.util.UUID,String> natureReceipts,
        com.arcanaworld.training.TrainingProgress training,MagicState magic,long coreExperienceMilli,int meditationTicks) {
    /** Existing callers and schema 221 snapshots without the new field start with zero Core EXP. */
    public PlayerArcana(int schema_version,boolean fixture,int coreRealm,Map<String,School> schools,String activeSchool,
            double mana,Map<String,Long> cooldowns,long lastCombatTick,long regenBlockedUntil,Map<UUID,String> natureReceipts,
            com.arcanaworld.training.TrainingProgress training,MagicState magic){
        this(schema_version,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,training,magic,0,0);
    }
    public PlayerArcana(int schema_version,boolean fixture,int coreRealm,Map<String,School> schools,String activeSchool,
            double mana,Map<String,Long> cooldowns,long lastCombatTick,long regenBlockedUntil,Map<UUID,String> natureReceipts,
            com.arcanaworld.training.TrainingProgress training,MagicState magic,long coreExperienceMilli){
        this(schema_version,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,training,magic,coreExperienceMilli,0);
    }
    public record School(int elementalRealm, long elementalExperienceMilli, MasteryAwards.Snapshot mastery) {
        public School {
            if (elementalRealm < 1 || elementalRealm > 4 || elementalExperienceMilli < 0 || mastery == null)
                throw new IllegalArgumentException("Invalid elemental/Mastery progress");
        }
    }
    public PlayerArcana {
        schools = Map.copyOf(schools); cooldowns = Map.copyOf(cooldowns);
        natureReceipts = natureReceipts==null?Map.of():Map.copyOf(natureReceipts);
        training=training==null?com.arcanaworld.training.TrainingProgress.fresh():training;
        magic=magic==null?MagicState.fresh():magic;
        if(magic.yinYang()!=null&&(!fixture||coreRealm!=6||!schools.isEmpty()||!activeSchool.isEmpty()))
            throw new IllegalArgumentException("Supplemental pilot must be an isolated fixture");
        for(var school:magic.passives().keySet())if(!schools.containsKey(school.id()))throw new IllegalArgumentException("Passive for an unawakened school");
        for(String assigned:natureReceipts.values())
            if(!assigned.isEmpty() && !assigned.equals("arcanaworld:poison") && !assigned.equals("arcanaworld:plant"))
                throw new IllegalArgumentException("Nature receipt assigned to a non-nature school");
        if (schema_version != 221 || coreExperienceMilli < 0 || meditationTicks<0 || meditationTicks>CultivationAuraRules.END_BONUS_TICKS
                || coreRealm < 1 || coreRealm > 6 || schools.size() > 5
                || activeSchool == null || (!activeSchool.isEmpty() && !schools.containsKey(activeSchool))
                || !Double.isFinite(mana) || mana < 0 || mana > maximumMana(coreRealm) || regenBlockedUntil < 0)
            throw new IllegalArgumentException("Invalid player arcana state");
        for (var school : schools.entrySet())
            if (!school.getKey().equals(school.getValue().mastery.mastery().school()))
                throw new IllegalArgumentException("Mismatched school progress");
        if (cooldowns.values().stream().anyMatch(tick -> tick < 0)) throw new IllegalArgumentException("Negative cooldown");
    }
    public static PlayerArcana unregistered() {
        return new PlayerArcana(221, false, 1, Map.of(), "", 100, Map.of(), -160, 0, Map.of(),com.arcanaworld.training.TrainingProgress.fresh(),MagicState.fresh());
    }
    public static PlayerArcana fireFixture(int core, int mastery, int mana) {
        var school = new School(1, 0, new MasteryAwards(new SchoolMastery("arcanaworld:fire", mastery, 0, Map.of())).snapshot());
        return new PlayerArcana(221, true, core, Map.of("arcanaworld:fire", school), "arcanaworld:fire", mana, Map.of(), -160, 0, Map.of(),com.arcanaworld.training.TrainingProgress.fresh(),MagicState.fresh());
    }
    /** Explicit development-world fixture; never assigned automatically. */
    public static PlayerArcana fullSkillFixture(com.arcanaworld.magic.MagicSchool school){
        var id=school.id();
        var progress=new School(4,0,new MasteryAwards(new SchoolMastery(id,1,0,Map.of())).snapshot());
        return new PlayerArcana(221,true,6,Map.of(id,progress),id,maximumMana(6),Map.of(),-160,0,
            Map.of(),com.arcanaworld.training.TrainingProgress.fresh(),MagicState.fresh());
    }
    public static PlayerArcana yinYangFixture(){
        return new PlayerArcana(221,true,6,Map.of(),"",maximumMana(6),Map.of(),-160,0,Map.of(),
            com.arcanaworld.training.TrainingProgress.fresh(),MagicState.fresh()
                .withYinYang(com.arcanaworld.magic.yinyang.YinYangProfile.fresh()));
    }
    public static int maximumMana(int core) { return switch (core) { case 1 -> 100; case 2 -> 250; case 3 -> 450; case 4 -> 800; case 5 -> 1500; case 6 -> 3000; default -> throw new IllegalArgumentException("Core realm"); }; }
    public double regeneration(long now) {
        if (now < regenBlockedUntil) return 0;
        boolean combat = now - lastCombatTick < 160;
        return (combat ? new double[]{.5,1,1.8,2.8,4,6} : new double[]{1.5,2.5,4,6.5,10,15})[coreRealm-1] / 20;
    }
    public PlayerArcana with(double nextMana, Map<String, Long> cds, Map<String, School> progress, long combat, long delay) {
        return new PlayerArcana(221, fixture, coreRealm, progress, activeSchool, nextMana, cds, combat, delay, natureReceipts,training,magic,coreExperienceMilli,meditationTicks);
    }
    /** Exactly25 nature EXP; this is never Fire EXP or Mastery EXP. Empty school means durable pending. */
    public PlayerArcana receiveNature(java.util.UUID operation) {
        if(natureReceipts.containsKey(operation))return this;
        var receipts=new java.util.HashMap<>(natureReceipts);receipts.put(operation,"");
        var pending=new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,receipts,training,magic,coreExperienceMilli,meditationTicks);
        boolean poison=schools.containsKey("arcanaworld:poison"),plant=schools.containsKey("arcanaworld:plant");
        return poison!=plant?pending.redeemNature(operation,poison?"arcanaworld:poison":"arcanaworld:plant"):pending;
    }
    public PlayerArcana redeemNature(java.util.UUID operation,String school) {
        if(!natureReceipts.containsKey(operation) || !natureReceipts.get(operation).isEmpty()
                || (!school.equals("arcanaworld:poison") && !school.equals("arcanaworld:plant")) || !schools.containsKey(school))
            throw new IllegalStateException("Nature receipt cannot be redeemed");
        var progress=new java.util.HashMap<>(schools);var original=progress.get(school);
        progress.put(school,new School(original.elementalRealm(),Math.addExact(original.elementalExperienceMilli(),25000),original.mastery()));
        var receipts=new java.util.HashMap<>(natureReceipts);receipts.put(operation,school);
        return new PlayerArcana(221,fixture,coreRealm,progress,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,receipts,training,magic,coreExperienceMilli,meditationTicks);
    }
    public PlayerArcana withTraining(com.arcanaworld.training.TrainingProgress next){return new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,next,magic,coreExperienceMilli,meditationTicks);}
    public PlayerArcana withMagic(MagicState next){return new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,training,next,coreExperienceMilli,meditationTicks);}
    public PlayerArcana selectSchool(String selected,long now){
        if(!schools.containsKey(selected)||selected.equals(activeSchool))throw new IllegalArgumentException("School not awakened or already active");
        if(now<magic.schoolSwitchReadyAt())throw new IllegalStateException("School switch cooldown");
        var next=activeSchool.isEmpty()?new MagicState(Math.addExact(now,10),magic.passives(),magic.rescueUntil()):magic.switchSchool(com.arcanaworld.magic.MagicSchool.byId(activeSchool),now);
        return new PlayerArcana(221,fixture,coreRealm,schools,selected,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,training,next,coreExperienceMilli,meditationTicks);
    }
    public PlayerArcana awaken(List<MagicSchool> selected){
        if(fixture||!schools.isEmpty()||coreRealm!=1||selected==null||selected.isEmpty()||selected.size()>5
                ||new HashSet<>(selected).size()!=selected.size())
            throw new IllegalStateException("Already awakened, fixture, or invalid awakening");
        var next=new LinkedHashMap<String,School>();
        for(MagicSchool school:selected){
            String id=Objects.requireNonNull(school).id();
            next.put(id,new School(1,0,new MasteryAwards(new SchoolMastery(id,1,0,Map.of())).snapshot()));
        }
        int nature=(next.containsKey("arcanaworld:plant")?1:0)+(next.containsKey("arcanaworld:poison")?1:0);
        var result=new PlayerArcana(221,false,coreRealm,next,selected.getFirst().id(),mana,cooldowns,lastCombatTick,
            regenBlockedUntil,natureReceipts,training,magic,coreExperienceMilli,meditationTicks);
        if(nature==1){
            String dest=next.containsKey("arcanaworld:plant")?"arcanaworld:plant":"arcanaworld:poison";
            for(var entry:natureReceipts.entrySet())if(entry.getValue().isEmpty())result=result.redeemNature(entry.getKey(),dest);
        }
        return result;
    }
    public PlayerArcana withMeditationTicks(int ticks){
        if(ticks==meditationTicks)return this;
        return new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,
            natureReceipts,training,magic,coreExperienceMilli,ticks);
    }
    public PlayerArcana awardCore(long offeredMilli,CultivationRules.Source source){
        if(fixture||coreRealm>=6||schools.isEmpty())return this;
        long next=CultivationRules.award(source,CultivationRules.Axis.CORE,coreExperienceMilli,offeredMilli,
            CultivationRules.coreThresholdMilli(coreRealm)).progressMilli();
        if(next==coreExperienceMilli)return this;
        return new PlayerArcana(221,false,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,
            natureReceipts,training,magic,next,meditationTicks);
    }
    public PlayerArcana awardElement(String school,long offeredMilli,long threshold,CultivationRules.Source source){
        var previous=schools.get(school);
        if(fixture||previous==null||previous.elementalRealm()>=4||threshold<=0)return this;
        long next=CultivationRules.award(source,CultivationRules.Axis.ELEMENTAL,previous.elementalExperienceMilli(),offeredMilli,threshold).progressMilli();
        if(next==previous.elementalExperienceMilli())return this;
        var updated=new HashMap<>(schools);updated.put(school,new School(previous.elementalRealm(),next,previous.mastery()));
        return with(mana,cooldowns,updated,lastCombatTick,regenBlockedUntil);
    }
    public PlayerArcana cultivationDeath(boolean insured){
        if(fixture||insured)return this;
        var updated=new HashMap<String,School>();
        schools.forEach((id,s)->updated.put(id,new School(s.elementalRealm(),
            CultivationRules.elementalAfterDeath(s.elementalExperienceMilli(),false),s.mastery())));
        return new PlayerArcana(221,false,coreRealm,updated,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,
            natureReceipts,training,magic,CultivationRules.coreAfterDeath(coreExperienceMilli,false),meditationTicks);
    }
    /** Idempotent rank CAS. Preconditions and catalyst settlement are server-adapter responsibilities. */
    public Optional<PlayerArcana> advanceCultivation(String school,int before,int after){
        if(fixture||schools.isEmpty()||before<1||after!=before+1)return Optional.empty();
        if(school==null){
            if(after>6)return Optional.empty();
            if(coreRealm==after)return Optional.of(this);
            if(coreRealm!=before)return Optional.empty();
            return Optional.of(new PlayerArcana(221,false,after,schools,activeSchool,mana,cooldowns,lastCombatTick,
                regenBlockedUntil,natureReceipts,training,magic,0,meditationTicks));
        }
        var current=schools.get(school);
        if(current==null||after>4)return Optional.empty();
        if(current.elementalRealm()==after)return Optional.of(this);
        if(current.elementalRealm()!=before)return Optional.empty();
        var updated=new HashMap<>(schools);updated.put(school,new School(after,0,current.mastery()));
        return Optional.of(with(mana,cooldowns,updated,lastCombatTick,regenBlockedUntil));
    }
}
