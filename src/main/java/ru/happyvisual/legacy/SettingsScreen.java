package ru.happyvisual.legacy;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public final class SettingsScreen extends Screen {
    public SettingsScreen() { super(new LiteralText("HappyVisual Legacy")); }

    @Override
    protected void init() {
        int x=this.width/2-100, y=Math.max(24,this.height/2-100), step=22;
        addToggle(x,y,"HUD",()->HVConfig.hudEnabled,v->HVConfig.hudEnabled=v); y+=step;
        addToggle(x,y,"FPS",()->HVConfig.fps,v->HVConfig.fps=v); y+=step;
        addToggle(x,y,"Ping",()->HVConfig.ping,v->HVConfig.ping=v); y+=step;
        addToggle(x,y,"Coordinates",()->HVConfig.coordinates,v->HVConfig.coordinates=v); y+=step;
        addToggle(x,y,"CPS",()->HVConfig.cps,v->HVConfig.cps=v); y+=step;
        addToggle(x,y,"Keystrokes",()->HVConfig.keystrokes,v->HVConfig.keystrokes=v); y+=step;
        addToggle(x,y,"TargetInfo",()->HVConfig.targetInfo,v->HVConfig.targetInfo=v); y+=step;
        addToggle(x,y,"Armor HUD",()->HVConfig.armorHud,v->HVConfig.armorHud=v); y+=step;
        addToggle(x,y,"Potion HUD",()->HVConfig.potionHud,v->HVConfig.potionHud=v); y+=step;
        addButton(new ButtonWidget(x,Math.min(this.height-26,y+2),200,20,new LiteralText("Save and close"),b->{
            HVConfig.save(); this.client.openScreen(null);
        }));
    }

    private void addToggle(int x,int y,String name,Getter getter,Setter setter) {
        ButtonWidget b = new ButtonWidget(x,y,200,20,label(name,getter.get()),button->{
            boolean next=!getter.get(); setter.set(next); button.setMessage(label(name,next)); HVConfig.save();
        });
        addButton(b);
    }
    private Text label(String name,boolean enabled) { return new LiteralText(name+": "+(enabled?"ON":"OFF")); }

    @Override
    public void render(MatrixStack matrices,int mouseX,int mouseY,float delta) {
        renderBackground(matrices);
        super.render(matrices,mouseX,mouseY,delta);
        textRenderer.drawWithShadow(matrices,"Right Shift - open this menu",this.width/2.0F-82,12,0xFFFFFFFF);
    }
    @Override public void onClose() { HVConfig.save(); super.onClose(); }

    private interface Getter { boolean get(); }
    private interface Setter { void set(boolean value); }
}
