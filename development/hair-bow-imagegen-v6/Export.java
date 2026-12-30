import javax.imageio.ImageIO;
import java.io.*;
class Export {
 public static void main(String[] args)throws Exception{
 try(var csv=new PrintWriter("bounds.csv")){
 csv.println("frame,view,xMin,yMin,xMax,yMax,crownX,soleX,offsetX");
 for(int f:new int[]{16,28,40,56,64}){
 var sheet=ImageIO.read(new File("sheets/F"+f+".png"));
 if(sheet.getWidth()!=1536||sheet.getHeight()!=1024)throw new AssertionError();
 int n=0;
 for(String v:"front left45 left90 left135 back right135 right90 right45".split(" ")){
 var a=sheet.getSubimage(n%4*384,n/4*512,384,512);n++;
 File file=new File("art/F"+f+"-"+v+".png");ImageIO.write(a,"png",file);
 var b=ImageIO.read(file);
 int l=384,r=0,t=512,u=0;long cx=0,sx=0,cc=0,sc=0;
 for(int y=0;y<512;y++)for(int x=0;x<384;x++){
 int c=a.getRGB(x,y);if(c!=b.getRGB(x,y))throw new AssertionError();
 if((c&255)+(c>>8&255)+(c>>16&255)<660){
 l=Math.min(x,l);r=Math.max(x,r);t=Math.min(t,y);u=Math.max(u,y);
 if(y<t+35){cx+=x;cc++;}if(y>=475){sx+=x;sc++;}
 }}
 if(l<5||t<5||u>506||r>378||sc==0||cc==0)throw new AssertionError();
 csv.printf(java.util.Locale.ROOT,"%d,%s,%d,%d,%d,%d,%.1f,%.1f,%.1f%n",f,v,l,t,r,u,1.*cx/cc,1.*sx/sc,1.*cx/cc-1.*sx/sc);
 }}}
 }
}
