import java.io.*;import javax.imageio.*;import java.nio.file.*;
class Zoom extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));
 var sheet=blank(960,560);var g=sheet.createGraphics();
 for(int i=0;i<2;i++)for(int j=0;j<2;j++){
 String p="wave-0"+(56+2*i);
 var a=j==0?get(p,v):fit(new File("keys/"+p+"-left45.png"),320);
 g.drawImage(a,i*480,j*280,i*480+480,j*280+280,54,63,114,118,null);}
 ImageIO.write(sheet,"png",new File("zoom.png"));}}
