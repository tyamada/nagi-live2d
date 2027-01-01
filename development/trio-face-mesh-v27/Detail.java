import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Detail {
 public static void main(String[] args)throws Exception{
  var out=new BufferedImage(976,700,1);var g=out.createGraphics();
  g.setColor(new Color(0x151c2c));g.fillRect(0,0,976,700);
  g.setFont(new Font("SansSerif",1,18));
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  for(int i=0;i<2;i++){
   String sub=i==0?"":"free/";
   for(int j=0;j<3;j++){
    var im=ImageIO.read(new File((j==0?args[0]+"/":"")+sub+"hair-turn-072.png"));
    int x=23+j*318,y=20+i*336,dx=j==2?628:0;
    g.setColor(new Color(0xa4edde));
    g.drawString((i==0?"FULL":"FREE")+"    /    "+new String[]{"V26","V27","IMAGEGEN"}[j]+"    F72",x,y+18);
    g.drawImage(im,x,y+32,x+294,y+164,dx+226,327,dx+324,371,null);
    g.setColor(new Color(0x80efdc));g.drawRect(x+54,y+89,42,21);
    int matches=0;
    for(int v=346;v<=352;v++)for(int u=244;u<=257;u++){
     int c=im.getRGB(u+dx,v),r=im.getRGB(u+628,v);
     boolean a=skin(c),b=skin(r);
     if(a&&b)matches++;
     if(j==1&&a!=b)throw new Error("location mismatch");
     g.setColor(new Color(c));int xx=x+21*(u-244),yy=y+176+21*(v-346);
     g.fillRect(xx,yy,20,20);
     if(a){g.setColor(new Color(0x003e40));g.fillOval(xx+4,yy+4,12,12);g.setColor(new Color(0x90ffed));g.fillOval(xx+6,yy+6,8,8);}
    }
    System.out.println(sub+" "+j+" matches "+matches);
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("locations.png"));
 }
 static boolean skin(int c){return Eyes.luma(c)>180&&(c>>16&255)>(c&255)+8;}
}
