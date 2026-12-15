package com.arcanaworld.remake;
import java.util.*;

/** Bounded child-effect ownership; counts are shared across all casts owned by a player. */
public final class OwnedResources {
    public enum Kind { PROJECTILE, ZONE, TEMP_BLOCK }
    private record Resource(CastService.Identity cast,UUID player,Kind kind,long expires,Runnable cleanup) {}
    private final Map<CastService.Identity,UUID> owners=new HashMap<>();
    private final Map<UUID,Resource> resources=new LinkedHashMap<>();
    public void bind(CastService.Identity cast,UUID player){if(owners.putIfAbsent(cast,player)!=null)throw new IllegalStateException("Already bound");}
    public Optional<UUID> acquire(CastService.Identity cast,Kind kind,long now,long lifetime,Runnable cleanup){
        UUID player=owners.get(cast);if(player==null||lifetime<1)throw new IllegalArgumentException("Invalid owner/lifetime");
        int cap=switch(kind){case PROJECTILE->12;case ZONE->2;case TEMP_BLOCK->24;};
        if(resources.values().stream().filter(r->r.player().equals(player)&&r.kind()==kind).count()>=cap)return Optional.empty();
        if(kind==Kind.PROJECTILE)lifetime=Math.min(lifetime,100);
        UUID id=UUID.randomUUID();resources.put(id,new Resource(cast,player,kind,Math.addExact(now,lifetime),Objects.requireNonNull(cleanup)));return Optional.of(id);
    }
    public void release(UUID id){Resource r=resources.remove(id);if(r!=null)r.cleanup().run();}
    public void tick(long now){for(var e:List.copyOf(resources.entrySet()))if(e.getValue().expires()<=now)release(e.getKey());}
    public boolean empty(CastService.Identity cast){return resources.values().stream().noneMatch(r->r.cast().equals(cast));}
    public void finish(CastService.Identity cast){if(!empty(cast))throw new IllegalStateException("Resources still active");owners.remove(cast);}
    public void cleanup(UUID player){for(var e:List.copyOf(resources.entrySet()))if(e.getValue().player().equals(player))release(e.getKey());owners.entrySet().removeIf(e->e.getValue().equals(player));}
    public void cleanupCast(CastService.Identity cast){for(var e:List.copyOf(resources.entrySet()))if(e.getValue().cast().equals(cast))release(e.getKey());owners.remove(cast);}
    public int count(){return resources.size();}
}
