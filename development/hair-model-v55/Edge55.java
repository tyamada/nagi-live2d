import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
class Edge55 {
 public static void main(String[] args)throws Exception{
  var ref=ImageIO.read(new File("../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"));
  try(var out=new PrintWriter("audit-v55/alpha-check.csv")){
   out.println("y,alpha48,alpha80,alpha128");
   var w=Files.readAllLines(Path.of("audit-v55/width-compare.csv"));
   try(var dst=new PrintWriter("audit-v55/verified-width.csv")){
   dst.println("y,alphaThreshold,referenceRight,error54,error55");
   for(int y=215;y<=300;y++){
    out.print(y);
    for(int min:new int[]{48,80,128}){
     int edge=-1;
     for(int x=550;x<=635;x++){
      int p=ref.getRGB(ref.getWidth()/2+(int)Math.round((x-496)*ref.getHeight()/1586.),(int)Math.round(y*ref.getHeight()/1586.));
      if((p>>>24)>=min)edge=x;
     }
     out.print(","+edge);
     if(edge<0)throw new IOException("missing contour");
     String[] row=w.get(w.size()-321+y).split(",");
     if(!row[0].equals("right45")||Integer.parseInt(row[1])!=y)throw new IOException("row");
     int width=edge-Integer.parseInt(row[3])+1;
     dst.println(y+","+min+","+edge+","+Math.abs(width-Integer.parseInt(row[6]))+","+Math.abs(width-Integer.parseInt(row[7])));
    }
    out.println();
   }
   }
  }
 }
}
