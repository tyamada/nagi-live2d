import static java.lang.Math.*;
class Portrait extends Draw {
 static byte[] labels=new byte[W*H];
 static int part;
 static double smooth(double m){m=min(1,max(0,m));return m*m*(3-2*m);}
 static int blend(int c,int d,double x){
  x=min(1,max(0,x));int out=0xff000000;
  for(int i=0;i<24;i+=8)out|=(int)round((c>>i&255)*(1-x)+(d>>i&255)*x)<<i;
  return out;
 }
 static int paint(V v){
  V q=v.sub(p("Head"));double xx=q.dot(hx),x=abs(xx),y=q.dot(hy),z=q.dot(hz);
  part=1;
  if(y>-.55)return 0xffefc4b0;
  double tone=smooth((x-5.1)/4)*.38+.26*smooth((z-1)/3.6)+.13*smooth((-z-7)/3);
  int skin=blend(0xfff9dbcc,0xffd29383,tone);
  if(x>3&&z<0)skin=blend(skin,0xfff99c99,.18*exp(-pow((x-5.25)/2.6,2)-pow((z+2.36)/1.28,2)));
  V eye=p(xx<0?"Eye.R":"Eye.L").sub(p("Head"));
  double u=(x-abs(eye.dot(hx)))/2.65,b=z-eye.dot(hz)-.30*u-.32-.29*(1-blink);
  double h=1-u*u,op=1-blink;
  if(abs(u)<1.16){
   double arc=2.47+.41*(1-pow(u+.08,2))-.28*u-.12*blink;
   if(abs(b-arc)<.066+.098*max(0,h)){part=xx<0?4:5;return 0xff553a40;}
   double w=sqrt(max(0,h)),closed=-.47-.28*h+lid*(.70-.38*u);
   double up=blink*closed+op*(.16+.83*w-.12*u),low=up-op*1.99*w;
   if((h>0||u>1&&u<1.15)&&abs(b-up-.04)<.105+.157*w+.055*u){part=xx<0?2:3;return 0xff271e34;}
   if(h>0&&op>.16&&abs(b-up-.52)<.059*w)return 0xffb57770;
   if(h>0&&b<up&&b>low){
    part=xx<0?2:3;
    double dx=(x-4.11)/1.17,dz=(b-.16)/1.28,r=dx*dx+dz*dz;
    if(r>1)return b>up-.38?0xffc8b6cc:0xfffffcf8;
    if(pow(dx+.38,2)+pow(dz-.22,2)<.044||pow(dx-.46,2)+pow(dz+.45,2)<.023)return 0xffffffff;
    if(r>.84||r<.19)return 0xff413255;
    return blend(0xff42355d,0xffc7aff3,smooth((.45-dz)/1.24));
   }
   if(h>0&&abs(b-low)<.072&&op>.25){part=xx<0?2:3;return 0xff9e7072;}
  }
  if(y<-5&&x<.58&&z<-2.4&&z>-4.25){
   part=6;
   if(hypot(xx+.1,(z+3.03)*.62)<.19)return 0xfffff7eb;
   if(hypot(xx-.12,z+3.64)<.135)return 0xff97665a;
   return blend(skin,0xffe9ae98,.55*smooth((xx+.4)/.6));
  }
  double a=x/(1.38+.60*open),t=1-a*a;
  double lip=z+6.61+.38*open-.11*a*a;
  if(t>0){
   double hi=.87*open*sqrt(t),lo=-1.34*open*sqrt(t);
   if(abs(lip-hi)<.095+.035*t||lip<hi&&lip>lo){
    part=7;
    if(lip>hi-.105||lip>.24*open)return 0xff783f45;
    return lip<lo+.14?0xffbd6e69:0xffee9990;
   }
   if(abs(lip-lo+.5)<.09&&a<.45)return 0xffe6ab99;
  }
  return skin;
 }
}
