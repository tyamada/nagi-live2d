import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import java.awt.Color;
import java.awt.Font;
import javax.imageio.ImageIO;
class Mix extends Inspect {
 static ArrayList<Patch> panels=new ArrayList<>();
 static DataInputStream f;
 static double[][] rest=new double[64][];
 static int seq,count;
 static boolean sample;
 static double hx,hy;
 static String[] pt;
 static List<String> names,poses,rows;
 static Map<String,String> titles=new HashMap<>();
 static Process proc;
 static PrintWriter log,heights;
 static boolean want(int j){return true;}
 static double coord(String joint,int axis){return 2*Double.parseDouble(pt[2*names.indexOf(joint)-1+axis]);}
 static void init(String[] args)throws Exception{
  heights=new PrintWriter("front-height.csv");heights.println("pose,pelvisY,band,hem,neck,rightShoulder,leftShoulder");
  sample=args.length>1;
  Angle.init("front");Update.init("front");Temple.initFit("front");
  poses=Files.readAllLines(Path.of("../../ModelAudit/Mesh21/project.txt"));
  names=Arrays.asList(poses.get(0).split(","));
  Path dev=Path.of(args[0]),src=Path.of("../../../UniformMesh6"),model=dev.resolve("uniform-mesh-v6");
  var layers=Files.readAllLines(dev.resolve("uniform-parts-v1/layers.csv"));
  var mesh=Files.readAllLines(model.resolve("mesh.csv"));
  rows=Files.readAllLines(model.resolve("frames.csv"));
  var atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  f=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("vertices.bin"))));
  var raw=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("pixels.bin"))));
  for(int i=1;i<=64;i++)panels.add(new Patch(mesh.get(i),layers.get(i),f,raw,atlas));
  raw.close();
  for(int j=0;j<5;j++){groups[j]=new BufferedImage(W,H,2);pixels[j]=buffer(groups[j]);}
  Follow.load(src.resolve("poses.txt"));
  for(String row:Files.readAllLines(Path.of("motions.csv"))){var a=row.split(",");titles.put(a[0],a[1]);}
  sample=true;
  {
   proc=new ProcessBuilder("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 760x1016 -r 30 -i - -c:v libx264 -threads 5 -crf 14 -preset veryfast -pix_fmt yuv420p -movflags +faststart front.mp4".split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
   log=new PrintWriter("surface.csv");log.println("pose,headOffsetX,headOffsetY,rightWristX,rightWristY,leftWristX,leftWristY,culledTriangles,hiddenPixels");
  }
 }
 static double mid(int k,int axis){
  double a=9999,b=-9999;var v=panels.get(k).pos;
  for(int i=axis;i<v.length;i+=2){a=Math.min(a,v[i]);b=Math.max(b,v[i]);}
  return (a+b)/2;
 }
 static double clamp(double a){return Math.max(0,Math.min(1,a));}
 static void sleeve(int k,String side){
  double x=mid(k+2,0),y=mid(k+2,1),u=mid(k+5,0),v=mid(k+5,1);
  double ex=coord("Elbow."+side,0),ey=coord("Elbow."+side,1),wx=coord("Wrist."+side,0),wy=coord("Wrist."+side,1);
  double rot=Math.atan2(wy-ey,wx-ex)-Math.atan2(v-y,u-x);
  rot=Math.atan2(Math.sin(rot),Math.cos(rot));
  for(var p:panels.subList(k,k+7))for(int i=0;i<p.pos.length;i+=2){
   double h=p.uv[i+1]+p.y,t=clamp((h-612)/181),w=clamp((h-470)/142);
   double a=rot*clamp((h-607)/65),c=Math.cos(a),s=Math.sin(a);
   double dx=p.pos[i]-x-(u-x)*t,dy=p.pos[i+1]-y-(v-y)*t;
   p.pos[i]+=w*((ex-x)*(1-t)+(wx-u)*t+(c-1)*dx-s*dy);
   p.pos[i+1]+=w*((ey-y)*(1-t)+(wy-v)*t+s*dx+(c-1)*dy);
  }
 }
 static int sock(int side){
  int k=side*5;
  double y=mid(k+2,1),x=mid(k+2,0),sum=0;
  int n=0;
  for(int j=(int)y-20;j<(int)y-10;j++)for(int i=320;i<864;i++)
   if(Render.owner[j*W+i]==66+side){sum+=i;n++;}
  double dx=n==0?0:sum/n-x;
  for(var p:panels.subList(k,k+3))for(int i=0;i<p.pos.length;i+=2)
   p.pos[i]+=(dx+.09*(p.pos[i]-x))*clamp((1410-p.y-p.uv[i+1])/215);
  return (int)y-10;
 }
 static void frame(String id,int j)throws Exception{
  pt=poses.get(j+1).split(" ");
  if(!pt[0].equals(id)||!rows.get(j+1).startsWith(id+","))throw new IOException(id);
  hx=coord("Head",0)-592;hy=coord("Head",1)-226.65206315373962;
  while(seq<=j){for(var p:panels)p.read(f);seq++;}
  String raw=Probe.measure();
  Follow.use(id);Arrays.fill(masks,0);for(var a:pixels)Arrays.fill(a,0);
  for(var p:panels){
   if(p.k>=18){
    double[] orig=p.pos.clone();
    double w=Follow.w,h=Follow.h,m=Follow.m,u=Follow.fit;
    Follow.w=1-w;Follow.h=1-h;Follow.m=1-m;Follow.fit=1-u;
    Follow.adjust(p);double[] test=p.pos.clone();
    System.arraycopy(orig,0,p.pos,0,orig.length);
    Follow.w=w;Follow.h=h;Follow.m=m;Follow.fit=u;
    Follow.adjust(p);
    if(!Arrays.equals(p.pos,test))throw new AssertionError(id);
   }else Follow.adjust(p);if(j==0)rest[p.k]=p.pos.clone();
   if(Follow.returning>0&&p.k>=18&&p.k<=31)
    for(int i=0;i<p.pos.length;i++)p.pos[i]+=.18*Follow.returning*(rest[p.k][i]-p.pos[i]);
  }
  sleeve(18,"R");sleeve(25,"L");
  Attach.bind(id);
  double hem=-1;
  for(var patch:panels)if(patch.k>=55&&patch.k<63)
   for(int i=1;i<patch.pos.length;i+=2)hem=Math.max(hem,patch.pos[i]);
  heights.println(id+","+coord("Pelvis",1)+","+mid(63,1)+","+hem+","+mid(48,1)+","+mid(18,1)+","+mid(25,1));
  int right=sock(0),left=sock(1);
  // Only outer panels. Inspect.Patch.paint rejects reversed winding before rasterization.
  inverted=clipped=0;
  long inside=(3L<<38)|(1L<<41)|(3L<<46);
  for(var p:panels)if(p.k<32)p.paint(false);
  Review.elbow0=Review.sleeves();Seam.elbow("R");Seam.elbow("L");Review.elbow1=Review.sleeves();
  for(var p:panels)if(p.k>=32&&((1L<<p.k)&inside)==0)p.paint(false);
  Attach.check();int hidden=0;
  for(long m:masks)if((m&inside)!=0)hidden++;
  if(hidden!=0)throw new IOException("underlayer "+id);

  var plate=new BufferedImage(W,H,2);var hands=new BufferedImage(W,H,2);
  int[] body=buffer(plate),hand=buffer(hands);
  double rx=coord("Wrist.R",0),ry=coord("Wrist.R",1),lx=coord("Wrist.L",0),ly=coord("Wrist.L",1);
  for(int i=0;i<N;i++){
   int n=Render.owner[i]-1;
   if(n>=137||n==6||n==7||n==14||n==16||(n>=63&&n<=68&&i/W<(n==65?right:left)))body[i]=Render.result[i];
   if(n>=142||n==11||n==12||n==17||n==18||n>=23&&n<=40||n==70||n==76||n>=78&&n<=124||n>=127&&n<=130||
    (n==72||n==73)&&Math.min(Math.hypot(i%W-rx,i/W-ry),Math.hypot(i%W-lx,i/W-ly))<32)hand[i]=Render.result[i];
  }
  var suit=combine(0,4);
  Review.wrist0=Review.metric(hand,"Wrist",32);
  Seam.wrist(hand,buffer(suit),"R");Seam.wrist(hand,buffer(suit),"L");
  Review.wrist1=Review.metric(hand,"Wrist",32);
  var g=plate.createGraphics();g.drawImage(suit,0,0,null);g.drawImage(hands,0,0,null);g.dispose();
  Neck.join(id,plate);Check.render(id,plate);Neck.log(id,plate);Face.capture(id);Crown.record(id,plate);
  var im=Angle.canvas;

  if(!sample)Probe.take(id,raw,plate,suit);
  Review.record(id,buffer(suit),hand,buffer(im));
  var vid=new BufferedImage(760,1016,5);g=vid.createGraphics();Angle.quality(g);
  g.setColor(Color.WHITE);g.fillRect(0,0,1920,1080);
  g.drawImage(im,0,0,760,1016,null);g.dispose();
  {
   log.println(id+","+hx+","+hy+","+rx+","+ry+","+lx+","+ly+","+inverted+","+hidden);
   proc.getOutputStream().write(((DataBufferByte)vid.getRaster().getDataBuffer()).getData());
  }
  if(count++%25==0)System.out.println(id);
 }
 static void finish()throws Exception{
  heights.close();Track.log.close();Check.log.close();f.close();Attach.checks.close();Review.csv.close();{Check.mask.close();log.close();proc.getOutputStream().close();if(proc.waitFor()!=0||count!=511)throw new IOException();}
 }
}
