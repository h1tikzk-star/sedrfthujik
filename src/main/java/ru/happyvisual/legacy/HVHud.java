package ru.happyvisual.legacy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public final class HVHud {
    private static final int PANEL=0xB9101420, ACCENT=0xFF72D5FF, WHITE=0xFFFFFFFF, MUTED=0xFFB8C2D8;
    private HVHud() { }

    public static void render(MatrixStack matrices,float tickDelta) {
        MinecraftClient c=MinecraftClient.getInstance();
        if (!HVConfig.hudEnabled || c.player==null || c.world==null || c.options.hudHidden) return;
        List<String> info=new ArrayList<String>();
        info.add("HAPPYVISUAL LEGACY");
        if(HVConfig.fps) info.add("FPS: "+currentFps());
        if(HVConfig.ping) {
            PlayerListEntry entry=c.getNetworkHandler()==null?null:c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
            info.add("PING: "+(entry==null?"—":entry.getLatency()+" ms"));
        }
        if(HVConfig.coordinates) info.add(String.format("XYZ: %.1f  %.1f  %.1f",c.player.getX(),c.player.getY(),c.player.getZ()));
        if(HVConfig.cps) info.add("CPS: "+ClickTracker.getLeftCps()+" | "+ClickTracker.getRightCps());
        int x=7,y=7,w=textWidth(c,info)+16,h=info.size()*11+10;
        panel(matrices,x,y,w,h);
        int yy=y+6;
        for(int i=0;i<info.size();i++){ draw(c,matrices,info.get(i),x+8,yy,i==0?ACCENT:WHITE); yy+=11; }
        if(HVConfig.keystrokes) drawKeys(c,matrices,7,y+h+7);
        if(HVConfig.targetInfo) drawTarget(c,matrices);
        if(HVConfig.armorHud) drawArmor(c,matrices);
        if(HVConfig.potionHud) drawPotions(c,matrices);
    }

    private static void drawKeys(MinecraftClient c,MatrixStack m,int x,int y) {
        panel(m,x,y,92,52);
        draw(c,m,key(c.options.keyForward.isPressed(),"W"),x+38,y+6,WHITE);
        draw(c,m,key(c.options.keyLeft.isPressed(),"A")+"  "+key(c.options.keyBack.isPressed(),"S")+"  "+key(c.options.keyRight.isPressed(),"D"),x+17,y+20,WHITE);
        draw(c,m,"JUMP "+(c.options.keyJump.isPressed()?"ON":"OFF"),x+17,y+35,MUTED);
    }
    private static String key(boolean pressed,String name){return pressed?"["+name+"]":name;}

    private static void drawTarget(MinecraftClient c,MatrixStack m) {
        Entity target=c.targetedEntity;
        if(!(target instanceof LivingEntity)||target==c.player) return;
        LivingEntity e=(LivingEntity)target;
        String name=e.getName().getString();
        String health=String.format("HP: %.1f / %.1f",e.getHealth(),e.getMaxHealth());
        int x=c.getWindow().getScaledWidth()-150,y=c.getWindow().getScaledHeight()-56;
        panel(m,x,y,143,43); draw(c,m,name,x+7,y+6,ACCENT); draw(c,m,health,x+7,y+22,WHITE);
    }

    private static void drawArmor(MinecraftClient c,MatrixStack m) {
        List<String> lines=new ArrayList<String>();
        for(ItemStack stack:c.player.getArmorItems()) if(!stack.isEmpty()) {
            String name=stack.getName().getString();
            if(stack.isDamageable()) name+=" "+Math.max(0,stack.getMaxDamage()-stack.getDamage())+"/"+stack.getMaxDamage();
            lines.add(name);
        }
        if(lines.isEmpty()) return;
        int x=c.getWindow().getScaledWidth()-150,y=7,w=textWidth(c,lines)+14,h=lines.size()*11+8;
        panel(m,x,y,w,h); int yy=y+5;
        for(String line:lines){draw(c,m,line,x+7,yy,WHITE);yy+=11;}
    }

    private static void drawPotions(MinecraftClient c,MatrixStack m) {
        List<String> lines=new ArrayList<String>();
        for(StatusEffectInstance effect:c.player.getStatusEffects()) {
            String name=effect.getEffectType().getName().getString();
            int seconds=Math.max(0,effect.getDuration()/20);
            lines.add(name+" "+(effect.getAmplifier()+1)+" ("+(seconds/60)+":"+String.format("%02d",seconds%60)+")");
        }
        if(lines.isEmpty()) return;
        int x=7,y=c.getWindow().getScaledHeight()-lines.size()*12-8,w=textWidth(c,lines)+14,h=lines.size()*12+8;
        panel(m,x,y,w,h); int yy=y+5;
        for(String line:lines){draw(c,m,line,x+7,yy,MUTED);yy+=12;}
    }

    private static long fpsWindowStart = System.currentTimeMillis();
    private static int fpsFrames = 0;
    private static int displayedFps = 0;

    private static int currentFps() {
        long now = System.currentTimeMillis();
        fpsFrames++;
        long elapsed = now - fpsWindowStart;
        if (elapsed >= 1000L) {
            displayedFps = (int) (fpsFrames * 1000L / elapsed);
            fpsFrames = 0;
            fpsWindowStart = now;
        }
        return displayedFps;
    }

    private static int textWidth(MinecraftClient c,List<String> lines) {
        int max=0; for(String line:lines) max=Math.max(max,c.textRenderer.getWidth(line)); return max;
    }
    private static void panel(MatrixStack m,int x,int y,int w,int h) {
        DrawableHelper.fill(m,x,y,x+w,y+h,PANEL);
        DrawableHelper.fill(m,x,y,x+w,y+1,ACCENT);
    }
    private static void draw(MinecraftClient c,MatrixStack m,String s,int x,int y,int color) {
        c.textRenderer.drawWithShadow(m,s,(float)x,(float)y,color);
    }
}
