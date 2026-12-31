import java.awt.*;import java.awt.image.*;import java.util.*;import java.io.*;import javax.imageio.*;import java.nio.file.*;
class ShapeStudy extends Heads{
 static String[] poses={"wave-013","wave-041","explain-023","mouth-020","mouth-036","turn-024","bow-040"};
 public static void main(String[] args)throws Exception{
  int N=args.length==1?2:3;
  var out=new BufferedImage(360*N,340*poses.length,1);var g=out.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  for(int i=0;i<poses.length;i++)for(int j=0;j<N;j++){
   String id=poses[i];var im=ImageIO.read((j==0?Path.of(args[0],"trio-key-art-v6/full",id+"-front.png"):Path.of(j==1?"../Common4/front":"front",id+".png")).toFile());
   int t=edge(im,1),b=edge(im,-1),l=im.getWidth(),r=0;boolean crop=id.startsWith("mouth")&&j==0;
   for(int y=t;y<t+(b-t)*(crop?.23:.095);y++)for(int x=0;x<im.getWidth();x++)if((col(im,x,y)>>16)<125){l=Math.min(l,x);r=Math.max(r,x);}
   double scale=id.startsWith("mouth")?424./(r-l+1):2880./(b-t);
   int cx=j*360,cy=i*340,base=id.startsWith("bow")?99:55;
   g.setClip(cx,cy,360,340);g.setColor(Color.white);g.fillRect(cx,cy,360,340);
   g.drawImage(im,cx+180-(int)Math.round((l+r)*.5*scale),cy+20-4*base-(int)Math.round(t*scale),(int)Math.round(scale*im.getWidth()),(int)Math.round(scale*im.getHeight()),null);
   g.setColor(new Color(0x1f3545));g.fillRect(cx,cy,360,20);g.setColor(Color.white);g.drawString(id+"    "+new String[]{"ART","v4","v5"}[j],cx+12,cy+15);
   for(int y=base+5;y<base+80;y+=10){int yy=cy+20+4*(y-base);g.setColor(new Color(20,160,190,70));g.drawLine(cx,yy,cx+360,yy);g.setColor(Color.darkGray);g.drawString(""+y,cx+4,yy);}
  }
  g.dispose();ImageIO.write(out,"png",new File("shape.png"));
 }
}
