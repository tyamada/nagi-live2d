import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class FacePlate{
 static String[] views="left45 left90 right45 right90 front left135 back right135".split(" ");
 static String[] ids="mouth-013 mouth-028 turn-024 turn-048 turn-072".split(" ");
 static int[] frames={461,476,375,399,423};
 static BufferedImage norm(BufferedImage im){
  int w=im.getWidth(),h=im.getHeight(),top=0,l=w,r=0;
  while(top<h){
   int n=0;for(int i=0;i<w;i++)if(Audit.dark(im.getRGB(i,top)))n++;
   if(n>5)break;top++;
  }
  for(int y=top;y<h&&y-top<max(8,.61*(r-l));y++)
   for(int x=0;x<w;x++)if(Audit.dark(im.getRGB(x,y))){l=min(l,x);r=max(r,x);}
  double s=160./(r-l);
  var a=new BufferedImage(200,200,1);var g=a.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,200,200);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.translate(100,0);g.scale(s,s);g.translate(-(l+r)/2.,-top);g.drawImage(im,0,0,null);g.dispose();return a;
 }
 public static void main(String[] args)throws Exception{
  var sheet=new BufferedImage(1600,1000,1);var g=sheet.createGraphics();
  for(int j=0;j<8;j++){
   String v=views[j];
   for(int i=0;i<5;i++){
    BufferedImage a;
    if(args[1].equals("art"))a=ImageIO.read(new File(args[0]+"/trio-key-art-v6/full/"+ids[i]+"-"+v+".png"));
    else{
     var p=new ProcessBuilder("ffmpeg","-v","error","-threads","1","-i",(args[1].equals("old")?"../Trio22B/":"")+v+".mp4","-vf","select=eq(n\\,"+frames[i]+")","-frames:v","1","-f","image2pipe","-c:v","png","-").start();
     a=ImageIO.read(p.getInputStream());if(p.waitFor()!=0)throw new IOException();
    }
    g.drawImage(norm(a),200*j,i*200,null);
   }
  }
  ImageIO.write(sheet,"png",new File(args[1]+".png"));
  g.setColor(new Color(32,138,146,80));
  for(int i=0;i<1600;i+=20)g.drawLine(i,0,i,1000);
  for(int i=0;i<1000;i+=20)g.drawLine(0,i,1600,i);
  ImageIO.write(sheet.getSubimage(0,0,1000,1000),"png",new File(args[1]+"-grid.png"));
 }
}
