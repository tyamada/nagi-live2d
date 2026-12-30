import java.io.*;import javax.imageio.*;import java.awt.image.*;import java.awt.*;
class Length45{
 static int edge(BufferedImage im,int y,int alpha,int blue){
  for(int x=310;x<370;x++){int p=im.getRGB(x,y);if((p>>>24)>alpha&&(p&255)>=blue)return x;}
  return -1;
 }
 static int dark(BufferedImage im,int x,int lo,int hi){
  int best=256,j=-1;
  for(int y=lo;y<=hi;y++){int p=im.getRGB(x,y);if((p>>>24)>127&&(p&255)<best){j=y;best=p&255;}}
  if(j<0)throw new AssertionError();return j;
 }
 public static void main(String[] a)throws Exception{
 var src=ImageIO.read(new File("../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"));
 var ref=new BufferedImage(992,1586,2);var g=ref.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);double scale=1.0219081272084805;g.drawImage(src,-28,4,(int)Math.round(src.getWidth()*scale),(int)Math.round(src.getHeight()*scale),null);g.dispose();
 var old=ImageIO.read(new File("../uniform-model-v44/shirt-layer/right45.png"));var cur=ImageIO.read(new File("shirt-layer/right45.png"));
 System.out.println("x,refTop,refBottom,refLength,v44Top,v44Bottom,v44Length,v45Top,v45Bottom,v45Length");
 for(int x=332;x<=362;x++){
  System.out.print(x);for(var im:new BufferedImage[]{ref,old,cur}){
   int a0=dark(im,x,779,785),b0=dark(im,x,805,825);
   System.out.printf(",%d,%d,%d",a0,b0,b0-a0);
  }System.out.println();
 }
 }
}