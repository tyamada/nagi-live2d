import javax.imageio.ImageIO;
import java.io.*;
class Locks{
 public static void main(String[] args)throws Exception{
 try(var out=new PrintWriter("locks.csv")){
 out.println("version,view,y,groups,gapPx");
 for(int v:new int[]{2,3})for(String side:new String[]{"left90","right90"}){
 var im=ImageIO.read(new File((v==2?args[0]+"/hair-bow-imagegen-v2/":"")+"art/F40-"+side+".png"));
 boolean left=side.startsWith("left");
 for(int y=131;y<=175;y++){
 int count=0,gap=0,last=-1;
 for(int i=left?91:232;i<=(left?132:262);i++){
 int c=im.getRGB(i,y),r=c>>16&255,b=c&255;
 if(r<135&&b>r+6){
 if(last<0||i>last+1){count++;if(last>=0)gap=i-last-1;}last=i;
 }}
 out.println(v+","+side+","+y+","+count+","+gap);
 }
 }}}
}
