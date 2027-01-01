import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Cheek extends Features{
 public static void main(String[] args)throws Exception{
  var table=Files.readAllLines(Path.of("../Trio12/boxes.csv"));
  try(var out=new PrintWriter("cheek.csv");var boxes=new PrintWriter("boxes.csv")){
   boxes.println(table.get(0));out.println("frame,version,refSkin,modelSkin,modelOnly,refOnly,iou");
   for(int i=0;i<fs.length;i++){
    int f=fs[i];
    var name=String.format("turn-%03d.png",f);
    var a=ImageIO.read(new File("../Trio12/"+name));var b=ImageIO.read(new File(name));
    var fields=table.get(2*i+2).split(",");
    var ref=new Head(image(Path.of(args[0]),f),Integer.parseInt(table.get(2*i+1).split(",")[2]),false);
    int version=12;
    for(var raw:List.of(a,b)){
     var h=new Head(raw,242,true);
     int n=0,m=0,c=0;
     for(int y=178;y<215;y++)for(int x=23;x<=256;x++){
      boolean r=ref.skin(x,y),v=h.skin(x,y);
      if(r)n++;if(v)m++;if(r&&v)c++;
     }
     out.println(f+","+(version++)+","+n+","+m+","+(m-c)+","+(n-c)+","+c/(double)(m+n-c));
    }
    boxes.println(table.get(2*i+1));
    // Match the dark strokes in each v12 manual box against the new render.
    for(int k=3;k<9;k++){
     int[] z=Arrays.stream(fields[k].split(" ")).mapToInt(Integer::parseInt).toArray();
     double best=Double.MAX_VALUE;int dy=0;
     for(int t=-7;t<=3;t++){
      double e=0;
      for(int x=z[0];x<z[2];x++)for(int y=z[1]-1;y<=z[3];y++)
       e+=Math.abs((a.getRGB(x,y)>>16&255)-(b.getRGB(x,y+t)>>16&255));
      if(e<best){best=e;dy=t;}
     }
     fields[k]=z[0]+" "+(z[1]+dy)+" "+z[2]+" "+(z[3]+dy);
     System.out.print(dy+" ");
    }
    System.out.println(" F"+f);
    boxes.println(String.join(",",fields));
   }
  }
 }
}
