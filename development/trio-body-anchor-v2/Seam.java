import static java.lang.Math.*;
import java.io.*;
import java.awt.image.*;
class Seam extends Mix {
 static PrintWriter audit;
 static double ease(double x){x=clamp(x);return x*x*(3-2*x);}
 static final int D=184;
 static void blur(double[] a,double[] b,int step,int r){
  for(int j=0;j<D;j++){
   int off=step==1?j*D:j;
   double s=0;
   for(int i=-r;i<D;i++){
    if(i+r<D)s+=a[off+(i+r)*step];
    if(i>r)s-=a[off+(i-r-1)*step];
    if(i>=0)b[off+i*step]=s/(2*r+1);
   }
  }
 }
 static int tone(int a,int b,double w){
  int out=0;
  for(int s=0;s<=24;s+=8)out|=(int)round((a>>s&255)*(1-w)+(b>>s&255)*w)<<s;
  return out;
 }
 static void elbow(String side){
  int x=(int)round(coord("Elbow."+side,0)),y=(int)round(coord("Elbow."+side,1));
  double len=hypot(coord("Wrist."+side,0)-x,coord("Wrist."+side,1)-y);
  double[] a=new double[D*D],b=a.clone();
  int[] col=new int[D*D];
  int start=(y-D/2)*W+x-D/2;
  for(int i=0;i<a.length;i++){
   int p=start+i/D*W+i%D;
   col[i]=blend(pixels[2][p],pixels[4][p]);
   a[i]=(col[i]>>>24)/255.;
  }
  for(int r:new int[]{6,6,5}){blur(a,b,1,r);blur(b,a,D,r);}
  int ink=side.equals("R")?0xff31446b:0xff663c46;
  int fill=side.equals("R")?0xff80abe2:0xffe99e91;
  for(int v=-64;v<=64;v++)for(int u=-64;u<=64;u++){
   int p=(y+v)*W+x+u,i=(v+D/2)*D+u+D/2;
   double w=ease((63-hypot(u,v))/18)*ease((len-20-hypot(u,v))/16);
   if(w<=0||a[i]<.01&&col[i]==0||a[i]>.985)continue;
   double dist=(a[i]-.46)*16;
   int base=fill;
   if(a[i]>.64&&col[i]>>>24>200)base=col[i];
   int paint=tone(ink,base,ease((dist-1.0)/1.35));
   int alpha=(int)round(255*ease((dist+.85)/1.7));
   int orig=col[i],out=tone((orig>>>24)==0?paint&0xffffff:orig,(paint&0xffffff)|(alpha<<24),w);
   if(pixels[4][p]!=0||hypot(u,v)<42){pixels[4][p]=out;pixels[2][p]=0;}
   else pixels[2][p]=out;
  }
 }
 static void wrist(int[] hand,int[] suit,String side){
  double x=coord("Wrist."+side,0),y=coord("Wrist."+side,1);
  double dx=x-coord("Elbow."+side,0),dy=y-coord("Elbow."+side,1),len=hypot(dx,dy);
  dx/=len;dy/=len;
  for(int v=(int)y-42;v<=y+42;v++)for(int u=(int)x-42;u<=x+42;u++){
   int p=u+v*W,n=Render.owner[p]-1;

   double a=(u-x)*dx+(v-y)*dy,b=(u-x)*dy-(v-y)*dx;
   if(abs(b)>34||a>22)continue;
   double t=a+7-.005*b*b;
   if(t>0&&abs(b)<14&&hand[p]>>>24<128){
    for(int step=1;step<=12;step++){
     int near=p+(int)round(dx*step)+(int)round(dy*step)*W;
     if(hand[near]>>>24>220){hand[p]=hand[near];break;}
    }
   }
   if(hand[p]==0||a>6)continue;
   if(a<-12&&(n==72||n==73)){hand[p]=0;continue;}
   if(suit[p]>>>24<128)continue;
   if(n==72||n==73||n==76||n==17||n==18||n==78||n==79){

    if(t<-.8)hand[p]=0;
    else if(t<2)hand[p]=tone(0xff513142,hand[p],ease((t-.15)/1.85));
   }
  }

  // Round the two corners of the hand at the cuff without touching the fingers.
  double[] mask=new double[D*D],tmp=mask.clone();
  int center=(int)round(y)*W+(int)round(x);
  for(int j=-40;j<=40;j++)for(int i=-40;i<=40;i++)
   mask[(D/2+j)*D+i+D/2]=(hand[center+j*W+i]>>>24)/255.;
  for(int r:new int[]{3,3}){blur(mask,tmp,1,r);blur(tmp,mask,D,r);}
  for(int j=-29;j<=29;j++)for(int i=-29;i<=29;i++){
   int p=center+j*W+i;
   double weight=ease((30-hypot(i,j))/6)*ease((17-i*dx-j*dy)/6);
   if(weight<=0||suit[p]>=0)continue;
   double a=mask[(D/2+j)*D+i+D/2];
   if(a<.01||a>.99)continue;
   double d=(a-.48)*7;
   int src=hand[p],color=src<0?src:0xffecc0aa;
   int val=tone(0xff513142,color,ease((d-.38)/1.35));
   int out=(val&0xffffff)|((int)round(255*ease((d+.68)/1.36))<<24);
   hand[p]=tone(src==0?val&0xffffff:src,out,weight);
  }
 }
}
