import static java.lang.Math.*;
class Portrait extends Draw {
 // Local heights, half width, anterior and posterior depth in cm.
 static final double[][] rings={
 {-10.02,0,6.82,-6.82},{-9.76,1.31,7.38,-5.1},{-9.12,2.93,7.81,-3.1},
 {-8.1,4.86,8.17,-.5},{-6.9,6.3,8.5,2.3},{-5.6,7.55,8.69,4.65},
 {-4,8.37,8.87,6.8},{-2.3,8.98,9.12,8.14},{0,9.55,9.55,9.65},
 {4,9.91,10.05,10.45},{7,9.72,9.82,10.46},{10,9,9.01,9.69},
 {12.6,7.52,7.8,8.4},{14.6,5.5,5.82,6.18},{15.9,3.1,3.34,3.54},{16.37,0,0,0}};
 static double sq(double x){return x*x;}
 static double bell(double x){return exp(-x*x);}
 static double spline(int i,int k,double t){
  double a=rings[max(0,i-1)][k],b=rings[i][k],c=rings[i+1][k],d=rings[min(i+2,rings.length-1)][k];
  return b+t*.5*(c-a+t*(2*a-5*b+4*c-d+t*(3*(b-c)+d-a)));
 }
 static double jaw(double z){return open*.48*Follow.ease((-z-5)/4.7);}
 static double lip(double z){return (z+6.05+mouthDrop+.31*open)/(.115+1.13*open);}
 static double lift(double y){return rise*Follow.ease((-y+.6)/5.);}
 static V local(double x,double y,double z){
  return p("Head").add(fx.m(x)).add(fy.m(y)).add(hz.m(z+lift(y)*max(0,5-z)));
 }
 static boolean[] onFace=new boolean[W*H];
 static double adjust,turn,sideView,eyeDrop,mouthDrop;
 static V fx,fy;
 static double rise,noseLift,noseOffset;
 static void surface(){
  // Illustration-space correction only. Preserve head, ear and neck joints.
  double yaw=Wardrobe.id.startsWith("turn")?atan2(hx.y(),hx.x()):0;
  adjust=(Wardrobe.id.startsWith("turn")?Follow.ease(abs(yaw)/.36):Wardrobe.id.startsWith("mouth")?Follow.ease(open*4+blink*2):0);
  turn=Follow.ease(abs(yaw)/.545);
  double lateral=hx.x()*D+hx.y()*C;
  double facing=hy.y()*C+hy.x()*D;
  double towards=Follow.ease((-lateral+.1)/.55);
  double da=toRadians(17)*Follow.ease(yaw/.545)*towards*Follow.ease((facing+.1)/.45);
  // Ease the projected cheek towards the camera on the middle crossing.
  boolean sweep=Wardrobe.id.startsWith("turn");
  int frame=Integer.parseInt(Wardrobe.id.split("-")[1]);
  double crossing=sweep?Follow.ease(1-abs(frame-48)/17.):0;
  double diagonal=4*C*C*D*D*Follow.ease(C/.6)*crossing;
  double profile=Follow.ease(yaw/.545)*Follow.ease((-D-.72)/.28);
  da+=toRadians(16)*(-D/.70710678)*diagonal+toRadians(8)*profile;
  // Taper the vertical correction to zero above the brow.
  rise=.18*profile-.162*diagonal;
  // Right profile at the first extreme: raise the lower face with ear falloff.
  double right=Follow.ease(-yaw/.545)*Follow.ease((D-.72)/.28);
  rise+=.213*right; noseLift=1.18*right;
  da+=toRadians(7)*right;
  // Right oblique correction in head space.
  double oblique=Follow.ease(-yaw/.545)*4*C*C*D*D*Follow.ease(D/.6)*Follow.ease(C/.6);
  rise+=.066*oblique; noseOffset=.77*oblique;
  noseLift+=.58*oblique;
  da+=toRadians(9)*oblique;
  fx=hx.m(cos(da)).add(hy.m(sin(da)));fy=hy.m(cos(da)).sub(hx.m(sin(da)));
  sideView=abs(fx.x()*D+fx.y()*C);
  eyeDrop=adjust*(.92*blink-1.04*turn);
  mouthDrop=adjust*(1.18-1.45*turn-.62*open);
  eyeDrop+=.35*diagonal-.22*profile;
  mouthDrop+=.76*diagonal+.38*right;
  eyeDrop-=.51*right;
  mouthDrop+=.16*oblique;
  if(Wardrobe.id.startsWith("mouth")){
   // Start easing the lid before the rapid closure, keep F13 closed.
   if(frame>=6&&frame<=13)blink=Follow.ease((frame-6)/7.);
   adjust=Follow.ease(open*4+blink*2);
   eyeDrop=.92*blink;
   mouthDrop=Follow.ease(open/.21)*(1.18-.62*open);
  }

  java.util.Arrays.fill(onFace,false);java.util.Arrays.fill(earMask,false);
  int N=80;V[] prev=null;
  for(int i=0;i<rings.length-1;i++){
   int steps=i<8?8:2;
   for(int j=0;j<steps+(i==rings.length-2?1:0);j++){
    double t=j/(double)steps,z=spline(i,0,t),w=spline(i,1,t),f=spline(i,2,t),r=spline(i,3,t);
    V[] row=new V[N];
    for(int k=0;k<N;k++){
     double a=k*2*PI/N,x=w*sin(a),y=.5*(r-f-(r+f)*cos(a)),h=z-jaw(z);
     if(cos(a)>0){
      double m=lip(h);
      y-=bell(x/.81)*(1.27*bell((h+3.55-noseLift)/.53)+.48*bell((h+3.08-noseLift)/1.15));
      y-=bell(x/1.56)*(.26*bell((m-1)*(.48+2.1*open))+.24*bell((m+1)*(.48+2.1*open))-.40*open*bell(m));
      y-=.23*bell((abs(x)-5.1)/2.6)*bell((h+3.85)/2.05);
     }
     // Shift only the projected ridge, preserving the actual skull and jaw.
     double ridge=cos(a)>0?noseOffset*bell(x/1.6)*bell((h+3.72-noseLift)/1.05):0;
     row[k]=proj(local(x,y,h).add(new V(C*ridge,-D*ridge,0)));
    }
    if(prev!=null)for(int k=0;k<N;k++){
     int l=(k+1)%N;tri(prev[k],prev[l],row[k],F);tri(row[l],prev[l],row[k],F);
    }
    prev=row;
   }
  }
 }
 static int mix(int a,int b,double t){
  t=max(0,min(1,t));int c=0xff000000;
  for(int i=0;i<=16;i+=8)c|=(int)(((a>>i)&255)*(1-t)+((b>>i)&255)*t+.5)<<i;
  return c;
 }
 static int shade(V q){
  double x=abs(q.dot(fx)),y=q.dot(fy),z=q.dot(hz);
  if(z<5)z=(z-lift(y)*5)/(1-lift(y));
  if(y>-.48)return S;
  double shift=adjust*(.32*sideView+.19);
  double u=(x-4.18-shift)/2.52,dx=abs(u),h=1-u*u;
  if(dx<1.18){
   z+=eyeDrop;
   double brow=2.62+.38*h+.14*u-.28*blink;
   if(dx<1.04&&abs(z-brow)<.076+.081*h)return 0xff564053;
   double e=sqrt(max(h,0)),s=.16*u-.52;
   double high=s+.24*u*u+e*(1.28*(1-blink)-.35*blink);
   double low=high-(1-blink)*2.31*e;
   if((dx<1&&abs(z-high)<.135+.15*e+.085*u)||(u>=.91&&u<1.16&&abs(z-.65*(u-.91))<.18))return 0xff30273d;
   if(h>0&&z>low&&z<high){
    double a=x-4.17-shift,b=z+.44;
    double d=sq(a/1.34)+sq(b/1.49);
    if(d>1)return z>high-.54?0xffd9cfdc:0xfffffaf9;
    if(sq(a+.51)+sq(b-.58)<.075||sq(a-.66)+sq(b+.53)<.029)return 0xfffffaff;
    if(d>.83||d<.155)return 0xff332945;
    return mix(0xff423959,0xffaaa7e2,(.69-b)/1.79);
   }
   if(h>0&&blink<.86){
    if(abs(z-low)<.072+.028*e)return 0xff935f67;
    if(abs(z-high-.63)<.065)return 0xffb98481;
   }
  }
  if(dx<1.18)z-=eyeDrop;
  if(y<-6&&sq((abs(q.dot(fx)-noseOffset*(fx.x()*C-fx.y()*D)))/.20)+sq((z+3.72-noseLift)/.26)<1)return 0xff9b6161;
  double side=Follow.ease((sideView-.72)/.28);
  double m=lip(z),d=sq(x/(1.39+.56*open+side*2.24))+sq(m-.14*x*x/(1+7*open+side*16));
  if(y<-6.6&&d<1.12){
   if(d>.76||open<.105)return 0xff63343a;
   return m<-.12+.11*x*x/(1+side*4)?0xffde898b:m>.60?0xff673340:0xff9d4754;
  }
  double blush=bell((x-5.93)/1.91)*bell((z+2.76)/.84);
  return mix(S,mix(0xfffbded0,0xffe19b93,.42*blush+.17*Follow.ease((x-6.7)/2.5)+.14*Follow.ease((z-2)/4)),Follow.ease((-y-.48)/3));
 }
 static void ear(V e,double side){
  link(e.add(hz.m(-1.4)),e.add(hz.m(1.4)),1.05,1.39,S);
  V base=e.add(hx.m(side*1.03));
  for(int i=0;i<14;i++){
   double a=i*.28-.6,b=a+.28;
   link(base.add(hy.m(.84*cos(a))).add(hz.m(1.5*sin(a))),base.add(hy.m(.84*cos(b))).add(hz.m(1.5*sin(b))),.145,.145,0xffbc7974);
  }
  link(base.add(hy.m(-.42)),base.add(hy.m(.36)).add(hz.m(.62)),.38,.41,0xffdf9a8e);
 }
}
