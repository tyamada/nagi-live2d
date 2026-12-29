import javax.imageio.ImageIO;
import java.io.*;
class Curve{
 public static void main(String[] a)throws Exception{
 var p=ImageIO.read(new File("../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png"));
 double u=p.getHeight()/1586.;
 try(var out=new PrintWriter("audit-v42/curve.csv")){
 out.println("aboveTip,refOuterDx,v41OuterDx,v42OuterDx");
 int[][] xs=new int[2][549];
 for(int i=0;i<2;i++)for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("../hair-model-v"+(41+i)+"/audit-v"+(41+i)+"/profiles.csv"))){
 if(line.startsWith("right90,L1,")){String[] z=line.split(",");xs[i][Integer.parseInt(z[2])]=Integer.parseInt(z[4]);}}
 double a0=0,a1=0;
 for(int y=508;y<=534;y+=2){
 int lo=999,hi=0;
 for(int x=511;x<570;x++){
 int c=p.getRGB(p.getWidth()/2+(int)Math.round((x-496)*u),(int)Math.round(y*u)),r=c>>16&255,g=c>>8&255,b=c&255;
 if((c>>>24)>127&&r<114&&g<111&&b>r+11&&b>g+11&&Math.abs(r-g)<17&&b>55){lo=Math.min(lo,x);hi=x;}
 }int dy=538-y;
 if(hi==0)throw new IllegalStateException();
 int ref=hi-524,b=xs[0][548-dy]-557,c=xs[1][548-dy]-557;
 if(xs[0][548-dy]==0||xs[1][548-dy]==0)throw new IllegalStateException();
 out.println(dy+","+ref+","+b+","+c);
 a0+=Math.abs(ref-b);a1+=Math.abs(ref-c);
 }
 System.out.println(a0/14+" "+a1/14);
 }
 }
}