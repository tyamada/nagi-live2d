import java.io.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Extract {
 static boolean ink(int c){return ((c>>16&255)+(c>>8&255)+(c&255))<708;}
 static int boundary(int[] a,int i,int n){
 if(i==0||i==n)return i*a.length/n;
 int t=i*a.length/n,r=a.length/n/3,b=t,s=Integer.MAX_VALUE;
 for(int j=t-r;j<=t+r;j++){
 int u=abs(t-j)+200*(a[j]+a[j-1])+20*(a[j+1]+a[j-2]);
 if(u<s){b=j;s=u;}}
 return b;}
 public static void main(String[]args)throws Exception{
 ImageIO.setUseCache(false);new File("art").mkdir();
 try(var out=new PrintWriter("cells.csv")){
 out.println("sheet,row,col,x,y,w,h,top,bottom,left,right,tealX,violetX,blueX,redX,warning");
 for(int k=0;k<31;k++){
 var file=new File("sheets/s"+k+".png");if(!file.exists())continue;
 var im=ImageIO.read(file);int w=im.getWidth(),h=im.getHeight();
 int[] p=im.getRGB(0,0,w,h,null,0,w),ys=new int[h];
 for(int i=0;i<p.length;i++)if(ink(p[i]))ys[i/w]++;
 for(int j=0;j<4;j++){
 int y=boundary(ys,j,4),Y=boundary(ys,j+1,4);int[]xs=new int[w];
 for(int i=y*w;i<Y*w;i++)if(ink(p[i]))xs[i%w]++;
 for(int a=0;a<8;a++){
 int x=boundary(xs,a,8),X=boundary(xs,a+1,8);
 int t=Y,b=y,l=X,r=x;long[]sum=new long[4],count=new long[4];
 for(int v=y;v<Y;v++)for(int u=x;u<X;u++){
 int c=p[v*w+u];if(!ink(c))continue;
 t=min(t,v);b=max(b,v);l=min(l,u);r=max(r,u);
 int R=c>>16&255,G=c>>8&255,B=c&255;
 int band=G-R>42&&G+18>B?0:B-G>28&&R-G>8?1:B-R>52&&B-G>28?2:R-G>65&&G<155?3:-1;
 if(band>=0){count[band]++;sum[band]+=u-x;}}
 int[] m=new int[4];for(int i=0;i<4;i++)m[i]=count[i]<50?-1:(int)(sum[i]/count[i]);
 boolean edge=t<=y||b>=Y-1||l<=x||r>=X-1;
 boolean reverse=a==2?count[0]>count[1]:a==6?count[1]>count[0]:min(m[0],m[1])<0||(m[0]<m[1])!=(a<2||a==7);
 boolean arm=a==2?count[2]>count[3]:a==6?count[3]>count[2]:min(m[2],m[3])<0||(m[2]<m[3])!=(a<2||a==7);
 String note=(edge?"edge ":"")+(reverse?"leg ":"")+(arm?"arm ":"")+((b-t)<.67*h/4?"size":"");
 out.println(k+","+j+","+a+","+x+","+y+","+(X-x)+","+(Y-y)+","+(t-y)+","+(Y-1-b)+","+(l-x)+","+(X-1-r)+","+m[0]+","+m[1]+","+m[2]+","+m[3]+","+note.trim());
 ImageIO.write(im.getSubimage(x,y,X-x,Y-y),"png",new File("art/"+(k*4+j)+"-"+a+".png"));
 }}}}}
}
