import java.awt.*;
import java.awt.image.*;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Scene extends Wardrobe {
 static double headX,headY;
 static PrintWriter joints;
 static PrintWriter log;static Process proc;static OutputStream output;
 static double[][][][] band=new double[8][2][17][4];
 static boolean[][] hidden=new boolean[8][2];
 static void init(String s)throws Exception{
  Angle.init(s);Update.init(s);Temple.initFit(s);
  for(String l:Files.readAllLines(Path.of("../TempleBone14/bands.csv"))){
   if(l.startsWith("id"))continue;var a=l.split(",");int i=Integer.parseInt(a[0]);if(i>=8)continue;
   var v=band[i][a[1].equals("T1")?0:1][Integer.parseInt(a[2])];
   for(int j=0;j<4;j++)v[j]=Double.parseDouble(a[j+3]);
  }
  hidden[2][0]=hidden[3][0]=hidden[5][1]=hidden[6][1]=true;
  joints=new PrintWriter(s+"-attach.csv");
  joints.println("pose,headX,headY,leadX,neckX,neckY,shoulderRX,shoulderRY,shoulderLX,shoulderLY,waistX,waistY,waistDrift,neckDrift,shoulderRDrift,shoulderLDrift");
  log=new PrintWriter(s+".csv");log.println("pose,headX,headY,waistX,waistY,wristDxR,wristDxL,hairHead,hairSuit,suitBody,hairVisible,bodyVisible,suitVisible,nearCuffR,nearCuffL,T1,T2,T1hidden,T2hidden,boneError,tuck");
  proc=new ProcessBuilder(("ffmpeg -y -v error -f rawvideo -pix_fmt bgr24 -s 760x1016 -r 30 -i - -threads 3 -c:v libx264 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart "+s+".mp4").split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
  output=proc.getOutputStream();
 }
 static int[] temple=new int[W*H],area=new int[3];
 static void sides(BufferedImage p){
  Arrays.fill(temple,0);Arrays.fill(area,0);
  double angle=Hair.view-Hair.yaw*4/PI;
  int a=Math.floorMod((int)floor(angle),8),b=(a+1)%8;
  double t=angle-floor(angle),rot=Hair.pitch*D,cs=cos(rot),sn=sin(rot);
  var g=p.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  for(int k=0;k<2;k++){
   double w=(hidden[a][k]?0:1-t)+(hidden[b][k]?0:t);
   if(w<.001)continue;
   var path=new java.awt.geom.Path2D.Double();
   for(int j=0;j<34;j++){
    int r=j<17?j:33-j,m=j<17?0:2;
    var u=band[a][k][r];var v=band[b][k][r];
    double tt=hidden[a][k]?1:hidden[b][k]?0:t;
    double x=.78*(u[m]+tt*(v[m]-u[m])-221),y=.78*(u[m+1]+tt*(v[m+1]-u[m+1])-222);
    double X=headX+592+x*cs-y*sn,Y=headY+226.652+x*sn+y*cs;
    if(j==0)path.moveTo(X,Y);else path.lineTo(X,Y);
   }
   path.closePath();var box=path.getBounds();
   g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)w));
   g.setPaint(new GradientPaint(box.x,box.y,new Color(43,42,69),box.x+box.width,box.y,new Color(67,65,96),true));
   var region=new java.awt.geom.Area(path);
   var clip=new java.awt.geom.Path2D.Double();
   for(int yy=max(0,box.y);yy<min(H,box.y+box.height);yy++){
    int first=-1;
    for(int xx=box.x;xx<=box.x+box.width;xx++){
     int col=p.getRGB(xx,yy);
     boolean ok=xx<box.x+box.width&&(col==S||col==0xffbc7974||col==0xffdf9a8e||col==0xff39364b)&&yy<headY+277;
     if(ok&&first<0)first=xx;
     if(!ok&&first>=0){clip.append(new Rectangle(first,yy,xx-first,1),false);first=-1;}
    }
   }
   region.intersect(new java.awt.geom.Area(clip));g.fill(region);
   for(int y=box.y;y<box.y+box.height;y++)for(int x=box.x;x<box.x+box.width;x++)if(path.contains(x+.5,y+.5)){if(region.contains(x+.5,y+.5))temple[y*W+x]=k+1;area[k+1]++;}
  }
  g.dispose();
 }
 static V screen(V v){var p=proj(v);return Bow.project(new V(7+4.5*p.x(),98+4.5*p.y(),p.z()),-1);}
 static void paint(String id,double err,double hem)throws Exception{
  points.putAll(raw);Bow.configure(id);
  if(id.startsWith("shift-")){
   V a=idle.get("Crown").sub(idle.get("Head")),b=p("Crown").sub(p("Head"));
   hx=rot(a,b,hx);hy=rot(a,b,hy);hz=rot(a,b,hz);
  }
  joints.print(id);
  var h=proj(p("Head"));
  joints.print(","+(7+4.5*h.x())+","+(98+4.5*h.y())+","+Bow.lead);
  for(String name:new String[]{"Neck","Shoulder.R","Shoulder.L"}){
   var u=screen(p(name));joints.print(","+u.x()+","+u.y());
  }
  var w=screen(belt());joints.print(","+w.x()+","+w.y());
  for(String[] link:new String[][]{{"waist","Pelvis"},{"neck","Neck"},{"Rshoulder","Shoulder.R"},{"Lshoulder","Shoulder.L"}})
   joints.print(","+scale*len(n(link[0]).sub(target(link[0],link[1]))));
  joints.println();group=-1;dressed=true;clear();model();
  var head=screen(p("Head"));headX=head.x()-592;headY=head.y()-226.652;
  var waist=screen(belt());
  var im=new BufferedImage(W,H,2);int[] pix=((DataBufferInt)im.getRaster().getDataBuffer()).getData();
  var near=depth.clone();var body=rgb.clone();byte[] part=new byte[pix.length];
  int sb=0;
  for(int i=0;i<pix.length;i++)if(body[i]!=0){part[i]=5;pix[i]=body[i];}
  assembled=true;
  for(int j=0;j<4;j++){
   clear();group=j;
   switch(j){case 0->shirt();case 1->skirt();case 2->socks();case 3->boots();}
   for(int i=0;i<rgb.length;i++)if(rgb[i]!=0){
    if(body[i]!=0)sb++;
    boolean skirt=j==1&&depth[i]>proj(belt()).z()-1&&(part[i]==1&&rgbAtWaist(pix[i])||pix[i]==B||pix[i]==0xff217f86||pix[i]==0xff805f9f);
    if(skirt||j==3&&part[i]==3||depth[i]>near[i]){pix[i]=rgb[i];near[i]=depth[i];part[i]=(byte)(j+1);}
   }
  }
  for(int i=W;i<pix.length-W;i++)if(part[i]!=0){
   int c=pix[i];
   if(part[i-1]!=part[i]||part[i-W]!=part[i]||part[i+1]==0||part[i+W]==0)pix[i]=0xff39364b;
   else if(part[i]==5&&Portrait.onFace[i]&&i/W<head.y()+113){
    if(!Portrait.onFace[i+W]||!Portrait.onFace[i+1]||!Portrait.onFace[i-1])pix[i]=0xff704a54;
    else if(!Portrait.onFace[i+2*W]||!Portrait.onFace[i+2]||!Portrait.onFace[i-2])
     pix[i]=Portrait.mix(c,0xff875457,.52);
   }
   else if(part[i]!=5&&near[i]-near[i-3]>1.6&&part[i-3]==part[i])pix[i]=0xff55526a;
  }
  int[] touch=new int[2];
  for(int k=0;k<2;k++){
   V u=screen(p(k==0?"Wrist.R":"Wrist.L"));
   for(int y=(int)u.y()-22;y<=u.y()+22;y++)for(int x=(int)u.x()-22;x<=u.x()+22;x++){
    int pos=y*W+x;if(pos<1||pos>=part.length-W)continue;
    if(part[pos]==1&&(part[pos+1]==5||part[pos-1]==5||part[pos+W]==5||part[pos-W]==5))touch[k]++;
   }
  }
  if(id.matches("wave-000|turn-024|turn-048|turn-072|mouth-013|mouth-028|bow-040|bow-056")){
   ImageIO.write(im,"png",Path.of(view,id+"-bare.png").toFile());
  }
  Angle.out(id,im);
  var frame=Hair.canvas;
  var g=frame.createGraphics();g.setComposite(AlphaComposite.DstOver);g.drawImage(im,0,0,null);g.dispose();
  int hh=0,hs=0,hv=0,sv=0,bv=0;int[] vis=new int[3];
  var dst=((DataBufferInt)frame.getRaster().getDataBuffer()).getData();
  for(int i=0;i<pix.length;i++){
   if(Hair.bits[i]!=0){if(part[i]==5&&i/W<head.y()+90)hh++;else if(part[i]>0&&part[i]<5)hs++;}
   if(temple[i]>0&&dst[i]==pix[i])vis[temple[i]]++;
   if(dst[i]!=pix[i]&&dst[i]!=0)hv++;else if(part[i]==5)bv++;else if(part[i]!=0)sv++;
  }
  log.println(id+","+head.x()+","+head.y()+","+waist.x()+","+waist.y()+","+(screen(n("Rwrist")).x()-screen(p("Wrist.R")).x())+","+(screen(n("Lwrist")).x()-screen(p("Wrist.L")).x())+","+hh+","+hs+","+sb+","+hv+","+bv+","+sv+","+touch[0]+","+touch[1]+","+vis[1]+","+vis[2]+","+(area[1]-vis[1])+","+(area[2]-vis[2])+","+err+","+hem);
  var video=new BufferedImage(760,1016,5);g=video.createGraphics();g.setColor(new Color(250,252,250));g.fillRect(0,0,760,1016);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(frame,0,0,760,1016,null);g.dispose();
  if(id.matches("wave-000|turn-024|turn-048|turn-072|mouth-013|mouth-028|bow-040|bow-056")||id.endsWith("000")||id.endsWith("040")){ImageIO.write(video,"png",Path.of(view,id+".png").toFile());log.flush();System.out.println(view+" "+id);}
  output.write(((DataBufferByte)video.getRaster().getDataBuffer()).getData());
 }
 static void stop()throws Exception{joints.close();log.close();output.close();if(proc.waitFor()!=0)throw new IOException();}
}
