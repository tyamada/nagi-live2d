import java.io.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.*;
import java.util.Arrays;
class Focus extends FacePlate{
 public static void main(String[] args)throws Exception{
  var sheet=new BufferedImage(3*300,3*300,1);
  var g=sheet.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  int col=0;
  for(String v:"right45 right90 left90".split(" ")){
   String id=v.equals("left90")?"turn-072":"turn-024";
   var art=norm(ImageIO.read(new File(args[0]+"/trio-key-art-v6/full/"+id+"-"+v+".png")));
   g.drawImage(art,col,0,300,300,null);
   String p=v+"/"+id;
   if(!v.equals("right45")&&!Arrays.equals(java.nio.file.Files.readAllBytes(java.nio.file.Path.of("../Trio26/"+p+"-bare.png")),java.nio.file.Files.readAllBytes(java.nio.file.Path.of(p+"-bare.png"))))throw new Error(v);
   int top=0,l=760,r=0,row=300;
   for(String base:new String[]{"../Trio26/",""}){
    var a=ImageIO.read(new File(base+p+".png"));
    if(row==300){
     while(top<a.getHeight()){
      int n=0;for(int i=0;i<760;i++)if(Audit.dark(a.getRGB(i,top)))n++;
      if(n>5)break;top++;
     }
     for(int y=top;y<1016&&y-top<Math.max(8,.61*(r-l));y++)
      for(int x=0;x<760;x++)if(Audit.dark(a.getRGB(x,y))){l=Math.min(l,x);r=Math.max(r,x);}
    }
    var tile=(Graphics2D)g.create(col,row,300,300);tile.translate(150,0);tile.scale(240./(r-l),240./(r-l));tile.translate(-(l+r)/2.,-top);tile.drawImage(a,0,0,null);tile.dispose();row+=300;
   }
   col+=300;
  }
  g.dispose();ImageIO.write(sheet,"png",new File("focus.png"));
 }
}
