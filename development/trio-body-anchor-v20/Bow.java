class Bow extends Wardrobe {
 static double b,waist,lead;
 static double offset(double y){return lead*Follow.ease((680-y)/330);}
 static double pulse(double f,double a,double m,double z){
  return Follow.ease((f-a)/(m-a))*Follow.ease((z-f)/(z-m));
 }
 static void configure(String id){
  lead=b=0;
  if(Boolean.getBoolean("nagi.rawBow")||!id.startsWith("bow-")||Math.abs(D)<.999)return;
  int f=Integer.parseInt(id.substring(4));
  // Ease in before the reversal, then limit combined speed against the measured head path.
  double[] release={46,45,43,40,35,29,25,22,20,17,13,7,2,0};
  double rise=f<52?46*Follow.ease((f-40)/12.):release[Math.min(f-52,release.length-1)];
  lead=D*(40*pulse(f,16,28,40)+rise);
  waist=7+4.5*proj(n("waist")).x();
  b=Math.min(1,Math.abs(waist-592)/51.7584316161065);
 }
 static V project(V v,int group){
  if(b==0)return v;
  double y=v.y(),x=v.x();
  double hip=Follow.ease((y-360)/315)*Follow.ease((1300-y)/410);
  if(group==1){
   double t=Follow.ease((y-705)/155);
   y-=b*t*(.19*D*(x-waist)+18);
   x+=b*t*.18*(x-waist);
  }
  return new V(x+offset(y)-D*b*(105-25*b)*hip,y,v.z());
 }
}
