import java.io.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.nio.file.*;
import static java.lang.Math.*;
import java.util.StringJoiner;class Trace{
 static int W=260,H=320;
 static BufferedImage blank(int w,int h){var b=new BufferedImage(w,h,1);var g=b.createGraphics();g.setColor(Color.white);g.fillRect(0,0,w,h);g.dispose();return b;}
 static boolean ink(int c){return (c>>>24)>110&&((c>>16&255)+(c>>8&255)+(c&255))<707;}
 static BufferedImage fit(File f,int h)throws Exception{
 var a=ImageIO.read(f);int w=a.getWidth(),t=a.getHeight(),b=0,xl=w,xr=0;
 for(int y=0;y<a.getHeight();y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){t=min(t,y);b=max(b,y);xl=min(xl,x);xr=max(xr,x);}
 int l=w,r=0;
 for(int y=b-(b-t)/24;y<=b;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}
 var z=blank(W,H);var g=z.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 if(h==0){l=xl;r=xr;h=(int)min(320,254.*(b-t+1)/(r-l+1));}
 double scale=1.*h/(b-t+1);g.translate(130,0);g.scale(scale,scale);g.translate(-(l+r)/2.,-t);g.drawImage(a,0,0,null);g.dispose();return z;}
 static int[] profile(BufferedImage a,int y){
  int l=W,r=-1;
  for(int x=0;x<W;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=x;}
  return new int[]{l,r};
 }
 static int center(BufferedImage a){
  int[] c=new int[15];
  for(int i=0;i<c.length;i++){int[] z=profile(a,7+i);c[i]=(z[0]+z[1])/2;}
  java.util.Arrays.sort(c);return c[7];
 }
 static int color(int c,int k){
  int r=c>>16&255,g=c>>8&255,b=c&255;
  return switch(k){
   case 0 -> g-r>28&&b-r>5?1+(g-b>15?1:b-g>20?2:0):0;
   case 1 -> r-b>87&&r-g>16&&r>135?1+(r-g>114?1:g>157?2:0):0;
   case 2 -> b-g>28&&b-r>6&&r+30>g?1+(r<96?1:r>155?2:0):0;
   default -> r-g>47&&b-g>12&&r>b+4?1+(r<160?1:g>111?2:0):0;
  };
 }
 static PrintWriter stripes;static int id;
 static void out(PrintWriter log,BufferedImage a,BufferedImage b,BufferedImage init,int k,boolean bow,boolean[] m){
  int cx=center(a),bx=center(b),dx=cx-bx;
  log.print(","+dx+","+ (cx-center(init)));
  for(var other:new BufferedImage[]{b,init}){
   for(int lo:new int[]{0,53,168}){
    int hi=lo==0?53:lo==53?168:H,u=0,d=0;
    for(int y=lo;y<hi;y++)for(int x=0;x<W;x++){
     boolean s=ink(a.getRGB(x,y)),t=ink(other.getRGB(x,y));
     if(s||t)u++;if(s!=t)d++;
    }log.printf(",%.2f",100.*d/max(1,u));
   }
  }
  int height=(new int[]{39,52,137,175})[k]+(bow?12:0);
  int[] label=new int[m.length],q=new int[m.length];boolean[] seen=new boolean[m.length];
  for(int y=0;y<height;y++)for(int x=0;x<W;x++){
   if(abs(x-cx)>(k<2?32:bow?106:56))continue;
   label[y*W+x]=color(a.getRGB(x,y),k);
  }
  for(int i=0;i<label.length;i++)if(!seen[i]&&label[i]>0){
   int n=1;q[0]=i;seen[i]=true;int top=i/W,bot=top;
   for(int j=0;j<n;j++){int v=q[j];bot=max(bot,v/W);
    for(int z:new int[]{1,-1,W,-W,W-1,W+1,1-W,-1-W}){int p=v+z;
     if(p>=0&&p<label.length&&label[p]>0&&!seen[p]){seen[p]=true;q[n++]=p;}}}
   if(n>=(k<2?4:10)&&bot-top>=2&&top<(k==1?32:k==2?(id==18?52:47):height))for(int j=0;j<n;j++)m[q[j]]=true;
  }
  id++;
  for(int y=0;y<height;y++){
   int start=-1,last=0;
   for(int x=0;x<W;x++){
    int c=m[y*W+x]?label[y*W+x]:0;
    if(c==last)continue;
    if(last>0)stripes.println(id+","+y+","+(start-cx)+","+(x-start)+","+last);
    start=x;last=c;
   }
  }
  int[] band=new int[6],tone=new int[4];int area=0,top=H,bot=-1,maxW=0,inside=0;
  StringJoiner rows=new StringJoiner("|");
  for(int y=0;y<height;y++){
   int n=0,start=-1;StringJoiner runs=new StringJoiner("/");
   for(int x=0;x<W;x++){
    if(m[y*W+x]){
     if(start<0)start=x;
     area++;tone[label[y*W+x]]++;n++;top=min(top,y);bot=y;
     band[y<20?0:y<40?1:y<54?2:y<70?3:y<115?4:5]++;
     if(x-dx>=0&&x-dx<W&&ink(b.getRGB(x-dx,y)))inside++;
    }else if(start>=0){runs.add((start-cx)+":"+(x-start));start=-1;}
   }
   if(n>0)rows.add(y+"="+runs);maxW=max(maxW,n);
  }
  log.print(","+area+","+(area==0?"":top)+","+(area==0?"":bot)+","+(area==0?0:bot-top+1)+","+maxW+","+inside);
  for(int z:band)log.print(","+z);for(int j=1;j<4;j++)log.print(","+tone[j]);
  log.print(","+rows);
 }
 static File resolve(Path d,String f){return f.startsWith("../")?d.resolve(f.substring(3)).toFile():new File(f);}
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);Path d=Path.of(args[0]),b=d.resolve("base-body-v1/imagegen-keys-v47"),h=Path.of(".");
  var body=Files.readAllLines(b.resolve("manifest.csv"));var hair=Files.readAllLines(h.resolve("manifest.csv"));
  stripes=new PrintWriter("stripes.tmp");var log=new PrintWriter("measure.csv");log.println("pose,view,part,dx,dxInitial,headDiff,torsoDiff,legDiff,initialHead,initialTorso,initialLeg,area,top,tip,span,peakWidth,bodyOverlap,crown,ear,neck,shoulder,torso,waist,tone1,tone2,tone3,scan,prevMaskDiff");
  boolean[][] prev=new boolean[32][];String last="";
  var old=b.resolveSibling("imagegen-keys-v1");var v1=Files.readAllLines(old.resolve("manifest.csv"));
  new File("proof").mkdir();var panel=blank(8*150,5*206);
  var g=panel.createGraphics();g.setColor(Color.BLACK);
  var reg=new PrintWriter("alignment.csv");reg.println("id,pose,view,part,shiftX,rawOverlap,alignedOverlap,clipped");
  for(int i=0;i<776;i++){
   var r=body.get(i+1).split(",",-1);var ref=fit(b.resolve(r[2]).toFile(),320);var init=fit(old.resolve(v1.get(i+1).split(",")[2]).toFile(),320);
   String mo=r[0].split("-")[0];
   if(!mo.equals(last))prev=new boolean[32][];last=mo;
   for(int k=0;k<4;k++){
    int j=i%8*4+k;var s=hair.get(4*i+k+1).split(",",-1);var a=fit(resolve(d,s[4]),320);
    log.print(s[2]+","+s[3]+","+s[1]);boolean[] m=new boolean[W*190];
    out(log,a,ref,init,k,mo.equals("bow"),m);
    int shift=center(ref)-center(a),before=0,after=0,lost=0;
    int x0=i%8*150,y0=(k+1)*206;
    if(k==0){g.setColor(Color.WHITE);g.fillRect(x0,0,150,1030);g.setColor(Color.BLACK);g.drawImage(ref,x0,0,x0+150,190,55,0,205,190,null);g.drawString(s[3],x0+6,202);}
    g.drawImage(ref,x0,y0,x0+150,y0+190,55,0,205,190,null);
    for(int t=0;t<m.length;t++)if(m[t]){
     int x=t%W,y=t/W,u=x+shift;
     if(ink(ref.getRGB(x,y)))before++;
     if(u<0||u>=W){lost++;continue;}
     if(ink(ref.getRGB(u,y)))after++;
     if(u>=55&&u<205)panel.setRGB(x0+u-55,y0+y,a.getRGB(x,y));
    }
    g.drawString(s[1]+"  "+shift+" px",x0+6,y0+202);
    reg.println(id+","+s[2]+","+s[3]+","+s[1]+","+shift+","+before+","+after+","+lost);
    if(i%8==7&&k==3)ImageIO.write(panel,"png",new File("proof/"+s[2]+".png"));
    log.print(",");if(prev[j]!=null){int u=0,e=0;for(int t=0;t<m.length;t++){if(m[t]||prev[j][t])u++;if(m[t]!=prev[j][t])e++;}if(u>0)log.printf("%.2f",100.*e/u);}
    prev[j]=m;log.println();
   }
  }g.dispose();reg.close();log.close();stripes.close();
 }
}
