package com.arcanaworld.player;

import com.arcanaworld.progression.MasteryAwards;
import com.arcanaworld.progression.SchoolMastery;
import java.util.Map;

/** The three progression axes are separate; an unregistered player has no school. */
public record PlayerArcana(int schema_version, boolean fixture, int coreRealm,
        Map<String, School> schools, String activeSchool, double mana, Map<String, Long> cooldowns,
        long lastCombatTick, long regenBlockedUntil, Map<java.util.UUID,String> natureReceipts,
        com.arcanaworld.training.TrainingProgress training,MagicState magic) {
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
        for(var school:magic.passives().keySet())if(!schools.containsKey(school.id()))throw new IllegalArgumentException("Passive for an unawakened school");
        for(String assigned:natureReceipts.values())
            if(!assigned.isEmpty() && !assigned.equals("arcanaworld:poison") && !assigned.equals("arcanaworld:plant"))
                throw new IllegalArgumentException("Nature receipt assigned to a non-nature school");
        if (schema_version != 221 || coreRealm < 1 || coreRealm > 6 || schools.size() > 5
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
    public static int maximumMana(int core) { return switch (core) { case 1 -> 100; case 2 -> 250; case 3 -> 450; case 4 -> 800; case 5 -> 1500; case 6 -> 3000; default -> throw new IllegalArgumentException("Core realm"); }; }
    public double regeneration(long now) {
        if (now < regenBlockedUntil) return 0;
        boolean combat = now - lastCombatTick < 160;
        return (combat ? new double[]{.5,1,1.8,2.8,4,6} : new double[]{1.5,2.5,4,6.5,10,15})[coreRealm-1] / 20;
    }
    public PlayerArcana with(double nextMana, Map<String, Long> cds, Map<String, School> progress, long combat, long delay) {
        return new PlayerArcana(221, fixture, coreRealm, progress, activeSchool, nextMana, cds, combat, delay, natureReceipts,training,magic);
    }
    /** Exactly25 nature EXP; this is never Fire EXP or Mastery EXP. Empty school means durable pending. */
    public PlayerArcana receiveNature(java.util.UUID operation) {
        if(natureReceipts.containsKey(operation))return this;
        var receipts=new java.util.HashMap<>(natureReceipts);receipts.put(operation,"");
        var pending=new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,receipts,training,magic);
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
        return new PlayerArcana(221,fixture,coreRealm,progress,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,receipts,training,magic);
    }
    public PlayerArcana withTraining(com.arcanaworld.training.TrainingProgress next){return new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,next,magic);}
    public PlayerArcana withMagic(MagicState next){return new PlayerArcana(221,fixture,coreRealm,schools,activeSchool,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,training,next);}
    public PlayerArcana selectSchool(String selected,long now){
        if(!schools.containsKey(selected)||selected.equals(activeSchool))throw new IllegalArgumentException("School not awakened or already active");
        if(now<magic.schoolSwitchReadyAt())throw new IllegalStateException("School switch cooldown");
        var next=activeSchool.isEmpty()?new MagicState(Math.addExact(now,10),magic.passives(),magic.rescueUntil()):magic.switchSchool(com.arcanaworld.magic.MagicSchool.byId(activeSchool),now);
        return new PlayerArcana(221,fixture,coreRealm,schools,selected,mana,cooldowns,lastCombatTick,regenBlockedUntil,natureReceipts,training,next);
    }
}
