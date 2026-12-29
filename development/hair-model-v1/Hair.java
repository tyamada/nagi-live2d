import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

class Hair {
 static final String[] names={"front","left45","left90","left135","back","right135","right90","right45"};
 static final String[] modes={"fringe","short","long","back","full"};
 static final String[] colors={
 "086D81","15A9A1","4FD2BD","39B6DD","176EAA","49C795",
 "CF5339","F3982E","FFBD44","E97658",
 "5245BD","9084EA","5565DD","A058C7",
 "AD3B6D","F47DA3","AD427F","DB5980","813569","D84F98","F495AB","B93C59","EF657A","9C3B91"};
 static final int W=992,H=1586;
 static int view,q,mode,flip;
 static Graphics2D g;
 static PrintWriter locks;
 static boolean ink;
 static Color color(int i){if(ink){int l=new int[]{2,6,-2,4,-4,0}[i%6];return new Color(64+l,64+l,94+l);}return new Color(Integer.parseInt(colors[i],16));}
 static String id(int i){return i<6?"F"+(i+1):i<10?"S"+(i-5):i<14?"L"+(i-9):"B"+(i-13);}
 static void quality(Graphics2D c){
  c.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  c.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
  c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 }
 static Color tint(Color c,double a){return new Color((int)(c.getRed()*(1-abs(a))+max(0,a)*255),(int)(c.getGreen()*(1-abs(a))+max(0,a)*255),(int)(c.getBlue()*(1-abs(a))+max(0,a)*255));}
 static void line(double w, Color c){g.setColor(c);g.setStroke(new BasicStroke((float)w,1,1));}
 // A lock is bounded by two independently drawn cubic curves from root to tip.
 static void strand(int i,double x,double y,double ax,double ay,double bx,double by,double tx,double ty,double cx,double cy,double dx,double dy){
  if(mode!=4&&mode!=(i<6?0:i<10?1:i<14?2:3))return;
  var path=new Path2D.Double();path.moveTo(x,y);path.curveTo(ax,ay,bx,by,tx,ty);path.curveTo(cx,cy,dx,dy,x,y);path.closePath();
  if(mode==4&&!ink)locks.printf(Locale.ROOT,"%s,%s,#%s,%.1f,%.1f,%.1f,%.1f%n",names[view],id(i),colors[i],496+x*flip,y,496+tx*flip,ty);
  Color c=color(i);
  var keep=g.getClip();
  g.setPaint(new GradientPaint(0,(float)y,tint(c,-.23),0,(float)(ty*.7+y*.3),c));g.fill(path);
  g.clip(path);
  var shadow=new Path2D.Double();shadow.moveTo(x,y);
  shadow.curveTo(ax,ay,bx,by,tx,ty);shadow.curveTo(cx*.25+bx*.75,cy*.25+by*.75,dx*.27+ax*.73,dy*.27+ay*.73,x,y);
  g.setColor(new Color(31,19,67,53));g.fill(shadow);
  var glint=new Path2D.Double();glint.moveTo(x,y);
  glint.curveTo(ax*.35+dx*.65,ay*.35+dy*.65,bx*.35+cx*.65,by*.35+cy*.65,tx,ty);
  glint.curveTo(bx*.46+cx*.54,by*.46+cy*.54,ax*.52+dx*.48,ay*.52+dy*.48,x,y);
  g.setColor(new Color(255,255,255,ink?18:45));g.fill(glint);
  if(y<145){
   var shine=new Path2D.Double();shine.moveTo(-126,119);shine.quadTo(0,170,126,115);shine.lineTo(125,125);shine.quadTo(35,163,3,155);shine.lineTo(-3,151);shine.quadTo(-57,160,-126,128);shine.closePath();
   g.setColor(new Color(255,255,255,ink?22:60));g.fill(shine);
  }
  g.setClip(keep);line(1.45,new Color(36,31,68,230));g.draw(path);
 }
 static void fringe(){
  strand(0,0,83,-64,65,-105,138,-78,222,-42,175,-25,129);
  strand(5,0,82,62,65,108,146,78,218,56,158,30,131);
  strand(1,-1,89,-46,77,-84,164,-64,232,-49,194,-17,177);
  strand(4,0,89,52,80,80,170,56,197,49,155,14,153);
  strand(2,-1,91,-32,103,-14,197,-56,222,-20,209,6,161);
  strand(3,-3,86,29,94,40,212,-14,239,6,207,-24,146);
 }
 static void side(int s){
  int i=s<0?6:8;
  strand(i,0,84,s*91,80,s*91,194,s*69,277,s*58,211,s*73,157);
  strand(i+1,s*4,94,s*72,112,s*59,226,s*46,269,s*87,235,s*87,102);
 }
 static void edge(Path2D.Double p,double[] a,double f,boolean rev){
  int n=a.length/3;
  for(int i=0;i<n;i++){
   int j=(rev?n-1-i:i)*3;
   double x=a[j]+f*a[j+2],y=a[j+1];
   if(i==0){if(!rev)p.moveTo(x,y);else p.lineTo(x,y);continue;}
   int d=rev?-3:3,k=j-d,r=i<2?k:k-d,t=i==n-1?j:j+d;
   double x0=a[k]+f*a[k+2],y0=a[k+1];
   p.curveTo(x0+(x-a[r]-f*a[r+2])*.15,y0+(y-a[r+1])*.15,x-(a[t]+f*a[t+2]-x0)*.15,y-(a[t+1]-y0)*.15,x,y);
  }
 }
 static void ribbon(int i,int s,double... a){
  if(mode!=4&&mode!=(i<6?0:i<10?1:i<14?2:3))return;
  int j=a.length-3;
  for(int k=0;k<a.length;k+=3)a[k]*=s;
  if(mode==4&&!ink)locks.printf(Locale.ROOT,"%s,%s,#%s,%.1f,%.1f,%.1f,%.1f%n",names[view],id(i),colors[i],496+a[0]*flip,a[1],496+a[j]*flip,a[j+1]);
  var p=new Path2D.Double();edge(p,a,-1,false);edge(p,a,1,true);p.closePath();var old=g.getClip();g.clip(p);
  Color c=color(i);
  g.setPaint(new GradientPaint(0,75,tint(c,-.18),0,450,c));g.fill(p.getBounds());
  for(double[] z:new double[][]{{-.99,-.51,-.26},{.15,.32,.25},{.68,.98,-.13}}){
   var band=new Path2D.Double();edge(band,a,z[0]*s,false);edge(band,a,z[1]*s,true);band.closePath();
   g.setColor(z[2]>0?new Color(255,255,255,ink?11:57):new Color(25,14,68,(int)(-250*z[2])));g.fill(band);
  }
  g.setColor(new Color(255,255,255,45));g.setStroke(new BasicStroke(9));g.draw(new QuadCurve2D.Double(-135,112,0,178,135,111));
  g.setClip(old);line(1.45,new Color(36,31,68,230));g.draw(p);
 }
 static void flowing(int s){
  int i=s<0?10:12;
  ribbon(i,s,0,84,0,46,105,18,71,160,15,70,217,7,71,270,7,66,346,11,78,458,12,71,518,7,51,547,0);
  ribbon(i+1,s,0,86,0,36,111,11,62,165,10,67,225,6,65,298,6,60,369,7,67,452,7,60,495,3,45,519,0);
 }
 static void fall(int s,boolean rear){
  int side=rear?-s:s;
  for(int n=0;n<=4;n++){
   int j=rear?n:4-n;
   int i=side<0?14+j:23-j;
   double k=1-j*.22;
   if(rear){
    ribbon(i,s,0,78,0,49*k,95,11,78*k,126,15,94*k,190,15,99*k,283,15,103*k,406,16,114*k,538,16,105*k,619,16,85*k,661-14*k,13,59*k,689-27*k,7,31*k,706-38*k,0);
   }else{
    double a=1-j*.22;
    double x=new int[]{174,145,110,64,20}[j];
    double y=new int[]{671,685,708,696,715}[j];
    ribbon(i,s,0,79,0,46*a,94,11,76*a,126,12,90*a,190,14,97*a,282,14,114*a,388,19,143*a,490,21,166*a,571,18,173*a,628,11,x,y,0);
   }
  }
 }
 static void drawFront(BufferedImage plate){
  fall(-1,false);fall(1,false);body(plate);
  flowing(-1);flowing(1);side(-1);side(1);fringe();
 }
 static void body(BufferedImage plate){
  var saved=g.getTransform();g.setTransform(new AffineTransform());g.drawImage(plate,0,0,null);g.setTransform(saved);
 }
 static void render(int v)throws Exception{
  view=v;q=min(view,8-view);flip=view>4?-1:1;
  var plate=ImageIO.read(new File(v==0?"../base-body-v1/front-v1/idle.png":"../base-body-v1/idle-v1/"+names[v]+".png"));
  if(plate.getWidth()!=W||plate.getHeight()!=H)throw new Error();
  for(int pass=0;pass<6;pass++){
   mode=min(4,pass);ink=pass==5;
   var img=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);
   g=img.createGraphics();quality(g);g.translate(496,0);g.scale(flip,1);
   if(q==0)drawFront(plate);else angled(plate);
   g.dispose();
   // Avoid rounding translucent edges during compositing outside the hair canvas.
   for(int y=0;y<H;y++)for(int x=0;x<W;x++)if(y>=800||x<210||x>782||y<45)
     img.setRGB(x,y,plate.getRGB(x,y));
   var dir=Files.createDirectories(ink?Path.of("tone"):Path.of("art",names[v]));
   ImageIO.write(img,"png",dir.resolve((ink?names[v]:modes[mode])+".png").toFile());
  }
 }
 static int lr(int i){if(flip==1)return i;return i<6?5-i:i<10?(i<8?i+2:i-2):i<14?(i<12?i+2:i-2):37-i;}
 static void bangs45(){
  strand(lr(0),-23,83,-110,66,-134,207,-85,264,-105,179,-66,114);
  strand(lr(1),-22,86,-89,69,-115,202,-75,231,-91,181,-56,133);
  strand(lr(2),-25,86,-72,93,-63,193,-89,219,-50,197,-32,144);
  strand(lr(5),-20,81,38,67,71,170,43,219,44,154,4,123);
  strand(lr(4),-24,87,19,81,44,156,35,198,15,156,-23,146);
  strand(lr(3),-24,85,6,108,-19,217,-65,235,-39,193,-58,134);
 }
 static void bangs90(){
  for(int j=0;j<6;j++){
   int k=new int[]{0,1,2,5,4,3}[j];
   double t=new int[]{-96,-102,-95,-41,-81,-101}[j];
   strand(lr(k),-11,81,-74-j*3,79,-133,181,t,new int[]{216,217,231,189,173,230}[j],k==5?-10:k==4?-90:t-6,162,k==5?-16:-52+j*5,111);
  }
 }
 static void temples(int i,double root,double x,double y){
  ribbon(lr(i),1,root,84,0,(root+x)*.5,104,16,x-4,151,14,x,193,11,x-1,236,6,x-14,y,0);
  ribbon(lr(i+1),1,root-1,89,0,(root+x)*.5-6,116,10,x-16,173,11,x-15,217,9,x-20,y-29,5,x-33,y-12,0);
 }
 static void sideLong(int i,double root,double x,double dx,double tip){
  double c=q==2||q==3?-1:1;
  if(q==1&&i==12)c=-1;
  ribbon(lr(i),1,root,83,0,(root+x)*.5,104,16,x-3,152,13,x,213,8,x+3,265,8,x+dx*.37,340,11,x+dx,429,12,x+dx+3*c,492,10,tip+11*c,527,4,tip,548,0);
  ribbon(lr(i+1),1,root,87,0,(root+x)*.5-5,113,12,x-10,162,9,x-8,211,6,x-6,275,6,x-6+dx*.47,349,8,x+dx-12,442,8,x+dx-13,492,5,tip-9,531,0);
 }
 static void curtain(int a){
  for(int j=0;j<10;j++){
   int k=a==3?9-j:a==2?9-j:j;
   double t=k/9.;
   double base=a==1?-76:a==2?-1:-31;
   double x=base+t*(a==1?162:a==2?106:129);
   double end=a==1?-100+268*t:a==2?51+63*t:-8+132*t;
   double y=696-85*pow(abs(t-.45),2)-9*(j%2);
   double w=a==2?11:a==3?12:16;
   double r=a==3?12:a==2?-11:-22;
   double tx=a==1?end-21*t:a==2?62+38*t:27+60*t;
   if(a==3&&flip<0)tx-=9;
   double offset=a==1?0:a==2?10:12;
   ribbon(lr(14+k),1,r,78,0,r+(x-r)*.54,83+12*pow(abs(x-r)/110,2),11,x*.85,126,w+3,x,191,w,x+6,275,w,x+(end-x)*.4+offset,397,w+3,end+offset,549,w+4,end+offset,609,w+1,tx+(end-tx)*.68,y-32,w*.69,tx,y,0);
  }
 }
 static void crown(BufferedImage plate,int a){
  // Recede behind the ear, then continue past the neck into the same locks.
  if(a==2){body(plate);var saved=g.getClip();var cl=new Area(new Rectangle2D.Double(-150,40,340,800));
    cl.subtract(new Area(new Ellipse2D.Double(3,212,36,57)));g.clip(cl);curtain(2);g.setClip(saved);
  }else{
   var saved=g.getClip();
   var cut=new Path2D.Double();cut.moveTo(-170,50);cut.lineTo(0,50);cut.curveTo(11,145,28,165,40,215);cut.curveTo(58,201,85,216,75,242);cut.curveTo(69,260,51,266,44,266);cut.quadTo(40,311,54,341);cut.lineTo(184,366);cut.lineTo(260,1610);cut.lineTo(-290,1610);cut.closePath();
   g.clip(cut);var tr=g.getTransform();{g.setTransform(new AffineTransform());g.drawImage(plate,0,0,null);g.setTransform(tr);}
   g.setClip(saved);
  }
 }
 static void angled(BufferedImage p){
  if(q==4){
   fringe();side(-1);side(1);flowing(-1);flowing(1);body(p);fall(-1,true);fall(1,true);
  }else if(q==1){
   curtain(1);sideLong(10,-26,-80,-22,-94);temples(6,-23,-60,265);
   if(mode==3||mode==4)crown(p,1);else body(p);sideLong(12,-22,46,-36,23);temples(8,-23,41,280);bangs45();
  }else if(q==2){
   sideLong(10,-12,-4,-11,-25);temples(6,-12,0,276);crown(p,2);
   sideLong(12,-10,4,-57,-38);temples(8,-10,-1,277);bangs90();
  }else{
   sideLong(10,12,66,4,51);temples(6,17,66,276);body(p);
   for(int i=0;i<6;i++)strand(lr(i),17,84,-48,55,-115,144,-98+i*5,246-i*4,-82,145,-9,103);
   sideLong(12,14,-73,-49,-106);temples(8,15,-61,270);curtain(3);
  }
 }
 public static void main(String[]args)throws Exception{
  Locale.setDefault(Locale.ROOT);
  try(var f=new PrintWriter("locks.csv")){
   locks=f;f.println("view,lock,color,rootX,rootY,tipX,tipY");
   for(int i=0;i<Integer.parseInt(args[0]);i++)render(i);
  }
 }
}