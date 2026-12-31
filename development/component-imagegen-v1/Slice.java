import java.io.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.util.*;
import static java.lang.Math.*;
class Slice{
 static boolean ink(int c){return ((c>>16&255)+(c>>8&255)+(c&255))<698;}
 static int[] split(int[] mass,int n){
  int len=mass.length;int[] cuts=new int[n+1];cuts[n]=len;
  ArrayList<int[]> runs=new ArrayList<>();
  for(int i=0;i<len;){if(mass[i]<2){i++;continue;}int j=i;while(j<len&&mass[j]>=2)j++;
   if(j-i>len/n*.12)runs.add(new int[]{i,j});i=j;}
  for(int a=1;a<n;a++){
   int t=len*a/n;
   if(runs.size()==n)t=(runs.get(a-1)[1]+runs.get(a)[0])/2;
   int radius=len/n*43/100,score=Integer.MAX_VALUE;
   for(int j=max(cuts[a-1]+len/n/3,t-radius);j<min(len-2,t+radius);j++){
    int cost=abs(j-t)+1000*(mass[j-1]+mass[j])+55*(mass[j-2]+mass[j+1]);
    if(cost<score){cuts[a]=j;score=cost;}}
  }return cuts;}
 static void work(File dir,String name,int rows,int cols)throws Exception{
  File f=new File(dir,name+".png");if(!f.isFile())return;
  File dst=new File(dir,"tiles/"+name);dst.mkdirs();File log=new File(dst,"cells.csv");
  if(log.isFile()&&log.lastModified()>max(f.lastModified(),new File("Slice.java").lastModified())&&dst.list().length>=1+rows*cols)return;
  var im=ImageIO.read(f);int w=im.getWidth(),h=im.getHeight();
  int[] p=im.getRGB(0,0,w,h,null,0,w),ys=new int[h];
  for(int i=0;i<p.length;i++)if(ink(p[i]))ys[i/w]++;
  int[] cuts=split(ys,rows);
  try(var out=new PrintWriter(log)){
   out.println("row,col,x,y,w,h,top,bottom,left,right,pixels,legCheck,edge");
   for(int j=0;j<rows;j++){
    int y=cuts[j],Y=cuts[j+1];int[]xs=new int[w];
    for(int i=y*w;i<Y*w;i++)if(ink(p[i]))xs[i%w]++;
    int[] xx=split(xs,cols);
    // Separate overlapping horizontal extents of hands and neighbouring figures.
    ArrayList<int[]> regions=new ArrayList<>();int[] owner=new int[(Y-y)*w];
    boolean[] marked=new boolean[(Y-y)*w];int[] q=new int[marked.length];
    for(int z=0;z<marked.length;z++)if(!marked[z]&&ink(p[z+y*w])){
     int nn=1;q[0]=z;marked[z]=true;int x0=w,x1=0,y0=Y-y,y1=0;
     for(int z0=0;z0<nn;z0++){
      int k=q[z0],u=k%w,v=k/w;x0=min(x0,u);x1=max(x1,u);y0=min(y0,v);y1=max(y1,v);
      for(int step:new int[]{1,-1,w,-w,w-1,w+1,-w-1,1-w}){
       int nb=k+step;
       if(nb>=0&&nb<marked.length&&!marked[nb]&&abs(nb%w-u)<=1&&ink(p[nb+y*w])){q[nn++]=nb;marked[nb]=true;}
      }}
     if(nn>600&&y1-y0>(Y-y)*.55){regions.add(new int[]{x0,x1,z+1});for(int h0=0;h0<nn;h0++)owner[q[h0]]=z+1;}
    }
    regions.sort(Comparator.comparingInt(e->e[0]+e[1]));
    for(int a=0;a<cols;a++){
     int x=xx[a],X=xx[a+1];
     if(regions.size()==cols){
      x=max(0,min(x,regions.get(a)[0]-2));X=min(w,max(X,regions.get(a)[1]+3));
     }
     int t=Y,b=y,l=X,r=x,n=0,te=0,vi=0;double tx=0,vx=0;
     for(int v=y;v<Y;v++)for(int u=x;u<X;u++){
      int c=p[v*w+u];if(!ink(c))continue;
      n++;t=min(t,v);b=max(b,v);l=min(l,u);r=max(r,u);
      if((v-y)*100<(Y-y)*54||(v-y)*100>(Y-y)*69)continue;
      int R=c>>16&255,G=c>>8&255,B=c&255;
      if(G-R>42&&G+18>B){te++;tx+=u;}
      if(B-G>28&&R-G>8){vi++;vx+=u;}
     }
     int angle=name.startsWith("arm")?3:name.startsWith("fix")?(Integer.parseInt(name.substring(3))<4?3:Integer.parseInt(name.substring(3))<7?4:6):rows==2?3+j:rows==1?(name.startsWith("rear")?5:0):a;
     String check=angle==2||angle==6?(te+vi<32?"hidden":(te>vi)==(angle==6)?"":"side"):min(te,vi)<30?"hidden":(tx/te<vx/vi)==(angle<2||angle==7)?"":"order";
     String note=n<500||b-t<h*.62/rows?"size":t<=y||b>=Y-1||l<=x||r>=X-1?"edge":"";
     out.println(j+","+a+","+x+","+y+","+(X-x)+","+(Y-y)+","+(t-y)+","+(Y-1-b)+","+(l-x)+","+(X-1-r)+","+n+","+check+","+note);
     if(note.equals("edge")&&regions.size()==cols){
      int id=regions.get(a)[2];StringBuilder points=new StringBuilder(),other=new StringBuilder();
      for(int v=0;v<Y-y;v+=2){
       int left=0,right=X-x;
       for(int u=x;u<X;u++){
        int idx=owner[w*v+u];
        if(idx==0||idx==id)continue;
        if(u<(x+X)/2)left=max(left,u-x+1);else right=min(right,u-x);
       }
       points.append(left+","+v+" ");other.insert(0,right+","+v+" ");
      }
      try(var csv=new PrintWriter(new File(dst,j+"-"+a+".clip"))){csv.println(points.toString()+other);}
     }
     ImageIO.write(im.getSubimage(x,y,X-x,Y-y),"png",new File(dst,j+"-"+a+".png"));
    }}}
 }
 public static void main(String[]args)throws Exception{
  ImageIO.setUseCache(false);
  for(String group:args){File d=new File(group);String[] parts=(group.equals("hair")?"fringe short long back":"shirt skirt ribbon socks shoes").split(" ");
   if(group.equals("hair"))for(int k=0;k<12;k++)work(d,"fix"+k,4,8);
   if(group.equals("hair"))for(int k=0;k<3;k++)work(d,"arm"+k,4,8);
   work(d,"pair",2,parts.length);work(d,"front",1,parts.length);work(d,"rearFix",1,parts.length);work(d,"idle",parts.length,8);
   for(String part:parts)for(int i=0;i<24;i++){work(d,part+i,4,8);work(d,part+i+"wide",4,8);}
  }
 }
}
