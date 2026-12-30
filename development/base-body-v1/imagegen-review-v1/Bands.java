import java.io.*;
import java.nio.file.*;
import java.util.*;
class Bands extends Inspect{
 public static void main(String[]a)throws Exception{
 var rows=Files.readAllLines(Path.of(a[0],"manifest.csv"));
 log=new PrintWriter(OutputStream.nullOutputStream());
 try(var o=new PrintWriter("bands.csv")){
 o.println("pose,view,hipR,kneeR,ankleR,hipL,kneeL,ankleL,blueSleeve,redSleeve,holes");
 for(int i=9;i<rows.size();i++){
 var r=rows.get(i).split(",");var m=measure(fit(new File(a[0],r[2]),320));o.print(r[0]+","+r[1]);
 for(int c=3;c<=6;c++){
 var ys=new ArrayList<Integer>();int sx=0,sy=0;
 for(int k=0;k<m.length;k++)if(m[k]==c&&(c<5?k/W>116:k/W<145)){ys.add(k/W);sx+=k%W-130;sy+=k/W;}
 if(c>4)o.print(ys.size()<48?",":","+sx/ys.size()+":"+sy/ys.size());
 else if(ys.size()<260)o.print(",,,");
 else{
 int t=ys.get(ys.size()/40),b=ys.get(ys.size()*39/40),mid=0,score=0;
 for(int y=196;y<249;y++){
 int n=0;
 for(int x=0;x<W;x++){int k=y*W+x;if(m[k-4*W]==c&&m[k+4*W]==c)n+=((fitRGB[k+4*W]>>8)&255)-((fitRGB[k-4*W]>>8)&255);}
 if(n>score){score=n;mid=y;}}
 o.print(","+t+","+(score>=210?""+mid:"")+","+b);
 }}
 int holes=0;for(int y=8;y<310;y++){int n=0;for(int x=0;x<W;x++)if(m[y*W+x]>1)n++;if(n<2)holes++;}o.println(","+holes);
 }}}
 static int[]fitRGB;
 static int[]measure(java.awt.image.BufferedImage b){fitRGB=b.getRGB(0,0,W,H,null,0,W);return Inspect.measure(b);}
}
