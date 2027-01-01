import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Detail{
 public static void main(String[] args)throws Exception{
 int[] keys={24,56,57,60,72,82,83,84};
 var im=new BufferedImage(4*280,2*3*226,1);var g=im.createGraphics();
 g.setFont(new Font("SansSerif",1,14));
 try(var w=new PrintWriter("difference.csv")){
 w.println("frame,pixels,meanAbsRGB,maxChannel");
 for(int f=0;f<=96;f++){
 String file=String.format("turn-%03d.png",f);
 var a=ImageIO.read(new File("../Trio15/"+file));var b=ImageIO.read(new File(file));
 var d=new BufferedImage(280,260,1);int peak=0,count=0,sum=0;
 for(int y=0;y<260;y++)for(int x=0;x<280;x++){
 int u=a.getRGB(x,y),v=b.getRGB(x,y),c=0;
 if(u!=v)count++;
 for(int j=0;j<24;j+=8){
 int h=Math.abs((u>>j&255)-(v>>j&255));peak=Math.max(peak,h);sum+=h;c|=Math.min(255,h*8)<<j;
 }d.setRGB(x,y,c);
 }
 w.println(f+","+count+","+sum/(280.*260*3)+","+peak);
 for(int k=0;k<8;k++)if(f==keys[k]){
 int x=k%4*280,y=k/4*678;
 for(int l=0;l<3;l++){
 g.drawImage(new BufferedImage[]{a,b,d}[l],x,y,x+280,y+226,0,0,280,226,Color.WHITE,null);
 g.setColor(l<2?Color.BLACK:Color.WHITE);g.drawString("F"+f+"  "+new String[]{"v15","v16","diff x8"}[l],x+5,y+17);y+=226;
 }
 }
 }}
 ImageIO.write(im,"png",new File("detail.png"));
 }
}
