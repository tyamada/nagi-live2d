import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Close{
 public static void main(String[] args)throws Exception{
 var b=new BufferedImage(1070,538,1);var g=b.createGraphics();
 g.setColor(new Color(0x151c2c));g.fillRect(0,0,1070,538);
 g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 g.setFont(new Font("SansSerif",Font.BOLD,20));
 g.setColor(Color.white);
 for(int j=0;j<3;j++)g.drawString(new String[]{"V23","V24","IMAGEGEN"}[j],187+333*j,32);
 for(int i=0;i<3;i++){
 int f=new int[]{23,24,72}[i];
 g.drawString("F"+f,12,130+i*163);
 String file="hair-turn-0"+f+".png";
 for(int j=0;j<3;j++){
 var im=ImageIO.read(new File(j==1?file:args[0]+"/"+file));
 int x=(f==72?233:100)+(j==2?628:0);
 g.drawImage(im,68+333*j,45+163*i,398+333*j,205+163*i,x,320,x+165,400,null);
 }
 }
 g.dispose();ImageIO.write(b,"png",new File("local.png"));
 }
}
