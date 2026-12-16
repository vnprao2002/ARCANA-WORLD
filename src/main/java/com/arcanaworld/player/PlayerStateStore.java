package com.arcanaworld.player;
import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.data.PassiveParameters;

import com.google.gson.*;
import com.arcanaworld.mana.ManaEconomyManager;
import java.util.*;

/** Server-thread owned state. No live mutable collections escape this service. */
public final class PlayerStateStore {
    public static final int SCHEMA = 221;
    public record DeathReceipt(long sequence,boolean insured,int cost) {}
    public record View(int realm, double mana, String activeSchool, Set<String> awakened,
                       Map<String,Integer> elemental, Map<String,Integer> mastery, Map<String,Long> cooldowns,
                       boolean stance, int charge, List<String> loadout, long credits) {
        public View {
            awakened=Set.copyOf(awakened); elemental=Map.copyOf(elemental); mastery=Map.copyOf(mastery);
            cooldowns=Map.copyOf(cooldowns); loadout=List.copyOf(loadout);
        }
    }
    private static final class State {
        int realm=1; double mana=100; String activeSchool=""; Set<String> awakened=new HashSet<>();
        Map<String,Integer> elemental=new HashMap<>(), mastery=new HashMap<>(); Map<String,Long> cooldowns=new HashMap<>();
        boolean stance; int charge; List<String> loadout=new ArrayList<>(Collections.nCopies(4,""));
        long credits, windowStart=-1, lastCapsule=-120, combatUntil; int capsuleUses;
        long deathSequence; DeathReceipt lastDeath;
        double lastStandShield; long lastStandExpires;
        OnboardingProgress onboarding=OnboardingProgress.fresh();
    }
    private final Map<UUID,State> players=new HashMap<>();
    private final Map<UUID,Map<UUID,Integer>> reservations=new HashMap<>();
    private long clock;
    public long clock(){return clock;}
    public void tick(Collection<UUID> online) {
        clock=Math.addExact(clock,1);
        for(UUID id:online){State s=state(id); double regen=ManaEconomyManager.calculateManaRegenPerSecond(s.realm, clock<s.combatUntil,0)/20;
            s.mana=Math.min(ManaEconomyManager.getBaseRealmMana(s.realm),s.mana+regen);
            var voltage=PassiveParameters.current().lightning();if(s.activeSchool.equals("arcanaworld:lightning")&&clock>=s.combatUntil+voltage.decayDelayTicks()&&(clock-s.combatUntil-voltage.decayDelayTicks())%20==0)s.charge=Math.max(0,s.charge-voltage.decayPerSecond());}
    }
    private State state(UUID id){return players.computeIfAbsent(Objects.requireNonNull(id),k->new State());}
    public View view(UUID id){State s=state(id);return new View(s.realm,s.mana,s.activeSchool,s.awakened,s.elemental,s.mastery,s.cooldowns,s.stance,s.charge,s.loadout,s.credits);}
    public OnboardingProgress onboarding(UUID id){return state(id).onboarding;}
    /** Compare-and-set prevents a duplicate event from replacing newer tutorial/receipt state. */
    public void onboarding(UUID id,OnboardingProgress expected,OnboardingProgress next){
        State s=state(id);if(!s.onboarding.equals(expected))throw new IllegalStateException("Stale tutorial transition");
        s.onboarding=Objects.requireNonNull(next);
    }
    /** Operator/test setup and later progression writer. It never changes another subsystem's state. */
    public void progress(UUID id,int realm,String school,int elemental,int mastery){
        if(realm<1||realm>6||!ContentCatalog.schools().containsKey(school)||elemental<1||elemental>4||mastery<1||mastery>1000)
            throw new IllegalArgumentException("Invalid progression");
        State s=state(id); if(!s.awakened.contains(school)&&s.awakened.size()>=5)throw new IllegalStateException("Five school limit");
        s.realm=realm; s.awakened.add(school); s.elemental.put(school,elemental); s.mastery.put(school,mastery);
        switchSchool(id,school);
    }
    public void switchSchool(UUID id,String school){State s=state(id);if(!s.awakened.contains(school))throw new IllegalArgumentException("School not awakened");
        s.activeSchool=school;s.stance=false;s.charge=0;cancelReservations(id);}
    public void loadout(UUID id,List<String> slots,ContentCatalog.Snapshot snapshot){
        if(slots.size()!=4)throw new IllegalArgumentException("Four slots required"); State s=state(id);
        for(int i=0;i<4;i++){String skill=slots.get(i);if(skill.isEmpty())continue;var def=snapshot.skills().get(skill);
            if(def==null||def.tier()!=i+1||!s.awakened.contains(def.school()))throw new IllegalArgumentException("Invalid loadout");}
        s.loadout=new ArrayList<>(slots);
    }
    public boolean reserve(UUID id,UUID token,int amount){if(amount<0)throw new IllegalArgumentException("Negative mana");
        State s=state(id);var r=reservations.computeIfAbsent(id,k->new HashMap<>());if(r.containsKey(token))return false;
        if(s.mana-r.values().stream().mapToInt(Integer::intValue).sum()<amount)return false;r.put(token,amount);return true;}
    public boolean commit(UUID id,UUID token,String skill,long cooldown){var r=reservations.get(id);Integer cost=r==null?null:r.remove(token);
        if(cost==null)return false;State s=state(id);if(s.mana<cost)throw new IllegalStateException("Reservation invariant");
        s.mana-=cost;s.cooldowns.put(skill,Math.addExact(clock,cooldown));return true;}
    public void release(UUID id,UUID token){var r=reservations.get(id);if(r!=null)r.remove(token);}
    public void cancelReservations(UUID id){reservations.remove(id);}
    public int outstanding(UUID id){return reservations.getOrDefault(id,Map.of()).values().stream().mapToInt(Integer::intValue).sum();}
    public boolean ready(UUID id,String key){return state(id).cooldowns.getOrDefault(key,0L)<=clock;}
    public void cooldown(UUID id,String key,long ticks){if(ticks<0)throw new IllegalArgumentException();state(id).cooldowns.put(key,Math.addExact(clock,ticks));}
    public void credits(UUID id,long amount){if(amount<0)throw new IllegalArgumentException();state(id).credits=amount;}
    /** Ordinary-death transaction only. Arena policy is deliberately outside this service until approved. */
    public DeathReceipt recordOrdinaryDeath(UUID id,long sequence,boolean insuranceEnabled){State s=state(id);
        if(sequence==s.deathSequence&&s.lastDeath!=null)return s.lastDeath;
        if(sequence!=s.deathSequence+1)throw new IllegalArgumentException("Stale or skipped death sequence");
        boolean insured=insuranceEnabled&&s.credits>=500;int cost=insured?500:0;
        s.credits-=cost;s.deathSequence=sequence;s.lastDeath=new DeathReceipt(sequence,insured,cost);return s.lastDeath;
    }
    public void combat(UUID id){state(id).combatUntil=Math.addExact(clock,160);}
    public void resetPassiveState(UUID id){State s=state(id);s.stance=false;s.charge=0;}
    public double lastStandShield(UUID id){State s=state(id);return clock<s.lastStandExpires?s.lastStandShield:0;}
    public void lastStandShield(UUID id,double amount,long duration){
        if(!Double.isFinite(amount)||amount<0||duration<0)throw new IllegalArgumentException("Invalid shield grant");
        State s=state(id);s.lastStandShield=amount;s.lastStandExpires=Math.addExact(clock,duration);
    }
    public double absorbLastStand(UUID id,double damage){
        if(!Double.isFinite(damage)||damage<0)throw new IllegalArgumentException("Invalid shield damage");
        State s=state(id);double absorbed=Math.min(damage,lastStandShield(id));s.lastStandShield-=absorbed;return damage-absorbed;
    }
    public boolean toggle(UUID id,boolean hardCc,boolean casting){State s=state(id);var school=ContentCatalog.schools().get(s.activeSchool);
        if(school==null||school.type()!=ContentCatalog.PassiveType.B||hardCc||casting||!ready(id,"stance:"+s.activeSchool))return false;
        int cd=switch(s.activeSchool){case "arcanaworld:shadow"->160;case "arcanaworld:gravity"->PassiveParameters.current().gravity().stanceCooldownTicks();default->120;};
        s.stance=!s.stance;cooldown(id,"stance:"+s.activeSchool,cd);return true;}
    public boolean charge(UUID id,boolean validHostile){return charge(id,validHostile,false);}
    public boolean consumeCharge(UUID id,int amount){
        if(amount<=0)throw new IllegalArgumentException("Invalid charge cost");State s=state(id);
        if(s.charge<amount)return false;s.charge-=amount;return true;
    }
    public boolean charge(UUID id,boolean validHostile,boolean ultimate){State s=state(id);var school=ContentCatalog.schools().get(s.activeSchool);
        if(!validHostile||school==null||school.type()!=ContentCatalog.PassiveType.D||clock>=s.combatUntil)return false;
        boolean lightning=s.activeSchool.equals("arcanaworld:lightning");var voltage=PassiveParameters.current().lightning();s.charge=Math.min(lightning?voltage.capacity():3,s.charge+(lightning?(ultimate?voltage.ultimateCharge():voltage.normalCharge()):1));return true;}
    public boolean trigger(UUID id,String passive,long icd,boolean eligible){var school=ContentCatalog.schools().get(state(id).activeSchool);
        if(!eligible||school==null||school.type()!=ContentCatalog.PassiveType.C||!school.passiveId().equals(passive)||!ready(id,passive))return false;
        cooldown(id,passive,icd);return true;}
    public double capsule(UUID id,boolean master){State s=state(id);if(clock-s.lastCapsule<120)return 0;
        if(s.windowStart<0||clock-s.windowStart>=600){s.windowStart=clock;s.capsuleUses=0;}
        s.lastCapsule=clock;int use=++s.capsuleUses;double amount=60*(master?1.15:1)*(use<=2?1:use<=4?.5:.25);
        s.mana=Math.min(ManaEconomyManager.getBaseRealmMana(s.realm),s.mana+amount);return amount;}
    public void death(UUID id,ContentCatalog.Snapshot snapshot){State s=state(id);cancelReservations(id);s.stance=false;s.charge=0;s.windowStart=-1;s.capsuleUses=0;
        s.mana=ManaEconomyManager.getBaseRealmMana(s.realm)*.5;s.lastStandShield=0;s.lastStandExpires=0;
        s.cooldowns.keySet().removeIf(k->snapshot.skills().containsKey(k)&&snapshot.skills().get(k).tier()<4);}
    public JsonObject save(){JsonObject root=new JsonObject();root.addProperty("schema",SCHEMA);root.addProperty("clock",clock);JsonObject data=new JsonObject();
        Gson gson=new Gson();players.forEach((id,s)->data.add(id.toString(),gson.toJsonTree(s)));root.add("players",data);return root;}
    public static PlayerStateStore load(JsonObject root){
        if(ContentCatalog.integer(root,"schema",SCHEMA,SCHEMA)!=SCHEMA)throw new IllegalArgumentException("Unsupported schema");
        PlayerStateStore result=new PlayerStateStore();JsonElement tick=root.get("clock");
        if(tick==null||!tick.isJsonPrimitive()||!tick.getAsJsonPrimitive().isNumber()||!tick.getAsString().matches("[0-9]+"))throw new IllegalArgumentException("Invalid clock");
        result.clock=Long.parseLong(tick.getAsString());if(result.clock<0)throw new IllegalArgumentException("Clock overflow");
        JsonObject players=root.getAsJsonObject("players");if(players==null)throw new IllegalArgumentException("Missing players");
        Gson gson=new Gson();for(var entry:players.entrySet()){UUID id=UUID.fromString(entry.getKey());
            JsonObject record=entry.getValue().getAsJsonObject();
            for(String required:List.of("realm","mana","activeSchool","awakened","elemental","mastery","cooldowns","stance","charge","loadout","credits","windowStart","lastCapsule","combatUntil","capsuleUses","deathSequence"))
                if(!record.has(required)||record.get(required).isJsonNull())throw new IllegalArgumentException("Missing player field "+required);
            State s=gson.fromJson(record,State.class);
            if(s==null||s.realm<1||s.realm>6||!Double.isFinite(s.mana)||s.mana<0||s.mana>ManaEconomyManager.getBaseRealmMana(s.realm)||s.awakened==null||s.awakened.size()>5||!ContentCatalog.schools().keySet().containsAll(s.awakened)
                ||s.activeSchool==null||(!s.activeSchool.isEmpty()&&!s.awakened.contains(s.activeSchool))||s.cooldowns==null||s.cooldowns.values().stream().anyMatch(v->v==null||v<0)||s.loadout==null||s.loadout.size()!=4||s.loadout.stream().anyMatch(Objects::isNull)
                ||s.elemental==null||s.mastery==null||!s.awakened.containsAll(s.elemental.keySet())||!s.awakened.containsAll(s.mastery.keySet())||s.charge<0||s.charge>(s.activeSchool.equals("arcanaworld:lightning")?100:3)||s.credits<0||s.capsuleUses<0||s.windowStart< -1||s.windowStart>result.clock||s.lastCapsule< -120||s.lastCapsule>result.clock||s.combatUntil<0||s.deathSequence<0
                ||(s.deathSequence>0&&(s.lastDeath==null||s.lastDeath.sequence()!=s.deathSequence||s.lastDeath.cost()!=(s.lastDeath.insured()?500:0))))throw new IllegalArgumentException("Invalid player: "+id);
            if(!Double.isFinite(s.lastStandShield)||s.lastStandShield<0||s.lastStandExpires<0)throw new IllegalArgumentException("Invalid Last Stand state");
            if(s.onboarding==null)throw new IllegalArgumentException("Invalid tutorial state");
            if(s.loadout.stream().anyMatch(skill->!skill.isEmpty()&&!ContentCatalog.knownSkillIds().contains(skill)))throw new IllegalArgumentException("Unknown saved skill ID");
            for(String school:s.awakened)if(s.elemental.getOrDefault(school,0)<1||s.elemental.get(school)>4||s.mastery.getOrDefault(school,0)<1||s.mastery.get(school)>1000)throw new IllegalArgumentException("Invalid progression: "+id);
            result.players.put(id,s);}
        return result;
    }
}
