import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

class Hair {
 static final String[] names={"front","left45","left90","left135","back","right135","right90","right45"};
 static final String[] modes={"fringe","short","long","back","full"};
 static final String[] colors={
 "086D81","15A9A1","4FD2BD","39B6DD","176EAA","49C795",
 "CF5339","F3982E","FFBD44","E97658",
 "5245BD","9084EA","5565DD","A058C7",
 "AD3B6D","F47DA3","AD427F","DB5980","813569","D84F98","F495AB","B93C59","EF657A","9C3B91"};
 static final int W=992,H=1586;
 static int view,q,mode,flip;
 static Graphics2D g;
 static PrintWriter locks;
 static boolean ink;
 static int highlight(int level){
  if(!ink||q!=2||!pose.startsWith("turn"))return level;
  return (int)round(level*(1-.46*smooth(abs(yaw)/.19)));
 }
 static Color color(int i){if(ink){int l=new int[]{2,6,-2,4,-4,0}[i%6];return new Color(64+l,64+l,94+l);}return new Color(Integer.parseInt(colors[i],16));}
 static String id(int i){return i<6?"F"+(i+1):i<10?"S"+(i-5):i<14?"L"+(i-9):"B"+(i-13);}
 static void quality(Graphics2D c){
  c.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  c.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
  c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 }
 static Color tint(Color c,double a){return new Color((int)(c.getRed()*(1-abs(a))+max(0,a)*255),(int)(c.getGreen()*(1-abs(a))+max(0,a)*255),(int)(c.getBlue()*(1-abs(a))+max(0,a)*255));}
 static void line(double w, Color c){g.setColor(c);g.setStroke(new BasicStroke((float)w,1,1));}
 // A lock is bounded by two independently drawn cubic curves from root to tip.
 // Scalp offsets are tied to the wearer. X right on front view, Z toward the viewer.
 static double rootX(int i){
  double a=view*PI/4;
  double x=new double[]{-14,-8,-4,1,7,13,-19,-15,19,15,-23,-17,23,17,-20,-15,-10,-6,-2,2,6,10,15,20}[i];
  double z=new double[]{12,20,23,24,20,12,9,13,9,13,3,6,3,6,-3,-7,-10,-12,-13,-13,-12,-10,-7,-3}[i];
  return flip*(x*cos(a)-z*sin(a));
 }
 static void strand(int i,double x,double y,double ax,double ay,double bx,double by,double tx,double ty,double cx,double cy,double dx,double dy){
  current=i;
  x=rootX(i);
  Temple.bind(i,y,ty);
  if(Temple.fit!=null){
   double w=Temple.fit[2]*.5;
   double a=(ax-dx)*w,b=(bx-cx)*w;
   ax+=a;dx-=a;bx+=b;cx-=b;
  }
  var path=new Path2D.Double();path.moveTo(x,y);
  if(q==1 && flip<0 && i==2){
   // Add a smooth offset between t=.25 and .75. Preserve the endpoint tangents.
   var curve=new CubicCurve2D.Double(x,y,ax,ay,bx,by,tx,ty);
   var halves=new CubicCurve2D.Double[]{new CubicCurve2D.Double(),new CubicCurve2D.Double()};
   curve.subdivide(halves[0],halves[1]);
   for(int j=0;j<2;j++){
    var l=new CubicCurve2D.Double();var r=new CubicCurve2D.Double();
    halves[j].subdivide(l,r);
    double dl=j==0?3.55:0,dr=j==1?3.55:0;
    path.curveTo(l.ctrlx1+dr,l.ctrly1,l.ctrlx2,l.ctrly2,l.x2,l.y2);
    path.curveTo(r.ctrlx1,r.ctrly1,r.ctrlx2+dl,r.ctrly2,r.x2+dl,r.y2);
   }
  }else path.curveTo(ax,ay,bx,by,tx,ty);
  path.curveTo(cx,cy,dx,dy,x,y);path.closePath();
  if(false)locks.printf(Locale.ROOT,"%s,%s,#%s,%.1f,%.1f,%.1f,%.1f%n",names[view],id(i),colors[i],496+x*flip,y,496+tx*flip,ty);
  Color c=color(i);
  var keep=g.getClip();
  g.setPaint(new GradientPaint(0,(float)(y+dy),tint(c,-.23),0,(float)(ty*.7+y*.3+dy),c));g.fill(bend(path));
  g.clip(bend(path));
  var shadow=new Path2D.Double();shadow.moveTo(x,y);
  shadow.curveTo(ax,ay,bx,by,tx,ty);shadow.curveTo(cx*.25+bx*.75,cy*.25+by*.75,dx*.27+ax*.73,dy*.27+ay*.73,x,y);
  g.setColor(new Color(31,19,67,53));g.fill(bend(shadow));
  var glint=new Path2D.Double();glint.moveTo(x,y);
  glint.curveTo(ax*.35+dx*.65,ay*.35+dy*.65,bx*.35+cx*.65,by*.35+cy*.65,tx,ty);
  glint.curveTo(bx*.46+cx*.54,by*.46+cy*.54,ax*.52+dx*.48,ay*.52+dy*.48,x,y);
  g.setColor(new Color(255,255,255,ink?highlight(18):45));g.fill(bend(glint));
  if(y<145){
   var shine=new Path2D.Double();shine.moveTo(-126,119);shine.quadTo(0,170,126,115);shine.lineTo(125,125);shine.quadTo(35,163,3,155);shine.lineTo(-3,151);shine.quadTo(-57,160,-126,128);shine.closePath();
   g.setColor(new Color(255,255,255,ink?highlight(22):60));g.fill(bend(shine));
  }
  g.setClip(keep);line(1.45,new Color(36,31,68,230));g.draw(bend(path));capture(path);
 }
 static void fringe(){
  strand(0,0,83,-64,68,-105,138,-78,222,-42,175,-25,129);
  strand(5,0,82,62,q==4?76:65,108,146,78,218,56,158,30,131);
  strand(1,-1,89,-46,77,-84,164,-64,232,-49,194,-17,177);
  strand(4,0,89,52,80,80,170,56,197,49,155,14,153);
  strand(2,-1,91,-32,103,-14,197,-56,222,-20,209,6,161);
  strand(3,-3,79,34,86,40,212,-14,239,6,207,-26,119);
 }
 static void side(int s){
  int i=s<0?6:8;
  strand(i,0,84,s*94,84,s*86,194,s*72,273,s*54,211,s*73,157);
  strand(i+1,s*4,94,s*72,112,s*59,226,s*47,262,s*87,235,s*87,102);
 }
 // Translate both sides and shading together over the chest bend.
 static void chestArc(Path2D.Double p,double edge,boolean fine,double x0,double y0,double x1,double y1,double x2,double y2,double x3,double y3){
  double x=x0,y=y0,dx=3*(x1-x0),dy=3*(y1-y0);
  int n=16;
  for(int i=1;i<=n;i++){
   double t=(double)i/n,u=1-t;
   double X=u*u*u*x0+3*u*t*(u*x1+t*x2)+t*t*t*x3,Y=u*u*u*y0+3*u*t*(u*y1+t*y2)+t*t*t*y3;
   double U=3*(u*u*(x1-x0)+2*u*t*(x2-x1)+t*t*(x3-x2)),V=3*(u*u*(y1-y0)+2*u*t*(y2-y1)+t*t*(y3-y2));
   if(Math.min(y0,y3)<527){
   if(fine){
    double d=(Y-526.6)/2.4;
    if(abs(d)<1){X+=1.85*pow(1-d*d,3);U-=1.85*6*d*pow(1-d*d,2)*V/2.4;}
   }
   double k=(Y-(fine?525.9:526.2))/1.75;
   double local=fine?(edge<0?4.66:4.9):edge>0?6.14:4.65; if(abs(k)<1){X+=local*pow(1-k*k,3);U-=local*6*k*pow(1-k*k,2)*V/1.75;}
   double z=(Y-(fine&&edge<0?518:518.25))/1.95; double pull=fine?(edge<0?7.32:4.15):(edge<0?1.55:1.47); if(abs(z)<1){X+=pull*pow(1-z*z,3);U-=pull*6*z*pow(1-z*z,2)*V/1.95;}
   double h=(Y-520)/6.6;
   if(abs(h)<1){X-=.96*pow(1-h*h,3);U+=.96*6*h*pow(1-h*h,2)*V/6.6;}
   double radius=fine?4.8:3.6, gain=fine?-.16:.49;
   double u2=(Y-(fine?520:522.6))/radius;
   if(abs(u2)<1){X-=gain*pow(1-u2*u2,3);U+=gain*6*u2*pow(1-u2*u2,2)*V/radius;}
   if(!fine && edge<0){double w=(Y-524)/3; if(abs(w)<1){X+=edge*.94*pow(1-w*w,3);U-=edge*.94*2*w*pow(1-w*w,2)*V;}}
   }
   if(!fine && edge<0){
    double a=(Y-520.5)/3.5;
    if(abs(a)<1){X+=edge*.13*pow(1-a*a,3);U-=edge*.13*6*a*pow(1-a*a,2)*V/3.5;}
    double b=(Y-531.25)/5.3;
    if(abs(b)<1){X+=edge*1.32*pow(1-b*b,3);U-=edge*1.32*6*b*pow(1-b*b,2)*V/5.3;}
    double w=(Y-536.55)/3.5;
    if(abs(w)<1){X-=edge*2.5*pow(1-w*w,3);U+=edge*2.5*6*w*pow(1-w*w,2)*V/3.5;}
   }
   p.curveTo(x+dx/(3*n),y+dy/(3*n),X-U/(3*n),Y-V/(3*n),X,Y);
   x=X;y=Y;dx=U;dy=V;
  }
 }
 static void edge(Path2D.Double p,double[] a,double f,boolean rev){
  int n=a.length/3;
  for(int i=0;i<n;i++){
   int j=(rev?n-1-i:i)*3;
   double x=a[j]+f*a[j+2],y=a[j+1];
   if(i==0){if(!rev)p.moveTo(x,y);else p.lineTo(x,y);continue;}
   int d=rev?-3:3,k=j-d,r=i<2?k:k-d,t=i==n-1?j:j+d;
   double x0=a[k]+f*a[k+2],y0=a[k+1];
   if(q==1 && flip<0 && ((shoulderPair && Math.min(y,y0)>=250 && Math.min(y,y0)<429 && Math.max(y,y0)>291)||((lock==14||lock==15||lock==22||lock==23)&&Math.min(y,y0)>=191 && Math.max(y,y0)<=397))){
    var c=new CubicCurve2D.Double(x0,y0,x0+(x-a[r]-f*a[r+2])*.15,y0+(y-a[r+1])*.15,x-(a[t]+f*a[t+2]-x0)*.15,y-(a[t+1]-y0)*.15,x,y);
    double w=shoulderPair?-20:lock==14?-(1+f)*3.1:0;
    shoulderBand(p,c,6,w,f);
    continue;
   }
   if(q==1 && flip<0 && a[a.length-3]==118 && a[a.length-2]==655 && Math.min(y,y0)>=191 && Math.max(y,y0)<=397){
    var c=new CubicCurve2D.Double(x0,y0,x0+(x-a[r]-f*a[r+2])*.15,y0+(y-a[r+1])*.15,x-(a[t]+f*a[t+2]-x0)*.15,y-(a[t+1]-y0)*.15,x,y);
    cheekBand(p,c,5,-(1+f)*3.1);
    continue;
   }
   if(q==1 && flip<0 && a[13]==258 && Math.min(y0,y)>=213 && Math.max(y0,y)<=288){
    var c=new CubicCurve2D.Double(x0,y0,x0+(x-a[r]-f*a[r+2])*.15,y0+(y-a[r+1])*.15,x-(a[t]+f*a[t+2]-x0)*.15,y-(a[t+1]-y0)*.15,x,y);
    cheekBand(p,c,4,(1-f)*6.45);
    continue;
   }
   if(q==1 && a[a.length-3]==-95 && Math.max(y,y0)==548){
    p.curveTo(x0+(x-a[r]-f*a[r+2])*.15+(y0==548?2.6*f:0),y0+(y-a[r+1])*.15,
              x-(a[t]+f*a[t+2]-x0)*.15+(y==548?2.6*f:0),y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   if(q==2 && a[a.length-3]==-70 && Math.max(y,y0)==531){
    p.curveTo(x0+(x-a[r]-f*a[r+2])*.15-(rev?4:0),y0+(y-a[r+1])*.15,
              x-(a[t]+f*a[t+2]-x0)*.15-(rev?0:4),y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   if(q==2 && Math.min(y,y0)==492 && (a[a.length-3]==-61||a[a.length-3]==-82)){
    double pull=a[a.length-3]==-61?1.75+.35*(1-f):1.7+1.15*f;
    chestArc(p,f,a[a.length-3]==-82,x0,y0,x0+(x-a[r]-f*a[r+2])*.15-pull+(a[a.length-3]==-82?.12*(1+f):0),y0+(y-a[r+1])*.15,
              x-(a[t]+f*a[t+2]-x0)*.15-pull+(a[a.length-3]==-61?1.56*(1-f):0),y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   if(q==2 && a[a.length-3]==98 && Math.min(y,y0)>608 && Math.max(y,y0)<=657 && f>0){
    double b1=x0+(x-a[r]-f*a[r+2])*.15, b2=x-(a[t]+f*a[t+2]-x0)*.15;
    p.curveTo(b1+f*(x0+(x-x0)/3-b1),y0+(y-a[r+1])*.15,
              b2+f*(x+(x0-x)/3-b2),y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   if(q==2 && a[a.length-3]==98 && f>0 && y0>665 && y>645){
    double b1=x0+(x-a[r]-f*a[r+2])*.175,b2=x-(a[t]+f*a[t+2]-x0)*.15;
    p.curveTo(b1+f*(x0+4.793-b1),y0+(y-a[r+1])*.032*(1-f),
              b2+f*(x-6.169-b2),y-(a[t+1]-y0)*.15*(1-f)+13.902*f,x,y);
    continue;
   }
   if(q==3 && a[a.length-2]==549 && Math.max(y,y0)==549){
    p.curveTo(x0+(x-a[r]-f*a[r+2])*.15-(rev?5.0:13.6),y0+(y-a[r+1])*.15,
              x-(a[t]+f*a[t+2]-x0)*.15+11.5*Math.min(0,f)-(rev?13.6:5.0),y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   if(q==3 && a[a.length-2]==558 && Math.max(y,y0)==558){
    p.curveTo(x0+(x-a[r]-f*a[r+2])*.15+(y0==558?6.55+1.45*Math.max(0,f):-10.15),y0+(y-a[r+1])*.15,
              x-(a[t]+f*a[t+2]-x0)*.15+(y==558?6.55+1.45*Math.max(0,f):-10.15),y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   // Keep the inside edge over the far lock; continue the outside arc below the bend.
   if(q==2 && a[a.length-2]==548 && a[a.length-3]==-61 && Math.min(y,y0)==527 && Math.max(y,y0)==548){
    double weight=(1-f)*.5;
    double first=rev?4.55:-6.9,second=rev?-6.9:4.55;
    chestArc(p,f,false,x0,y0,x0+(x-a[r]-f*a[r+2])*.15+first*weight,y0+(y-a[r+1])*.15,
              x-(a[t]+f*a[t+2]-x0)*.15+second*weight,y-(a[t+1]-y0)*.15,x,y);
    continue;
   }
   p.curveTo(x0+(x-a[r]-f*a[r+2])*(q==2&&y0>620&&i==1?.175:.15),y0+(y-a[r+1])*(q==2&&y0>620&&i==1?.032:.15),x-(a[t]+f*a[t+2]-x0)*(q==2&&y>620&&i==n-1?.175:.15),y-(a[t+1]-y0)*(q==2&&y>620&&i==n-1?.032:.15),x,y);
  }
 }
 static boolean shoulderPair;
 static int lock, sway;
 static double window(double y,double start,double peak,double end){
  double t=Math.max(0,Math.min(1,Math.min((y-start)/(peak-start),(end-y)/(end-peak))));
  return t*t*(3-2*t);
 }
 static double offset(double y,double f){
  double align=window(y,299,315,342);
  double d=3.45*window(y,286,320,362);
  // Register both shoulder contours without shifting roots or the cheek.
  double shoulder=3.6*window(y,286,311,339);
  double fan=.82*window(y,319,342,364)+4.8*window(y,316,347,391)+2.15*window(y,319,345,379);
  if(lock==12)return .84*(1-f)*align+d+.95*window(y,321,361,398)*(f-1)+shoulder*(.58-.59*f)-fan-3.03*(1-f)*window(y,340,379,417);
  if(lock==13)return .95*(1-f)*align+d+.43*shoulder-fan-.97*(1-f)*window(y,352,377,416);
  if(lock==14)return 1.15*window(y,286,315,342)+d+1.05*(1+f)*window(y,321,349,389)+3.6*window(y,286,311,368)*(.77+.03*f);
  if(lock==15)return .72*align+.65*d+.6*shoulder;
  if(lock==22)return 3.65*window(y,267,322,393)-5.42*window(y,308,344,373);
  if(lock==23)return -3.85*window(y,319,365,397)-3.15*window(y,363,379,397)-3.1*window(y,327,362,393)-5.85*window(y,312,347,389);
  return 0;
 }
 static double cheekWeight(double y,double w){
  if(w==-20){
   double t=Math.max(0,Math.min(1,Math.min((y-299)/23,(429-y)/92)));
   return .265*t*t*(3-2*t);
  }
  if(w<0){
   double t=Math.max(0,Math.min(1,Math.min((y-206)/42,(303-y)/35)));
   return t*t*(3-2*t);
  }
  double u=Math.max(0,Math.min(1,Math.min((y-213)/30,(281-y)/38)));
  return u*u*(3-2*u);
 }
 static void shoulderBand(Path2D.Double p,CubicCurve2D.Double c,int level,double w,double f){
  if(level>0){
   var a=new CubicCurve2D.Double();var b=new CubicCurve2D.Double();
   c.subdivide(a,b);shoulderBand(p,a,level-1,w,f);shoulderBand(p,b,level-1,w,f);
  }else p.curveTo(c.ctrlx1-w*cheekWeight(c.ctrly1,w)+offset(c.ctrly1,f),c.ctrly1,c.ctrlx2-w*cheekWeight(c.ctrly2,w)+offset(c.ctrly2,f),c.ctrly2,c.x2-w*cheekWeight(c.y2,w)+offset(c.y2,f),c.y2);
 }
 static void cheekBand(Path2D.Double p,CubicCurve2D.Double c,int level,double w){
  if(level>0){
   var a=new CubicCurve2D.Double();var b=new CubicCurve2D.Double();
   c.subdivide(a,b); cheekBand(p,a,level-1,w); cheekBand(p,b,level-1,w);
  }else p.curveTo(c.ctrlx1-w*cheekWeight(c.ctrly1,w),c.ctrly1,c.ctrlx2-w*cheekWeight(c.ctrly2,w),c.ctrly2,c.x2-w*cheekWeight(c.y2,w),c.y2);
 }
 static Shape templeTip;
 static void ribbon(int i,int s,double... a){
  if(q==3 && flip<0 && i==11){
   // Thin section below the jaw. Keep the inner edge clear of L1.
   int n=15;
   a=java.util.Arrays.copyOf(a,a.length+3);
   System.arraycopy(a,n,a,n+3,a.length-n-3);
   a[n]=-54.9; a[n+1]=314; a[n+2]=4.1;
  }
  if(q==1 && flip>0 && i==7){
   int m=a.length;
   a=java.util.Arrays.copyOf(a,m+3);
   System.arraycopy(a,m-3,a,m,3);
   a[m-3]=-84.3; a[m-2]=245; a[m-1]=2.5;
  }
  if(q==2&&i==lr(17)&&pitch>0){
      double e=6*smooth(pitch/.7854);
      a[9]+=e;a[11]+=e;a[12]+=.25*e;a[14]+=.25*e;
    }
    if(q==2&&i==lr(19)){
   int m=a.length;
   a=java.util.Arrays.copyOf(a,m+3);
   System.arraycopy(a,m-3,a,m,3);
   a[m-3]=106.963;a[m-2]=651;a[m-1]=11.792;
  }
  current=i;
  int j=a.length-3;
  for(int k=0;k<a.length;k+=3)a[k]*=s;
  a[0]=rootX(i);
   // Shift the midsections of the inner back locks toward their eight-view fit.
   if(q==1 && flip<0 && i>=17 && i<=23){
    for(int k=3;k<j;k+=3)if(a[k+1]>=191 && a[k+1]<=397)
     a[k]+=new double[]{.4,1.2,1.8,1.8,1.8,1.6,.8}[i-17];
   }
   // Correct the back sections hidden by the head and torso.
   if(q==1 && flip<0 && i>=18 && i<=22){
    for(int k=3;k<j;k+=3){
     if(a[k+1]==126)a[k]+=3.3;
     if(a[k+1]==549)a[k]+=i==18?2.4:4.15;
    }
   }
   if(i>=10 && i<14 && sway!=0){
    for(int k=3;k<=j;k+=3)a[k]+=flip*sway*(a[k+1]-a[1])/(a[j+1]-a[1]);
   }
   lock=i; shoulderPair=q==1 && flip<0 && (i==12 || i==13);
  if(false)locks.printf(Locale.ROOT,"%s,%s,#%s,%.1f,%.1f,%.1f,%.1f%n",names[view],id(i),colors[i],496+a[0]*flip,a[1],496+a[j]*flip,a[j+1]);
  Temple.bind(i,a[1],a[a.length-2]);
  if(Temple.fit!=null)for(int k=2;k<a.length;k+=3)a[k]*=1+Temple.fit[2]*smooth((a[k-1]-a[1])/52.);
  var p=new Path2D.Double();edge(p,a,-1,false);edge(p,a,1,true);if(q==1&&flip>0&&i==7)templeTip=p;p.closePath();var old=g.getClip();
  Shape outline=bend(p);
  if(q==2&&pitch>.46&&i==lr(17)){
    priorCrown=true;
    var area=new Area(bend(p));priorCrown=false;
    double x=flip*(bodyPts[1][0]-592)-28,y=bodyPts[1][1];
    var wedge=new Path2D.Double();
    wedge.moveTo(x+29,y-70);wedge.curveTo(x+88,y-12,x+134,y+4,x+201,y+65);
    wedge.lineTo(x+230,y+65);wedge.lineTo(x+230,y-70);wedge.closePath();
    area.intersect(new Area(wedge));
    var pair=new Area(outline);pair.add(area);originalPair=pair;
    // Move the lower part of the crown patch onto B4 where the two ribbons meet.
    double strength=smooth((pitch-.46)/.3254);
    double seam=y+70-51*strength;
    var zone=new Path2D.Double();
    zone.moveTo(x+132,seam+7);zone.curveTo(x+158,seam+1,x+172,seam-4,x+207,seam-5);
    zone.lineTo(x+230,y+72);zone.lineTo(x+132,y+72);zone.closePath();
    var transfer=new Area(area);transfer.intersect(new Area(zone));
    var joined=new Area(outline);joined.add(transfer);outline=joined;
    transfer.subtract(new Area(new BasicStroke(5).createStrokedShape(zone)));
    area.subtract(transfer);cap=area;adjacent=outline;
  }
  if(q==2&&pitch>.46&&i==lr(16)&&cap!=null){
    var full=new Area(outline);full.add(new Area(cap));cap=null;
    outline=full;
  }
  g.clip(outline);
  Color c=color(i);
  g.setPaint(new GradientPaint(0,(float)(75+dy),tint(c,-.18),0,(float)(450+dy),c));g.fill(outline.getBounds());
  for(double[] z:new double[][]{{-.99,-.51,-.26},{.15,.32,.25},{.68,.98,-.13}}){
   var band=new Path2D.Double();edge(band,a,z[0]*s,false);edge(band,a,z[1]*s,true);band.closePath();
   g.setColor(z[2]>0?new Color(255,255,255,ink?highlight(11):57):new Color(25,14,68,(int)(-250*z[2])));g.fill(bend(band));
  }
  g.setColor(new Color(255,255,255,45));g.setStroke(new BasicStroke(9));g.draw(bend(new QuadCurve2D.Double(-135,112,0,178,135,111)));
  g.setClip(old);line(1.45,new Color(36,31,68,230));g.draw(outline);captureFinal(outline);
  if(q==2&&pitch>.46&&i>=14&&!skipCapture)coats[i]=canvas.getRGB(0,0,ww,320,null,0,ww);
 }
 static void flowing(int s){
  int i=s<0?10:12;
  ribbon(i,s,0,84,0,46,105,18,71,160,15,70,217,7,71,270,7,66,346,11,78,458,12,71,518,7,51,547,0);
  ribbon(i+1,s,0,86,0,36,111,11,62,165,10,67,225,6,65,298,6,60,369,7,67,452,7,60,495,3,45,519,0);
 }
 static void fall(int s,boolean rear){
  int side=rear?-s:s;
  for(int n=0;n<=4;n++){
   int j=4-n;
   int i=side<0?14+j:23-j;
   double k=1-j*.22;
   if(rear){
    double ex=new int[]{104,75,45,22,2}[j],ey=new int[]{680,693,708,719,725}[j];
    double b=new int[]{124,96,70,42,13}[j];
    ribbon(i,s,0,78+4*k*k,3,32*k,82,11,52*k,95,13,71*k,126,14,87*k,190,14,95*k,283,14,96*k,406,16,b*.93,523,j==0?7:17,b,600,j==0?5:16,b*.94,647,j==0?4:17,new int[]{110,89,66,40,11}[j],ey-24,j==0?3:17,ex+(j==0?4:j==4?3:11),ey-8,j==0?1:9,ex,ey,0);
   }else{
    double a=1-j*.22;
    double x=new int[]{104,75,45,22,2}[j];
    double y=new int[]{680,693,708,719,725}[j];
    ribbon(i,s,0,79+4*a*a,3,21*a,85,8,46*a,94,11,76*a,126,12,90*a,190,14,97*a,282,14,114*a,388,19,143*a,490,21,162*a,571,17,(j==0?156:141*a),623,13,x,y,0);
   }
  }
 }
 static void drawFront(BufferedImage plate){
  fall(-1,false);fall(1,false);body(plate);
  flowing(-1);flowing(1);side(-1);side(1);fringe();
 }
 static void body(BufferedImage plate){
  var saved=g.getTransform();g.setTransform(new AffineTransform());paintBody(plate);g.setTransform(saved);
 }
 static void render(int v)throws Exception{
  view=v;q=min(view,8-view);flip=view>4?-1:1;
  var plate=ImageIO.read(new File(v==0?"../base-body-v1/front-v1/idle.png":"../base-body-v1/idle-v1/"+names[v]+".png"));
  if(plate.getWidth()!=W||plate.getHeight()!=H)throw new Error();
  for(int pass=0;pass<6;pass++){
   mode=min(4,pass);ink=pass==5;
   var img=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);
   g=img.createGraphics();quality(g);g.translate(592,0);g.scale(flip,1);
   if(q==0)drawFront(plate);else angled(plate);
   g.dispose();
   // Avoid rounding translucent edges during compositing outside the hair canvas.
   for(int y=0;y<H;y++)for(int x=0;x<W;x++)if(y>=800||x<210||x>782||y<45)
     img.setRGB(x,y,plate.getRGB(x,y));
   var dir=Files.createDirectories(ink?Path.of("tone"):Path.of("art",names[v]));
   ImageIO.write(img,"png",dir.resolve((ink?names[v]:modes[mode])+".png").toFile());
  }
 }
 static int lr(int i){if(flip==1)return i;return i<6?5-i:i<10?(i<8?i+2:i-2):i<14?(i<12?i+2:i-2):37-i;}
 static void bangs45(){
  strand(lr(0),-23,83,flip>0?-110:-73,66,flip>0?-144:-141,207,-85,247,flip>0?-105:-92,179,flip>0?-66:-49,114);
  strand(lr(1),-22,86,flip<0?-78:-89,69,flip<0?-102:-115,202,-75,231,flip<0?-75:-91,181,flip<0?-41:-56,133);
  strand(lr(2),-25,86,flip>0?-78:-68,93,flip>0?-73:-69,193,flip>0?-99:-67,219,flip>0?-57:-52,197,flip>0?-40:-28,144);
  strand(lr(5),-20,81,38,67,flip<0?46:55,170,36,240,flip<0?13:24,154,4,123);
  strand(lr(4),-24,87,21,85,31,160,9,198,10,160,-19,143);
  strand(lr(3),-24,85,flip>0?-4:-3,108,flip>0?-34:-24,206,flip>0?-76:-42,235,flip>0?-51:-32,193,flip>0?-65:-60,134);
 }
 static void bangs90(){
  for(int j=0;j<6;j++){
   int k=new int[]{0,1,2,5,4,3}[j];
   double t=new int[]{flip>0?-57:-62,-61,-95,flip>0?-49:-45,-60,-101}[j];
   double y=new int[]{192,201,213,200,186,220}[j];
   if(k==5)strand(lr(k),-11,81,-68,82,-84,154,t,y,-51,164,-12,129);
   else if(k==4)strand(lr(k),-11,81,-71,82,-87,154,t,y,-70,155,-28,126);
   else if(k==1)strand(lr(k),-11,81,-75,83,-94,168,t,y,-67,170,-38,121);
   else strand(lr(k),-11,81,-75-j*3,80,flip<0?(k==0?-103:-113):k==0?-95:-130,164,t,y,k==0&&flip>0?t+7:flip<0&&k==3?t+5:t-9,175,-52+j*5,120);
  }
 }
 static void bangsRear(){
  // The far locks follow the forehead behind the skull.
  for(int k=0;k<6;k++){
   double x=new int[]{43,9,-65,-89,-75,-85}[k];
   double tipX=new int[]{40,9,flip>0?-42:-76,flip>0?-67:-99,-75,-85}[k];
   double y=new int[]{219,198,235,219,231,247}[k];
   double bias=lr(k)==2?(flip>0?12:0):lr(k)==3?13:lr(k)==5&&flip<0?-7:lr(k)==0&&flip>0?-8:0;
   strand(lr(k),0,83+k%3,x*.74-17+bias-(k==0?9:0),85,x-39+(flip<0&&k==3?10:0)+bias,164,tipX,y,x-14+(tipX-x)*.65+bias,176,x*.45+5+bias,113);
  }
 }
 static void temples(int i,double root,double x,double y){
  ribbon(lr(i),1,root,82,0,(root+x)*.5,104,16,x-4,151,14,x,193,11,x-3,236,6,x-17,y,0);
  double depth=q==2?(i==6?-11:-5):q==1&&i==6?(flip<0?8:4):q==3&&i==6?2:0;
  double shift=q==2?-3:q==1?(i==6?10:-2):(i==8?12:-2);
  double bend=q==2?-9:q==3&&i==8?2:0;
  ribbon(lr(i+1),1,root-1,89,0,(root+x)*.5-6+(q==2&&i==6?-1:0)+(q==1&&i==6?7:q==1?5:0),116,10,x-16+depth+(q==1&&i==6?4:0),173,11,x-15+depth*.55+bend*.25+shift*.18-(q==2&&i==6?4:0),217,9,x-18+bend*.68+(q==2?(i==6?-8:0):shift*.52)-(q==3&&i==8?13.22:q==1&&i==6?16.2:0),y-31,(q==1&&flip>0&&i==6?5.5:5),x-31+bend+shift,y-16,0);
 }
 static void sideLong(int i,double root,double x,double dx,double tip){
  double c=q==2||q==3?-1:1;
  if(q==1&&i==12)c=-1;
  boolean farSide=q==2&&i==10;
  double tuck=q==1&&flip<0&&i==10?7:0;
  double outer=q==1&&i==10&&flip>0?7:0;
  double bend=q==1?(i==10?10:4):q==2?-7:-5;
  if(farSide)ribbon(lr(i),1,root,83,0,-8,104,16,-7,152,13,-4,213,8,-3,265,7,-7,310,6,-24,349,6,-36,382,7,-55,429,12,-57,492,10,-54,527,4,tip,548,0);
  else if(tuck>0)ribbon(lr(i),1,root,83,0,(root+x)*.5,104,16,x-3+bend,152,13,x+bend*.6-outer*.7-tuck*.85,213,8+outer*.3,x+5,258,8,x+15,288,8,x+dx*.37+tuck*.6-(q==3&&flip<0?7:0),340,11,x+dx+(q==2?1:q==3&&flip<0?-7:0),429,12,x+dx+3*c-(q==1&&i==12?1:q==2?2:q==3&&flip<0?3:0),492,q==2?10.9:10,tip+3*c-(q==1&&i==12?3:q==2?10.54:0),527,q==1&&i==12?5:q==2?5.11:4,tip,548,0);
  else ribbon(lr(i),1,root,83,0,(root+x)*.5,104,16,x-3+bend,152,13,x+bend*.6-outer*.7-tuck*.85,213,8+outer*.3,x+3-outer*.7+tuck,265,8+outer*.3,x+dx*.37+tuck*.6-(q==3&&flip<0?7:0),340,11,x+dx+(q==2?1:q==3&&flip<0?-7:0),429,12,x+dx+3*c-(q==1&&i==12?1:q==2?2:q==3&&flip<0?3:0),492,q==2?10.9:10,tip+3*c-(q==1&&i==12?3:q==2?10.54:0),527,q==1&&i==12?5:q==2?5.11:4,tip,548,0);

  double fineTip=q==2?(farSide?-38:-45):q==1&&i==10?-93:18;
  double drift=q==2?(i==10?-23:-28):q==1?(i==10?4:-30):-30;
  double sweep=q==1&&i==10?13:q==2?(farSide?-4:-9):q==3?-6:0;
  double temple=q==1?(i==10?9:3):q==2?(farSide?0:-8):-7;
  if(farSide){
   ribbon(lr(i+1),1,root,87,0,(root+x)*.5-5,113,12,x-10+sweep-(q==3&&flip<0?5:0),162,9,x-8+temple-outer*.7-tuck*.85-(q==3&&flip<0?3:0),211,6+outer*.3,-8,275,5,-13,310,5,-32,349,6,-67,442,6,-69,492,3.5,fineTip-9+drift,531,0);
   return;
  }
  ribbon(lr(i+1),1,root,87,0,(root+x)*.5-5,113,12,x-10+sweep-(q==3&&flip<0?5:0),162,9,x-8+temple-outer*.7-tuck*.85-(q==3&&flip<0?3:0),211,6+outer*.3,x-6-outer*.7+tuck+(tuck>0?5:0)+(q==1?(i==10?10:4):-6),275,6+outer*.3,x-6+dx*.47+tuck*.6+(q==2?-6:q==3?-7:i==10?7:2),349,8,x+dx-12+(q==1&&i==10?1:-28)*.24-(q==3?16:q==2?2:q==1&&i==10?-1:q==1?-3:0),442,q==1?6:8,x+dx-13+drift*.48-(q==3?10:q==1&&i==10?-6:q==1?-9:-3.05),492,q==1?4:q==2?6.55:5,fineTip-9+drift,531,0);
 }
 static double yaw,pitch;
 static boolean alternate,skipCapture;
 static double smooth(double t){t=min(1,max(0,t));return t*t*(3-2*t);}
 static void curtain(int a){
  double w=a==2?smooth(max(abs(yaw)/.47,pitch/(pose.startsWith("bow")?.15:.43))):0;
  if(w==0){drawCurtain(a);return;}
  if(w==1){alternate=true;drawCurtain(a);alternate=false;return;}
  var target=g;
  var layer=new BufferedImage(ww,H,BufferedImage.TYPE_INT_ARGB_PRE);
  g=layer.createGraphics();quality(g);g.setTransform(target.getTransform());g.setClip(target.getClip());
  alternate=w>=.5;drawCurtain(a);g.dispose();
  var copy=new BufferedImage(ww,H,BufferedImage.TYPE_INT_ARGB_PRE);
  g=copy.createGraphics();quality(g);g.setTransform(target.getTransform());g.setClip(target.getClip());
  alternate=!alternate;skipCapture=true;drawCurtain(a);g.dispose();skipCapture=false;alternate=false;
  int[] l=((DataBufferInt)layer.getRaster().getDataBuffer()).getData(),r=((DataBufferInt)copy.getRaster().getDataBuffer()).getData();
  double weight=min(w,1-w);
  for(int i=0;i<l.length;i++)if(l[i]!=r[i]){
   int c=0;for(int shift=0;shift<32;shift+=8)c|=(int)round(mix((l[i]>>>shift)&255,(r[i]>>>shift)&255,weight))<<shift;l[i]=c;
  }
  g=target;var tr=g.getTransform();g.setTransform(new AffineTransform());g.drawImage(layer,0,0,null);g.setTransform(tr);
 }
 static void drawCurtain(int a){
  for(int slot=0;slot<10;slot++){
   int j=alternate&&slot>=1&&slot<=8?((slot%2==1)?slot+1:slot-1):slot;
   if(a==2&&alternate&&pose.startsWith("bow"))j=new int[]{8,6,4,2,0,1,3,5,7,9}[slot];
   int k=a==2?new int[]{5,4,6,3,7,2,8,1,9,0}[j]:a==3?9-j:j;
   double t=a==2?(9-j)/9.:k/9.;
   double base=a==1?-76:a==2?-1:-31;
   double x=base+t*(a==1?172:a==2?106:126);
   double end=a==1?-98+265*t:a==2?51+63*t:-8+132*t;
   double y=696-85*pow(abs(t-.45),2)-9*(j%2);
   double w=a==2?11:a==3?12:16;
   double r=a==3?12:a==2?-2:-4;
   double tx=a==1?end-21*t:a==2?62+38*t:27+60*t;
   if(a==1){
    tx=new int[]{-26,-9,10,24,47,58,68,82,96,118}[k];
    end=-78+227*t;
    y=new int[]{653,668,683,693,700,702,691,684,672,655}[k];
   }
   if(a==2 && Bow.b>0){
    double s=smooth((Bow.b-.24)/.76);
    tx+=s*(27*(t-.5)-5);
    y+=s*(12*sin(j*2.5)+13-18*abs(t-.5));
   }
   if(a==2&&j<=1)tx-=j==0?2:6;
   double arc=a==1?(k==0?10:k==9&&flip<0?-4:0):a==2?(j==9?12:j==8?5:0):k==9?-5:0;
   double extra=a==2&&flip<0&&j==0?8:0;
   double center=sin(PI*t);
   double shoulder=(a==1?17:a==2?13:-17)*pow(1-t,4);
   double offset=a==1?0:a==2?10:12;
   double rise=a==1?36*center:0;
   if(a==1)end+=22*center+(k==0?16:k==1?4:0);
   if(a==2){offset-=11*t;end-=6*t;}
   if(a==3){
    double b=new int[]{-43,-28,-7,15,37,56,76,93,110,137}[k];
    double fx=new int[]{-26,-9,10,24,47,58,68,82,96,118}[k];
    double fy=new int[]{644,660,672,678,685,688,681,671,662,645}[k]+(flip<0?12:0);
    if(k==0)b-=5;
    double ww=k==0?10:k==9?6:14;
    ribbon(lr(23-k),1,r,78+4*abs(2*t-1),3,rootX(lr(23-k))*.71+x*.27,85+5*t*t,10,r+(x-r)*.53+9*center,98,14,x*.86+21*center+arc,125,18,x+26*center+shoulder*.20+arc*.34,191,16+shoulder*.20+(k==1?3:0),x+9+19*center-(flip<0?2.2*pow(t,3)+(k==9?.65:k==8?2.35:k==7?2.95:k<=6?3.2*k/6:0):0)+shoulder*.35-(k==9?4:k==0?(flip<0?2:5):0),275,15+shoulder*.35+(k==1?9:k==0?(flip<0?-2.55:1):0),x*.50+b*.50+22*center-(flip<0?3.9*pow(t,3)+(k==9?.8:k==8?2.1:k==7?2.85:k<=6?3.2*k/6:0):0)-(k==0?(flip<0?2:4):k==9?3:0),400,ww+4+(k==0?(flip<0?.5:3):0)+(k==1?2:0),b+16*center+(k==9?4:k==0?-3:0),538,ww+2+(k==9?4:k==0?3:0),b+9*center+(k==0?4:0),595,k==0?7:ww,fx+(b+(k==0?5:0)-fx)*.72,fy-22,k==0||k==9?3:13,fx,fy,0);
    continue;
   }
   // Keep the crown and ends fixed. Spread the outer locks together toward the occiput.
   double spread=a==1?pow(t,6):0;
   double taperY=a==2?new double[]{29,0,4,flip>0?15:14.5,0,-2,11,7,11,-2}[k]:0;
   double taperW=a==2?new double[]{2.925,-1,1.37402,flip>0?6.5124:6.3624,0,4.5,5.826068,5.61588,-.12733,2.90284}[k]:0;
   if(a==2 && Bow.b>0){
    double tip=smooth((Bow.b-.30)/.7);
    taperY=mix(taperY,1,tip);
    taperW=mix(taperW,-3,tip);
   }
   ribbon(lr(14+k),1,r,78+4*abs(2*t-1),3,rootX(lr(14+k))*.65+x*.25,84+6*pow(x/100,2),10,r+(x-r)*.54+rise*.33,90+9*pow(abs(x-r)/110,2),12,x*.83-(a==1&&flip<0?2*pow(t,4):0)+rise*.89+arc-(a==1?4*t:0),126,w+6+extra,x+.5*spread*(flip>0?7:13)+(a==1&&flip<0?3*pow(t,4):0)+rise*1.14+shoulder*.65+arc*.4,191,w+rise*.17+extra+.5*spread*(flip>0?7:13),x+.5*spread*(flip>0?8:6)+6+(a==1&&flip<0?10*pow(t,4):0)+rise*1.12+shoulder+(a==1?(k==0?5:k==9?-6:0):j==9?8:j==8?5:0),275,w+rise*.13+extra*.75+.5*spread*(flip>0?8:6),x+(end-x)*.4+offset+rise*.68+(a==1&&flip<0&&k==9?3.1:0)-(a==1&&flip<0?5*pow(t,4):0)+(a==1?(k==0?14:k==9?-6:0):j==9?5:0),397,w+5,end+offset+(a==1?(k==0?6:k==9?-4:k==1?7:k==8?-4:0):j==8?-4:j==7?-3:j==6?-5:0),549,w+4+(a==1&&k==1?3:0),end+offset+(a==1?(k==0?4:k==9?-4:0):j==9?2:j==8?-1:0),609,w+1,tx+(a==2?new double[]{-2.5,0,1.9228,1.35,0,1.8,-5.97944,-3.948698,.44221,-2.5}[k]:0)+(end-tx)*(.68-.37*Bow.b)+(a==1?(k==0?2:k==9?-2:0):0),y-32+taperY,taperW+w*(a==2?(k==8||k==1?1.04:k==2||k==7?.82:.69):.69),tx,y,0);
  }
 }
 static void crown(BufferedImage plate,int a){
  // Recede behind the ear, then continue past the neck into the same locks.
  if(a==2){body(plate);var saved=g.getClip();var cl=new Area(new Rectangle2D.Double(-150,40,340+280*smooth(pitch/.75)+220*Bow.b,800));
    cl.subtract(new Area(new Ellipse2D.Double(3,212,36*(1-smooth(Bow.b*3)),57)));var cover=new Area(faceClip(cl));
    if(pitch>0){
     var ear=bodyPts[flip==1?3:2];
     double ex=flip*(ear[0]-592),ey=ear[1];
     double earScale=1-.60*Bow.b-(1-.60*Bow.b)*smooth((Bow.b-.54)/.39);var cut=new Ellipse2D.Double(ex-18*earScale,ey-29*earScale,36*earScale,58*earScale);
     cover.subtract(new Area(AffineTransform.getRotateInstance(-pitch,ex,ey).createTransformedShape(cut)));
    }
    g.clip(cover);curtain(2);
    if(pose.startsWith("bow"))for(int pos=0;pos<ww*480;pos++)
     if(owner[pos]>=15 && !cover.contains(flip*(pos%ww+.5-592),pos/ww+.5))owner[pos]=0;g.setClip(saved);
    if(pitch>0){
     var tr=g.getTransform();g.setTransform(new AffineTransform());
     double level=bodyPts[5][1]-48;
     double sx=bodyPts[5][0]+Bow.offset(level);
     var sleeve=new Area(new Ellipse2D.Double(sx-60,level-12,120,132));
     sleeve.intersect(new Area(new Rectangle2D.Double(0,0,ww,H)));
     g.clip(sleeve);var comp=g.getComposite();g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)smooth(pitch/.087)));paintBody(plate);g.setComposite(comp);g.setClip(null);g.setTransform(tr);
    }
  }else{
   var saved=g.getClip();
   var cut=new Path2D.Double();cut.moveTo(-170,54);cut.curveTo(-75,54,-11,80,1,107);cut.curveTo(11,145,28,165,40,215);cut.curveTo(58,201,85,216,75,242);cut.curveTo(69,260,51,266,44,266);cut.quadTo(40,311,54,341);cut.lineTo(184,366);cut.lineTo(260,1610);cut.lineTo(-290,1610);cut.closePath();
   var range=new Area(faceClip(cut));

   g.clip(range);var tr=g.getTransform();{g.setTransform(new AffineTransform());paintBody(plate);g.setTransform(tr);}
   g.setClip(saved);
  }
 }
 // Separate shadow returns behind the body. Do not bridge the open rear triangle or tips.
 static boolean showUnderpaint=true;
 static void underpaint(){
  if((mode!=3 && mode!=4)||(view!=1 && view!=6))return;
  var tr=g.getTransform();g.setTransform(AffineTransform.getTranslateInstance(96,0));
  var path=new Path2D.Double();
  if(view==1){
   path.moveTo(436,247);path.curveTo(405,267,421,311,406,368);
   path.curveTo(401,393,426,404,443,394);path.lineTo(448,267);
  }else{
   path.moveTo(488,300);path.curveTo(498,313,515,346,524,373);
   path.quadTo(516,393,479,386);path.lineTo(473,316);
  }
  path.closePath();
  Color c=color(view==1?14:23);
  g.setPaint(new GradientPaint(410,260,tint(c,-.29),431,386,tint(c,-.13)));Shape patch=bend(path);
  if(view==6 && pose.startsWith("bow") && pitch>0){
   double w=smooth(pitch/.64);
   var box=patch.getBounds2D();
   var pull=new AffineTransform();
   pull.translate(box.getCenterX()-45*w,box.getCenterY()-48*w);
   pull.scale(1-.54*w,1-.54*w);
   pull.translate(-box.getCenterX(),-box.getCenterY());
   patch=pull.createTransformedShape(patch);
  }
  g.fill(patch);
  line(1.3,new Color(36,31,68,225));g.draw(patch);capture(path);
  g.setTransform(tr);
 }
 static void angled(BufferedImage p){
  current=view==1?14:23;if(showUnderpaint)underpaint();
  if(q==4){
   g.scale(-1,1);flip=-1;fringe();side(-1);side(1);flowing(-1);flowing(1);flip=1;g.scale(-1,1);body(p);fall(-1,true);fall(1,true);
  }else if(q==1){
   curtain(1);sideLong(10,-26,-80,-22,-95);temples(6,-23,-60,265);
   var saveClip=g.getClip();
   if(flip>0&&(mode==1||mode==4)){
    var tip=new Area(templeTip);
    tip.intersect(new Area(new Ellipse2D.Double(-90,237,8.5,18)));
    var layer=new Area(new Rectangle2D.Double(-500,0,1000,H));
    layer.subtract(tip);g.clip(faceClip(layer));
   }
   if(mode==3||mode==4)crown(p,1);else body(p);
   g.setClip(saveClip);sideLong(12,-22,46,-36,3);temples(8,-23,41,280);bangs45();
  }else if(q==2){
   sideLong(10,-12,-4,-11,-55);temples(6,-12,0,276);crown(p,2);
   if(Bow.b>0){
    var earPos=Scene.screen(Draw.p(Draw.D>0?"Ear.R":"Ear.L"));
    double ex=earPos.x(),ey=earPos.y();
    ex-=Draw.D*13*Bow.b;ey-=11*Bow.b;
    var eg=(Graphics2D)g.create();eg.setTransform(new AffineTransform());
    eg.translate(ex,ey);eg.scale(-Draw.D*.87,.87);eg.rotate(-pitch);
    eg.setComposite(AlphaComposite.SrcOver.derive((float)smooth((Bow.b-.54)/.39)));
    eg.setColor(new Color(68,49,69));eg.fillOval(-15,-27,32,56);
    eg.setColor(new Color(255,218,200));eg.fillOval(-13,-25,28,52);
    eg.setColor(new Color(215,145,129));eg.fillOval(-8,-17,19,34);
    eg.setColor(new Color(250,196,173));eg.fillOval(-8,-11,13,24);eg.dispose();
   }
   if(pose.startsWith("bow")){
    rearColor=canvas.getRGB(0,0,ww,480,null,0,ww);
    rearOwner=Arrays.copyOf(owner,ww*480);
   }
   sideLong(12,-10,4,-62,-61);temples(8,-10,-1,277);bangs90();
  }else{
   sideLong(10,12,58,-33,3);temples(6,17,41,280);bangsRear();body(p);
   ribbon(lr(12),1,0,83,0,-50,109,16,-69,156,14,-69,222,10,flip<0?-46.5:-68,278,flip<0?11.5:10,flip<0?-50:-74,348,12,-106,415,12,-112,472,10,-108,520,6,-83,558,0);
   ribbon(lr(13),1,0,87,0,-48,119,10,-79,168,8,-79,230,6,flip<0?-59.2:-77,290,flip<0?8.2:7,flip<0?-67.6:-91,354,flip<0?7.6:7,flip<0?-122:-121,433,flip<0?6:5,-124.2,482,5,-120.08,521,4.5,-90,549,0);
   temples(8,15,-64,267);curtain(3);
  }
 }
 static int current,ww=1184;
 static double[][][] nodes=new double[24][17][];
 static double[][] bodyPts=new double[7][];
 static double dx,dy;
 static String pose;
 static int[] owner=new int[1184*1586],bits=new int[owner.length];
 static int[] order=new int[24];static int ord;
 static BufferedImage stencil=new BufferedImage(1184,1586,BufferedImage.TYPE_BYTE_GRAY);
 static byte[] st=((DataBufferByte)stencil.getRaster().getDataBuffer()).getData();
 static Graphics2D pen=stencil.createGraphics();
 static Shape faceClip(Shape s){
  double pitch=(bodyPts[1][1]-87-dy)/40.9;
  var tr=AffineTransform.getTranslateInstance(flip*dx,dy);
  if(q==1){
   tr.translate(0,226);tr.shear(.46*pitch,0);tr.translate(0,-226);
  }
  if(q==2&&abs(pitch)>.01||q==2&&pose.startsWith("turn"))tr.translate(flip*(bodyPts[2+((view==2)?1:0)][0]-bodyPts[0][0])-23.67,(bodyPts[2][1]-bodyPts[0][1])-5.74);
  return tr.createTransformedShape(s);
 }
 static double mix(double a,double b,double t){return a+(b-a)*t;}
 static double[][][] move=new double[24][17][2];
 static void setupMotion(){
  dx=bodyPts[0][0]-592;dy=bodyPts[0][1]-226.652063;
  for(int i=0;i<24;i++)for(int j=0;j<=16;j++){
   var u=nodes[i][j];var a=move[i][j];
   double w=min(1,max(0,(u[1]-85)/165));

   a[0]=mix(dx+(bodyPts[1][0]-bodyPts[0][0])*.82,u[2]-u[0]-96,.55+.45*w);
   a[1]=mix(dy,u[3]-u[1],.18+.82*w);
   if(i<6 && (pose.startsWith("turn")||pose.startsWith("bow"))){
    double slope=pose.startsWith("bow")?max(0,min(1,(u[1]-97)/56)):1;
    slope=slope*slope*(3-2*slope);
    a[0]=mix(a[0],u[2]-u[0]-96,slope);
    a[1]=mix(a[1],u[3]-u[1],slope);
   }
   if(i>=14&&pitch>0){
    double follow=smooth((u[1]-90)/153);
    a[0]=mix(a[0],u[2]-u[0]-96,follow);
    a[1]=mix(a[1],u[3]-u[1],follow);
   }
   if(j>0){
    double step=max(1,u[1]-nodes[i][j-1][1]);
    for(int l=0;l<2;l++){double prev=move[i][j-1][l];a[l]=max(prev-step*(l==0?1.1:.55),min(prev+step*(l==0?1.1:.8),a[l]));}
   }
  }
 }
 static double shared(double y,int axis){
  double total=0;
  for(int i=14;i<24;i++){
   var u=nodes[i];int j=0;while(j<15&&u[j+1][1]<y)j++;
   double t=max(0,min(1,(y-u[j][1])/(u[j+1][1]-u[j][1])));
   total+=mix(move[i][j][axis],move[i][j+1][axis],t);
  }
  return total/10;
 }
 static boolean priorCrown;
 static Shape cap,adjacent,originalPair;
 static int[][] coats=new int[24][];
 static int blendColor(int fg,int bg,double w){
  int out=0;
  for(int z=0;z<32;z+=8)out|=(int)round(mix(fg>>>z&255,bg>>>z&255,w))<<z;
  return out;
 }
 static Shape bend(Shape path){
  if(Response.originalPath() && !((current==7||current==9)&&Temple.fit!=null)){Angle.bypass++;return path;}
  var out=new Path2D.Double();var it=path.getPathIterator(null,.22);double[] a=new double[6];
  var u=nodes[current];var m=move[current];double px=0,py=0;
  boolean absolute=g.getTransform().getTranslateX()==96;
  while(!it.isDone()){
   int kind=it.currentSegment(a);it.next();if(kind==4){out.closePath();continue;}
   int count=kind==0?1:max(1,(int)ceil(abs(a[1]-py)/4));
   for(int k=1;k<=count;k++){
    double x=mix(px,a[0],1.*k/count),y=mix(py,a[1],1.*k/count);int j=0;
    while(j<15&&y>u[j+1][1])j++;
    double t=max(0,min(1,(y-u[j][1])/(u[j+1][1]-u[j][1])));
    double delta=mix(m[j][0],m[j+1][0],t);
    double own=(q==2||q==1?.18+.33*smooth((y-230)/430):.22*smooth((y-636)/96))*smooth(pitch/.24);
    if(q!=0 && q!=4 && current>=14 && pitch>0 && pose.startsWith("bow"))own=mix(own,.88,smooth((y-420)/220)*smooth(pitch/.24));
    if(current>=14)delta=mix(shared(y,0),delta,pose.startsWith("bow")?own:(current==14||current==23?.56:.16));
    if(current>=14 && q==2 && pitch>0)
     delta+=flip*19*smooth(pitch/.77)*exp(-pow((y-171)/68,2))*smooth((y-135)/43);
    if(current<14 && y<245){

     if(current>=6 && pose.startsWith("turn"))delta=mix(delta,dx,.28*max(0,min(1,(245-y)/85)));
    }
    if((view==2&&current==9)||(view==6&&current==7))
     delta-=flip*15*smooth(-flip*yaw/.545)*smooth((y-85)/42);
    if((view==1&&current==4)||(view==7&&current==0))
     delta-=flip*(view==1?17:12)*smooth(pitch/.785)*smooth((y-85)/41);
    double rise=0;
    if(current>=14 && q==2 && pitch>0){
     double inner=1-abs(current-18.5)/4.5;
     double deep=smooth(pitch/.7854);
     double central=smooth((inner-.61)/.26);
     delta-=flip*deep*central*(29*exp(-pow((y-86)/34,2))+9*exp(-pow((y-164)/63,2)));
     rise=deep*inner*inner*26*(1-smooth((y-80)/65));
     rise-=(deep*1.09+.23*sin(PI*deep))*(current==17||current==20?26:current==16||current==21?16:6)*exp(-pow((y-121)/54,2))*smooth((y-51)/45);
     if(current==lr(16)){
       delta-=flip*smooth((pitch-.46)/.3254)*10*exp(-pow((y-91)/20,2));
     }
     if(current==lr(17)&&!priorCrown){
       double blend=smooth((pitch-.46)/.3254);
       rise+=blend*25*(1-smooth((y-108)/110));
       delta-=flip*blend*(26*exp(-pow((y-83)/35,2))+12*exp(-pow((y-168)/54,2)));
     }
     if(current==lr(20)){
      rise+=deep*25*(1-smooth((y-108)/110));
      delta-=flip*deep*(26*exp(-pow((y-83)/35,2))+12*exp(-pow((y-168)/54,2)));
     }
     delta+=flip*deep*(inner*2-1)*11*exp(-pow((y-173)/70,2))*smooth((y-110)/46);
    }
    if(pose.startsWith("turn")){
     double w=smooth((y-130)/85)*smooth((335-y)/84);
     double left=smooth((-yaw-.12)/.36),right=smooth((yaw-.14)/.39);
     if(current==3)delta+=w*(left*20-right*11);
     if(current==10||current==11||current==6||current==7)delta-=w*left*6;
     if(current==12||current==13||current==8||current==9)delta+=w*right*15;
    }
    if(current>=14&&pose.startsWith("bow")){
      double w=smooth(pitch/.7854)*smooth((y-273)/400);
      double end=smooth((y-487)/170.);
      rise+=w*(82-21*end);
      delta-=w*x*(.028+.054*end);
      if(current==14||current==23)delta+=Math.signum(x)*w*7*exp(-pow((y-565)/59.,2));
    }
    if(pose.startsWith("bow")){
      double w=smooth(pitch/.7854);
      delta+=w*flip*(q==2?1:q==1||q==3?.71:0)*(14+14*smooth((y-160)/310));
      if(current>=14&&q!=4){
       double side=q==2?1:.56;
       delta+=flip*w*side*(.40*(absolute?flip*(x-496):x)+13)*smooth((y-85)/115)*smooth((650-y)/220);
       rise-=w*side*(18*exp(-pow((y-154)/65,2))+20*smooth((y-400)/170));
      }
    }
    if(pose.startsWith("turn")&&current<14&&q<=2){
      double w=smooth(abs(yaw)/.55)*(flip*yaw>0?1:.17)*smooth((y-91)/75)*smooth((390-y)/130);
      if(current<6){delta+=flip*w*(q==2?28:10);rise+=w*14;
       // Lift the overlapping fringe only near the far brow; retain tapered ends.
       if(view==2)rise-=23*smooth((yaw-.105)/.425)*smooth((y-111)/91);
       if(view==6)rise-=23*smooth((-yaw-.105)/.425)*smooth((y-111)/91);}
      else delta+=w*flip*(flip*yaw>0?17:-7);
    }
    if((current==7||current==9)&&Temple.fit!=null){
     x+=Temple.x(y);rise+=Temple.y(y);
    }
    if(current>=14 && Bow.b>0){
      double fall=smooth((y-210)/380);
      delta+=flip*Bow.b*smooth(Bow.b/.42)*((62+.51*(x-75))*fall-(36+13*smooth((Bow.b-.54)/.39))*smooth((y-85)/180)*smooth((510-y)/200));
      rise+=Bow.b*42*fall;
      delta-=.72*Bow.lead*smooth((y-257)/365);

    }
    x+=(absolute?1:flip)*delta;
    y+=current>=14&&pose.startsWith("bow")?mix(shared(y,1),mix(m[j][1],m[j+1][1],t),own):mix(m[j][1],m[j+1][1],t);
    y+=rise;
    if(view==7 && current<6 && pose.startsWith("turn"))x-=13*smooth((-yaw-.12)/.42)*smooth((y-115)/92)*smooth((-x-12)/45);
    if(q==2 && pose.startsWith("turn")){
     double peak=smooth((flip*yaw-.08)/.46);
     // Soften the rear envelope while keeping attachments and tips.
     if(view==2 && current>=6 && current<14)x+=peak*3*smooth((y-95)/90)*smooth((340-y)/110);
     if(current>=14){
      double outer=smooth((x-5)/78);
      x+=peak*(view==2?3*outer:-1*flip*(5+19*outer))*smooth((y-(view==6?208:119))/91)*smooth((465-y)/180);
     }else if(current<6){
      double end=smooth((y-95)/92);
      x-=peak*end*(view==2?6:2);
      if(view==2){x-=peak*16*exp(-pow((y-151)/42,2))*smooth((-x-60)/39);x+=peak*end*(current==3?-2:current==2?3:current==1?26:20);y+=peak*end*(current==3?0:current==2?0:17);}
      if(view==6)y+=peak*end*9*smooth((-x-85)/23);
     }
    }
    if(kind==0)out.moveTo(x,y);else out.lineTo(x,y);
   }
   px=a[0];py=a[1];
  }
  return out;
 }
 static void capture(Shape path){if(skipCapture)return;
  if(g.getTransform().getTranslateX()==96)return;
  captureFinal(bend(path));
 }
 static void captureFinal(Shape path){
  if(skipCapture)return;
  var s=g.getTransform().createTransformedShape(path);var r=s.getBounds().intersection(new Rectangle(ww,H));
  pen.setColor(Color.white);pen.fill(s);pen.draw(s);order[current]=++ord;
  for(int y=r.y;y<r.y+r.height;y++)for(int j=y*ww+r.x;j<y*ww+r.x+r.width;j++)if(st[j]!=0){bits[j]|=1<<current;owner[j]=current+1;}
  pen.setColor(Color.BLACK);pen.fillRect(r.x-3,r.y-3,r.width+6,r.height+6);
 }
 static void paintBody(BufferedImage p){
  var clip=g.getClip();g.drawImage(p,0,0,null);
  for(int y=0;y<1000;y++)for(int j=y*ww;j<(y+1)*ww;j++)if(owner[j]!=0&&p.getRGB(j%ww,y)<0&&(clip==null||clip.contains(j%ww,y)))owner[j]=0;
 }
 static double[] numbers(BufferedReader r)throws Exception{return Arrays.stream(r.readLine().split(" ")).mapToDouble(Double::parseDouble).toArray();}
 static PrintWriter stats,hits;
 static BufferedImage canvas,bodyPlate;
 static int[] rearColor, rearOwner;
 static java.util.Map<String,double[][]> sections=new HashMap<>();
 static PrintWriter metric,scan;
 static void readCurve()throws Exception{
  for(String line:Files.readAllLines(Path.of("sections.txt"))){
   String[] a=line.split(" ");var block=sections.computeIfAbsent(a[0]+a[1]+a[2],key->new double[18][54]);
   for(int n=0;n<54;n++)block[Integer.parseInt(a[3])][n]=Double.parseDouble(a[n+4]);
  }
  scan=new PrintWriter("scan.txt");metric=new PrintWriter("outline.csv");
  metric.println("pose,view,art,rows,oldEdgePx,newEdgePx,oldCenterPx,newCenterPx,oldWidthPx,newWidthPx,shaded");
 }
 static void curve(){
  for(int k=14;k<24;k++){
   var grid=sections.get(pose+names[view]+id(k));
   double[][] left=new double[2][H],right=new double[2][H];
   double[][] dz=new double[H][9],cnt=new double[H][9];
   for(int mode=0;mode<2;mode++){
    Arrays.fill(left[mode],1e6);Arrays.fill(right[mode],-1e6);
    for(int j=0;j<7;j++)for(int r=0;r<9;r++){
     int p=6*r+3*mode;
     var a=grid[j];var b=grid[j+1];
     for(int y=(int)ceil(min(a[p+1],b[p+1])-.5);y+.5<max(a[p+1],b[p+1]);y++){
      double t=(y+.5-a[p+1])/(b[p+1]-a[p+1]);
      double x=mix(a[p],b[p],t);
      left[mode][y]=min(left[mode][y],x);right[mode][y]=max(right[mode][y],x);
      if(mode==1){dz[y][r]+=mix(a[p+2],b[p+2],t);cnt[y][r]++;}
     }
    }
    for(int j=0;j<=7;j++)for(int r=0;r<8;r++){
     int p=6*r+3*mode;var a=grid[j];
     for(int y=(int)ceil(min(a[p+1],a[p+7])-.5);y+.5<max(a[p+1],a[p+7]);y++){
      double x=mix(a[p],a[p+6],(y+.5-a[p+1])/(a[p+7]-a[p+1]));
      left[mode][y]=min(left[mode][y],x);right[mode][y]=max(right[mode][y],x);
     }
    }
   }
   double[] vals=new double[6];int rows=0,lit=0;
   for(int y=0;y<H;y++){
    if(left[0][y]>right[0][y]||left[1][y]>right[1][y])continue;
    int l=ww,r=-1;
    for(int x=0;x<ww;x++)if((bits[y*ww+x]&(1<<k))!=0){l=min(l,x);r=x;}
    if(r<l)continue;
    scan.println(pose+" "+names[view]+" "+id(k)+" "+y+" "+l+" "+(r+1));rows++;
    for(int m=0;m<2;m++){
     double a=left[m][y]-l,b=right[m][y]-r-1;
     vals[m]+=(abs(a)+abs(b))/2;vals[m+2]+=abs(a+b)/2;vals[m+4]+=abs(a-b);
    }
    if(cnt[y][0]*cnt[y][8]==0)continue;
    for(int x=l;x<=r;x++){
     if(owner[y*ww+x]!=k+1)continue;
     double t=(x+.5-l)/(r+1-l);
     if(view>=3&&view<=5)t=1-t;
     int a=(int)(8*t);if(cnt[y][a]*cnt[y][a+1]==0)continue;
     double u=mix(dz[y][a]/cnt[y][a],dz[y][a+1]/cnt[y][a+1],8*t-a);
     double chord=mix(dz[y][0]/cnt[y][0],dz[y][8]/cnt[y][8],t);
     double w=sin(PI*t)*smooth(pitch/.28)*smooth((y-grid[0][1])/36)*smooth((grid[7][1]-y)/55);
     int delta=(int)round(w*max(-7,min(7,(u-chord)*1.25)));
     if(delta==0)continue;
     int rgb=canvas.getRGB(x,y),col=rgb&0xff000000;
     for(int a1=0;a1<24;a1+=8)col|=max(0,min(255,((rgb>>>a1)&255)+delta))<<a1;
     canvas.setRGB(x,y,col);lit++;
    }
   }
   metric.print(pose+","+names[view]+","+id(k)+","+rows);
   for(double a:vals)metric.print(","+a/max(1,rows));
   metric.println(","+lit);
  }
 }

 static void measure(){
  var area=new int[24];var vis=new int[24];var overlap=new int[24];var rev=new int[24];var filled=new int[24];var lo=new int[24];var hi=new int[24];Arrays.fill(lo,H);
  int topConflict=0,hiddenConflict=0,topRear=0,hiddenRear=0;
  int gaps=0,narrow=0,bottom=0;
  for(int y=0;y<H;y++){
   int row=0,x0=-1;
   for(int x=0;x<ww;x++){
    int mask=bits[y*ww+x];row|=mask;
    if((mask>>14)!=0){
     if(x0>=0&&x>x0+1&&y>=110+dy&&y<=430+dy){gaps+=x-x0-1;narrow++;}
     x0=x;
    }
   }
   while(row!=0){int k=Integer.numberOfTrailingZeros(row);row&=row-1;filled[k]++;lo[k]=min(lo[k],y);hi[k]=y;}
  }
  hits.println(pose+","+names[view]+","+narrow+","+gaps);
  double[][] depth=new double[24][H];
  for(int k=0;k<24;k++)for(int y=0;y<H;y++){
   var a=nodes[k];int j=0;while(j<15&&a[j+1][3]<y)j++;
   depth[k][y]=mix(a[j][4],a[j+1][4],max(0,min(1,(y-a[j][3])/max(.01,a[j+1][3]-a[j][3]))));
  }
  for(int j=0;j<bits.length;j++){
   int b=bits[j];if(b==0)continue;
   int promoted=-1;
   if(rearOwner!=null && j<rearOwner.length && rearOwner[j]>=15 && rearColor[j]!=bodyPlate.getRGB(j%ww,j/ww) && owner[j]>0 && owner[j]<15){
    int h=rearOwner[j]-1,fore=owner[j]-1;
    double gap=depth[h][j/ww]-depth[fore][j/ww];
    double w=smooth((pitch-.27)/.39)*smooth(gap/4);
    if(w>0){
     int fg=canvas.getRGB(j%ww,j/ww),bg=rearColor[j],out=0;
     for(int z=0;z<32;z+=8)out|=(int)round(mix(fg>>>z&255,bg>>>z&255,w))<<z;
     canvas.setRGB(j%ww,j/ww,out);
     if(w>=.5){owner[j]=h+1;promoted=h;}
    }
   }
   if(q==2&&pitch>.46&&j<ww*320&&owner[j]>=15&&rearOwner[j]>=15){
    int old=owner[j]-1,top=old;
    for(int mask=b>>>14;mask!=0;mask&=mask-1){
     int k=14+Integer.numberOfTrailingZeros(mask);
     if(coats[k]!=null&&depth[k][j/ww]>depth[top][j/ww]&&coats[k][j]!=bodyPlate.getRGB(j%ww,j/ww))top=k;
    }
    if(top!=old){
     double w=smooth((pitch-.46)/.3254)*smooth((depth[top][j/ww]-depth[old][j/ww])/4);
     canvas.setRGB(j%ww,j/ww,blendColor(canvas.getRGB(j%ww,j/ww),coats[top][j],w));
     if(w>=.5){owner[j]=top+1;promoted=top;}
    }
   }
   if(owner[j]>0)vis[owner[j]-1]++;
   while(b!=0){int i=Integer.numberOfTrailingZeros(b);b&=b-1;area[i]++;if(Integer.bitCount(bits[j])>1)overlap[i]++;
    for(int r=b;r!=0;r&=r-1){int k=Integer.numberOfTrailingZeros(r);
     int f=promoted==i||promoted==k?promoted:order[i]>order[k]?i:k;
     if((depth[i][j/ww]-depth[k][j/ww])*(f==i?1:-1) < -2){
       rev[f]++;
       if(owner[j]==f+1){topConflict++;if(k>=14)topRear++;}
       else{hiddenConflict++;if(k>=14)hiddenRear++;}
     }}
   }
  }
  for(int k=0;k<24;k++){
   if(k==0&&pose.startsWith("bow"))System.out.printf("%s,%s,%d,%d,%d,%d%n",pose,names[view],topConflict,hiddenConflict,topRear,hiddenRear);
   double len=0,gl=0,werr=0,e=0,peak=0;int n=0,inside=0;
   for(int j=0;j<=16;j++){
    var p=nodes[k][j];if(j>0){var z=nodes[k][j-1];len+=hypot(p[2]-z[2],p[3]-z[3]);gl+=hypot(p[5]-z[5],p[6]-z[6]);}
    int y=(int)round(p[6]),l=ww,r=-1;for(int x=0;x<ww;x++)if((bits[y*ww+x]&(1<<k))!=0){l=min(l,x);r=x;}
    if(r>=0){n++;double err=abs((l+r+1)*.5-p[5]);peak=max(peak,err);e+=err;werr+=abs(r-l+1-p[7]);if(p[2]>=l&&p[2]<=r+1)inside++;}
   }
   if(n==0||area[k]==0)throw new Error(pose+id(k));
   stats.printf("%s,%s,%s,%.3f,%.3f,%d,%d,%.3f,%.3f,%.3f,%d,%d,%d,%d,%d,%d,%d,%d%n",pose,names[view],id(k),len,gl,n,inside,e/n,peak,werr/n,area[k],vis[k],overlap[k],rev[k],order[k],lo[k],hi[k],hi[k]-lo[k]+1-filled[k]);
  }
 }
 static void overlay(BufferedImage im)throws Exception{
  var z=im.createGraphics();quality(z);
  for(int i=23;i>=0;i--)for(int j=1;j<=16;j++){
   var a=nodes[i][j-1];var b=nodes[i][j];int x=(int)((a[2]+b[2])/2),y=(int)((a[3]+b[3])/2);
   boolean seen=owner[ww*y+x]==i+1;
   var link=new Line2D.Double(a[2],a[3],b[2],b[3]);
   z.setStroke(new BasicStroke(seen?2.8f:1.4f));z.setColor(new Color(12,20,44,seen?200:80));z.draw(link);
   z.setColor(seen?Color.WHITE:new Color(0,193,220,190));z.setStroke(seen?new BasicStroke(1.35f):new BasicStroke(1,0,0,1,new float[]{3,3},0));z.draw(link);
   if(j%4==0){z.setColor(j==16?Color.ORANGE:Color.WHITE);z.fill(new Ellipse2D.Double(b[2]-1.6,b[3]-1.6,3.2,3.2));}
  }
  for(var p:bodyPts){z.setColor(new Color(0x9e2544));z.setStroke(new BasicStroke(2));z.draw(new Ellipse2D.Double(p[0]-4,p[1]-4,8,8));}
  z.dispose();
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);Path dev=Path.of(args[0]);mode=4;ink=false;
  for(String dir:new String[]{"art","bones"})Files.createDirectories(Path.of(dir));
  var legacy=new HashMap<String,double[][][]>();
  try(var old=Files.newBufferedReader(Path.of("prior.txt"))){
   for(String line;(line=old.readLine())!=null;){
    var a=line.split(" ");var block=new double[24][17][];
    for(int j=0;j<7;j++)numbers(old);
    for(var chain:block)for(int j=0;j<=16;j++)chain[j]=numbers(old);
    legacy.put(a[0]+" "+a[1],block);
   }
  }
  readCurve();var input=Files.newBufferedReader(Path.of("draw.txt"));stats=new PrintWriter("shape"+(args.length>2?args[2]:"")+".csv");
  stats.println("pose,view,lock,projectedLength,guideLength,sections,boneInside,meanCenterError,maxCenterError,meanWidthError,area,visible,overlap,depthConflictPairs,order,firstY,lastY,missingRows");hits=new PrintWriter("spaces"+(args.length>2?args[2]:"")+".csv");hits.println("pose,view,rearRuns,rearPixels");
  for(String line;(line=input.readLine())!=null;){
   pose=line.split(" ")[0];String v=line.split(" ")[1];view=Arrays.asList(names).indexOf(v);q=min(view,8-view);flip=view>4?-1:1;
   for(int i=0;i<7;i++)bodyPts[i]=numbers(input);
   for(var a:nodes)for(int j=0;j<=16;j++)a[j]=numbers(input);
   if(args.length>1&&!pose.matches(args[1]))continue;
   yaw=Double.parseDouble(line.split(" ")[2]);pitch=Double.parseDouble(line.split(" ")[3]);setupMotion();

   var shifts=new double[24][17][2];
   for(int k=14;k<24;k++)for(int j=0;j<=16;j++)shifts[k][j]=move[k][j].clone();

   var src=legacy.get(pose+" "+v);
   for(int k=14;k<24;k++)for(int j=0;j<=16;j++){
    double[] a=nodes[k][j];double[] z=src[k][j];
    for(int l=0;l<2;l++){double t=a[l+2];a[l+2]=z[l+2];z[l+2]=t;}
   }
   setupMotion();
   for(int k=14;k<24;k++)for(int j=0;j<=16;j++){
    double[] a=nodes[k][j];
    for(int l=0;l<2;l++){
     a[l+2]=src[k][j][l+2];
     move[k][j][l]=mix(move[k][j][l],shifts[k][j][l],smooth((a[1]-(q==2?300:590))/130));
    }
   }
   Arrays.fill(bits,0);Arrays.fill(owner,0);ord=0;
   String file=pose+"-"+v+".png";var base=ImageIO.read(dev.resolve("base-body-v1/motion-v5/art/"+file).toFile());
   var im=new BufferedImage(ww,H,2);bodyPlate=base;Arrays.fill(coats,null);canvas=im;rearOwner=null;g=im.createGraphics();quality(g);g.translate(592,0);g.scale(flip,1);
   if(q==0)drawFront(base);else angled(base);g.dispose();
   if(q==1){var c=im.createGraphics();c.setComposite(AlphaComposite.DstOver);c.drawImage(base,0,0,null);c.dispose();}if(ord!=24)throw new Error(file+ord);
   measure();curve();ImageIO.write(im,"png",new File("art/"+file));overlay(im);ImageIO.write(im,"png",new File("bones/"+file));
   if(view==7){stats.flush();System.out.println(pose);}
  }
  scan.close();metric.close();stats.close();hits.close();
 }
}
