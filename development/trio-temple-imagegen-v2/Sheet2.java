import java.awt.*;
import java.io.*;
import javax.imageio.*;
class Sheet2{
 public static void main(String[] args)throws Exception{
 for(String s:new String[]{"idle","turn"}){
 boolean idle=s.equals("idle");
 var sheet=ImageIO.read(new File("../trio-temple-imagegen-v1/"+s+".png"));
 var src=ImageIO.read(new File(idle?"rear.png":"motion.png"));
 var g=sheet.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 int[] cells=idle?new int[]{3,5}:new int[]{1,2,6,7};
 int size=src.getWidth()/2;
 for(int j=0;j<cells.length;j++){
 int k=cells[j],x=k%4,y=k/4;
 int w=(x+1)*1774/4-x*1774/4,h=(y+1)*887/2-y*887/2;
 var a=(Graphics2D)g.create(x*1774/4,y*887/2,w,h);
 a.setColor(Color.WHITE);a.fillRect(0,0,w,h);
 int inset=idle?0:5;
 if(!idle&&j==3)a.drawImage(ImageIO.read(new File("return.png")),0,0,w,h,null);else a.drawImage(src.getSubimage(j%2*size,j/2*size,size,size),inset,idle?0:8,w-2*inset,h-inset,null);
 a.dispose();
 }
 g.dispose();ImageIO.write(sheet,"png",new File(s+".png"));
 }
 }
}
