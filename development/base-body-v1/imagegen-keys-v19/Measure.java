import java.io.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Measure extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));
 var current=Files.readAllLines(Path.of("manifest.csv"));
 try(var out=new PrintWriter("landmarks.csv")){
 out.println("pose,version,kneeX,kneeY,thighWidth180,thighWidth195,thighWidth205,calfWidth245,ankleWidth285");
 for(String p:"wave-013 wave-026 wave-031 wave-032 wave-033 wave-034 wave-035 explain-013 explain-014 explain-015 explain-016 explain-017".split(" ")){
 var r=current.stream().filter(l->l.startsWith(p+",right90,")).findFirst().get().split(",");
 for(int v=18;v<=19;v++){
 var a=v==18?get(p,"right90"):fit(resolve(args[0],r[2]),320);
 int sx=0,sy=0,n=0;
 for(int y=202;y<=229;y++){int[] e=edges(a,y);
 for(int x=e[0]+4;x<=e[1]-4;x++){
 int col=a.getRGB(x,y);if(min(col>>16&255,min(col>>8&255,col&255))>=210){sx+=x-130;sy+=y;n++;}}}
 if(n<4)throw new IOException(p);
 out.printf("%s,%d,%.1f,%.1f",p,v,1.*sx/n,1.*sy/n);
 for(int y:new int[]{180,195,205,245,285}){int[] e=edges(a,y);out.print(","+(e[1]-e[0]+1));}
 out.println();}}}}}
