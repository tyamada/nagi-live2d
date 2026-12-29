import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Focus {
 public static void main(String[] a)throws Exception{
  String[] views={"left45","right90","right135","left135"};
  String[] groups={"long","short","back","long"};
  var out=new BufferedImage(1400,1190,1);
  var g=out.createGraphics();
  g.setColor(Color.WHITE);g.fillRect(0,0,1400,1190);
  g.setFont(new Font("SansSerif",1,19));g.setColor(new Color(0x143557));
  for(int i=0;i<4;i++){
   int y=296*i;
   String v=views[i];
   String[] labels={v+" / REF","v8 "+groups[i],"v9 "+groups[i],"v8 full","v9 full"};
   String base="../hair-model-v8/",solo="art/"+v+"/"+groups[i]+".png",full="art/"+v+"/full.png";
   String rear="../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-";
   String baseRef="../fullbody-rebuild-v1/artwork/N0278/";
   var ref=ImageIO.read(new File(new String[]{baseRef+"v4/idle-left45.png",baseRef+"v5/idle-right90.png",rear+"right.png",rear+"left.png"}[i]));
   for(int j=0;j<5;j++){
    int x=j*280;
    g.drawString(labels[j],x+50,y+24);
    if(j==0){
     double u=ref.getHeight()/1586.;
     int d=(int)Math.round(135*u),m=ref.getWidth()/2;
     g.drawImage(ref,x+5,y+32,x+275,y+288,m-d,(int)Math.round(59*u),m+d,(int)Math.round(315*u),null);continue;
    }
    var pic=ImageIO.read(new File((j%2==1?base:"")+(j<3?solo:full)));
    g.drawImage(pic,x+5,y+32,x+275,y+288,361,59,631,315,null);
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("audit-v9/focus.png"));
 }
}