import java.awt.*;
import java.io.*;
import javax.imageio.*;
class Assemble{
 public static void main(String[] args)throws Exception{
 File dir=new File(args.length>0?args[0]:"../trio-temple-imagegen-v2");
 var sheet=ImageIO.read(new File(dir,"turn.png"));
 var g=sheet.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 for(int k:new int[]{0,1,3}){
 var src=ImageIO.read(new File("f"+(48+12*k)+".png"));
 int x=k*1774/4,w=(k+1)*1774/4-x;
 // Register only the ImageGen revision windows against the v2 sheet.
 int[][] windows=k==0?new int[][]{{52,92,152,191},{290,92,397,191}}:
 k==1?new int[][]{{341,111,392,278}}:new int[][]{{126,208,184,273}};
 for(int[] r:windows){
 var layer=new java.awt.image.BufferedImage(w,444,1);
 var a=layer.createGraphics();
 a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 a.drawImage(src,0,k==0?-3:0,w,444,null);
 a.dispose();
 for(int j=r[1];j<r[3];j++)for(int i=r[0];i<r[2];i++){
 double dx=Math.min(i-r[0],r[2]-i),dy=Math.min(j-r[1],r[3]-j);
 double fade=Math.min(1,Math.min(dx/(k==3?6:14),dy/(k==0?22:12)));
 if(k==0 && j<136)fade=Math.min(1,Math.min(dx/14,(j-92)/15.0))*Math.min(1,Math.max(0,(Math.min(i,w-i)+j-199)/12.0));
 if(k==3 && i<140)fade=Math.min(1,Math.max(0,(i-(j>238?129:126))/1.0))*Math.min(1,dy/11);
 int b=sheet.getRGB(i+x,j+443),c=layer.getRGB(i,j),out=0;
 for(int l=0;l<24;l+=8)out|=(int)Math.round(((b>>l)&255)*(1-fade)+((c>>l)&255)*fade)<<l;
 sheet.setRGB(i+x,j+443,0xff000000|out);
 }
 }
 }
 g.dispose();ImageIO.write(sheet,"png",new File("turn.png"));
 }
}
