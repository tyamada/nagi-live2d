import java.io.*;
import java.nio.file.*;
import java.util.*;
class Support{
 public static void main(String[] args)throws Exception{
 int w=592,h=794,n=w*h;
 int[] q=new int[n];byte[] a=new byte[n*3];boolean[] ink=new boolean[n];
 try(var in=new BufferedInputStream(new FileInputStream("old.bgr"));var out=new PrintWriter("support.csv")){
 for(String line:Files.readAllLines(Path.of("project.txt"))){
 if(line.startsWith("pose,")){out.println(line);continue;}
 if(in.readNBytes(a,0,a.length)!=a.length)throw new EOFException();
 for(int i=0;i<n;i++)ink[i]=(a[3*i]&255)+(a[3*i+1]&255)+(a[3*i+2]&255)<707;
 var f=line.split(" ");out.print(f[0]);
 for(int i=1;i<f.length;i+=2){
 int x=(int)Math.round(Double.parseDouble(f[i])),y=(int)Math.round(Double.parseDouble(f[i+1])),best=99999;
 for(int j=Math.max(0,y-20);j<=Math.min(h-1,y+20);j++)for(int k=Math.max(0,x-20);k<=Math.min(w-1,x+20);k++)if(ink[j*w+k])best=Math.min(best,(x-k)*(x-k)+(y-j)*(y-j));
 out.print(","+(best==99999?-1:(int)Math.ceil(Math.sqrt(best))));
 }
 int max=0,next=0;
 for(int i=0;i<n;i++)if(ink[i]){
 ink[i]=false;q[0]=i;int z=1;
 for(int j=0;j<z;j++)for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
 int k=q[j]+dy*w+dx;if(k>=0&&k<n&&ink[k]&&Math.abs(k%w-q[j]%w)<=1){q[z++]=k;ink[k]=false;}
 }
 if(z>max){next=max;max=z;}else next=Math.max(z,next);
 }
 out.println(","+next);
 }
 }}
}
