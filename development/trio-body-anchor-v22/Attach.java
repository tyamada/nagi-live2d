import static java.lang.Math.*;
import java.io.*;
class Attach extends Mix {
 static double[] zero;
 static PrintWriter checks;
 static double smooth(double x){x=clamp(x);return x*x*(3-2*x);}
 static double lerp(double a,double b,double w){return a+(b-a)*w;}
 static void bind(String id)throws Exception{
  double[] cur=new double[26];
  for(int i=0;i<2;i++){
   cur[i]=coord("Pelvis",i);
   cur[2+i]=coord("Chest",i);
   cur[4+i]=coord("Collar",i);
   cur[6+i]=coord("Shoulder.R",i);
   cur[8+i]=coord("Shoulder.L",i);
   cur[10+i]=mid(63,i);
   cur[12+i]=(mid(34,i)+mid(35,i))/2;
   cur[14+i]=(mid(48,i)+mid(51,i))/2;
   cur[16+i]=mid(54,i);
   cur[18+i]=mid(18,i);
   cur[20+i]=mid(25,i);
   cur[22+i]=(mid(32,i)+mid(33,i))/2;
  }
  cur[24]=coord("Lumbar",0);
  cur[25]=coord("Lumbar",1);
  if(zero==null){zero=cur.clone();checks=new PrintWriter("bindings.csv");
   checks.println("pose,rawBeltDx,rawBeltDy,beltDx,beltDy,knotDx,knotDy,shoulderRdx,shoulderRdy,shoulderLdx,shoulderLdy,bandRuns,bandContact,collarContact");}
  for(int i=0;i<cur.length;i++)cur[i]-=zero[i];
  for(int a=0;a<2;a++){
   double waist=lerp(cur[a],cur[24+a],id.startsWith("bow-")?.70:0)-cur[10+a];
   double collar=cur[4+a]-cur[14+a],knot=cur[4+a]-cur[16+a];

   double sr=cur[6+a]-cur[18+a],sl=cur[8+a]-cur[20+a];
   for(var p:panels){
    int k=p.k;if(k<18||k>=32&&k<48||k>=55&&k<63)continue;
    for(int i=0;i<p.pos.length;i+=2){
     double y=p.uv[i+1]+p.y,x=p.uv[i]+p.x;
     double diff;
     if(k==63)diff=waist;
     else if(k==48||k==51)diff=collar;
     else if(k>=49)diff=knot;
     else diff=(k<=24?sr:sl)*(1-smooth((y-490)/95));
     p.pos[i+a]+=diff;
    }
   }
  }
  if(id.startsWith("bow-")){
   for(int a=0;a<2;a++)cur[a]=lerp(cur[a],cur[24+a],.70);
  }
  Drape.place(cur);
  if(id.startsWith("bow-")){
   for(int a=0;a<2;a++){
    double err=cur[a]+zero[10+a]-mid(63,a);
    for(var patch:panels)if(patch.k>=55||patch.k>=32&&patch.k<48)
     for(int i=a;i<patch.pos.length;i+=2)
      patch.pos[i]+=err*(patch.k>=55?1:smooth((rest[patch.k][i-a+1]-488)/110));
   }
  }
  checks.print(id+","+(cur[10]-cur[0])+","+(cur[11]-cur[1]));
  for(int[] k:new int[][]{{63,10,0},{54,16,4},{18,18,6},{25,20,8}})
   for(int i=0;i<2;i++)checks.print(","+(mid(k[0],i)-zero[k[1]+i]-cur[k[2]+i]));
 }
 static void check(){
  int runs=0,band=0,collar=0;
  int x=(int)round(mid(63,0));
  long torso=65535L<<32,neck=(1L<<48)|(1L<<51),ribbon=(3L<<49)|(7L<<52);
  for(int y=275;y<=765;y++)for(int u=x-210;u<=x+210;u++){
   int p=y*W+u;long m=masks[p];
   if(m<0){if(u==x&&masks[p-W]>=0)runs++;if((m&torso)!=0)band++;}
   if((m&neck)!=0&&(m&ribbon)!=0)collar++;
  }
  checks.println(","+runs+","+band+","+collar);
 }
}
