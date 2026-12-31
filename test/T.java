package fpstext;
import java.nio.file.*; import java.util.*; import net.minecraft.client.*; import net.minecraft.client.gui.*; import net.minecraft.client.gui.components.*; import net.minecraft.client.input.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents; import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
public class T {
 static int bad; static void ck(boolean b,String n){System.out.println((b?"ok   ":"BUG  ")+n);if(!b)bad++;}
 static MouseButtonEvent at(double x,double y){return new MouseButtonEvent(x,y);}
 static Set<String> keys=new TreeSet<>(); static void lab(SettingsScreen s){for(Object o:s.kids)if(o instanceof AbstractWidget w&&w.m!=null)keys.add(w.m.toString().replaceAll("\\[.*",""));}
 public static void main(String[] a)throws Exception{
  Path f=Path.of("testcfg/fpstext.properties"); Files.createDirectories(f.getParent());
  Files.writeString(f,"x=10\ny=20\nformat=FPS: %fps%\nsize=150\nred=1\n"); // file of version 1
  new FpsTextClient().onInitializeClient(); var mc=Minecraft.getInstance(); var g=new GuiGraphicsExtractor(); var L=GuiGraphicsExtractor.log; var K=KeyMappingHelper.all;
  ck(Config.X.value==10&&Config.SIZE.value==150&&Config.RED.value==1,"settings of old version kept"); Config.reset(); Overlay.changed();
  Overlay.renderHud(g); System.out.println("     "+L); ck(L.size()==1&&L.get(0).contains("'10 FPS'")&&L.get(0).contains("#bfffffff"),"default look unchanged");
  K.get(0).clicks=1; ClientTickEvents.last.onEndTick(mc); L.clear(); Overlay.renderHud(g); ck(L.isEmpty(),"toggle key off"); K.get(0).clicks=1; ClientTickEvents.last.onEndTick(mc);
  mc.debugEntries.v=true; Overlay.renderHud(g); ck(L.isEmpty(),"hidden with F3"); Config.HIDE_F3.value=false; Overlay.renderHud(g); ck(L.size()==1,"F3 option off"); mc.debugEntries.v=false;
  Config.ONLY_BELOW.value=5; L.clear(); Overlay.renderHud(g); ck(L.isEmpty(),"only-below hides"); Config.ONLY_BELOW.value=60; Overlay.renderHud(g); ck(L.size()==1,"only-below shows"); Config.reset();
  // stats: 100 frames, 10 ms each and one of 100 ms
  Config.FORMAT.value="%low%"; long t=System.nanoTime(); Stats.frame(t+=5_000_000_000L); for(int i=0;i<99;i++)Stats.frame(t+=10_000_000L); Stats.frame(t+=100_000_000L); Stats.frame(t+=250_000_000L);
  System.out.println("     avg "+Stats.average+" min "+Stats.min+" max "+Stats.max+" low "+Stats.low1); ck(Stats.max==100&&Stats.min==4&&Stats.average==75&&Stats.low1==4,"statistics");
  Config.LIVE.value=true; Stats.frame(t+=1000); for(int i=0;i<200;i++)Stats.frame(t+=5_000_000L); ck(Stats.fps>=198&&Stats.fps<=202,"live fps "+Stats.fps); Stats.frame(t+=60_000_000_000L); ck(Stats.past(0)==0,"pause ignored"); Config.reset();
  mc.player=new net.minecraft.client.player.LocalPlayer(); Config.FORMAT.value="%fps% FPS|%x% %y% %z%| |%ram% %time% 100% $1 \\"; Config.GRAPH.value=Config.BACKGROUND.value=Config.BORDER.value=Config.BOLD.value=true; Overlay.changed(); L.clear(); Overlay.renderHud(g); System.out.println("     "+L); ck(L.stream().filter(x->x.startsWith("text")).count()==3&&L.toString().contains("12 64 -4"),"multi line, coordinates, box");
  Set<String> cols=new HashSet<>(); Config.reset(); Config.COLOR_MODE.value=2; Config.RAINBOW_SPEED.value=100; for(int i=0;i<20;i++){L.clear();Overlay.renderHud(g);cols.add(L.get(0).replaceAll(".*#(\\w+).*","$1"));Thread.sleep(10);} ck(cols.size()>10&&cols.stream().allMatch(c->c.startsWith("bf")&&c.length()==8),"rainbow "+cols.size());
  Config.COLOR_MODE.value=1; for(int[] c:new int[][]{{10,0xff5555},{45,0xffff55},{90,0x55ff55}}){Minecraft.FPS=c[0];Thread.sleep(260);L.clear();Overlay.renderHud(g);ck(L.get(0).contains(Integer.toHexString(c[1])),"color at "+c[0]+" FPS");}
  // settings: press every control on every page
  Config.reset(); K.get(1).clicks=1; ClientTickEvents.last.onEndTick(mc); int n=0;
  for(int w:new int[]{320,480})for(int p=0;p<5;p++){ var s=(SettingsScreen)mc.gui.screen(); ((Button)s.kids.get(p)).p.onPress((Button)s.kids.get(p)); s=(SettingsScreen)mc.gui.screen(); s.open(w,w==320?240:270); lab(s); int size=s.kids.size();
   for(int i=5;i<size-1;i++){ s=(SettingsScreen)mc.gui.screen(); s.open(w,w==320?240:270); Object o=s.kids.get(i); for(int k=0;k<4;k++){ if(o instanceof Button b)b.p.onPress(b); else if(o instanceof AbstractSliderButton b){b.sim(k/3.0);lab(s);} else if(o instanceof EditBox e)e.setValue("x".repeat(k*100)); s=(SettingsScreen)mc.gui.screen(); lab(s); s.extractRenderState(g); s.extractRenderState(g,0,0,0f);} n++; } }
  ck(n>60,"pressed "+n+" controls"); Config.reset(); Overlay.changed();
  for(String l:new String[]{"en_us","de_de"}){ String j=Files.readString(Path.of("res/assets/fpstext/lang/"+l+".json")); var miss=new ArrayList<String>(); for(String k:keys)if(k.startsWith("fpstext.")&&!j.contains("\""+k+"\""))miss.add(k); ck(miss.isEmpty(),l+" complete "+miss); }
  // drag, click-through, scroll
  Config.Y.value=97; var s=new SettingsScreen(null); mc.gui.setScreen(s); var e=at(Overlay.left(480)+3,Overlay.top(270)+3); s.mouseClicked(e,false);s.mouseReleased(e); ck(s.clicks==1&&Config.Y.value==97,"click passes to button below text");
  s.mouseClicked(e,false); s.mouseDragged(at(e.x()-100,e.y()-100),0,0); ck(Math.abs(Overlay.left(480)-(e.x()-103))<=1,"drag follows"); s.mouseReleased(e); s=(SettingsScreen)mc.gui.screen(); s.mouseClicked(at(Overlay.left(480),Overlay.top(270)),false); s.mouseDragged(at(9999,-9999),0,0); ck(Config.X.value==100&&Config.Y.value==0,"stays inside"); s.mouseReleased(e);
  s=(SettingsScreen)mc.gui.screen(); int z=Config.SIZE.value; s.mouseScrolled(Overlay.left(480)+1,Overlay.top(270)+1,0,1); ck(Config.SIZE.value==z+5,"scroll resizes"); mc.gui.setScreen(null);
  // designs
  Config.reset(); Config.X.value=12; Config.GRAPH.value=true; var looks=new HashSet<String>(); for(Design d:Design.values()){d.apply();Overlay.changed();L.clear();Overlay.draw(g);looks.add(L.toString()+Config.COLOR_MODE.value);ck(Config.X.value==12&&Overlay.width()<=200,"design "+d);} Design.CLASSIC.apply();ck(looks.size()==6&&!Config.GRAPH.value&&Config.OPACITY.value==75,"designs differ, classic = default");
  // profiles
  Config.reset(); while(Config.profile!=1)Config.nextProfile(); Config.reset(); Config.RED.value=11; K.get(2).clicks=1; ClientTickEvents.last.onEndTick(mc); Config.reset(); Config.RED.value=22; Config.save(); Config.start(); ck(Config.profile==2&&Config.RED.value==22,"profile 2 remembered"); Config.nextProfile();Config.nextProfile(); ck(Config.RED.value==11,"profile 1 untouched");
  for(String c:new String[]{"","size=abc\nx=NaN\ny=Infinity\nred=999\ncolorMode=77\nalign=-3","\\uZZZZ"}){Files.writeString(f,c);Config.load();Overlay.changed();Overlay.draw(g);} Files.write(f,new byte[]{(byte)255,1,2});Config.load(); ck(Config.X.value==50,"broken files");
  int out=0,c=0; Config.reset(); Config.FORMAT.value="%fps% FPS|avg %avg%"; for(int m=0;m<4;m++)for(int size:new int[]{50,100,200})for(int[] w:new int[][]{{320,240},{480,270},{1920,1080}})for(int p=0;p<=20;p++)for(int q=0;q<=20;q++){Config.GRAPH.value=(m&1)>0;Config.BORDER.value=(m&2)>0;Config.SIZE.value=size;Config.X.value=p*5;Config.Y.value=q*5;Overlay.changed();c++;if(Overlay.left(w[0])+Overlay.width()>w[0]+1||Overlay.top(w[1])+Overlay.height()>w[1]+1)out++;} ck(out==0,c+" positions on screen");
  // cost per frame
  Config.reset(); Config.GRAPH.value=Config.BACKGROUND.value=true; Config.FORMAT.value="%fps% FPS|1% low %low%"; Overlay.changed(); for(int r=0;r<3;r++){long q=System.nanoTime();for(int i=0;i<300000;i++){Overlay.tick();Overlay.width();} if(r==2)System.out.printf("     %.0f ns per frame for measuring and layout%n",(System.nanoTime()-q)/300000.0);}
  System.out.println("bugs: "+bad);
 }}
