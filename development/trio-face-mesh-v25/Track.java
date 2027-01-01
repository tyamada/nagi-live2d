import java.io.*;
import java.util.*;
import java.nio.file.*;
class Track extends Film {
 public static void main(String[] args)throws Exception{
 bin=new DataInputStream(new BufferedInputStream(new FileInputStream("motion.bin")));
 var p=new ArrayList<Part>();for(String r:Files.readAllLines(Path.of("mesh.csv")))if(!r.startsWith("layer,"))p.add(new Part(r));
 for(int f=0;f<=96;f++){
 double max=0;String id="";
 for(var q:p){q.read(f==0);if(f<1)continue;
 for(int l=0;l<q.pos.length;l+=2){
 double dist=Math.hypot(q.pos[l]-q.last[l],q.pos[l+1]-q.last[l+1]);
 if(dist>max){max=dist;id=q.id+" "+q.op;}
 }}
 if(f>=1)System.out.println(f+","+id.replace(" ",",")+","+max);
 }}}
