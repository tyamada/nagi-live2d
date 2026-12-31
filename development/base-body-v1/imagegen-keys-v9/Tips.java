import java.io.*;import java.nio.file.*;import static java.lang.Math.*;
class Tips extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));log=new PrintWriter(OutputStream.nullOutputStream());
 try(var o=new PrintWriter("tips.csv")){
 o.println("pose,view,oldLeft,newLeft,oldBottom,newBottom,oldSkinAtWaist,newSkinAtWaist");
 for(int f=33;f<=39;f++)for(String v:new String[]{"left45","right45"}){
 String p="wave-0"+f;var a=get(p,v);var b=f<34||f>38?a:fit(new File("keys/"+p+"-"+v+".png"),320);
 var old=stats(a);var now=stats(b);o.print(p+","+v);
 for(int i=0;i<3;i++)o.print(","+old[i]+","+now[i]);o.println();}}}
 static int[] stats(java.awt.image.BufferedImage im){
 int[] m=measure(im);int l=W,h=0,n=0;
 for(int y=72;y<173;y++)for(int x=0;x<126;x++)if(m[y*W+x]==2){
 if(y>=108&&y<=135&&x>=98)n++;
 if(x<122){h=max(h,y);l=min(l,x);}}
 return new int[]{l,h,n};}}
