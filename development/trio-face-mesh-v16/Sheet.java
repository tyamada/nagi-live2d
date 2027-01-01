import javax.imageio.ImageIO;
import java.io.*;
import java.awt.*;
import java.awt.image.*;
class Sheet {
 public static void main(String[] args)throws Exception{
  var out=new BufferedImage(1040,1110,1);var g=out.createGraphics();
  g.setColor(new Color(0x151c2c));g.fillRect(0,0,1040,1110);
  g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",1,18));
  for(int j=0;j<3;j++)g.drawString(new String[]{"V15","V16","IMAGEGEN"}[j],132+300*j,26);
  int y=38;
  for(String k:"hair-turn-023 hair-turn-024 hair-turn-072 mouth-013 mouth-016 mouth-020".split(" ")){
   var old=ImageIO.read(new File(args[0]+"/"+k+".png"));var now=ImageIO.read(new File(k+".png"));
   g.drawString(k.replace("hair-",""),8,y+88);
   for(int j=0;j<3;j++){
    int x=128+300*j,cx=j==2?954:326;
    g.drawImage(j==0?old:now,x,y,x+296,y+172,cx-212,287,cx+212,533,null);
   }
   if(k.equals("mouth-016"))g.drawString("Ref F13",9,y+116);y+=178;
  }
  g.dispose();ImageIO.write(out,"png",new File("comparison.png"));
 }
}
