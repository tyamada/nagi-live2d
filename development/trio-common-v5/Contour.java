import static java.lang.Math.*;
class Contour extends Draw{
 // Local height, lateral radius, depth radius, frontmost surface.
 static double[][] shape(double jaw){
  double yaw=abs(hy.x()),tilt=max(0,hy.z());
  double openOffset=jaw*(1.48+6.8*taper)+.23*(open-jaw);
  double length=10.66+openOffset-.54*yaw*yaw+.03*tilt;
  double[][] p={
    {-length,0,0,-6.75},
    {-length+.19,.62,.93,-7.38},
    {-length+.78,1.67,2.05,-7.95},
    {-8.8-.78*openOffset,3.61,4.12,-8.47},
    {-7.55-.62*openOffset,5.14+.4*tilt,5.67,-8.83},
    {-6.25-.36*openOffset,6.13+.4*tilt,6.76,-9.04},
    {-4.65-.15*openOffset,6.92+.3*tilt,7.87,-9.18},
    {-3.1,7.55,8.54,-9.38},
    {-1.6,8.49,9.13,-9.52},
    {0,9.62,9.65,-9.65},
    {4,9.91,10.25,-10.05},{7,9.72,10.14,-9.82},{10,9,9.35,-9.01},
    {12.6,7.52,8.1,-7.8},{14.6,5.5,6,-5.82},{15.9,3.1,3.44,-3.34},{16.37,0,0,.1}
  };
  int n=p.length;
  double[][] out=new double[(n-1)*4+1][5];
  for(int i=0;i<out.length;i++){
   int k=min(i/4,n-2);double t=i*.25-k,d=p[k+1][0]-p[k][0];
   double[] a=out[i];a[0]=p[k][0]+t*d;
   for(int j=1;j<=3;j++){
    double v=grad(p,k,j),w=grad(p,k+1,j);
    a[j]=p[k][j]+(p[k+1][j]-p[k][j])*t*t*(3-2*t)+d*t*(1-t)*((1-t)*v-t*w);
   }
   a[4]=a[3]+a[2];a[3]=F;
  }
  return out;
 }
 static double grad(double[][] p,int k,int j){
  int i=max(0,k-1),l=min(k+1,p.length-1);
  if(k!=i&&k!=l&&(p[l][j]-p[k][j])*(p[k][j]-p[i][j])<=0)return 0;
  return (p[l][j]-p[i][j])/(p[l][0]-p[i][0]);
 }
}
