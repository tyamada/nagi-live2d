import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Sheet extends FacePlate{
 public static void main(String[] args)throws Exception{
  BufferedImage sheet=ImageIO.read(new File("old.png"));
  var g=sheet.createGraphics();
  var bare=new BufferedImage(8*200,7*200,1);var bg=bare.createGraphics();
  bg.setColor(new Color(238,241,245));bg.fillRect(0,0,1600,1400);
  for(int j=0;j<8;j++){
   String v=views[j];if(j==4)continue;
   for(int i=0;i<5;i++){
    var f=new File(v+"/"+ids[i]+".png");
    if(!f.exists()&&args.length>0)continue;
    g.drawImage(norm(ImageIO.read(f)),200*j,i*200,null);
   }
   int k=0;
   for(String id:"wave-000 mouth-013 mouth-028 turn-024 turn-048 turn-072 bow-040 bow-056".split(" ")){
    var f=new File(v+"/"+id+"-bare.png");
    if(!f.exists()&&args.length>0)continue;
    var a=ImageIO.read(f);
    int x=0,y=0;for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("../Trio22B/"+v+".csv")))if(line.startsWith(id+",")){
     var t=line.split(",");x=(int)Double.parseDouble(t[1]);y=(int)Double.parseDouble(t[2]);}
    bg.drawImage(a,200*k,200*(j>4?j-1:j),200*k+200,200*(j>4?j-1:j)+200,x-152,y-151,x+152,y+153,null);k++;
   }
  }
  ImageIO.write(bare,"png",new File("surface.png"));
  ImageIO.write(sheet,"png",new File("new.png"));
  g.setColor(new Color(32,138,146,80));
  for(int i=0;i<1600;i+=20)g.drawLine(i,0,i,1000);
  for(int i=0;i<1000;i+=20)g.drawLine(0,i,1600,i);
  ImageIO.write(sheet.getSubimage(0,0,800,1000),"png",new File("new-grid.png"));
 }
}
