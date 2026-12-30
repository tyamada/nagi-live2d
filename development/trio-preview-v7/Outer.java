import java.nio.file.*;import java.io.*;import javax.imageio.*;
class Outer{
 public static void main(String[] args)throws Exception{
 try(var o=new PrintWriter("outer.csv")){
 o.println("id,leftCandidate,rightCandidate");
 for(String l:Files.readAllLines(Path.of("front.txt"))){
 String id=l.split(" ")[0];Path p=Path.of("frames/"+id+".png");if(!Files.exists(p))p=Path.of("../TrioPreview3/frames/"+id+".png");
 var a=ImageIO.read(p.toFile());o.print(id);
 for(int s:new int[]{-1,1}){
 int n=0;
 for(int y=385;y<530;y++){
 int edge=0;
 for(int d=85;d<=210;d++){
 int c=a.getRGB(592+s*d,y),g=c>>8&255;
 if(c<0&&g>117&&(c&255)>g+6&&(c>>16&255)>g-9)edge=d;
 }
 if(edge<100)continue;
 for(int d=edge+1;d<=edge+14;d++){
 int c=a.getRGB(592+s*d,y),r=c>>16&255;
 if(c<0&&r>135&&r-(c&255)>28&&r-(c>>8&255)>12)n++;
 }
 }
 o.print(","+n);
 }o.println();
 }
 }
 }}
