package com.arcanaworld.combat;

import com.arcanaworld.magic.EffectiveSkill;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Created on the release tick from server body-center/facing; presentation uses this same box. */
public final class CastRelease {
    private final UUID id;
    private final EffectiveSkill skill;
    private final OrientedBox box;
    private final Set<UUID> targets = new HashSet<>();
    public CastRelease(UUID id, EffectiveSkill skill, double x, double y, double z, double facingX, double facingZ) {
        if (id == null || skill == null) throw new IllegalArgumentException("Missing server cast identity");
        this.id = id; this.skill = skill;
        var definition = skill.definition();
        box = new OrientedBox(x, y, z, facingX, facingZ, definition.width(), definition.height(), definition.length());
    }
    public boolean claimTarget(UUID target, OrientedBox.Bounds targetBounds) {
        if (target == null || targets.size() >= skill.definition().maxTargets() || !box.intersects(targetBounds)) return false;
        return targets.add(target);
    }
    public UUID id() { return id; }
    public OrientedBox box() { return box; }
    public EffectiveSkill skill() { return skill; }
}
