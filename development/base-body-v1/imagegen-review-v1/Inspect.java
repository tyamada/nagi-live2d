import java.io.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Inspect{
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
 static PrintWriter log;
 static int[] measure(BufferedImage a){
 int[] m=new int[W*H];int[] span=new int[H],cx=new int[H];
 for(int y=0;y<H;y++){int l=W,r=0;for(int x=0;x<W;x++){
 int c=a.getRGB(x,y),R=c>>16&255,G=c>>8&255,B=c&255;
 if(ink(c)){l=min(l,x);r=max(r,x);}
 m[y*W+x]=min(R,min(G,B))>215&&max(R,max(G,B))-min(R,min(G,B))<21?0:!ink(c)?1:R>150&&R-G>10&&R-B>17&&G>B-10&&R-G<85?2:G-R>35&&G+20>B?3:B-G>22&&R-G>6?4:B-R>50&&B-G>22?5:R-G>65?6:7;
 }span[y]=max(0,r-l+1);cx[y]=(l+r)/2-130;}
 int chin=34;for(int y=35;y<67;y++)if(span[y]>0&&span[y]<span[chin])chin=y;
 log.print(","+chin+","+cx[21]+","+span[21]+","+span[155]+","+span[232]+","+span[309]);
 for(int color=0;color<=2;color+=2){
 log.print(",");boolean[] seen=new boolean[m.length];int[] q=new int[m.length];
 for(int i=0;i<m.length;i++)if(m[i]==color&&!seen[i]){
 int n=1;q[0]=i;seen[i]=true;double sx=0,sy=0,xx=0,yy=0,xy=0;int l=W,r=0,t=H,b=0;
 for(int j=0;j<n;j++){int p=q[j],x=p%W,y=p/W;l=min(x,l);r=max(x,r);t=min(t,y);b=max(b,y);sx+=x;sy+=y;xx+=x*x;yy+=y*y;xy+=x*y;
 for(int k:new int[]{p-1,p+1,p-W,p+W})if(k>=0&&k<m.length&&m[k]==color&&!seen[k]){seen[k]=true;q[n++]=k;}}
 if(color==0?(n>=6&&n<150&&r-l>=2&&b-t>=2&&max(r-l,b-t)<=2*min(r-l,b-t)&&sy/n>=42):(n>=27))
 log.printf("%.1f:%.1f:%d:%d:%d:%.1f|",sx/n-130,sy/n,n,r-l+1,b-t+1,toDegrees(.5*atan2(2*(xy-sx*sy/n),xx-yy-(sx*sx-sy*sy)/n)));
 }}
 return m;}
 public static void main(String[] args)throws Exception{
 ImageIO.setUseCache(false);var d=Path.of(args[0]);var rows=Files.readAllLines(d.resolve("manifest.csv"));
 log=new PrintWriter("raw.csv");log.println("pose,view,neckMin,headX,headWidth,hipSpan,kneeSpan,footSpan,dots,skin,headDelta,armDelta,legDelta");
 for(int mode=0;mode<2;mode++){
 int[][] prev=new int[8][];String last="";BufferedImage page=null;
 for(int i=0;i<96;i++){
 if(i%8==0)page=blank(9*142,8*201);
 var g=page.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 for(int j=-1;j<8;j++){
 var r=rows.get(9+i*8+max(0,j)).split(",",-1);String name=r[0],mo=name.split("-")[0];int x=(j+1)*142,y=i%8*201;
 var a=fit(j<0?d.resolve("../../trio-key-art-v6/anchors/"+name+".png").toFile():d.resolve(mode==1&&!r[9].isEmpty()?r[9]:r[2]).toFile(),j<0?0:320);
 g.setClip(x,y,142,201);g.setColor(Color.black);g.drawString(j<0?name:r[1],x+3,y+12);
 g.drawImage(a,x-2,y+17,147,181,null);
 if(j<0)continue;
 log.print(name+","+r[1]);var m=measure(a);
 for(int[] z:new int[][]{{0,55},{55,181},{181,320}}){log.print(",");if(last.equals(mo)){int n=0,k=0;for(int p=z[0]*W;p<z[1]*W;p++)if(m[p]>1||prev[j][p]>1){n++;if(m[p]!=prev[j][p])k++;}log.printf("%.2f",100.*k/n);}}
 prev[j]=m;log.println();
 if(j==7)last=mo;
 }g.dispose();if(i%8==7)ImageIO.write(page,"jpg",new File("p"+mode+"-"+i/8+".jpg"));
 }}log.close();}
}
