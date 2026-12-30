import java.awt.*;import java.io.*;import javax.imageio.*;import java.awt.image.*;
class Panels{
 public static void main(String[] args)throws Exception{
 String[] dirs="front left45 left90 left135 back right135 right90 right45".split(" ");
 for(String id:"wave-041 explain-025 bow-040 shift-028 turn-024 mouth-036".split(" ")){
 BufferedImage m=new BufferedImage(1680,1126,1);var g=m.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 for(int j=0;j<8;j++)g.drawImage(ImageIO.read(new File("bones/"+id+"-"+dirs[j]+".jpg")),j%4*420,j/4*563,420,563,null);
 g.dispose();ImageIO.write(m,"jpg",new File(id+".jpg"));}
 BufferedImage m=new BufferedImage(960,900,1);var g=m.createGraphics();g.setColor(Color.white);g.fillRect(0,0,960,900);g.setColor(Color.darkGray);
 int row=0;
 for(String id:"bow-028-left90 explain-036-left45 explain-037-left45".split(" ")){
 int j=0;
 for(String src:new String[]{args[0],args[1],"."}){
 var p=ImageIO.read(new File(src+"/art/"+id+".png"));
 g.drawImage(p,j*320,row*300+20,(j+1)*320,row*300+300,130,116,1090,956,null);
 g.drawString(id+"  "+new String[]{"Base v5","Uniform v13","Uniform v14"}[j],j*320+15,row*300+15);
 j++;}row++;}
 g.dispose();ImageIO.write(m,"jpg",new File("compare.jpg"));
 }
}
