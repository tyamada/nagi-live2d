import java.nio.file.*;import javax.imageio.*;import java.io.*;
class Sources extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));
 for(int y:new int[]{0,150}){var a=blank(1200,1360);var g=a.createGraphics();int i=0;
 for(int f=56;f<=63;f++){String p="wave-0"+f;int j=0;
 for(String v:"left45 front right45".split(" ")){
 for(int h=0;h<2;h++){
 var b=h==0?get(p,v):fit(root.resolve("../../trio-key-art-v6/"+(j==1?"anchors/"+p:"full/"+p+"-"+v)+".png").toFile(),0);
 int x=j*200+h*600;g.drawImage(b,x,i*170,x+200,i*170+170,30,y,230,y+170,null);}j++;}i++;}
 ImageIO.write(a,"png",new File(y==0?"upper.png":"ref.png"));}}}
