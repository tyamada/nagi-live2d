import java.io.*;import javax.imageio.*;import java.awt.image.*;import java.awt.*;
class Edge44{
 static int edge(BufferedImage im,int y,int alpha,int blue){
  for(int x=310;x<370;x++){int p=im.getRGB(x,y);if((p>>>24)>alpha&&(p&255)>=blue)return x;}
  return -1;
 }
 public static void main(String[] a)throws Exception{
 var src=ImageIO.read(new File("../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"));
 var ref=new BufferedImage(992,1586,2);var g=ref.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);double scale=1.0219081272084805;g.drawImage(src,-28,4,(int)Math.round(src.getWidth()*scale),(int)Math.round(src.getHeight()*scale),null);g.dispose();
 var old=ImageIO.read(new File("../uniform-model-v43/shirt-layer/right45.png"));var cur=ImageIO.read(new File("shirt-layer/right45.png"));
 int n=0;for(int y=0;y<1586;y++)for(int x=0;x<992;x++)if((old.getRGB(x,y)>>>24)!=(cur.getRGB(x,y)>>>24))n++;
 System.err.println("alpha changes "+n);
 System.out.println("y,refOuter,v43Outer,v44Outer,refFill,v43Fill,v44Fill");
 for(int y=760;y<=807;y++){
 System.out.print(y);for(int b:new int[]{0,143})for(var im:new BufferedImage[]{ref,old,cur})System.out.print(","+edge(im,y,b==0?127:185,b));System.out.println();}
 }
}