import javax.imageio.*;import java.io.*;
class Preview extends Inspect{public static void main(String[]args)throws Exception{var p=blank(1500,450);var g=p.createGraphics();var b=ImageIO.read(new File("palms-detail.png"));for(int i=0;i<15;i++)for(int j=0;j<2;j++)g.drawImage(b,i*100,j*225,i*100+100,j*225+225,i*280+75,j*260,i*280+205,j*260+247,null);ImageIO.write(p,"png",new File("preview.png"));}}
