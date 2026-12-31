import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
import java.util.*;
class Cheeks extends ShapeStudy{
 public static void main(String[] args)throws Exception{
  var im=ImageIO.read(new File("shape.png"));
  try(var w=new PrintWriter("cheeks.csv")){
   w.println("pose,source,y,width720");
   for(int i=0;i<3;i++)for(int j=0;j<3;j++)for(int y:new int[]{93,98,103}){
    int[] widths=new int[7];
    for(int k=-3;k<=3;k++){
     int x=360*j+185,row=340*i+20+(y-55)*4+k;
     for(int s:new int[]{-1,1}){
      int d=42;while(d<170&&(col(im,x+s*d,row)>>16)>174)d++;
      widths[k+3]+=d;
     }
    }
    Arrays.sort(widths);
    w.println(poses[i]+","+new String[]{"art","v4","v5"}[j]+","+y+","+widths[3]*.25);
   }
  }
 }
}
