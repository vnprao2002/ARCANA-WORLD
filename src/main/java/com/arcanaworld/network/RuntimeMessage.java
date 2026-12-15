package com.arcanaworld.network;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RuntimeMessage(String json) implements CustomPayload {
    public static final Id<RuntimeMessage> S2C=new Id<>(Identifier.of("arcanaworld","r2_message_s2c"));
    public static final PacketCodec<RegistryByteBuf,RuntimeMessage> CODEC=new PacketCodec<>(){
        public void encode(RegistryByteBuf b,RuntimeMessage m){b.writeString(m.json,2048);}
        public RuntimeMessage decode(RegistryByteBuf b){return new RuntimeMessage(b.readString(2048));}
    };
    public RuntimeMessage{if(json==null||json.length()>2048)throw new IllegalArgumentException("Message too large");}
    @Override public Id<? extends CustomPayload> getId(){return S2C;}
    public record Intent(String json) implements CustomPayload {
        public static final Id<Intent> ID=new Id<>(Identifier.of("arcanaworld","r2_message_c2s"));
        public static final PacketCodec<RegistryByteBuf,Intent> CODEC=new PacketCodec<>(){
            public void encode(RegistryByteBuf b,Intent m){b.writeString(m.json,2048);}
            public Intent decode(RegistryByteBuf b){return new Intent(b.readString(2048));}
        };
        public Intent{if(json==null||json.length()>2048||json.indexOf('[')>=0||json.chars().filter(c->c=='{').count()!=1)throw new IllegalArgumentException("Intent must be one bounded flat object");}
        @Override public Id<? extends CustomPayload> getId(){return ID;}
    }
}
