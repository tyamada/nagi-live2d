import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Cover {
 public static void main(String[] args)throws Exception{
  try(var out=new PrintWriter("cover.csv")){
   out.println("edition,version,frame,irisArea,irisCovered,pupilArea,pupilCovered,fringeMaxStep");
   for(String sub:new String[]{"full","free"})for(int version:new int[]{23,24}){
    Path root=Path.of(version==23?args[0]:".",sub.equals("full")?"":"free");
    Film.bin=new DataInputStream(new BufferedInputStream(Files.newInputStream(root.resolve("motion.bin"))));
    Film.atlas=ImageIO.read(root.resolve("atlas.png").toFile());
    var parts=new ArrayList<Film.Part>();
    for(String r:Files.readAllLines(root.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Film.Part(r));
    for(int f=0;f<97;f++){
     Film.step=0;parts.get(0).read(f==0);double peak=Film.step;
     for(int i=1;i<parts.size();i++)parts.get(i).read(f==0);
     var hair=new BufferedImage(520,462,2);parts.get(0).paint(hair);
     var iris=new BufferedImage(520,462,2);var pupil=new BufferedImage(520,462,2);
     for(var p:parts)if(p.id.matches("R_(Iris.*|Catchlight|Pupil)")){
      p.paint(iris);if(p.id.equals("R_Pupil"))p.paint(pupil);
     }
     int a=0,b=0,c=0,d=0;
     for(int y=150;y<235;y++)for(int x=120;x<360;x++){
      boolean hit=(hair.getRGB(x,y)>>>24)>0;
      if(iris.getRGB(x,y)!=0){a++;if(hit)b++;}
      if(pupil.getRGB(x,y)!=0){c++;if(hit)d++;}
     }
     out.printf(Locale.ROOT,"%s,%d,%d,%d,%d,%d,%d,%.4f%n",sub,version,f,a,b,c,d,peak);
    }
    Film.bin.close();
   }
  }
 }
}
