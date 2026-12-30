import java.io.*;import javax.imageio.*;import java.nio.file.*;import java.util.*;
class Link{
 public static void main(String[] args)throws Exception{
 var log=new PrintWriter("connect.csv");log.println("id,largestDetachedPx,otherPx");
 int w=1184,h=1586;int[] q=new int[w*h];int[] ds={1,-1,w,-w};
 for(var l:Files.readAllLines(Path.of("front.txt"))){
 String id=l.split(" ")[0];if(!id.matches("(wave|explain|bow)-.*"))continue;
 var im=ImageIO.read(new File("frames/"+id+".png"));var a=im.getRGB(0,0,w,h,null,0,w);int m=0,n=0,sum=0;
 for(int i=0;i<a.length;i++)if(a[i]<0){
 q[0]=i;a[i]=0;int t=1;for(int j=0;j<t;j++)for(int d:ds){int k=q[j]+d;if(k>=0&&k<a.length&&a[k]<0){q[t++]=k;a[k]=0;}}
 sum+=t;if(t>m){n=m;m=t;}else n=Math.max(t,n);
 }
 log.println(id+","+n+","+(sum-m));if(n>50)System.out.println(id+" "+n);
 }log.close();
 }}
