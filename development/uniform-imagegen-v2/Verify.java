import java.nio.file.*;
import javax.imageio.*;
class Verify extends Check{
 public static void main(String[] args)throws Exception{
 load(args[0]);int n=0;System.setProperty("original","true");
 for(int i=1;i<=3880;i++){
 var p=Path.of("tiles/"+i+".png");if(!Files.exists(p))continue;
 var im=ImageIO.read(p.toFile());
 if(im.getWidth()!=260||im.getHeight()!=352)throw new Exception();
 for(int y=0;y<352;y++)if(ink(im.getRGB(0,y))||ink(im.getRGB(259,y)))throw new Exception("edge"+i);
 if(i%5==1){
 var orig=tile(args[0],i);
 for(int y=120;y<=200;y++)for(int x=0;x<260;x++)if(im.getRGB(x,y+16)!=orig.getRGB(x,y))throw new Exception("hem"+i);}
 n++;}
 System.out.println(n);}
}
