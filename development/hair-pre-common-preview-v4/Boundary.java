import java.io.*;
import javax.imageio.*;
class Boundary{
 static int[] read(String folder,int i)throws Exception{
  var p=ImageIO.read(new File(folder+String.format("/bow-%03d.png",i)));
  return p.getRGB(0,0,700,540,null,0,700);
 }
 static int diff(int[] a,int[] b){
  int count=0;for(int i=0;i<a.length;i++)if(a[i]!=b[i])count++;
  return count;
 }
 static int holes(int[] a){
  boolean[] seen=new boolean[a.length];int[] q=new int[a.length];int holes=0;
  int[] dirs={-700,700,-1,1};
  for(int j=0;j<a.length;j++)if(!seen[j]&&(a[j]>>>24)<128){
   int n=1;seen[j]=true;q[0]=j;boolean edge=false;
   for(int h=0;h<n;h++){
    int i=q[h];if(i<700||i>=a.length-700||i%700==0||i%700==699){edge=true;continue;}
    for(int d:dirs){int k=i+d;if(!seen[k]&&(a[k]>>>24)<128){q[n++]=k;seen[k]=true;}}
   }
   if(!edge)holes+=n;
  }
  return holes;
 }
 public static void main(String[] args)throws Exception{
 try(var o=new PrintWriter("boundary.csv")){
  o.println("frame,v3patch,v4patch,diff,v3enclosed,v4enclosed");
  for(int i=0;i<=80;i++){
   int[] x=read("old",i),y=read("right90",i),z=read("clean",i);
   o.printf("%d,%d,%d,%d,%d,%d%n",i,diff(x,z),diff(y,z),diff(x,y),holes(x),holes(y));
  }
 }
 }
}
