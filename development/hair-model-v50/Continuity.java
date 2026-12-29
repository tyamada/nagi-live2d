import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Continuity {
 public static void main(String[] args)throws Exception{
  var b=new BufferedImage(912,424,1); var g=b.createGraphics();
  g.setColor(Color.WHITE);g.fillRect(0,0,912,424);g.setFont(new Font("SansSerif",1,16));
  String[] keys={"left135,F1","right135,F6","left45,L1","right45,L3"};
  int[] start={83,83,536,536},cx={501,492,402,590};
  for(int v=49;v<=50;v++){
   int y=49+(v-49)*190;
   g.setColor(Color.decode("#183450"));g.drawString("v"+v,12,y+77);
   var lines=Files.readAllLines(Path.of("../hair-model-v"+v+"/audit-v"+v+"/profiles.csv"));
   for(int i=0;i<4;i++){
    int x=76+i*210;
    g.setColor(Color.decode("#183450"));g.drawString(keys[i].replace(",","   "),x,y-14);
    for(int j=0;j<14;j++){
     int row=start[i]+j;boolean found=false;
     for(String l:lines)if(l.startsWith(keys[i]+","+row+",")){
      String[] p=l.split(",");int a=Integer.parseInt(p[3]),c=Integer.parseInt(p[4]);found=true;
      g.setColor(Color.decode(i<2?"#138883":"#5446ae"));g.fillRect(x+85+(a-cx[i])*10,y+j*11,(c-a+1)*10,10);break;
     }
     if(!found && row<548 && row>83 && !(v==49 && i==1 && row==84)){
      g.setColor(Color.decode("#ffded7"));g.fillRect(x,y+j*11,173,10);
     }
    }
   }
  }
  g.dispose();ImageIO.write(b,"png",Path.of("audit-v50/continuity.png").toFile());
 }
}