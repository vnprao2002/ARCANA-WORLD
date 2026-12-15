package com.arcanaworld.magic;
import com.arcanaworld.data.ContentCatalog;
import com.arcanaworld.player.PlayerStateStore;

import com.arcanaworld.mana.ManaEconomyManager;
import java.util.*;

/** One server-thread cast owner. Production handlers are installed explicitly in R4, never inferred from legacy AoE. */
public final class CastService {
    public enum Phase { START, RELEASE, IMPACT, CANCEL, END }
    public record Identity(UUID session,long cast) {}
    public record Event(Identity cast,long eventId,int sequence,String dimension,String skill,Phase phase,long tick) {}
    public record Request(UUID session,long revision,long requestId,int slot,String dimension,double x,double y,double z) {}
    public record Result(boolean accepted,String reason,Identity cast) {}
    public record HitContext(UUID player,ContentCatalog.Skill skill) {}
    public interface Handler {
        boolean validate(UUID player, ContentCatalog.Skill skill);
        void release(UUID player, ContentCatalog.Skill skill, Identity cast);
    }
    private record Pending(UUID player, UUID reservation, ContentCatalog.Snapshot snapshot, ContentCatalog.Skill skill,
                           Identity id, String dimension,long releaseAt) {}
    private final ContentCatalog catalog; private final PlayerStateStore store;
    private final UUID session=UUID.randomUUID(); private long nextCast,nextEvent;
    private final Map<String,Handler> handlers=new HashMap<>();
    private final Map<UUID,Pending> active=new HashMap<>();
    private final Map<UUID,Long> requests=new HashMap<>();
    private final List<Event> events=new ArrayList<>();
    private final OwnedResources resources=new OwnedResources();
    private final Map<Identity,Pending> released=new HashMap<>();
    public OwnedResources resources(){return resources;}
    public CastService(ContentCatalog catalog,PlayerStateStore store){this.catalog=catalog;this.store=store;}
    public UUID session(){return session;}
    /** Only a currently released, owned cast may report authoritative skill hits. */
    public Optional<HitContext> hitContext(Identity identity){
        Pending pending=released.get(identity);
        return pending==null?Optional.empty():Optional.of(new HitContext(pending.player(),pending.skill()));
    }
    public void register(String id,Handler handler){if(handlers.putIfAbsent(id,Objects.requireNonNull(handler))!=null)throw new IllegalStateException("Duplicate handler");}
    public Result request(UUID player,Request request,boolean alive,boolean hardCc){
        var snapshot=catalog.current();
        if(!session.equals(request.session())||request.revision()!=snapshot.revision())return reject("STALE_SESSION_OR_REVISION");
        if(request.requestId()<0||request.slot()<0||request.slot()>3||request.dimension()==null||!request.dimension().matches("[a-z0-9_.-]+:[a-z0-9_./-]+")
            ||!Double.isFinite(request.x())||!Double.isFinite(request.y())||!Double.isFinite(request.z())||Math.abs(request.x())>1||Math.abs(request.y())>1||Math.abs(request.z())>1
            ||request.x()*request.x()+request.y()*request.y()+request.z()*request.z()<.0001)return reject("INVALID_INTENT");
        if(request.requestId()<=requests.getOrDefault(player,-1L))return reject("DUPLICATE_REQUEST");
        requests.put(player,request.requestId());
        if(!alive||hardCc||active.containsKey(player))return reject("INVALID_PLAYER_STATE");
        var state=store.view(player);String skillId=state.loadout().get(request.slot());var skill=snapshot.skills().get(skillId);
        if(skill==null||!skill.school().equals(state.activeSchool())||!state.awakened().contains(skill.school()))return reject("INVALID_LOADOUT_OR_SCHOOL");
        if(!com.arcanaworld.component.DualGateValidator.isSlotUnlockedByCoreRealm(request.slot(),state.realm())
            ||!com.arcanaworld.component.DualGateValidator.isElementalTierUnlocked(skill.tier(),state.elemental().getOrDefault(skill.school(),0)))return reject("LOCKED");
        if(!store.ready(player,skillId))return reject("COOLDOWN");
        Handler handler=handlers.get(skillId);if(handler==null)return reject("UNMAPPED_EXECUTION_R4_REQUIRED");
        if(!handler.validate(player,skill))return reject("INVALID_TARGET");
        int cost=ManaEconomyManager.calculateEffectiveManaCost(skill.mana(),0);UUID token=UUID.randomUUID();
        if(!store.reserve(player,token,cost))return reject("INSUFFICIENT_MANA");
        Identity identity=new Identity(session,++nextCast);var pending=new Pending(player,token,snapshot,skill,identity,request.dimension(),store.clock()+skill.windupTicks());
        resources.bind(identity,player);active.put(player,pending);emit(pending,Phase.START,0);
        if(skill.windupTicks()==0)release(pending);
        return new Result(true,"ACCEPTED",identity);
    }
    private Result reject(String reason){return new Result(false,reason,null);}
    public void tick(){resources.tick(store.clock());for(var pending:List.copyOf(active.values()))if(pending.releaseAt()<=store.clock())release(pending);
        for(var p:List.copyOf(released.values()))if(resources.empty(p.id()))complete(p);}
    private void release(Pending p){
        Handler handler=handlers.get(p.skill().id());
        if(handler==null||!store.view(p.player()).activeSchool().equals(p.skill().school())||!store.ready(p.player(),p.skill().id())||!handler.validate(p.player(),p.skill())){cancel(p.player());return;}
        if(!store.commit(p.player(),p.reservation(),p.skill().id(),p.skill().cooldownTicks()))throw new IllegalStateException("Missing cast reservation");
        active.remove(p.player());emit(p,Phase.RELEASE,1);
        // Handlers must preflight all failure cases in validate; no legacy fallback on an execution failure.
        released.put(p.id(),p);
        try{handler.release(p.player(),p.skill(),p.id());}catch(RuntimeException e){resources.cleanupCast(p.id());complete(p);throw e;}
        if(resources.empty(p.id()))complete(p);
    }
    private void emit(Pending p,Phase phase,int sequence){events.add(new Event(p.id(),++nextEvent,sequence,p.dimension(),p.skill().id(),phase,store.clock()));}
    private void complete(Pending p){released.remove(p.id());resources.finish(p.id());emit(p,Phase.END,2);}
    public void cancel(UUID id){Pending p=active.remove(id);if(p!=null){store.release(id,p.reservation());resources.finish(p.id());emit(p,Phase.CANCEL,1);}}
    public void disconnect(UUID id){cancel(id);resources.cleanup(id);for(var p:List.copyOf(released.values()))if(p.player().equals(id)){released.remove(p.id());emit(p,Phase.END,2);}store.cancelReservations(id);requests.remove(id);}
    public void stop(){Set<UUID> players=new HashSet<>(active.keySet());released.values().forEach(p->players.add(p.player()));for(UUID id:players)disconnect(id);requests.clear();}
    public boolean casting(UUID id){return active.containsKey(id);}
    public List<Event> drain(){List<Event> result=List.copyOf(events);events.clear();return result;}
}
