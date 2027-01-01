import java.awt.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
class Show extends Assemble{
 static BufferedImage sheet(int w,int h){
  var a=new BufferedImage(w,h,1);var g=a.createGraphics();g.setColor(new Color(0x222639));g.fillRect(0,0,w,h);g.dispose();return a;
 }
 static void tile(BufferedImage board,BufferedImage a,int x,int y,int w,int h,int cx,int cy,int sw,int sh,String title){
  var g=board.createGraphics();g.setColor(new Color(0x54576b));g.fillRect(x,y+32,w,h);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.drawImage(a,x,y+32,x+w,y+32+h,cx-sw/2,cy-sh/2,cx-sw/2+sw,cy-sh/2+sh,null);
  g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",1,15));g.drawString(title,x+8,y+22);g.dispose();
 }
 static BufferedImage read(String k)throws Exception{return ImageIO.read(new File(k+".png"));}
 public static void main(String[] args)throws Exception{
  art=Path.of(args[0],"trio-key-art-v6/full");
  var board=sheet(1232,616);int i=0;
  for(String t:new String[]{"Original   /   F53","Reassembled + context","Raw layers + underpaint","Clean   /   F53","Iris off","Closed   /   F13","Half   /   F09","Open   /   F20"}){
   String path="art restored states/proof states/053 states/white states/013 states/009 states/020".split(" ")[i];
   tile(board,i==0?readArt("mouth-053-front"):read(path),8+306*(i%4),2+i/4*306,300,270,260,184,280,252,t);i++;
  }
  save(board,"comparison");
  board=sheet(902,1086);i=0;
  for(String k:"009 013 020 023 028 045 048".split(" ")){
   boolean eye=i<3,neutral=i==3;
   String key=(neutral?"explain-":"mouth-")+k;
   tile(board,readArt(key+"-front"),8,i*154,440,116,eye?584:neutral?449:260,eye?(i==1?521:491):neutral?298:258,eye?344:154,eye?91:41,key+"   /   source");
   tile(board,read("states/"+k),454,i*154,440,116,260,eye?194:258,eye?200:154,eye?53:41,"Registered   /   "+(eye?"eyes":"mouth"));i++;
  }
  save(board,"expressions");
 }
}
