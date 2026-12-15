package com.arcanaworld.network;

import java.util.UUID;

/** One connection's current server-issued contract; every re-handshake invalidates the old lease. */
public final class HandshakeLease {
    public record Contract(UUID token,long revision,String dimension) {}
    public Contract contract(){if(token==null)throw new IllegalStateException("No lease");return new Contract(token,revision,dimension);}
    private UUID token;
    private long revision;
    private String dimension;
    private boolean ready;
    public UUID begin(long revision,String dimension){this.revision=revision;this.dimension=dimension;ready=false;return token=UUID.randomUUID();}
    public boolean acknowledge(UUID token,long revision,String dimension){
        if(!matches(token,revision,dimension))return false;ready=true;return true;
    }
    public boolean accepts(UUID token,long revision,String dimension){return ready&&matches(token,revision,dimension);}
    private boolean matches(UUID token,long revision,String dimension){return this.token!=null&&this.token.equals(token)&&this.revision==revision&&this.dimension.equals(dimension);}
    public boolean ready(){return ready;}
}
