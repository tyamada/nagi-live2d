import java.nio.file.*;
import javax.imageio.ImageIO;
class LayerCheck {
 public static void main(String[] args)throws Exception{
  System.out.println("view,rawOutside,maskedOutside,remainingOutside,hiddenSkinCandidates");
  for(String v:"front left45 left90 left135 back right135 right90 right45".split(" ")){
   var dir=Path.of(args[0]);
   var a=ImageIO.read(dir.resolve("projection/"+v+".png").toFile());
   var layer=ImageIO.read(dir.resolve("shirt-layer/"+v+".png").toFile());
   var file=dir.resolve("under-shirt/"+v+".png");
   var under=Files.exists(file)?ImageIO.read(file.toFile()):a;
   int raw=0,hidden=0,gap=0,skin=0;
   for(int y=390;y<610;y++)for(int x=220;x<780;x++){
    int p=a.getRGB(x,y),q=under.getRGB(x,y),r=p>>16&255,g=p>>8&255,b=p&255;
    if((p>>>24)>100 && (q>>>24)==0 && r>175 && g>135 && r-b>20)skin++;
    if((layer.getRGB(x,y)>>>24)>=128)continue;
    if((p>>>24)>185){raw++;if((q>>>24)==0)hidden++;}
    if((q>>>24)>185)gap++;
   }
   System.out.printf("%s,%d,%d,%d,%d%n",v,raw,hidden,gap,skin);
   if(gap!=0||skin!=0||raw!=hidden)throw new AssertionError(v);
  }
 }
}