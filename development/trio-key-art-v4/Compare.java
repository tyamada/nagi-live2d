import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
import javax.imageio.*;
class Compare{
 static BufferedImage blank(int w,int h){var b=new BufferedImage(w,h,1);var g=b.createGraphics();g.setColor(Color.white);g.fillRect(0,0,w,h);g.dispose();return b;}
 static Graphics2D draw(BufferedImage b){var g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);return g;}
 static boolean ink(int c){return c<0&&((c>>16&255)+(c>>8&255)+(c&255)<703);}
 static boolean skin(int c){int r=c>>16&255,g=c>>8&255,b=c&255;return r>156&&r-g>10&&r-b>13&&g-b>-8;}
 static int W=400,H=400;
 static BufferedImage norm(File file,String key)throws Exception{
 var a=ImageIO.read(file);int w=a.getWidth(),h=a.getHeight(),top=h,bot=0;
 for(int y=0;y<h;y++){int n=0;for(int x=0;x<w;x++)if(ink(a.getRGB(x,y)))n++;if(n>4){top=min(top,y);bot=y;}}
 int l=w,r=0;for(int y=top;y<top+.095*(bot-top);y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))&&!skin(a.getRGB(x,y))&&(a.getRGB(x,y)>>8&255)<150){l=min(x,l);r=max(x,r);}
 boolean bust=(key.startsWith("turn")||key.startsWith("mouth"))&&r-l>.25*(bot-top);
 if(key.startsWith("bow")||!bust){l=w;r=0;for(int y=bot-(bot-top)/28;y<=bot;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(x,r);}}
 double s=bust?56./(r-l):399./(bot-top);
 var b=blank(W,H);var g=draw(b);g.translate(200,0);g.scale(s,s);g.translate(-(r+l)/2.,-top);g.drawImage(a,0,0,null);g.dispose();
 log.print(","+w+","+h+","+(bust?"crop":"body"));return b;}
 static PrintWriter log;
 static int[] feat(BufferedImage a){
 int[] res=new int[W*H];int bw=0,bt=0,sk=0,hair=0;
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 if(ink(c)){res[y*W+x]=1;if(g<130&&b>=r){res[y*W+x]=2;if(y<180)hair++;if(y>=180&&y<245)sk++;}if(skin(c))res[y*W+x]=3;}}
 double sum=0;int count=0;for(int i=175*W;i<215*W;i++)if(res[i]==2){sum+=i%W-200;count++;}log.print(","+hair+","+sk+","+(count==0?"":String.format("%.1f",sum/count)));
 boolean[] seen=new boolean[W*H];int[] q=new int[W*H];StringBuilder sb=new StringBuilder();
 for(int i=1;i<260*W;i++)if(!seen[i]&&res[i]==3){
 int n=1;seen[i]=true;q[0]=i;double sx=0,sy=0,xx=0,yy=0,xy=0;
 for(int j=0;j<n;j++){int p=q[j],x=p%W,y=p/W;sx+=x;sy+=y;xx+=x*x;yy+=y*y;xy+=x*y;
 for(int t:new int[]{p-1,p+1,p-W,p+W})if(t>=0&&t<res.length&&!seen[t]&&res[t]==3){seen[t]=true;q[n++]=t;}}
 if(n>=17&&sy/n<250)sb.append(String.format("%.1f:%.1f:%d:%.1f|",sx/n-200,sy/n,n,toDegrees(.5*atan2(2*(xy-sx*sy/n),xx-yy-(sx*sx-sy*sy)/n))));
 }log.print(","+sb);return res;}
 static void delta(int[] a,int[] b){
 for(int[] z:new int[][]{{0,83},{83,178},{178,255},{255,400}}){
 if(b==null){log.print(",");continue;}int n=0,k=0;
 for(int i=z[0]*W;i<z[1]*W;i++)if(a[i]+b[i]>0){n++;if(a[i]!=b[i])k++;}
 log.print(n>0?String.format(",%.2f",100.*k/n):",");}}
 public static void main(String[] args)throws Exception{
 var dir=Path.of(args[0]);var rows=Files.readAllLines(dir.resolve("mapping.csv"));ImageIO.setUseCache(false);
 log=new PrintWriter("raw.csv");log.println("pose,view,source,ref,width,height,scope,darkTop,darkMid,skirtX,skin,headStep,armStep,waistStep,legStep,headRef,armRef,waistRef,legRef");
 BufferedImage page=null,face=null;int[][] prev=new int[8][];String last="";
 for(int i=0;i<96;i++){
 if(i%8==0){page=blank(9*184,8*218);face=blank(9*120,8*128);}
 var g=draw(page);var f=draw(face);int y=i%8*218;
 int[] anchor=null;
 for(int j=-1;j<8;j++){
 var r=rows.get(1+8*i+max(0,j)).split(",");String k=r[0]+"-"+String.format("%03d",Integer.valueOf(r[1]));
 File file=j<0?new File("anchors/"+k+".png"):dir.resolve(r[5]).toFile();
 log.print(k+","+(j<0?"guide":r[3])+","+r[4]+","+r[7]);var a=norm(file,k);var v=feat(a);delta(v,j<0||!last.equals(r[0])?null:prev[j]);delta(v,anchor);log.println();
 if(j<0)anchor=v;else prev[j]=v;
 int x=(j+1)*184;g.setClip(x,y,184,218);g.drawImage(a,x-6,y+18,196,196,null);g.setColor(j<0?Color.BLUE:Color.BLACK);g.drawString(j<0?k:r[3]+" "+r[4].charAt(0),x+3,y+14);
 x=(j+1)*120;int fy=i%8*128;f.setClip(x,fy,120,128);f.setColor(Color.black);f.drawString(j<0?k:r[3],x+3,fy+15);int sx=0,nn=0;for(int z=0;z<W*43;z++)if(v[z]==2){sx+=z%W;nn++;}f.drawImage(a,x+60-(int)(1.3*(nn>0?sx/nn:200)),fy+18,520,520,null);
 }last=rows.get(1+8*i).split(",")[0];g.dispose();f.dispose();if(i%8==7){ImageIO.write(page,"jpg",new File("grid"+i/8+".jpg"));ImageIO.write(face,"jpg",new File("face"+i/8+".jpg"));}}
 log.close();}
}
