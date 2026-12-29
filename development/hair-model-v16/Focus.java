import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Focus {
 public static void main(String[] a)throws Exception{
  String[] views={"left45","right45","right90","left90"};
  String[] groups={"long","long","long","back"};
  var out=new BufferedImage(1400,1190,1);
  var g=out.createGraphics();
  g.setColor(Color.WHITE);g.fillRect(0,0,1400,1190);
  g.setFont(new Font("SansSerif",1,19));g.setColor(new Color(0x143557));
  for(int i=0;i<4;i++){
   int y=296*i, top=new int[]{330,330,305,460}[i];
   String v=views[i];
   String[] labels={v+" / REF","v15 "+groups[i],"v16 "+groups[i],"v15 full","v16 full"};
   String base="../hair-model-v15/",solo="art/"+v+"/"+groups[i]+".png",full="art/"+v+"/full.png";
   String rear="../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-";
   String baseRef="../fullbody-rebuild-v1/artwork/N0278/";
   var ref=ImageIO.read(new File(new String[]{baseRef+"v4/idle-left45.png",baseRef+"v3/idle-right45.png",baseRef+"v5/idle-right90.png",baseRef+"v5/idle-left90.png"}[i]));
   for(int j=0;j<5;j++){
    int x=j*280, dx=i==2?20:0;
    g.drawString(labels[j],x+50,y+24);
    if(j==0){
     double u=ref.getHeight()/1586.;
     int d=(int)Math.round(135*u),m=ref.getWidth()/2+(int)Math.round(u*dx);
     g.drawImage(ref,x+5,y+32,x+275,y+288,m-d,(int)Math.round(top*u),m+d,(int)Math.round((top+256)*u),null);continue;
    }
    var pic=ImageIO.read(new File((j%2==1?base:"")+(j<3?solo:full)));
    g.drawImage(pic,x+5,y+32,x+275,y+288,361+dx,top,631+dx,top+256,null);
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("audit-v16/focus.png"));
 }
}