package com.arcanaworld.client;

import com.arcanaworld.presentation.SkillDamagePreview;
import java.util.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;

/** Read-only client view of server-synced Arcana state. Never invents gameplay numbers. */
public final class ClientArcanaState {
    public record SkillView(
        String id, int slot, boolean unlocked, boolean ultimate,
        int castTicks, int cooldownTicks, int manaCost, long cooldown,
        String shape, double range, double damage, double baseDamage,
        double width, double height, double length, double radius, double angle,
        int maxTargets, int duration, double dps, double burstDamage, int burstDelay
    ) {
        public Identifier iconTexture() {
            String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
            return Identifier.of("arcanaworld", "textures/gui/skills/" + path + ".png");
        }
        public SkillDamagePreview damagePreview(){
            return new SkillDamagePreview(damage,baseDamage,dps,duration,burstDamage,burstDelay);
        }
        public boolean ready(double currentMana) {
            return unlocked && cooldown <= 0 && currentMana >= manaCost;
        }
    }

    public record SchoolView(
        String id, int elementalRealm, int masteryLevel, long masteryExp,
        String passiveId, String passiveType,
        boolean stanceAlternate, int passiveCharge, long passiveCooldown, long stanceCooldown, int entropyCycle,
        List<SkillView> skills
    ) {
        public Identifier passiveIconTexture() {
            String path = passiveId.contains(":") ? passiveId.substring(passiveId.indexOf(':') + 1) : passiveId;
            return Identifier.of("arcanaworld", "textures/gui/skills/" + path + ".png");
        }
    }

    private NbtCompound raw = new NbtCompound();
    private final List<SchoolView> schools = new ArrayList<>();
    private SchoolView activeSchoolView;

    public void applyDelta(NbtCompound delta) {
        raw.copyFrom(delta);
        rebuild();
    }

    public void clear() {
        raw = new NbtCompound();
        schools.clear();
        activeSchoolView = null;
    }

    public NbtCompound snapshot() { return raw.copy(); }
    public boolean registered() { return raw.getBoolean("registered"); }
    public boolean fixture() { return raw.getBoolean("fixture"); }
    public String activeSchool() { return raw.getString("active_school"); }
    public int coreRealm() { return raw.getInt("core_realm"); }
    public int elementalRealm() { return raw.getInt("elemental_realm"); }
    public int masteryLevel() { return raw.getInt("mastery_level"); }
    public long masteryExp() { return raw.getLong("mastery_exp"); }
    public long masteryThreshold() { return raw.getLong("mastery_threshold"); }
    public double mana() { return raw.getDouble("mana"); }
    public int maxMana() { return Math.max(1, raw.getInt("max_mana")); }
    public boolean inCombat() { return raw.getBoolean("in_combat"); }
    public String result() { return raw.getString("result"); }
    public long failureTick() { return raw.getLong("failure_tick"); }
    public String castingSkill() { var skill=activeSkill(raw.getInt("casting_slot")-1);return skill==null?"":skill.id(); }
    public long startupRemaining() { return raw.getLong("startup"); }
    public int castingTotal() { var skill=activeSkill(raw.getInt("casting_slot")-1);return skill==null?0:skill.castTicks(); }
    public List<SchoolView> schools() { return schools; }
    public SchoolView activeSchoolView() { return activeSchoolView; }

    public SkillView activeSkill(int slotIndex) {
        if (activeSchoolView == null || slotIndex < 0 || slotIndex >= activeSchoolView.skills().size()) return null;
        return activeSchoolView.skills().get(slotIndex);
    }

    private void rebuild() {
        schools.clear();
        activeSchoolView = null;
        String activeId = raw.getString("active_school");
        var list = raw.getList("schools", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            var c = list.getCompound(i);
            var skillList = new ArrayList<SkillView>();
            var rawSkills = c.getList("skills", NbtElement.COMPOUND_TYPE);
            for (int j = 0; j < rawSkills.size(); j++) {
                var s = rawSkills.getCompound(j);
                skillList.add(new SkillView(
                    s.getString("id"), s.getInt("slot"), s.getBoolean("unlocked"), s.getBoolean("ultimate"),
                    s.getInt("windup"), s.getInt("cooldown_total"), s.getInt("mana_cost"), s.getLong("cooldown"),
                    s.getString("shape"), s.getDouble("range"), s.getDouble("damage"), s.getDouble("base_damage"),
                    s.getDouble("width"), s.getDouble("height"), s.getDouble("length"), s.getDouble("radius"), s.getDouble("angle"),
                    s.getInt("max_targets"), s.getInt("duration"), s.getDouble("dps"), s.getDouble("burst_damage"), s.getInt("burst_delay")
                ));
            }
            var view = new SchoolView(
                c.getString("id"), c.getInt("elemental_realm"), c.getInt("mastery_level"), c.getLong("mastery_exp"),
                c.getString("passive_id"), c.getString("passive_type"),
                c.getBoolean("stance_alternate"), c.getInt("passive_charge"), c.getLong("passive_cooldown"),
                c.getLong("stance_cooldown"), c.getInt("entropy_cycle"), List.copyOf(skillList)
            );
            schools.add(view);
            if (view.id().equals(activeId)) activeSchoolView = view;
        }
    }
}
