import java.awt.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Panel extends Trace{
 public static void main(String[] args)throws Exception{
 var d=Path.of(args[0]);var h=d.resolve("component-imagegen-v1");var b=d.resolve("base-body-v1/imagegen-keys-v1");var body=Files.readAllLines(b.resolve("manifest.csv"));var hair=Files.readAllLines(Path.of("manifest.csv"));
 for(int i=0;i<97;i++){
 String name=body.get(i*8+1).split(",")[0];if(!java.util.List.of(args).contains(name))continue;
 var page=blank(8*202,5*184);var g=page.createGraphics();
 for(int j=0;j<8;j++)for(int k=-1;k<4;k++){
 int n=i*8+j;var r=body.get(n+1).split(",",-1);
 var p=k<0?b.resolve(r[2]):resolve(d,hair.get(n*4+k+1).split(",")[4]).toPath();
 var im=fit(p.toFile(),320);int x=202*j,y=(k+1)*184;
 g.setClip(x,y,201,182);g.drawImage(im,x-29,y+13,null);g.setColor(Color.GRAY);g.drawString((j==0?name:r[1]),x+2,y+12);
 }g.dispose();ImageIO.write(page,"png",new java.io.File(name+".png"));
 }
 }}
