import java.io.*;import java.nio.file.*;import java.util.*;import java.awt.*;import java.awt.image.*;import javax.imageio.*;import static java.lang.Math.*;
class Compare{
 static final int W=520,H=720,N=W*H;
 static boolean ink(int c){return c<0&&(c>>16&255)+(c>>8&255)+(c&255)<707;}
 static class Fig{
  BufferedImage im=new BufferedImage(W,H,1);int[] pix=((DataBufferInt)im.getRaster().getDataBuffer()).getData();boolean[] mask=new boolean[N];double mid,sc;int top;
  Fig(BufferedImage a,boolean video){
   int w=a.getWidth(),h=a.getHeight(),l=w,r=-1,b=0;top=h;
   int[] z=a.getRGB(0,0,w,h,null,0,w);
   for(int y=video?34:0;y<h;y++)for(int x=0;x<w;x++)if(ink(z[y*w+x])){top=min(top,y);b=y;}
   for(int y=b-(b-top)/24;y<=b;y++)for(int x=0;x<w;x++)if(ink(z[y*w+x])){l=min(l,x);r=max(r,x);}
   sc=720./(b-top+1);mid=(l+r)/2.;
   var g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,W,H);
   g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.translate(W/2,0);g.scale(sc,sc);g.translate(-mid,-top);g.drawImage(a,0,0,null);g.dispose();
   int[] q=new int[N];int n=0;Arrays.fill(mask,true);
   for(int i=0;i<N;i++)if((i%W==0||i%W==W-1||i<W||i>=N-W)&&!ink(pix[i]|0xff000000)){mask[i]=false;q[n++]=i;}
   int[] ds={-1,1,-W,W};for(int i=0;i<n;i++)for(int d:ds){int k=q[i]+d;if(k>=0&&k<N&&mask[k]&&!ink(pix[k]|0xff000000)){mask[k]=false;q[n++]=k;}}

