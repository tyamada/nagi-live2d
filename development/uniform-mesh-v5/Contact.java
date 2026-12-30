import java.awt.*;import java.awt.image.*;import javax.imageio.*;import java.io.*;
class Contact{
 public static void main(String[] a)throws Exception{
 var im=new BufferedImage(1200,850,1);var g=im.createGraphics();g.setColor(new Color(0xf1f5fa));g.fillRect(0,0,1200,850);g.setColor(Color.DARK_GRAY);
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);int i=0;
 for(String n:"wave-000 wave-063 explain-025 bow-046 shift-074 turn-024 mouth-036 bow-040".split(" ")){
 int x=i%4*300,y=i/4*425;i++;var f=new File("combined-"+n+".png");if(!f.exists())continue;
 g.drawString(n,x+112,y+19);g.drawImage(ImageIO.read(f),x,y+22,300,402,null);}
 g.dispose();ImageIO.write(im,"png",new File("contact.png"));
 }}
