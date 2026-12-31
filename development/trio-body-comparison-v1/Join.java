import java.io.*;import java.nio.file.*;import java.util.*;
class Join{
 public static void main(String[]args)throws Exception{
 var rows=Files.readAllLines(Path.of("projection.csv"));int w=1184,h=1586,n=w*h;var raw=new byte[n*3];var q=new int[n];var seen=new int[n];var in=new BufferedInputStream(System.in);
 try(var out=new PrintWriter("contact.csv")){
 out.println("pose,connected,missing");
 for(int i=0;i<511;i++){
 if(in.readNBytes(raw,0,raw.length)!=raw.length)throw new Error();
 var nodes=new int[19];var names=new String[19];String id="";
 for(int j=0;j<19;j++){var a=rows.get(i*19+j).split(",");id=a[0];names[j]=a[1];nodes[j]=(int)Math.round(Double.parseDouble(a[2]))+w*(int)Math.round(Double.parseDouble(a[3]));}
 int[] ds={1,-1,w,-w};int r=1;q[0]=nodes[0];seen[q[0]]=i+1;
 for(int l=0;l<r;l++)for(int d:ds){int k=q[l]+d;if(k<0||k>=n||seen[k]==i+1)continue;
 if((raw[k*3]&255)+(raw[k*3+1]&255)+(raw[k*3+2]&255)<705){seen[k]=i+1;q[r++]=k;}}
 int count=0;String why="";
 for(int j=0;j<19;j++)if(seen[nodes[j]]==i+1)count++;else why+=names[j]+" ";
 out.println(id+","+count+","+why.trim());
 }}}
}
