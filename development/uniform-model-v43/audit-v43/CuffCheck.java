import javax.imageio.ImageIO;
import java.io.File;
class CuffCheck {
 public static void main(String[] args)throws Exception {
  System.out.println("layer,x0,y0,x1,y1,changed");
  for(String name:new String[]{"shirt-layer/right45","projection/right45","art/right45/shirt","art/right45/skirt","art/right45/socks","art/right45/shoes","waist/right45"}){
   var a=ImageIO.read(new File("../uniform-model-v42/"+name+".png"));
   var b=ImageIO.read(new File(name+".png"));
   int l=992,r=0,t=1586,d=0,n=0;
   for(int y=0;y<1586;y++)for(int x=0;x<992;x++)if(a.getRGB(x,y)!=b.getRGB(x,y)){
    l=Math.min(l,x);r=Math.max(r,x);t=Math.min(t,y);d=Math.max(d,y);n++;
   }
   System.out.printf("%s,%d,%d,%d,%d,%d%n",name,l,t,r,d,n);
  }
 }
}