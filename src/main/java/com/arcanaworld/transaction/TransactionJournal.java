package com.arcanaworld.transaction;

import com.arcanaworld.data.AtomicStoreFile;
import com.arcanaworld.data.LatencyMetrics;
import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** Synchronous exact-image coordination. Caller must fence concurrent writes and stop on any failure. */
public final class TransactionJournal {
    public record Mutation(String path,byte[] before,byte[] after) {
        public Mutation {before=before==null?null:before.clone();after=Objects.requireNonNull(after).clone();}
        @Override public byte[] before(){return before==null?null:before.clone();}
        @Override public byte[] after(){return after.clone();}
    }
    @FunctionalInterface public interface Checkpoint {void reached(String boundary,UUID transaction) throws IOException;}
    private final Path world,directory;
    private Checkpoint checkpoint=(boundary,id)->{};
    private boolean fenced;
    public TransactionJournal(Path world){this.world=world.toAbsolutePath().normalize();directory=this.world.resolve("data/transactions");}
    public boolean fenced(){return fenced;}
    public void fence(){fenced=true;}
    public void checkpoint(Checkpoint observer){checkpoint=Objects.requireNonNull(observer);}
    private void point(String boundary,UUID id) throws IOException {checkpoint.reached(boundary,id);}
    private Path target(String name) throws IOException {
        if(!name.matches("(?:playerdata/[a-f0-9-]{36}\\.dat|data/arcanaworld_r2\\.dat)"))throw new IOException("Unapproved transaction participant "+name);
        var path=world.resolve(name).normalize();
        if(!path.startsWith(world))throw new IOException("Participant outside world");
        for(var p=path;p!=null&&p.startsWith(world);p=p.getParent())if(Files.isSymbolicLink(p))throw new IOException("Symlink participant");
        return path;
    }
    private static String hash(byte[] bytes){
        if(bytes==null)return "ABSENT";
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    private byte[] read(Path p) throws IOException {
        if(!Files.exists(p))return null;
        if(Files.size(p)>64L*1024*1024)throw new IOException("Participant exceeds64MiB");return Files.readAllBytes(p);
    }
    public Mutation mutation(String relative,byte[] after) throws IOException {
        if(after.length>64L*1024*1024)throw new IOException("After image exceeds64MiB");return new Mutation(relative,read(target(relative)),after);
    }
    private JsonObject record(UUID id,UUID owner,String kind,List<Mutation> mutations){
        var j=new JsonObject();j.addProperty("version",1);j.addProperty("id",id.toString());j.addProperty("owner",owner.toString());j.addProperty("kind",kind);
        var entries=new JsonArray();for(var m:mutations){var e=new JsonObject();e.addProperty("path",m.path());e.addProperty("before_hash",hash(m.before));e.addProperty("after_hash",hash(m.after));
            if(m.before!=null)e.addProperty("before",Base64.getEncoder().encodeToString(m.before));e.addProperty("after",Base64.getEncoder().encodeToString(m.after));entries.add(e);}
        j.add("entries",entries);return j;
    }
    private void publish(JsonObject j,String stage) throws IOException {
        j.addProperty("stage",stage);j.remove("checksum");j.addProperty("checksum",hash(j.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));var file=directory.resolve(j.get("id").getAsString()+".json");
        long start=System.nanoTime();try{AtomicStoreFile.write(file,j.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),p->point("JOURNAL_"+stage+"_PRE_REPLACE",UUID.fromString(j.get("id").getAsString())));}
        finally{LatencyMetrics.record("journal_write",System.nanoTime()-start);}
    }
    private List<Mutation> decode(JsonObject j) throws IOException {
        var result=new ArrayList<Mutation>();Set<String> names=new HashSet<>();
        var entries=j.getAsJsonArray("entries");if(entries==null||entries.size()!=2)throw new IOException("Expected player and mod participants");
        for(var row:entries){var e=row.getAsJsonObject();String path=e.get("path").getAsString();target(path);if(!names.add(path))throw new IOException("Duplicate participant");
            byte[] before=e.has("before")?Base64.getDecoder().decode(e.get("before").getAsString()):null;
            byte[] after=Base64.getDecoder().decode(e.get("after").getAsString());
            if(after.length>64L*1024*1024||before!=null&&before.length>64L*1024*1024||!hash(before).equals(e.get("before_hash").getAsString())||!hash(after).equals(e.get("after_hash").getAsString()))throw new IOException("Journal image hash/size mismatch");
            result.add(new Mutation(path,before,after));}
        String owner=j.get("owner").getAsString();UUID.fromString(owner);
        if(!names.equals(Set.of("playerdata/"+owner+".dat","data/arcanaworld_r2.dat")))throw new IOException("Owner/participant mismatch");
        return result;
    }
    private void validate(List<Mutation> mutations,boolean prepared) throws IOException {
        for(var m:mutations){String current=hash(read(target(m.path())));
            if(!current.equals(hash(m.before))&&(prepared||!current.equals(hash(m.after))))throw new IOException("Ambiguous participant, original retained: "+m.path());}
    }
    private void apply(UUID id,List<Mutation> mutations,boolean recovery) throws IOException {
        for(int i=0;i<mutations.size();i++){var m=mutations.get(i);long start=System.nanoTime();
            final int index=i;
            try{if(!hash(read(target(m.path()))).equals(hash(m.after)))AtomicStoreFile.write(target(m.path()),m.after,p->point((recovery?"RECOVERY_":"")+"TARGET_"+index+"_PRE_REPLACE",id));}
            finally{LatencyMetrics.record("transaction_participant_io",System.nanoTime()-start);}
            point((recovery?"RECOVERY_":"")+"AFTER_TARGET_"+i,id);
        }
    }
    private void finish(JsonObject j) throws IOException {
        // Receipt keeps hashes/identity, not stale full inventory images. APPLIED must never replay.
        for(var row:j.getAsJsonArray("entries")){var e=row.getAsJsonObject();e.remove("before");e.remove("after");}
        publish(j,"APPLIED");
    }
    public UUID execute(UUID owner,String kind,List<Mutation> mutations,Runnable applyMemory) throws IOException {
        if(fenced)throw new IOException("Transaction storage fenced");UUID id=UUID.randomUUID();long start=System.nanoTime();
        try{
            var j=record(id,owner,kind,mutations);mutations=decode(j);validate(mutations,true);
            point("BEFORE_PREPARE",id);publish(j,"PREPARED");point("AFTER_PREPARE",id);
            point("BEFORE_COMMIT",id);publish(j,"COMMITTED");point("AFTER_COMMIT",id);
            applyMemory.run();apply(id,mutations,false);point("BEFORE_APPLIED",id);finish(j);point("AFTER_APPLIED",id);return id;
        }catch(IOException|RuntimeException failure){fenced=true;throw failure;}
        finally{LatencyMetrics.record("transaction_total",System.nanoTime()-start);}
    }
    public void recover() throws IOException {
        long start=System.nanoTime();fenced=true;
        try{
            target("data/arcanaworld_r2.dat"); // also reject symlink ancestors of the journal directory
            if(!Files.exists(directory)){fenced=false;return;}
            if(Files.isSymbolicLink(directory))throw new IOException("Symlink journal directory");
            List<Path> files;try(var stream=Files.list(directory)){files=stream.filter(p->p.getFileName().toString().endsWith(".json")).sorted().toList();}
            var pending=new LinkedHashMap<JsonObject,List<Mutation>>();Set<String> participants=new HashSet<>();
            for(var file:files){
                try{
                    if(Files.isSymbolicLink(file)||Files.size(file)>384L*1024*1024)throw new IOException("Unsafe journal file");
                    var j=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                    String checksum=j.get("checksum").getAsString();j.remove("checksum");
                    if(!checksum.equals(hash(j.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8))))throw new IOException("Journal checksum mismatch");
                    UUID id=UUID.fromString(j.get("id").getAsString());UUID.fromString(j.get("owner").getAsString());
                    if(j.get("version").getAsInt()!=1||!file.getFileName().toString().equals(id+".json"))throw new IOException("Journal identity/version mismatch");
                    String stage=j.get("stage").getAsString();
                    if(stage.equals("APPLIED")||stage.equals("ABORTED"))continue;
                    if(!Set.of("PREPARED","COMMITTED").contains(stage))throw new IOException("Unknown journal stage");
                    var changes=decode(j);validate(changes,stage.equals("PREPARED"));
                    for(var m:changes)if(!participants.add(m.path()))throw new IOException("Overlapping unresolved transactions");
                    pending.put(j,changes);
                }catch(Exception corrupt){try{AtomicStoreFile.quarantineCopy(file);}catch(IOException copy){corrupt.addSuppressed(copy);}throw new IOException("Journal recovery rejected; original retained: "+file,corrupt);}
            }
            for(var entry:pending.entrySet()){
                var j=entry.getKey();UUID id=UUID.fromString(j.get("id").getAsString());
                if(j.get("stage").getAsString().equals("PREPARED")){publish(j,"ABORTED");continue;}
                point("RECOVERY_BEFORE_REPLAY",id);apply(id,entry.getValue(),true);point("RECOVERY_BEFORE_APPLIED",id);finish(j);point("RECOVERY_AFTER_APPLIED",id);
            }
            fenced=false;
        }finally{LatencyMetrics.record("recovery_total",System.nanoTime()-start);}
    }
}
