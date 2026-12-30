import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
import static java.lang.Math.*;
class Trio extends Hair {

 static void stance(BufferedImage im,double w,int f){
  if(abs(w)<.001)return;
  int[] a=im.getRGB(0,0,1184,H,null,0,1184),source=a.clone();
  for(int y=470;y<1450;y++){
   double knee=smooth((y-856)/175.)*smooth((1390-y)/310.);
   double hip=smooth((y-470)/174.)*smooth((1020-y)/224.);
   for(int x=230;x<940;x++){
    double side=Math.tanh((x-592)/26.);
    double delayed=smooth((f-20)/15.)*smooth((50-f)/11.);
    double load=smooth(abs(w)/.67);
    double pull=load*smooth((y-706)/140.)*smooth((958-y)/77.)*smooth((abs(x-592)-86)/55.);
    double sx=x-knee*(w*(-4)-9*delayed-side*load*7)-hip*(w*7-9*delayed)+side*pull*12;
    double outer=smooth((abs(x-592+22*w)-14)/61.);
    double late=smooth((f-49)/12.)*smooth((102-f)/12.);
    double leftPeak=smooth((f-22)/13.)*smooth((48-f)/9.);
    double early=smooth((f-1)/9.)*smooth((25-f)/9.);
    double kneeLine=exp(-pow((y-1041)/85.,2));
    sx+=knee*(late*(4.3+3.2*max(0,-side)*outer)+leftPeak*(3.7-1.6*outer)-early*6.0)
        +kneeLine*load*side*1.6*outer;
    double sy=y-w*hip*(x-592)*.051;
    int u=(int)sx,v=(int)sy,i=v*1184+u;
    a[y*1184+x]=lerp(lerp(source[i],source[i+1],sx-u),lerp(source[i+1184],source[i+1185],sx-u),sy-v);
   }
  }
  im.setRGB(0,0,1184,H,a,0,1184);
 }
 static int lerp(int a,int b,double t){
  if(a==b)return a;
  if(a==0||b==0)return t<.5?a:b;
  int c=0;for(int k=0;k<=24;k+=8)c|=(int)round(mix(a>>>k&255,b>>>k&255,t))<<k;return c;
 }
 static void oral(BufferedImage im,boolean wave,int f){
  double close=wave?smooth((f-35)/9.)*smooth((58-f)/9.):0;
  if(wave&&close==0)return;
  int t=300,b=0;
  for(int y=265;y<294;y++)for(int x=573;x<=611;x++){
   int a=im.getRGB(x,y);if((a>>8&255)<141&&(a>>16&255)>85){t=min(t,y);b=max(b,y);}
  }
  if(b-t<5)return;
  double h=b-t+1;
  if(wave){
   var lip=im.getSubimage(572,t-1,40,b-t+3);
   var saved=new BufferedImage(40,b-t+3,2);var sc=saved.createGraphics();sc.drawImage(lip,0,0,null);sc.dispose();
   var g=im.createGraphics();quality(g);

   g.setPaint(new GradientPaint(568,274,new Color(im.getRGB(568,274)),616,274,new Color(im.getRGB(616,274))));
   g.fillRoundRect(572,t-2,40,b-t+6,12,12);
   int ht=(int)round(saved.getHeight()*(1-close));
   if(ht>1)g.drawImage(saved,572,(int)round((t+b-ht)*.5),40,ht,null);
   g.setComposite(AlphaComposite.SrcOver.derive((float)smooth((close-.72)/.28)));
   g.setColor(new Color(99,52,58));g.setStroke(new BasicStroke(1.45f));
   g.draw(new java.awt.geom.QuadCurve2D.Double(579,278,592,282,605,278));g.dispose();
  }else{
   for(int y=t;y<=b;y++)for(int x=572;x<=612;x++){
    int a=im.getRGB(x,y);if((a>>8&255)>=148)continue;
    double u=(x-592)/17.,v=(y-t+.5)/h;
    int col=v<.22?lerp(0xff542d32,0xfffdf2e0,smooth((v-.035-.15*u*u)*17)*smooth((.195-.18*u*u-v)*18)):v<.45+.27*u*u?0xff66313a:v<.62+.15*u*u?0xffca716e:0xffed9d90;
    if(abs(u)>.89||v>.96)col=0xff89444a;
    if(v<.25&&y>t&&y<t+4&&abs(u)<.56)col=lerp(0xff5e3035,0xfffcf3e7,smooth((.56-abs(u))/.15)*smooth((3.6-(y-t))*.84));
    im.setRGB(x,y,lerp(a,col,smooth((h-6)/10.)));
   }
  }
 }
 static BufferedImage renderFrame(String line)throws Exception{
  var p=line.split(" ");pose=p[0];String id=pose;
  Path src=Path.of("frames",id+".png");
  var im=ImageIO.read((Files.exists(src)?src:Path.of("../TrioPreview3/frames",id+".png")).toFile());
  yaw=Double.parseDouble(p[1]);pitch=Double.parseDouble(p[2]);int idx=3;
  for(int i=0;i<7;i++){bodyPts[i]=new double[3];for(int j=0;j<3;j++)bodyPts[i][j]=Double.parseDouble(p[idx++]);}
  for(var chain:nodes)for(int i=0;i<=16;i++){chain[i]=new double[8];for(int j=0;j<8;j++)chain[i][j]=Double.parseDouble(p[idx++]);}
  if(idx!=p.length)throw new Error(id);
  int f=Integer.parseInt(id.split("-")[1]);
  if(id.startsWith("wave")||id.startsWith("mouth"))oral(im,id.startsWith("wave"),f);
  if(id.startsWith("mouth")&&f>0&&f<62){
    double w=smooth((f-6)/19.)*smooth((57-f)/17.);
    for(int y=350;y>230;y--){
     double d=w*(6*smooth((y-254)/19.)+11*smooth((y-230)/45.))*smooth((350-y)/27.);
     int j=(int)(y-d);
     for(int x=495;x<690;x++){
       double yy=y-d*smooth((96-abs(x-592))/49.);
       j=(int)yy;
       im.setRGB(x,y,lerp(im.getRGB(x,j),im.getRGB(x,j+1),yy-j));
     }
    }
  }
  if(id.startsWith("shift"))stance(im,(592-bodyPts[0][0])/30.,f);
  setupMotion();mode=4;view=q=0;flip=1;ink=true;
  double dy0=dy;
  int top=0;outer:for(int y=30;y<320;y++)for(int x=405;x<780;x++)if(im.getRGB(x,y)<0){top=y;break outer;}
  long sx=0,n=0;for(int y=top+6;y<top+54;y++)for(int x=392;x<780;x++)if(im.getRGB(x,y)<0){sx+=x;n++;}
  double x=sx/(double)n+.5;
  var all=new BufferedImage(1184,H,2);canvas=all;bodyPlate=im;
  g=all.createGraphics();quality(g);ord=0;Arrays.fill(owner,0);
  var tr=new java.awt.geom.AffineTransform();
  tr.translate(x,top-3);tr.scale(1.04,1.0);tr.translate(-dx,-87-dy0);
  if(pose.startsWith("bow")&&pitch>0)
   for(int i=0;i<14;i++)for(int j=0;j<=16;j++){
    double w=smooth((nodes[i][j][1]-95)/55);
    move[i][j][1]=mix(dy,move[i][j][1],w);
   }
  g.setTransform(tr);drawFront(im);
  if(id.startsWith("bow")&&pitch>0){
   g.setTransform(new java.awt.geom.AffineTransform());
   g.setComposite(AlphaComposite.DstOver);
   double drop=6*(1-smooth(pitch/.49));
   g.setColor(new Color(0x2e2b4c));
   g.fill(new java.awt.geom.Ellipse2D.Double(x-47,top-12.5+drop,94,46));
  }
  g.dispose();
  if(ord!=24)throw new Error(id+ord);
  if(id.startsWith("bow")||id.startsWith("turn")){
  int skin=0;int[][] iris=new int[2][25];int mid=(int)(592+yaw*54);
  for(int yy=top;yy<top+162;yy++)for(int xx=(int)x-77;xx<x+77;xx++){
   int a=all.getRGB(xx,yy),b=im.getRGB(xx,yy),r=a>>16&255,blue=a&255;
   if(yy<top+32&&abs(xx-x)<35&&a<0&&r>154&&r-blue>25)skin++;
   if(yy>=top+132&&pose.startsWith("turn")&&b<0&&(b&255)-(b>>16&255)>30&&(b&255)>92){
    iris[xx<mid?0:1][owner[yy*1184+xx]]++;
   }
  }
  log.print(id+","+top+","+skin);
  for(int[] t:iris){
   int sum=Arrays.stream(t).sum();log.print(","+sum+","+t[0]+",");
   for(int j=1;j<=24;j++)if(t[j]>0)log.print(id(j-1)+":"+t[j]+" ");
  }log.println();
  if(id.matches("bow-0(00|40|43)|turn-0(24|26|72|00)")){
   var diag=new BufferedImage(680,360,1);var z=diag.createGraphics();z.setColor(Color.WHITE);z.fillRect(0,0,680,360);
   z.drawImage(im,0,0,340,360,422,top-20,762,top+340,null);z.drawImage(all,340,0,680,360,422,top-20,762,top+340,null);z.dispose();ImageIO.write(diag,"png",new File("test-"+id+".png"));
  }
  }
  var canvas=new BufferedImage(1920,1080,BufferedImage.TYPE_3BYTE_BGR);var c=canvas.createGraphics();quality(c);
  c.setColor(new Color(0xeaf0f6));c.fillRect(0,0,1920,1080);c.setColor(Color.WHITE);c.fillRoundRect(42,42,858,996,42,42);c.fillRoundRect(928,148,950,824,40,40);
  c.drawImage(all,96,42,744,996,null);
  c.setClip(928,148,950,824);c.drawImage(all,928,148,1878,972,117,0,1067,824,null);c.setClip(null);
  c.setColor(new Color(0x1b344f));c.setFont(new Font("Yu Gothic",Font.BOLD,39));c.drawString("瀬尾 凪",940,101);
  var m=id.split("-");String[] seq={"wave","explain","bow","shift","turn","mouth"};int num=Arrays.asList(seq).indexOf(m[0])+1;
  c.setFont(new Font("Yu Gothic",Font.BOLD,34));c.drawString("0"+num+"   /   "+new String[]{"あいさつ","説明","お礼","左右の重心移動","顔の左右往復","口の開閉"}[num-1],1190,101);
  c.setFont(new Font("Consolas",1,28));c.drawString("F "+m[1]+"   "+String.format(Locale.ROOT,"%4.2f s",Integer.parseInt(m[1])/30.),1640,100);
  c.setFont(new Font("Yu Gothic",1,24));c.drawString("素体 v17    +    ヘアー 24束    +    制服メッシュ v6     /     原画着色版",943,1024);
  c.setColor(new Color(0x257c82));c.fillRoundRect(946,119,num*150,6,6,6);c.dispose();return canvas;
 }
 static PrintWriter log;
 public static void main(String[] args)throws Exception{
 boolean only=args.length>0&&args[0].equals("bow");log=new PrintWriter(only?"crown.csv":"hair.csv");log.println("id,top,skin,leftIris,leftVisible,leftHair,rightIris,rightVisible,rightHair");
  var lines=Files.readAllLines(Path.of("front.txt"));
  var sheet=new BufferedImage(1152,1296,1);var s=sheet.createGraphics();quality(s);int j=0;
  var keys=Arrays.asList("wave-000","wave-047","explain-025","bow-040","shift-074","turn-024","turn-072","mouth-036");
  OutputStream out=new BufferedOutputStream(System.out);
  for(String line:lines){String id=line.split(" ")[0];if(only&&!id.startsWith("bow"))continue;boolean key=keys.contains(id);if(!key&&args.length==0)continue;
   var im=renderFrame(line);
   if(id.equals("bow-040"))ImageIO.write(im.getSubimage(1220,270,340,290),"png",new File("detail.png"));if(key){int u=j%2*576,v=j/2*324;s.drawImage(im,u,v,u+576,v+324,0,0,1920,1080,null);j++;}
   if(args.length>0)out.write(((DataBufferByte)im.getRaster().getDataBuffer()).getData());
  }
  log.close();out.flush();s.dispose();if(!only)ImageIO.write(sheet,"png",new File("trio.png"));
 }
}
