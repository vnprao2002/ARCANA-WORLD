package com.arcanaworld.network;
import com.arcanaworld.magic.CastService;
import java.util.*;

/** Bounded presentation dedup. Transform sequence cannot suppress distinct one-shot impacts. */
public final class EventWindow {
    private final UUID session;private final String dimension;private final int capacity;private final long ttl;
    private final LinkedHashMap<Long,Long> seen=new LinkedHashMap<>();
    private final LinkedHashMap<CastService.Identity,Long> terminal=new LinkedHashMap<>();
    public EventWindow(UUID session,String dimension,int capacity,long ttl){if(capacity<1||ttl<1)throw new IllegalArgumentException();this.session=session;this.dimension=dimension;this.capacity=capacity;this.ttl=ttl;}
    public boolean accept(CastService.Event event,long now){
        if(!session.equals(event.cast().session())||!dimension.equals(event.dimension())||event.tick()>now||now-event.tick()>ttl)return false;
        seen.entrySet().removeIf(e->now-e.getValue()>ttl);terminal.entrySet().removeIf(e->now-e.getValue()>ttl);
        if(seen.containsKey(event.eventId())||terminal.containsKey(event.cast()))return false;
        seen.put(event.eventId(),now);
        if(event.phase()==CastService.Phase.END||event.phase()==CastService.Phase.CANCEL)terminal.put(event.cast(),now);
        while(seen.size()>capacity)seen.remove(seen.keySet().iterator().next());
        while(terminal.size()>capacity)terminal.remove(terminal.keySet().iterator().next());return true;
    }
}
