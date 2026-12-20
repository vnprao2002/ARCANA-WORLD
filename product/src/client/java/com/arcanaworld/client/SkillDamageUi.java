package com.arcanaworld.client;

import com.arcanaworld.presentation.SkillDamagePreview;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

/** Shared damage readout for the wide book and its compact fallback. */
final class SkillDamageUi {
    private static final String KEY="ui.arcanaworld.skill_damage.";
    private SkillDamageUi(){}

    static SkillDamagePreview read(NbtCompound skill){
        return new SkillDamagePreview(skill.getDouble("damage"),skill.getDouble("base_damage"),
            skill.getDouble("dps"),skill.getInt("duration"),skill.getDouble("burst_damage"),skill.getInt("burst_delay"));
    }

    static Text headline(SkillDamagePreview info){
        return switch(info.headline()){
            case HIT -> label("hit",number(info.hit()));
            case PERIODIC -> label("dps",number(info.baseDps()));
            case DELAYED -> label("burst_short",number(info.burst()));
            case NONE -> Text.empty();
        };
    }

    static List<Text> details(SkillDamagePreview info){
        var lines=new ArrayList<Text>();
        if(info.hit()>0)lines.add(label("hit_detail",number(info.hit()),number(info.baseHit())));
        if(info.baseDps()>0){
            var dps=label("dps_long",number(info.baseDps()));
            if(info.durationTicks()>0)dps.append(" · ").append(label("field_time",number(info.durationTicks()/20.0)));
            lines.add(dps);
        }
        if(info.burst()>0&&info.burstDelayTicks()>0)
            lines.add(label("burst",number(info.burst()),number(info.burstDelayTicks()/20.0)));
        return List.copyOf(lines);
    }

    static String number(double value){
        return String.format(Locale.ROOT,"%.2f",value).replaceFirst("\\.?0+$","");
    }
    private static net.minecraft.text.MutableText label(String key,Object... args){return Text.translatable(KEY+key,args);}
}
