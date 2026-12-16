package com.arcanaworld.client.gui;
import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.gui.theme.*;
import com.arcanaworld.client.gui.widget.InterfaceButton;
import com.google.gson.JsonObject;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.Locale;

/** Own registrar GUI: local presentation of a server-issued view, with bounded action intents. */
public final class RegistrationScreen extends Screen {
    private final JsonObject view;
    private InterfaceLayout layout;
    private boolean submitted;
    public RegistrationScreen(JsonObject view){super(Text.translatable("interface.arcanaworld.registration_official"));this.view=view.deepCopy();}
    private String stage(){return view.get("stage").getAsString().toLowerCase(Locale.ROOT);}
    @Override protected void init(){
        layout=InterfaceLayout.fit(width,height);int x=layout.x(),y=layout.y(),w=layout.width(),h=layout.height();
        addDrawableChild(new InterfaceButton(x+w-26,y+8,18,18,Text.translatable("interface.arcanaworld.close"),this::close));
        if(w<120||h<150)return;
        String action=switch(stage()){case "new"->"register";case "ready","failed"->"start";case "completed"->"claim_items";default->"none";};
        var primary=new InterfaceButton(x+8,y+h-56,w-16,20,Text.translatable("interface.arcanaworld.training_action."+action),()->send(action)).primary();
        primary.active=!action.equals("none")&&(!action.equals("claim_items")||view.get("lootPending").getAsBoolean());addDrawableChild(primary);
        boolean cancel=stage().equals("ready")||stage().equals("failed")||stage().equals("active");
        addDrawableChild(new InterfaceButton(x+8,y+h-30,w-16,20,Text.translatable(cancel?"interface.arcanaworld.training_action.cancel":"gui.back"),cancel?()->send("cancel"):this::close));
    }
    private void send(String action){if(submitted)return;var intent=new JsonObject();intent.addProperty("kind","onboarding");intent.addProperty("action",action);submitted=RuntimeProtocolClient.sendIntent(intent);if(submitted)children().forEach(child->{if(child instanceof InterfaceButton button)button.active=false;});}
    @Override public void renderBackground(DrawContext context,int mx,int my,float delta){
        super.renderBackground(context,mx,my,delta);if(layout==null)return;int x=layout.x(),y=layout.y(),w=layout.width(),h=layout.height();
        InterfaceTheme.frame(context,"panel",x,y,w,h);InterfaceTheme.frame(context,"title",x+6,y+6,Math.max(0,w-12),24);
        context.drawText(textRenderer,textRenderer.trimToWidth(title.getString(),Math.max(1,w-42)),x+12,y+14,InterfaceTheme.TEXT,false);
        if(w<120||h<150)return;
        context.drawTextWrapped(textRenderer,Text.translatable("interface.arcanaworld.training_stage."+stage()),x+10,y+42,w-20,InterfaceTheme.TEXT);
        if(view.get("pendingNatureExperience").getAsInt()>0)context.drawText(textRenderer,Text.translatable("interface.arcanaworld.pending_nature_exp",view.get("pendingNatureExperience").getAsInt()),x+10,y+h-72,InterfaceTheme.SELECTED,false);
    }
    @Override public boolean shouldPause(){return false;}
}
