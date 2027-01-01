import static java.lang.Math.*;
class Drape extends Attach {
 static void place(double[] delta){
  double bx=mid(63,0)-zero[10],by=mid(63,1)-zero[11];
  double bend=Follow.b;
  double minY=1e9,maxY=-1e9;
  for(int i=0;i<rest[63].length;i+=2){
   double u=rest[63][i]-592;
   double y=rest[63][i+1]+bend*28.5*(2*min(1,u*u/(97*97))-1);
   minY=min(minY,y);maxY=max(maxY,y);
  }
  double center=(minY+maxY)/2-zero[11];
  for(var p:panels){
   int k=p.k;
   if(k<32||k>=48&&k<55)continue;
   double[] base=rest[k];
   for(int i=0;i<base.length;i+=2){
    double u=base[i]-592,v=base[i+1];
    double arc=bend*28.5*(2*min(1,u*u/(97*97))-1)-center;
    if(k>=55){
     double t=smooth((v-638)/250);
     // The same map acts on both sides of every pleat boundary.
     p.pos[i]=base[i]+bx+u*bend*(.026+.038*t)+t*.12*(bx-delta[2]);
     p.pos[i+1]=v+by+arc*(1-t)-bend*12*t;
    }else{
     double atBelt=smooth((v-488)/110);
     double atChest=smooth((v-382)/105);
     double lateral=smooth((abs(u)-58)/68)*(1-smooth((v-417)/90));
     int shoulder=u<0?6:8;
     for(int a=0;a<2;a++){
      double hi=lerp(delta[4+a],delta[2+a],atChest);
      if(a==1)hi=lerp(hi-36*bend*(1-smooth((v-340)/95)),delta[shoulder+1],lateral);
      else hi=lerp(hi,delta[shoulder],lateral);
      p.pos[i+a]=base[i+a]+lerp(hi,a==0?bx+u*bend*.026:by+arc,atBelt);
     }
    }
   }
  }
 }
}
