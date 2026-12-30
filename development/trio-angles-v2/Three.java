import java.awt.*;
import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
class Three extends Audit {
 public static void main(String[] args)throws Exception{
  var im=blank(3*296*2,3*450);var g=gfx(im);
  for(int k=0;k<6;k++){
   int m=new int[]{2,2,0,1,4,5}[k],f=new int[]{40,40,46,25,72,36}[k],i=new int[]{3,5,1,4,3,4}[k];
   String v=vs[i],id=String.format("%s-%03d.png",en[m],f);
   int x=k%2*888,y=k/2*450;
   for(int t=0;t<3;t++){
    var b=ImageIO.read(new File(t==0?"art/"+v+"-"+id:(t==1?"../Angles7/":"")+v+"/"+id));
    var pic=norm(b,m>=4,t!=0||b.getHeight()>950);
    g.drawImage(pic,x+t*296,y+42,null);
   }
   g.setColor(new Color(0x173148));g.fillRect(x,y,888,42);g.setColor(Color.white);label(g,x+12,y+28,18,ja[m]+" "+jp[i]+" F"+f+" 原画");label(g,x+316,y+28,18,"7方向 v1");label(g,x+610,y+28,18,"8方向 v2");
  }
  g.dispose();ImageIO.write(im,"png",new File("changes.png"));
 }
}
