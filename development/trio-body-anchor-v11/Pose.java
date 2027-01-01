import static java.lang.Math.*;
class Pose {
 // Project only the visible head mesh, keeping both skeletal anchors intact.
 static double gain(double a){return Render.smooth(abs(a)/19);}
 static double shift(double a,double y){
  // Spread the projection over the whole turn, reducing the slope at 8-11 degrees.
  double dx=a>0?10.8*tanh(a/8.4)+7.6*Render.smooth((a-9)/14):0;
  return dx*Render.smooth((y-126)/75)*Render.smooth((340-y)/63);
 }
 static double perspective(double a,double y){
  return 5.9*Render.smooth(a/14.5)*Render.smooth((27-a)/10)*Render.smooth((y-135)/75)*Render.smooth((335-y)/55);
 }
 static void adjust(Render.Part p,int i,int f){
  if(i<139||f==0||f==96)return;
  double a=Render.t[74],g=gain(a),dir=signum(a);
  if(a<0&&i<170)return;
  if(a<0)g*=.76*Render.smooth((-a-13)/13);
  double cx=Render.t[12]+a*.95;
  for(int j=0;j<p.xy.length;j+=2){
   double x=p.xy[j],y=p.xy[j+1],u=0,v=0;
   if(i<=145){u=1;v=3;}
   if(i==170){u=dir*6;v=(y-261)*.13;}
   if(i==171||i==172){v=4-.28*(y-284);u=dir*2;}
   if(i>=173&&i<=187){
    boolean near=p.name.endsWith("R")== (a>0);
    u=(a<0?-4:0)+(x-cx-(p.name.endsWith("R")?-36:36))*(near?.06:-.06);
    v=4-.21*(y-229);
   }
   if(i>=188){v=3-.15*(y-208);u=dir*4;}
   if(a>0){
    double mid=Render.smooth(a/12)*Render.smooth((28-a)/13);
    double peak=Render.smooth((a-16)/11);
    if(i==170){u+=8+(x-cx-12)*.34;v+=.26*(y-261)-1;}
    if(i==189){u+=8+3*peak+.15*(x-cx+40);v-=2;}
    if(i>=170){v+=mid*7;u+=mid*1.5;}
    if(i==171||i==172)u+=peak;
   }
   p.xy[j]+=shift(a,y)+perspective(a,y)+g*u;p.xy[j+1]+=g*v;
  }
 }
}
