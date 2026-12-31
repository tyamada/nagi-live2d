import java.awt.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Compare extends Trace{
 public static void main(String[] args)throws Exception{
 var h=Path.of(args[0],"component-imagegen-v1");var hair=Files.readAllLines(h.resolve("hair/manifest.csv"));
 String[][] pairs={{"wave-029","wave-030","back","long"},{"wave-037","wave-038","back","long"},{"explain-022","explain-023","back","long"},{"wave-050","wave-051","right90","short"},{"explain-034","explain-035","right45","back"},{"wave-033","wave-034","back","back"},{"wave-041","wave-042","back","fringe"},{"wave-029","wave-030","left135","short"}};
 var page=blank(4*252,2*194);var g=page.createGraphics();
 for(int i=0;i<pairs.length;i++)for(int k=0;k<2;k++){
 var z=pairs[i];for(String l:hair)if(l.startsWith("hair,"+z[3]+","+z[k]+","+z[2]+",")){
 var im=fit(h.resolve(l.split(",")[4]).toFile(),320);int x=(i%4)*252+k*123,y=i/4*194;
 g.setClip(x,y,122,192);g.drawImage(im,x-center(im)+61,y+26,null);g.setColor(Color.DARK_GRAY);g.drawString(z[k],x+2,y+11);g.drawString(z[2]+" "+z[3],x+2,y+24);
 }}
 g.dispose();ImageIO.write(page,"png",new java.io.File("pairs.png"));
 }}
