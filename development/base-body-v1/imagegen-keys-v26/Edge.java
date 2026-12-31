import java.io.*;
import java.nio.file.*;
class Edge extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));var current=Files.readAllLines(Path.of("manifest.csv"));
 log=new PrintWriter(OutputStream.nullOutputStream());
 try(var o=new PrintWriter("arm.csv")){
 o.println("pose,version,boundarySamples,contrast");
 for(String p:"wave-013 wave-026 wave-031 wave-032 wave-033 wave-034 wave-035 explain-014 explain-015 explain-016".split(" ")){
 var r=current.stream().filter(l->l.startsWith(p+",right90,")).findFirst().get().split(",");
 for(int v=25;v<=26;v++){
 var a=v==25?get(p,"right90"):fit(resolve(args[0],r[2]),320);var m=measure(a);double total=0;int n=0;
 for(int y=86;y<171;y++)for(int x=83;x<190;x++)if(m[y*W+x]==2)
 for(int d:new int[]{1,-1,W,-W}){
 int u=y*W+x+d;if(m[u]==2)continue;
 int c=a.getRGB(x,y),b=a.getRGB(u%W,u/W);
 int diff=(c>>8&255)-(b>>8&255);if(diff>15){total+=diff;n++;}}
 o.printf("%s,%d,%d,%.2f%n",p,v,n,total/n);}}}}}
