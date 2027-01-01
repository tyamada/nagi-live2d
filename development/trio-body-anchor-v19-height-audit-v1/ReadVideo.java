import java.io.*;
import java.nio.file.*;
import java.util.*;
class ReadVideo {
 public static void main(String[] args)throws Exception{
 var rows=Files.readAllLines(Path.of("left45-height.csv"));
 for(String view:new String[]{"front","left45"}){
 var p=new ProcessBuilder("ffmpeg","-v","error","-i","../"+view+".mp4","-vf","crop=160:290:300:350","-pix_fmt","rgb24","-f","rawvideo","-").start();
 var in=p.getInputStream();
 var out=new PrintWriter(view+"-visible.csv");
 out.println("pose,bandCenterY,centerHemY");
 byte[] b=new byte[160*290*3];
 for(int i=1;i<=511;i++){
 if(in.readNBytes(b,0,b.length)!=b.length)throw new IOException();
 String id=rows.get(i).split(",")[0];boolean front=view.equals("front");
 int x=front?90:85;int band=0,n=0,hem=0;
 for(int y=0;y<280;y++){
 int k=(160*y+x)*3,r=b[k]&255,g=b[k+1]&255,h=b[k+2]&255;
 if(y<115&&y>30&&r>55&&r<125&&g<120&&h>g+24&&h<172&&Math.abs(g-r)<22){band+=y+350;n++;}
 if(front&&y>155&&(front?r>185&&g>148&&h<181:r>105&&h>100&&g>96&&Math.max(r,h)>140))hem=y+350;
 }
 out.println(id+","+(n>4?String.valueOf(band*1./n):"")+","+(hem>0?String.valueOf(hem):""));
 }
 out.close();if(p.waitFor()!=0)throw new IOException();
 }
 }
}
