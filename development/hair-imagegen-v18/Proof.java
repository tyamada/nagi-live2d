import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.*;
class Proof{
 public static void main(String[] a)throws Exception{
 var p=Path.of(a[0],"hair-imagegen-v17");
 var m=Files.readAllLines(p.resolve("manifest.csv"));
 var out=new BufferedImage(1080,1100,1);var g=out.createGraphics();g.setColor(Color.white);g.fillRect(0,0,1080,1100);
 g.setColor(Color.darkGray);g.setFont(new Font("SansSerif",1,14));int z=0;
 for(int i=1;i<m.size();i++){
 var path=Path.of(i+".png");if(!Files.exists(path))continue;
 var old=ImageIO.read(p.resolve(m.get(i).split(",")[4]).toFile());var now=ImageIO.read(path.toFile());
 int w=old.getWidth(),h=old.getHeight(),n=0,lo=h,hi=0,X=0;
 for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(old.getRGB(x,y)!=now.getRGB(x,y)){
 if(i!=19&&Extract.ink(now.getRGB(x,y)))throw new Exception();
 if(i==19&&Extract.ink(old.getRGB(x,y)))throw new Exception();
 lo=Math.min(lo,y);hi=Math.max(hi,y);X+=x;n++;}
 int x=z%6*180,y=200+z/6*180;
 if(i==19){g.drawString("19   v17                                  v18",12,17);
 g.drawImage(old,10,25,230,195,62,31,117,74,null);g.drawImage(now,244,25,464,195,62,31,117,74,null);
 g.drawString("v17   /   v18",540,112);continue;}
 int l=X/n<w/2?0:w-40,t=(lo+hi)/2-40;
 g.drawString(""+i,x+8,y+16);g.drawImage(old,x+6,y+18,x+86,y+178,l,t,l+40,t+80,null);
 g.drawImage(now,x+90,y+18,x+170,y+178,l,t,l+40,t+80,null);
 g.setColor(Color.lightGray);g.drawRect(x+5,y+17,81,161);g.drawRect(x+89,y+17,81,161);g.setColor(Color.darkGray);z++;
 }
 g.dispose();ImageIO.write(out,"png",Path.of("proof.png").toFile());
 }}
