import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Check extends Hair {
 static PrintWriter log,mask;
 static BitSet[] keep=new BitSet[97];
 static void init()throws Exception{
  Controller.load();Temple14.init();
  for(int f=0;f<97;f++)keep[f]=new BitSet();
  for(String line:Files.readAllLines(Path.of("earMask.csv")).subList(1,Files.readAllLines(Path.of("earMask.csv")).size())){
   String[] a=line.split(",");keep[Integer.parseInt(a[0])].set(Integer.parseInt(a[1]));
  }
  for(String line:Files.readAllLines(Path.of("../TempleParts2/profiles.csv")))
   if(line.startsWith("turn-"))Temple14.yaw[Integer.parseInt(line.substring(5,8))]=Double.parseDouble(line.split(",")[1]);
  log=new PrintWriter("frames.csv");
  log.println("frame,passes,T1draw,T2draw,T1area,T2area,overRear,frontEdge,insideLock,earChanges,eyeChanges,browChanges,earVisible,gaps,outside,light,sha256");
  mask=new PrintWriter("mask.csv");
  mask.println("frame,strand,near,estimatedBound,frontExcluded,otherUnseen,beforeEdge,addedRear,fringe,visibleV16,extension");
 }
 static void render(String id,BufferedImage plate)throws Exception{
  if(log==null)init();
  Root.calls=0;Arrays.fill(PanelsT.draws,0);
  Root.measure=true;
  Angle.out(id,plate);
  Track.measure(id,canvas);
  if(!id.startsWith("turn-")){
   Track.composite(id,canvas);
   return;
  }
  int f=Integer.parseInt(id.substring(5));
  Root.calls=0;Arrays.fill(PanelsT.draws,0);

  int[] base=Inspect.buffer(canvas),ob=bits.clone(),oh=owner.clone();
  Root.measure=false;Angle.out(id,plate);
  int[] dst=Inspect.buffer(canvas);
  int cx=(int)round(592+Mix.hx);
  int outside=0;
  for(int i=0;i<dst.length;i++){
   if(dst[i]!=base[i]&&(i%ww<442||i%ww>=742||i/ww<40||i/ww>=340))outside++;
  }
  for(int side:new int[]{-1,1})for(int row=92;row<=240;row++){
   boolean inside=false;
   for(int k=140;k>0;k--){
    int i=row*ww+cx+side*k,n=Render.owner[i]-1;
    if((ob[i]&16383)!=0)inside=true;
    if(inside||n>=142&&n<=145||n>=173&&n<=189)dst[i]=base[i];
   }
  }
  for(int i=0;i<90000;i++){
   int j=(40+i/300)*ww+442+i%300;
   Temple14.base[i]=base[j];Temple14.v1[i]=dst[j];Temple14.n[i]=Render.owner[j]-1;
   Temple14.bits[i]=ob[j];Temple14.owner[i]=oh[j];
  }
  Temple14.ear=keep[f];Temple14.raw=Temple14.v1.clone();
  Temple14.audit(f,cx-442,null);
  for(int k=0;k<2;k++)Temple14.control[k]=Controller.evaluate(k,Temple14.yaw[f],Temple14.speed(f),Temple14.occlusion[f][k]);
  for(int i=0;i<90000;i++)Temple14.newer[i]=Temple14.v1[i]=Temple14.finish(i,cx-442);
  Temple14.audit(f,cx-442,mask);Contact.join(f);
  int l=0,r=0,ear=0,eyes=0,brows=0,rear=0,edge=0,interior=0;
  double light=0;
  for(int i=0;i<90000;i++){
   int j=(40+i/300)*ww+442+i%300,n=Temple14.n[i];
   dst[j]=Temple14.newer[i];
   if(dst[j]==base[j])continue;
   if(j%ww<cx)l++;else r++;
   light+=abs(Temple14.lum(dst[j])-Temple14.lum(base[j]));
   if(n>=142&&n<=145)ear++;
   if(n>=173&&n<=187)eyes++;
   if(n==188||n==189)brows++;
   if(oh[j]>=15)rear++;
   if((ob[j]&16383)!=0){
    if(j%ww>cx&&(ob[j+1]&16383)==0&&Temple14.newer[i+1]!=Temple14.base[i+1])edge++;
    else interior++;
   }
  }
  var counts=Temple14.scan(Temple14.newer,cx-442);
  var buf=java.nio.ByteBuffer.allocate(360000);buf.asIntBuffer().put(Temple14.newer);
  var hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(buf.array()));
  log.printf(Locale.ROOT,"%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%.3f,%s%n",f,Root.calls,PanelsT.draws[0],PanelsT.draws[1],l,r,rear,edge,interior,ear,eyes,brows,counts[1],counts[0],outside,light,hash);
  log.flush();mask.flush();
 }
}
