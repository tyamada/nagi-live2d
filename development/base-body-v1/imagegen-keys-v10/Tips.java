import java.io.*;import java.nio.file.*;import java.awt.image.*;import javax.imageio.*;import static java.lang.Math.*;
class Tips extends Build{
 static int green(BufferedImage a,int x,int y){return (a.getRGB(x+10,y+16)>>8)&255;}
 static double sharp(BufferedImage a,int l,int top,int w,int h){
 double sum=0;for(int y=top;y<top+h;y++)for(int x=l;x<l+w;x++){
 double z=4*green(a,x,y)-green(a,x-1,y)-green(a,x+1,y)-green(a,x,y-1)-green(a,x,y+1);sum+=z*z;}
 return sqrt(sum/(w*h));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);try(var o=new PrintWriter("tips.csv")){
 o.println("frame,oldCuff,newCuff,oldHand,newHand");
 for(int f=14;f<=25;f++){String p=String.format("between/wave-%03d-right90.png",f);
 var a=ImageIO.read(root.resolve(p).toFile());var b=ImageIO.read(new File(p));
 var r=Files.readAllLines(Path.of("lift.csv")).get(f-12).split(",");
 int x=(int)Double.parseDouble(r[3]),y=(int)Double.parseDouble(r[4]);
 int l=(int)((Double.parseDouble(r[1])+118)/2)-12;
 o.printf("%d,%.2f,%.2f,%.2f,%.2f%n",f,sharp(a,l,74,24,19),sharp(b,l,74,24,19),sharp(a,x-10,y-9,44,45),sharp(b,x-10,y-9,44,45));
 }} }}