   // Keep enclosed spaces between limbs. Fill only small white islands such as joint markers.
   boolean[] visited=new boolean[N];
   for(int i=0;i<N;i++)if(mask[i]&&!visited[i]&&!ink(pix[i]|0xff000000)){
    n=1;q[0]=i;visited[i]=true;
    for(int j=0;j<n;j++)for(int d:ds){int k=q[j]+d;if(k>=0&&k<N&&mask[k]&&!visited[k]&&!ink(pix[k]|0xff000000)){visited[k]=true;q[n++]=k;}}
    int yy0=H,yy1=0;for(int j=0;j<n;j++){yy0=min(yy0,q[j]/W);yy1=max(yy1,q[j]/W);}if(n>850||yy1-yy0>35)for(int j=0;j<n;j++)mask[q[j]]=false;
   }
   }
  int[] widths(int y){
   int[] a=new int[8];int n=0,s=0;for(int x=0;x<W;x++)if(mask[y*W+x])s++;else{if(s>=6&&n<8)a[n++]=s;s=0;}
   if(y<115)return new int[]{Arrays.stream(a).max().getAsInt(),0,0};
   if(y<435)return n==3?new int[]{a[1],a[0],a[2]}:new int[3];
   return n==2?new int[]{0,a[0],a[1]}:new int[3];
  }
 }
 static double change(Fig a,Fig b){
 int n=0,u=0;for(int i=0;i<N;i++){if(a.mask[i]!=b.mask[i])n++;if(a.mask[i]||b.mask[i])u++;}return 100.*n/u;
 }
 static int support(Fig a,double x,double y){
 int d=10000;for(int i=-8;i<=8;i++)for(int j=-8;j<=8;j++){
 int X=W/2+(int)round(x)+i,Y=(int)round(y)+j;
 if(X>=0&&X<W&&Y>=0&&Y<H&&a.mask[X+Y*W])d=min(d,i*i+j*j);}
 return d==10000?-1:(int)ceil(sqrt(d));}
 static int[] levels={0,118,205,318,435,516,660,720};
 static String[] bands={"head","shoulders","arms","pelvis","thigh","shin","feet"};
 static int[] cuts={45,78,94,102,232,273,308,366,402,456,500,558,628,681,704};
 public static void main(String[]args)throws Exception{
 Locale.setDefault(Locale.US);ImageIO.setUseCache(false);
 var raw=new BufferedImage(592,794,5);byte[] buf=((DataBufferByte)raw.getRaster().getDataBuffer()).getData();
 var board=new BufferedImage(1560,770,5);var g=board.createGraphics();var overlay=new BufferedImage(W,H,1);int[] px=((DataBufferInt)overlay.getRaster().getDataBuffer()).getData();
 var proc=new ProcessBuilder("ffmpeg -v error -y -f rawvideo -s 1560x770 -r 30 -pix_fmt bgr24 -i - -c:v libx264 -threads 6 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart compare.mp4".split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
 try(var tr=new PrintWriter("temporal.csv");var in=new BufferedInputStream(new FileInputStream("old.bgr"));var out=proc.getOutputStream();var scores=new PrintWriter("frames.csv");var joints=new PrintWriter("joints.csv");var widths=new PrintWriter("width.csv")){
 scores.println("pose,reference,lag,top,scale,xorPct,"+String.join(",",bands));joints.println("pose,reference,point,x,y,supportPx,refX,refY,dx,dy,dist");widths.println("pose,reference,y,bodyVideo,bodyArt,rightVideo,rightArt,leftVideo,leftArt");
 tr.println("from,to,videoChangePct,artChangePct,fromRef,toRef");
 Fig prev=null,art=null;String old="";Fig b=null;String last="";
 for(String line:Files.readAllLines(Path.of("sources.txt"))){
 var f=line.split(";",-1);String id=f[0],key=f[2];int lag=Integer.parseInt(id.split("-")[1])-Integer.parseInt(f[1].split("-")[1]);
 in.readNBytes(buf,0,buf.length);Fig a=new Fig(raw,true);
 String prior=last; if(!last.equals(key)){b=new Fig(ImageIO.read(new File(f[3])),false);last=key;}
 if(!id.endsWith("-000"))tr.printf("%s,%s,%.4f,%.4f,%s,%s%n",old,id,change(prev,a),change(art,b),prior,key);
 prev=a;art=b;old=id;
 int u=0,d=0;String val="";
 for(int t=0;t<7;t++){int area=0,diff=0;for(int i=levels[t]*W;i<levels[t+1]*W;i++){
 boolean x=a.mask[i],y=b.mask[i];if(x||y)area++;if(x!=y)diff++;
 px[i]=x&&y?0xd2dbe3:x?0x067fa3:y?0xf47a32:0xfafafa;
 }u+=area;d+=diff;val+=String.format(",%.2f",100.*diff/max(1,area));}
 scores.printf("%s,%s,%d,%d,%.6f,%.2f%s%n",id,key,lag,a.top,a.sc,100.*d/u,val);
 for(int y:cuts){int[] p=a.widths(y),q=b.widths(y);widths.printf("%s,%s,%d,%d,%d,%d,%d,%d,%d%n",id,key,y,p[0],q[0],p[1],q[1],p[2],q[2]);}
 g.setColor(new Color(0x182b40));g.fillRect(0,0,1560,770);g.setFont(new Font("SansSerif",1,21));g.setColor(Color.WHITE);
 g.drawString("Mesh v18     "+id,18,32);g.drawString("ImageGen v47     "+key+"     lag "+lag,W+18,32);g.drawString("Blue: v18      Orange: v47",2*W+18,32);
 g.drawImage(a.im,0,50,null);g.drawImage(b.im,W,50,null);g.drawImage(overlay,2*W,50,null);
 var used=new HashSet<String>();
 for(String p:f[4].split(",")){
 var r=p.split(":");String name=r[0],part=name.split("[.]")[0];double x=(Double.parseDouble(r[1])*.5-a.mid)*a.sc,y=(Double.parseDouble(r[2])*.5-a.top)*a.sc;
 joints.printf("%s,%s,%s,%.2f,%.2f,%d",id,key,name,x,y,support(a,x,y));
 int X=(int)round(W*2.5+x),Y=(int)round(50+y);g.setStroke(new BasicStroke(2));g.setColor(new Color(0x194c86));g.drawOval(X-4,Y-4,8,8);
 double best=48,h=0,k=0;String mark="";
 for(String z:f[5].split("[|]")){
 if(z.isEmpty()||used.contains(z))continue;
 var m=z.split(":");double a1=Double.parseDouble(m[0]),a2=Double.parseDouble(m[1]),area=Double.parseDouble(m[2]);
 if(area<8||area>100||abs(a1)<6||a1*(name.endsWith(".R")?-1:1)<0)continue;
 boolean ok=switch(part){
 case "Shoulder"->abs(a1)>14&&a2>52&&a2<77&&area<50;
 case "Elbow"->abs(a1)>15&&a2>80&&a2<130&&area>=11;
 case "Wrist"->abs(a1)>24&&a2>134&&a2<163&&area<25&&abs(a1)>32;
 case "Hip"->abs(a1)<34&&a2>119&&a2<151&&area>=25;
 case "Knee"->a2>193&&a2<238&&area>=25;
 case "Ankle"->a2>273&&a2<303;
 default->false;};
 if(!ok)continue;
 double dist=hypot(x-a1*2.25,y-a2*2.25);if(dist<best && (!part.equals("Wrist")||dist<36)){best=dist;h=a1*2.25;k=a2*2.25;mark=z;}
 }
 if(mark.isEmpty())joints.println(",,,,,");else{
 used.add(mark);joints.printf(",%.2f,%.2f,%.2f,%.2f,%.2f%n",h,k,x-h,y-k,best);
 int A=(int)round(W*2.5+h),B=(int)round(50+k);g.setColor(new Color(0xad4023));g.drawLine(A-4,B,A+4,B);g.drawLine(A,B-4,A,B+4);g.setStroke(new BasicStroke(1));g.drawLine(A,B,X,Y);
 }}
 if(Arrays.asList("wave-000","wave-041","wave-052","wave-058","explain-023","bow-040","turn-024","mouth-036","shift-028","shift-085","bow-056","explain-025","turn-023","mouth-045").contains(id))ImageIO.write(board,"png",new File(id+".png"));
 out.write(((DataBufferByte)board.getRaster().getDataBuffer()).getData());
 }}if(proc.waitFor()!=0)throw new Error();
 }}
