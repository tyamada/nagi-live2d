import static java.lang.Math.*;

final class Response extends Hair {
 static double[][][] idle = new double[24][17][2];
 static double x0, y0, head, hair;
 static boolean calibrated, affected, deform;
 static void apply(String id){
  if(!calibrated){
   if(!id.equals("wave-000"))throw new IllegalStateException();
   x0=dx;y0=dy;
   for(int i=0;i<24;i++)for(int j=0;j<17;j++)idle[i][j]=move[i][j].clone();
   calibrated=true;
  }
  head=hypot(dx-x0,dy-y0);
  affected=id.startsWith("wave-")||id.startsWith("explain-")||id.startsWith("mouth-");
  hair=0;
  for(int i=0;i<24;i++)for(int j=0;j<17;j++){
   double[] a=move[i][j],b=idle[i][j];
   hair=max(hair,hypot(a[0]-b[0],a[1]-b[1]));
   // Front and rear were drawn from the original paths at rest.
   if(affected&&(view==0||view==4)){a[0]-=b[0];a[1]-=b[1];}
  }
  deform=head>1e-4||hair>1e-4||abs(yaw)+abs(pitch)>1e-4;
 }
 static boolean originalPath(){
  if(!affected)return !pose.startsWith("turn")&&!pose.startsWith("bow")&&abs(dx)+abs(dy)<.0001;
  // Other views have a nonzero bind transform even at rest.
  return !deform&&(view==0||view==4);
 }
 static double[] filtered(String id){
  String[] pair=id.split("-");String m=pair[0];int f=Integer.parseInt(pair[1]);
  if(!(m.equals("wave")||m.equals("explain")||m.equals("mouth")))return Update.get(id);
  int end=Update.trends.get(m).lastKey();
  double[] a=new double[17];
  int radius=m.equals("mouth")?4:2;
  for(int d=-radius;d<=radius;d++){
   double[] u=Update.get(m+"-"+max(0,min(end,f+d)));
   double w=(radius+1-abs(d))/pow(radius+1,2);
   for(int j=0;j<12;j++)a[j]+=w*u[j];
  }
  double ease=smooth(min(f,end-f)/4.);
  for(int j=0;j<12;j++)a[j]*=ease;
  return a;
 }
}
