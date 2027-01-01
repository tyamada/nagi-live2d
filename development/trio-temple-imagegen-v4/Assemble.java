import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
class Assemble{
 static double smooth(double t){t=Math.min(1,Math.max(0,t));return t*t*(3-2*t);}
 public static void main(String[] args)throws Exception{
 File dir=new File(args.length>0?args[0]:"../trio-temple-imagegen-v3");
 for(boolean idle:new boolean[]{true,false}){
 String name=idle?"idle.png":"turn.png";
 var sheet=ImageIO.read(new File(dir,name));
 var src=ImageIO.read(new File(idle?"right45.png":"f48.png"));
 var cell=sheet.getSubimage(idle?1330:0,443,idle?444:443,444);
 // Register the ImageGen windows only. Keep the original ear, eye and tip.
 int[][] windows=idle?new int[][]{{89,138,188,255,-12,0,486}}:
 new int[][]{{69,96,151,189,0,1,443},{293,96,378,189,1,4,443}};
 for(int[] r:windows){
 var layer=new BufferedImage(444,444,1);
 var a=layer.createGraphics();
 a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 a.drawImage(src,r[4],r[5],r[6],444,null);a.dispose();
 for(int j=r[1];j<r[3];j++)for(int i=r[0];i<r[2];i++){
 double dx=Math.min(i-r[0],r[2]-i),dy=Math.min(j-r[1],r[3]-j);
 double fade=smooth(dx/14)*smooth(dy/21);
 if(!idle)fade*=smooth((Math.min(i,443-i)+j-200)/13.);
  if(!idle)fade*=smooth((Math.min(i,443-i)+j*.35-135)/9.);
 double pos=i;
 if(idle) pos+=(i-127)*.095*(1-smooth((j-138)/48.)+smooth((j-218)/29.));
 int x=(int)pos,b=cell.getRGB(i,j),c=layer.getRGB(x,j),d=layer.getRGB(x+1,j),out=0;
 for(int l=0;l<24;l+=8)out|=(int)Math.round(((b>>l)&255)*(1-fade)+(((c>>l)&255)*(1-pos+x)+((d>>l)&255)*(pos-x))*fade)<<l;
 cell.setRGB(i,j,0xff000000|out);
 }
 }
 ImageIO.write(sheet,"png",new File(name));
 }
 }
}
