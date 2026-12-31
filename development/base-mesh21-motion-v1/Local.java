import java.util.*;import java.io.*;import java.nio.file.*;import java.awt.image.*;import javax.imageio.*;
class Local {
 static double diff(Compare.Fig a,Compare.Fig b,int x0,int x1,int y0,int y1){
 int n=0,u=0;
 for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){int k=y*520+x+260;if(a.mask[k]||b.mask[k])u++;if(a.mask[k]!=b.mask[k])n++;}
 return 100.0*n/u;}
 public static void main(String[] args)throws Exception{
 Locale.setDefault(Locale.US);
 var raw=new BufferedImage(592,794,5);var data=((DataBufferByte)raw.getRaster().getDataBuffer()).getData();
 try(var out=new PrintWriter("regions.csv")){
 out.println("version,pose,region,x0,x1,y0,y1,diffPct");
 var lines=Files.readAllLines(Path.of("sources.txt"));
 for(var v:new String[]{"v20","v21"}){
 String file=v.equals("v20")?Path.of(args[0],"base-mesh20-motion-v1","all.mp4").toString():"all.mp4";
 var p=new ProcessBuilder("ffmpeg","-v","error","-i",file,"-pix_fmt","bgr24","-f","rawvideo","-").start();
 try(var f=new BufferedInputStream(p.getInputStream())){
 for(String line:lines){var z=line.split(";");if(f.readNBytes(data,0,data.length)!=data.length)throw new EOFException();if(!z[0].equals(z[2]))continue;
 var a=new Compare.Fig(raw,true);var b=new Compare.Fig(ImageIO.read(new File(z[3])),false);
 for(String box:new String[]{"jaw -58 58 76 115","waveArm -260 -72 145 290","hand -145 -84 181 251","waist -65 65 290 360","thigh -65 65 360 475"}){
 var t=box.split(" ");var xy=Arrays.stream(t,1,5).mapToInt(Integer::parseInt).toArray();
 out.printf("%s,%s,%s,%.3f%n",v,z[0],box.replace(' ',','),diff(a,b,xy[0],xy[1],xy[2],xy[3]));}
 }}if(p.waitFor()!=0)throw new IOException();
 }}}
}
