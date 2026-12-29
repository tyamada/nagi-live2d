import java.io.*;import javax.imageio.*;import java.awt.*;import java.awt.image.*;import java.util.*;
class Edges{
 public static void main(String[] args)throws Exception{
 String p=args[0]+"/";var src=ImageIO.read(new File(p+"fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png"));var ref=new BufferedImage(992,1586,2);
 double scale=1.0204513399153738;var g=ref.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(src,-15,3,(int)Math.round(src.getWidth()*scale),(int)Math.round(src.getHeight()*scale),null);g.dispose();
 String path=p+"uniform-model-v"+args[1]+"/";var layer=ImageIO.read(new File(path+"shirt-layer/left45.png"));var base=ImageIO.read(new File(path+"projection/left45.png"));var both=ImageIO.read(new File(path+"waist/left45.png"));
 System.out.println("y,refL,refR,outerL,outerR,baseL,baseR,layerL,layerR,exposed");
 for(int y=570;y<=815;y++){int[] L={992,992,992,992},R={0,0,0,0};int n=0;
 for(int x=280;x<=730;x++){
 for(int i=0;i<4;i++){int c=(i==0?ref:i==1?both:i==2?base:layer).getRGB(x,y);if((c>>>24)<=185)continue;
 if(i==0&&((c>>16&255)<133||(c&255)<143))continue;L[i]=Math.min(L[i],x);R[i]=Math.max(R[i],x);}
 if((x<390||x>600)&&(base.getRGB(x,y)>>>24)>185&&(layer.getRGB(x,y)>>>24)<128)n++;}
 System.out.print(y);for(int i=0;i<4;i++)System.out.print(","+L[i]+","+R[i]);System.out.println(","+n);}
 for(int[] w:new int[][]{{351,796},{641,806}}){for(int y=w[1]-17;y<=w[1]+17;y++){
 int dx=(int)Math.sqrt(289-(y-w[1])*(y-w[1])),l=w[0],r=l;while((base.getRGB(l,y)>>>24)>185)l--;while((base.getRGB(r,y)>>>24)>185)r++;
 if(l>=w[0]-dx||r<=w[0]+dx)System.err.println(y+" "+l+".."+r+" need "+(w[0]-dx)+".."+(w[0]+dx));}}
}}