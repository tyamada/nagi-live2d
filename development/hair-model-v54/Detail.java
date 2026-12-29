import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Detail {
 public static void main(String[] args)throws Exception{
  var panel=new BufferedImage(950,1100,1);
  var g=panel.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,950,1100);
  String[] dirs={"left45","right90","right135","right90","left90"};
  int[] cx={433,550,569,554,579},cy={218,209,226,516,662};
  String[] label={"S2","F6","S2 / F1","L1 / L2","Back"};
  String[] refs=Files.readString(Path.of("audit-v54/check.inc")).split("String\\[\\] refs=\\{")[1].split("\\};")[0].replace("\"","").split(",");
  for(int j=0;j<dirs.length;j++){
   String dir=dirs[j],ref=refs[new int[]{1,6,5,6,2}[j]],solo=new String[]{"short","fringe","short","long","back"}[j];
   for(int i=0;i<5;i++){
    String p=i==0?ref:(i%2==1?"../hair-model-v53/":"")+(i<3?"art/"+dir+"/"+solo:"art/"+dir+"/full")+".png";
    var img=ImageIO.read(new File(p)); double scale=img.getHeight()/1586.;
    int x=img.getWidth()/2+(int)Math.round((cx[j]-496)*scale),y=(int)Math.round(cy[j]*scale),r=(int)Math.round(61*scale);
    int a=i*190,b=j*220;
    g.setColor(new Color(0x27344e));g.setFont(new Font("SansSerif",1,14));
    g.drawString(i==0?dir+" / REF":(i%2==1?"v53  ":"v54  ")+(i<3?label[j]:"Full"),a+10,b+21);
    g.drawImage(img,a+4,b+28,a+186,b+210,x-r,y-r,x+r,y+r,null);
   }
  }
  g.dispose();ImageIO.write(panel,"png",new File("audit-v54/detail.png"));
 }
}