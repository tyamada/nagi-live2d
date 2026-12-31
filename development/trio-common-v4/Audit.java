import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Audit extends Wardrobe {
 static PrintWriter w;
 static BufferedImage last;
 static void frame(BufferedImage base,BufferedImage hair)throws Exception{
  if(w==null){
   w=new PrintWriter(view+"-portrait.csv");
   w.print("view,pose,open,blink,cx,cy,left,top,right,bottom,shadeMean,shadeSD,deltaRGB");
   for(String n:"skin eyeR eyeL browR browL nose lips".split(" "))w.print(","+n+","+n+"Seen");
   w.println();Files.createDirectories(Path.of("detail",view));
  }
  V h=proj(p("Head"));int cx=px(h),cy=py(h);
  BufferedImage tile=new BufferedImage(272,312,1);var g=tile.createGraphics();
  g.setColor(java.awt.Color.white);g.fillRect(0,0,272,312);g.drawImage(hair,136-cx,184-cy,null);g.dispose();
  int l=W,r=0,t=H,b=0;
  long sum=0,sq=0,delta=0;int[] n=new int[8],seen=new int[8];
  if(id.endsWith("-000"))last=null;
  for(int y=0;y<312;y++)for(int x=0;x<272;x++){
   int u=cx+x-136,v=cy+y-184;
   if(last!=null){int a=tile.getRGB(x,y),c=last.getRGB(x,y);for(int j=0;j<24;j+=8)delta+=abs((a>>j&255)-(c>>j&255));}
   if(u<0||u>=W||v<0||v>=H)continue;
   int i=v*W+u,k=Portrait.labels[i];if(k==0||owner[i]!=5)continue;
   int col=base.getRGB(u,v);
   n[k]++;if(hair.getRGB(u,v)==col)seen[k]++;
   if(k==1){int z=(col>>8)&255;sum+=z;sq+=z*z;}
   l=min(l,u);r=max(r,u);t=min(t,v);b=max(b,v);
  }
  double mean=(double)sum/n[1];
  w.printf("%s,%s,%.7f,%.7f,%d,%d,%d,%d,%d,%d,%.4f,%.4f,%s",view,id,open,blink,cx,cy,l,t,r,b,mean,sqrt(max(0,(double)sq/n[1]-mean*mean)),last==null?"":String.format("%.6f",delta/(272.*312*3)));
  for(int i=1;i<=7;i++)w.printf(",%d,%d",n[i],seen[i]);w.println();w.flush();
  ImageIO.write(tile,"png",Path.of("detail",view,id+".png").toFile());last=tile;
 }
}
