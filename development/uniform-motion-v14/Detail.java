import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
class Detail {
 public static void main(String[] args)throws Exception{
  String[] poses={"explain-030-right45","explain-036-left45","bow-028-left90"};
  int[] x={300,110,250},y={525,490,180};
  BufferedImage board=new BufferedImage(1260,960,1);
  Graphics2D g=board.createGraphics();
  g.setColor(new Color(0xeef2f7));g.fillRect(0,0,1260,960);
  g.setColor(new Color(0x1b3650));g.setFont(new Font("SansSerif",1,16));
  for(int row=0;row<3;row++)for(int col=0;col<3;col++){
   int a=420*col,b=320*row;
   File file=new File((col==2?".":args[col])+"/art/"+poses[row]+".png");
   g.drawImage(ImageIO.read(file),a,b+32,a+420,b+320,x[row],y[row],x[row]+420,y[row]+288,null);
   g.drawString(new String[]{"Base v5","Uniform v13","Uniform v14"}[col]+"   /   "+poses[row],a+12,b+23);
  }
  g.dispose();ImageIO.write(board,"png",new File("detail.png"));
 }
}
