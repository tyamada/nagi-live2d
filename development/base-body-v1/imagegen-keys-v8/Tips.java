import java.io.*;import java.nio.file.*;import static java.lang.Math.*;
class Tips extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));log=new PrintWriter(OutputStream.nullOutputStream());
 try(var o=new PrintWriter("tips.csv")){
 o.println("view,oldBottom,newBottom,refCenterY");
 int j=-1;for(String v:views){j++;var a=get("wave-033",v);var b=dst[j]==null?a:fit(new File("keys/wave-033-"+v+".png"),320);
 o.print(v);
 for(var im:new java.awt.image.BufferedImage[]{a,b}){
 var m=measure(im);int h=0;
 for(int y=110;y<173;y++)for(int x=64;x<193;x++){
 if(j==2||((j==0||j==1||j==7)?x>124:j==6?x<113:x<136))continue;
 if(m[y*W+x]==2)h=y;}
 o.print(","+(h==0?"":h+""));}
 o.println(","+new String[]{"150.7","151.0","154.5","","155.3","154.9","155.2","152.6"}[j]);}}}}
