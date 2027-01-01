class Bow extends Wardrobe {
 static double b,waist;
 static void configure(String id){
  b=0;
  if(!id.startsWith("bow-")||Math.abs(D)<.999)return;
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
  return new V(x-D*b*(105-25*b)*hip,y,v.z());
 }
}
