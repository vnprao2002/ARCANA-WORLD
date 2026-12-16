package com.arcanaworld.config;

import com.arcanaworld.data.ContentCatalog;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Bounded transport waiting policy, separate from gameplay tuning and lease validation. */
public record HandshakeParameters(int initialJoinTimeoutTicks,int revalidationTimeoutTicks) {
    public HandshakeParameters {
        if(revalidationTimeoutTicks<20||initialJoinTimeoutTicks<revalidationTimeoutTicks||initialJoinTimeoutTicks>1200)
            throw new IllegalArgumentException("Handshake deadlines must be bounded and ordered");
    }
    private static final HandshakeParameters CURRENT=load();
    public static HandshakeParameters current(){return CURRENT;}
    private static HandshakeParameters load(){
        try(var stream=Objects.requireNonNull(HandshakeParameters.class.getResourceAsStream("/network_parameters.json"),"Missing network parameters")){
            var json=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            return new HandshakeParameters(ContentCatalog.integer(json,"initial_join_timeout_ticks",20,1200),ContentCatalog.integer(json,"revalidation_timeout_ticks",20,1200));
        }catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
    }
}
