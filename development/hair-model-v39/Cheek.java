import java.nio.file.*;
import java.io.*;
import javax.imageio.ImageIO;

class Cheek {
 public static void main(String[] args) throws Exception {
  var img=ImageIO.read(new File("../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"));
  var old=Files.readAllLines(Path.of("../hair-model-v38/audit-v38/outline.csv"));
  var now=Files.readAllLines(Path.of("audit-v39/outline.csv"));
  try(var out=new PrintWriter("audit-v39/cheek.csv")){
   out.println("y,standardRight,shadowRight,right38,right39,error38,error39,alphaEdge,over38,over39");
   int n=0,a=0,b=0;
   for(int i=1;i<old.size();i++){
    var row=old.get(i).split(",");
    int y=Integer.parseInt(row[1]);
    if(!row[0].equals("right45")||y<235||y>285)continue;
    int edge=-1,alpha=-1;
    for(int x=270;x<=721;x++){
     int xx=img.getWidth()/2+(int)Math.round((x-496)*img.getHeight()/1586.);
     int p=img.getRGB(xx,(int)Math.round(y*img.getHeight()/1586.)),r=p>>16&255,g=p>>8&255,d=p&255;
     if((p>>>24)>127)alpha=x; if((p>>>24)>127&&r<114&&g<111&&d>r+4&&d>g+4&&Math.abs(r-g)<17&&d>32)edge=x;
    }
    int u=Integer.parseInt(row[6]),v=Integer.parseInt(now.get(i).split(",")[6]);
    a+=Math.abs(u-edge);b+=Math.abs(v-edge);n++;
    out.println(y+","+row[3]+","+edge+","+u+","+v+","+(u-edge)+","+(v-edge)+","+alpha+","+Math.max(0,u-alpha)+","+Math.max(0,v-alpha));
   }
   System.out.println(n+" "+a/(double)n+" "+b/(double)n);
  }
 }
}
