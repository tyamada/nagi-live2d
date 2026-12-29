import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
class Track {
 public static void main(String[] args)throws Exception{
  var ref=ImageIO.read(new File("../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"));
  var rows=Files.readAllLines(Path.of("audit-v56/cheek.csv"));
  try(var out=new PrintWriter("audit-v56/temple-edge.csv")){
   out.println("y,previousColorEdge,trackedEdge,alpha,red,green,blue,model,delta,step,innerContour,gapWidth,classification");
   int last=-1;
   for(String row:rows.subList(1,rows.size())){
    String[] a=row.split(",");
    int y=Integer.parseInt(a[0]),right=Integer.parseInt(a[4]),edge=-1,rgba=0;
    for(int x=550;x<=610;x++){
     int p=ref.getRGB(ref.getWidth()/2+(int)Math.round((x-496)*ref.getHeight()/1586.),(int)Math.round(y*ref.getHeight()/1586.));
     int r=p>>16&255,g=p>>8&255,b=p&255;
     // Restrict to the outer temple, reject warm skin and faint fringes.
     if((p>>>24)>=80 && r<115 && g<112 && b>32 && b>=g+2 && r-b<=14 && Math.abs(r-g)<=17 && (last<0||Math.abs(x-last)<=9)){
      edge=x;rgba=p;
     }
    }
    if(edge<0)throw new IOException("Review row "+y);
    // A low-alpha valley separates the cheek contour from the outer lock.
    int inner=-1, gap=0, best=-1, peak=0;
    int[] line=new int[611];
    for(int x=550;x<=610;x++){
     line[x]=ref.getRGB(ref.getWidth()/2+(int)Math.round((x-496)*ref.getHeight()/1586.),(int)Math.round(y*ref.getHeight()/1586.));
    }
    for(int x=550;x<=Math.min(610,edge+9);x++){
     if((line[x]>>>24)<48)break;
     inner=x;
    }
    if(inner>=550 && last>=0){
     for(int x=inner+2;x<=Math.min(610,last+1);x++){
      int p=line[x],a0=p>>>24,r=p>>16&255,g=p>>8&255,b=p&255;
      if(a0>=40 && a0>peak && b>=g+2 && r-b<=16 && r<120 && Math.abs(x-last)<=3){
       best=x; peak=a0;
      }
     }
    }
    String label="combined";
    if(best>=0){
     for(int k=inner+1;k<best && (line[k]>>>24)<48;k++)gap++;
     while(best<610 && (line[best+1]>>>24)>=80 && best+1<=last+1)best++;
     edge=best;rgba=line[edge];label=peak<80?"faint-tip":"separated";
    } else inner=-1;
    out.println(y+","+a[2]+","+edge+","+(rgba>>>24)+","+(rgba>>16&255)+","+(rgba>>8&255)+","+(rgba&255)+","+right+","+(right-edge)+","+(last<0?0:edge-last)+","+inner+","+gap+","+label);
    last=edge;
   }
  }
 }
}


