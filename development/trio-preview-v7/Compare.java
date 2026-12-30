import javax.imageio.*;
import java.io.*;
import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Compare{
 static int W=440,H=640;
 static boolean fg(int a){return a<0&&((a>>16&255)+(a>>8&255)+(a&255))<688;}
 static boolean[] mask(BufferedImage im){
  boolean[] fg=new boolean[W*H];int[] queue=new int[W*H];int z=0;
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int i=y*W+x;fg[i]=true;
   if((y==0||y==H-1||x==0||x==W-1)&&!fg(im.getRGB(x,y))){fg[i]=false;queue[z++]=i;}
  }
  int[] ds={1,-1,W,-W};
  for(int j=0;j<z;j++)for(int d:ds){int i=queue[j]+d;if(i>=0&&i<W*H&&fg[i]&&!fg(im.getRGB(i%W,i/W))){queue[z++]=i;fg[i]=false;}}
  return fg;
 }
 static BufferedImage crop(BufferedImage im,boolean face,int model){
  int w=im.getWidth(),h=im.getHeight(),t=h,b=0;
  for(int y=0;y<h;y++){
   int n=0;for(int x=1;x<w-1;x++)if(fg(im.getRGB(x,y)))n++;
   if(n>6){t=min(t,y);b=y;}
  }
  int foot=b;int left=w,right=0;
  int from=face?t+(b-t)/(model==1?6:5):b-(b-t)/30;
  if(face&&model==0&&(h>1500||h==1024))from=t+(b-t)/12;
  for(int y=from;y<=min(h-1,from+(face?6:(b-t)/30));y++)for(int x=0;x<w;x++)if(fg(im.getRGB(x,y))){left=min(left,x);right=max(right,x);}
  double scale=face?225./(right-left):590./(b-t);
  if(!Double.isFinite(scale)||scale<=0)throw new Error();
  var res=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);var c=res.createGraphics();c.setColor(Color.white);c.fillRect(0,0,W,H);
  c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  c.translate(W*.5,25);c.scale(scale,scale);c.translate(-(left+right)*.5,-t);c.drawImage(im,0,0,null);c.dispose();return res;
 }

 static PrintWriter seams,head;
 static int rim(BufferedImage a,int y,int side){
  for(int x=169;x>0;x--){
   int c=a.getRGB(220+side*x,y);
   if((c>>8&255)<125&&(c&255)>(c>>16&255))return x;
  }return 0;
 }
 static BufferedImage standard(BufferedImage a){
  double span=225,mid=220;
  for(int n=0;n<6;n++){
   int l=0,r=0,y0=25+(int)round(span*.45);
   for(int y=y0-3;y<=y0+3;y++){l+=rim(a,y,-1);r+=rim(a,y,1);}
   span=(l+r)/7.;mid=220+(r-l)/14.;
  }
  if(span<120||span>340)throw new Error();
  var out=new BufferedImage(W,H,1);var g=out.createGraphics();
  g.setColor(Color.WHITE);g.fillRect(0,0,W,H);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.translate(220,25);g.scale(225/span,225/span);g.translate(-mid,-25);g.drawImage(a,0,0,null);g.dispose();return out;
 }
 static BufferedImage cached;
 static int anchor,tip;
 static int chin(BufferedImage a,int x){
  if(cached!=a){
   cached=a;double score=-1;
   for(int y=222;y<320;y++)for(int center=208;center<=232;center+=2){
    double total=0;
    for(int d=-32;d<=32;d+=2){
     int q=y-(int)Math.round(.54*abs(d)),lo=255;
     for(int j=-2;j<=2;j++)lo=min(lo,lum(a.getRGB(center+d,q+j)));
     int hi=lum(a.getRGB(center+d,q-6));
     total+=min(120,max(0,hi-lo-25));
    }
    if(total>score){score=total;anchor=y;tip=center;}
   }
  }
  int target=anchor-(int)round(abs(x-tip)*.55),best=-1;double strength=18;
  for(int y=target-7;y<=target+7;y++){
   int v=lum(a.getRGB(x,y)),above=lum(a.getRGB(x,y-4));
   double z=above-v-abs(y-target)*3;
   if(z>strength){strength=z;best=y;}
  }return best;
 }
 static String profile(BufferedImage a,boolean mouth){
  int[] sums=new int[3];int dark=0;
  for(int y=78;y<=171;y++){
   if(y<=128){sums[0]+=rim(a,y,-1);sums[1]+=rim(a,y,1);}
   if(y>=150)sums[2]+=rim(a,y,-1)+rim(a,y,1);
   if(y>=100&&y<151)for(int x=155;x<=285;x++){
    int c=a.getRGB(x,y);if((c>>8&255)<115&&(c&255)>(c>>16&255))dark++;
   }
  }
  String val=String.format(Locale.ROOT,"%.2f,%.2f,%.2f,%d",sums[0]/51.,sums[1]/51.,sums[2]/22.,dark);
  for(int x:new int[]{180,200,220,240,260}){
   int[] ys=new int[7];for(int i=0;i<7;i++)ys[i]=chin(a,x+i-3);
   Arrays.sort(ys);val+=","+(mouth?ys[3]:-1);
  }
  return val;
 }
 static BufferedImage upper(BufferedImage src){
  var a=new BufferedImage(W,H,1);var g=a.createGraphics();g.setColor(Color.white);g.fillRect(0,0,W,H);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.drawImage(src,132,15,176,256,null);g.dispose();return a;
 }
 static int lum(int c){return ((c>>16&255)*3+(c>>8&255)*6+(c&255))/10;}
 static boolean cloth(int c){int r=c>>16&255,b=c&255,g=c>>8&255;return g>115&&g<232&&b>g+4&&r>g-7;}
 static int center(BufferedImage a){
  int n=0,s=0;for(int y=136;y<199;y++)for(int x=177;x<263;x++){
   int c=a.getRGB(x,y),r=c>>16&255,b=c&255,g=c>>8&255;
   if(g-r>17&&b>g&&r<128){n++;s+=x;}
  }return n<12?220:Math.round(s*1f/n);
 }
 static int[] edge(BufferedImage a,int cx,int side,int y){
  int best=0,pos=0;
  for(int d=30;d<=53;d++){
   int x=cx+d*side;
   int l=a.getRGB(x-3,y),r=a.getRGB(x+3,y);
   if(!cloth(l)||!cloth(r))continue;
   int v=Math.min(lum(l),lum(r))-lum(a.getRGB(x,y));
   if(v>best){best=v;pos=d;}
  }
  return new int[]{pos,best};
 }
 static void inspect(String[] f,BufferedImage a,BufferedImage b){
  int ca=center(a),cb=center(b);
  for(int side:new int[]{-1,1}){
   int na=0,nb=0,both=0,sum=0,la=0,lb=0,miss=0,run=0;
   for(int y=158;y<225;y++){
    int[] x=edge(a,ca,side,y),z=edge(b,cb,side,y);
    if(x[1]>=20)na++;if(z[1]>=20)nb++;
    if(x[1]>=20&&z[1]>=20){both++;sum+=abs(x[0]-z[0]);la+=x[1];lb+=z[1];}
    run=x[1]>=20&&z[1]<20?run+1:0;miss=max(miss,run);
   }
   seams.println(f[0]+","+f[1]+","+f[2]+","+side+","+na+","+nb+","+both+","+sum+","+la+","+lb+","+miss);
  }
 }
 public static void main(String[] a)throws Exception{
 var lines=Files.readAllLines(Path.of("map.csv"));lines.remove(0);
 var in=new BufferedInputStream(System.in);byte[] buf=new byte[1920*1080*3];var raw=new BufferedImage(1920,1080,BufferedImage.TYPE_3BYTE_BGR);
 head=new PrintWriter("profiles.csv");head.println("motion,frame,ref,artLeft,artRight,artLowerWidth,artFringe,art180,art200,art220,art240,art260,v7Left,v7Right,v7LowerWidth,v7Fringe,v7180,v7200,v7220,v7240,v7260");
 seams=new PrintWriter("edges.csv");seams.println("motion,frame,ref,side,artRows,videoRows,pairedRows,sumAbsOffset,sumArtContrast,sumVideoContrast,maxArtOnlyRun");
 var out=new BufferedOutputStream(System.out);var log=new PrintWriter("scores.csv");log.println("motion,frame,ref,lag,scope,XORoverUnionPct,MAE,topMAE,midMAE,lowMAE");
 String last="";BufferedImage ref=null;int idx=0;var page=new BufferedImage(1344,720,BufferedImage.TYPE_3BYTE_BGR);
 for(String line:lines){
 String[] f=line.split(",");boolean face=f[0].equals("mouth")||f[0].equals("turn");int n=Integer.parseInt(f[1]);
 if(n==0||!last.equals(f[4])){ref=crop(ImageIO.read(new File("../TrioAudit3/refs/"+f[4])),face,0);last=f[4];}
 if(in.readNBytes(buf,0,buf.length)!=buf.length)throw new Error();
 System.arraycopy(buf,0,((DataBufferByte)raw.getRaster().getDataBuffer()).getData(),0,buf.length);
 var mov=crop(face?raw.getSubimage(928,148,950,824):raw.getSubimage(96,42,648,996),face,1);boolean[] lmask=mask(ref),rmask=mask(mov);var dif=new BufferedImage(W,H,1);
 if(face){
  boolean jaw=f[0].equals("mouth");
  head.println(f[0]+","+f[1]+","+f[2]+","+profile(standard(ref),jaw)+","+profile(standard(mov),jaw));
 }
 inspect(f,face?upper(ref):ref,face?upper(mov):mov);
 var c=page.createGraphics();c.setColor(new Color(0xe9eff4));c.fillRect(0,0,1344,720);
 int[] counts=new int[4];long[] sums=new long[4];int xor=0;
 for(int y=0;y<(face?320:H);y++)for(int x=0;x<W;x++){
  int r=ref.getRGB(x,y),v=mov.getRGB(x,y);boolean l=lmask[y*W+x],m=rmask[y*W+x];int err=0;
  for(int z=0;z<24;z+=8)err+=abs((r>>z&255)-(v>>z&255));
  int j=face?(y<116?1:y<208?2:3):(y<156?1:y<365?2:3);
  if(l||m){counts[0]++;counts[j]++;sums[0]+=err;sums[j]+=err;if(l!=m)xor++;}
  dif.setRGB(x,y,l!=m?(l?0xe26138:0x008da1):l?0x1010101*(245-min(220,err/2)):0xffffff);
 }
 log.print(String.join(",",Arrays.copyOf(f,4))+","+(face?"head":"full")+","+100.*xor/counts[0]);for(int k=0;k<4;k++)log.printf(Locale.ROOT,",%.3f",sums[k]/3./max(1,counts[k]));log.println();
 c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);c.setColor(new Color(0x18334d));c.setFont(new Font("Yu Gothic",1,20));
 for(int j=0;j<3;j++){
 int x=6+446*j;var src=j==0?ref:j==1?mov:dif;
 c.drawString(new String[]{"原画  F"+f[2]+(f[3].equals("0")?"  同時刻":"  近接時刻"),"着色版  "+f[0]+"  F"+n+"   "+String.format(Locale.ROOT,"%.3f s",n/30.),"輪郭差    橙  原画のみ  /  青  動画のみ"}[j],x+14,33);
 if(face){c.drawImage(src,x,106,x+440,546,60,0,380,320,null);}else c.drawImage(src,x,52,null);
 }
 if(face){c.setFont(new Font("Yu Gothic",1,20));c.drawString("頭部拡大   /   頭頂と頭幅を合わせて比較",24,610);c.drawString("灰色は重なる部分の色の差。濃いほど差が大きくなります。",24,650);}
 c.dispose();if(Arrays.asList("wave-47","explain-25","bow-40","bow-43","shift-74","turn-26","shift-28","wave-46","explain-14","bow-42","turn-23","turn-72","mouth-36").contains(f[0]+"-"+n))ImageIO.write(page,"png",new File(f[0]+"-"+n+".png"));
 out.write(((DataBufferByte)page.getRaster().getDataBuffer()).getData());idx++;
 }head.close();seams.close();log.close();out.flush();if(idx!=511||in.read()!=-1)throw new Error();
 }
}
