import static java.lang.Math.*;
class Pose {
 // The source head already contains yaw. One projection for the entire mesh,
 // anchored at the original crown. Never use the motion envelope at zero yaw.
 static double gain(double a){return Render.smooth(abs(a)/19);}
 static double advance(double a){
  return a>0?14*tanh(a/12)+6*sin(toRadians(a))/.5+5*Render.smooth((a-15)/15) : .32*a;
 }
 static double hair(double a,double y){
  if(a<=0)return 0;
  return (10.8*tanh(a/8.4)+7.6*Render.smooth((a-9)/14))*Render.smooth((y-126)/75)*Render.smooth((340-y)/63);
 }
 static double sweep(double a,double y){
  return 5.9*Render.smooth(a/14.5)*Render.smooth((27-a)/10)*Render.smooth((y-135)/75)*Render.smooth((335-y)/55);
 }
 static double fringe(double a,double y){
  return .36*sweep(a,y);
 }
 static void adjust(Render.Part p,int i,int f){project(p,i,true);
  // Let the common lift ease out on the return from the second turn.
  if(i>=170 && f>72){
   double back=3.8*Render.smooth((f-73)/10.)*Render.smooth(abs(Render.t[74])/12.);
   for(int j=1;j<p.xy.length;j+=2)p.xy[j]+=back;
  }}
 static void project(Render.Part p,int i,boolean details){
  double a=Render.t[74];
  if(i<139||abs(a)<1e-7)return;
  double dx=advance(a),g=gain(a);
  for(int j=0;j<p.xy.length;j+=2){
   double x=p.xy[j],y=p.xy[j+1];
   double band=Render.smooth((y-110)/88);
   double u=dx*band,v=0;
   if(i<=145){
    // Pin ear fill to the same ear plane. Recede behind the cheek on the near side.
    u-=sin(toRadians(a))*(a>0?1:2);v+=g*2;
    if(i<=141)v-=10*g*Render.smooth((y-218)/47);
   }
   if(i>=170){
    // One local frame for the eyes, brows, nose and lips. Keep the source expression.
    u=dx+sin(toRadians(a))*(a>0?10:5);
    // Rigid facial group: soften lift during the return to the neutral pose.
    double lift=Render.smooth(abs(a)/12)*(a<0?4.0:3.8);
    v=3.5*g-lift;
    if(details){
     if(i==170)u+=sin(toRadians(a))*18;
     if(i==189&&a>0)u+=g*8;
     if(i>=173&&i<=187)v-=g*.19*(y-230);
     if(i==171||i==172)v-=g*.23*(y-279);
    }
   }
   p.xy[j]+=u;p.xy[j+1]+=v;
  }
 }
}
