import java.io.*;
class Elbow extends Check{
 public static void main(String[]args)throws Exception{
 load(args[0]);
 try(var o=new PrintWriter("elbow.csv")){
 o.println("frame,version,y,left,right,width");
 for(int f=53;f<=55;f++)for(int ver:new int[]{47,10,11}){
 System.setProperty("prior",""+(ver==10));int id=1166+(f-54)*40;
 var a=tile(args[0],ver==47?-(id/5+1):id);
 for(int y=95;y<=110;y++){
 int l=108,r=-1;
 for(int x=80;x<=105;x++)if(ink(a.getRGB(x,y))){l=Math.min(l,x);r=x;}
 if(r>=0)o.println(f+","+ver+","+y+","+l+","+r+","+(r-l+1));
 }
 }} }}
