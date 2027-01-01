import java.io.*;
import java.nio.file.*;
import java.util.*;
class Belt {
 public static void main(String[] args)throws Exception{
  var rows=Files.readAllLines(Path.of("left45-height.csv"));
  try(var out=new PrintWriter("visible.csv")){
   out.println("version,view,pose,x,bandCenterY,bandColumns");
   for(String version:List.of("20","21"))
    for(String view:"front left45 left90 left135 back right135 right90 right45".split(" ")){
     var p=new ProcessBuilder("ffmpeg","-v","error","-threads","1","-i",(version.equals("20")?"../Trio20/":"")+view+".mp4","-vf","crop=160:130:300:340","-pix_fmt","rgb24","-f","rawvideo","-").start();
     var in=p.getInputStream();
     byte[] b=new byte[160*130*3];
     for(int i=1;i<=511;i++){
      if(in.readNBytes(b,0,b.length)!=b.length)throw new IOException();
      String id=rows.get(i).split(",")[0];
      int x=view.equals("front")?90:85;
      ArrayList<Double> centers=new ArrayList<>();
      for(int u=x-5;u<=x+5;u++){
       int run=0,longest=0,last=0;
       for(int y=0;y<130;y++){
        int k=(160*y+u)*3,r=b[k]&255,g=b[k+1]&255,h=b[k+2]&255;
        run=(r>55&&r<125&&g<120&&h>g+24&&h<172&&Math.abs(g-r)<22)?run+1:0;
        if(run>longest){longest=run;last=y;}
       }
       if(longest>=5&&longest<32)centers.add(340+last-(longest-1)*.5);
      }
      Collections.sort(centers);
      out.println(version+","+view+","+id+","+(300+x)+","+(centers.size()<4?"":centers.get(centers.size()/2))+","+centers.size());
     }
     if(p.waitFor()!=0)throw new IOException();
    }
  }
 }
}
