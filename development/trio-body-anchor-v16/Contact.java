import java.io.*;
import static java.lang.Math.*;
class Contact extends Temple14 {
 static PrintWriter stats;
 static void join(int f)throws Exception{
  if(stats==null){stats=new PrintWriter("contact.csv");stats.println("frame,adjusted,localResidualBefore,localResidualAfter");}
  int[] src=newer.clone();int count=0;
  double before=0,after=0;
  for(int y=147;y<184;y++)for(int x=36;x<264;x++){
   int i=y*300+x;
   if(src[i]==base[i]||!blue(src[i])||ear.get(i)||(bits[i]&16383)!=0)continue;
   double prox=0;
   for(int dy=-3;dy<=5;dy++)for(int dx=-4;dx<=4;dx++){
    int j=i+dy*300+dx;
    if((ear.get(j)||n[j]>=142&&n[j]<=145)&&skin(src[j]))prox=max(prox,1-hypot(dx,dy)/5);
   }
   if(prox<=0)continue;
   int r=0,g=0,b=0,m=0;
   for(int d:new int[]{-301,-300,-299,-1,1,299,300,301}){
    int a=src[i+d];if(!blue(a)||abs(lum(a)-lum(src[i]))>32)continue;
    r+=a>>16&255;g+=a>>8&255;b+=a&255;m++;
   }
   if(m<3)continue;
   int avg=0xff000000|((r+m/2)/m<<16)|((g+m/2)/m<<8)|(b+m/2)/m;
   int c=mix(src[i],avg,.55*smooth(prox));
   double a=abs(lum(src[i])-lum(avg)),z=abs(lum(c)-lum(avg));
   if(c==base[i]||!blue(c)||z>=a)continue;
   newer[i]=c;count++;before+=a;after+=z;
  }
  stats.println(f+","+count+","+before+","+after);stats.flush();
 }
}
