import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import javax.imageio.ImageIO;import java.util.*;
class Verify{
 public static void main(String[] args)throws Exception{
 System.out.println("view,item,skinPixels,notOpaque,transparent");
 for(int i=0;i<8;i++){
 Uniform.i=i;Uniform.m=Math.min(i,8-i);Uniform.project();String v=Uniform.V[i];
 var b=Uniform.read("../base-body-v1/"+(i==0?"front-v1/idle":"idle-v1/"+v));
 if(true)b=Uniform.read("projection/"+v);for(int k=2;k<=3;k++){
 var plate=Uniform.empty();Uniform.setup(plate);int s=i<4?0:1;if(Uniform.m!=2)Uniform.foot(s,k==3);Uniform.foot(1-s,k==3);Uniform.g.dispose();
 int n=0,m=0,t=0;for(int y=1450;y<1550;y++)for(int x=200;x<800;x++){
 int c=b.getRGB(x,y),a=plate.getRGB(x,y)>>>24;
 if((c>>>24)>185&&(c>>16&255)>165&&(c>>16&255)-(c&255)>20){n++;if(a<255)m++;if(a==0)t++;}
 }
 System.out.println(v+","+Uniform.K[k]+","+n+","+m+","+t);
 }}}}class Uniform{
 static final String[] V={"front","left45","left90","left135","back","right135","right90","right45"},K={"shirt","skirt","socks","shoes"},J={"頭","首","胸","腰","肩","肘","手首","手","股","膝","足首","足先"};
 // head neck chest waist, R then L shoulder elbow wrist palm hip knee ankle toe
 static int[][] pts={
 {150,61,150,102,150,144,150,190,114,123,110,184,94,244,92,261,130,227,132,319,132,430,131,457,186,123,190,184,206,244,208,261,170,227,168,319,168,430,169,457},
 {149,60,149,103,145,144,147,190,124,122,120,181,100,241,96,258,131,226,130,317,135,429,117,456,178,123,185,184,197,244,196,261,166,227,161,321,163,433,143,459},
 {150,58,149,103,144,145,148,190,149,122,148,181,142,239,140,256,148,226,144,318,151,429,124,456,156,123,154,183,147,243,146,261,154,227,148,320,154,432,124,457},
 {150,58,148,103,149,144,147,190,177,122,182,180,197,240,199,258,166,225,163,317,169,428,155,450,123,123,116,184,99,245,94,263,130,228,131,321,137,433,122,455},
 {150,59,150,102,150,144,150,190,186,123,190,184,206,244,208,261,170,227,168,319,168,430,169,457,114,123,110,184,94,244,92,261,130,227,132,319,132,430,131,457},
 {149,58,148,102,146,143,148,190,123,122,115,182,100,243,100,261,131,227,125,319,124,431,139,449,172,122,178,182,194,241,196,258,165,226,157,316,155,429,175,453},
 {147,58,145,103,150,145,149,190,140,123,141,184,146,244,147,261,144,227,151,320,141,432,172,457,146,122,147,181,151,240,152,257,150,226,149,319,144,430,173,456},
 {151,60,150,102,154,145,150,190,117,122,112,184,103,243,102,260,133,227,131,321,132,433,153,459,171,122,177,182,193,241,196,258,165,226,159,316,156,428,178,455}};
 static Graphics2D g;static int i,m;static int[] a;static BufferedImage body;
 static int ink=0x30354d;
 static Color c(int v){return new Color(v);}
 static Graphics2D gg(BufferedImage b){Graphics2D q=b.createGraphics();q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);q.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);return q;}
 static Path2D p(double...t){Path2D q=new Path2D.Double();q.moveTo(t[0],t[1]);for(int j=2;j<t.length;){double x=t[j++];if(x==-1)q.quadTo(t[j++],t[j++],t[j++],t[j++]);else q.lineTo(x,t[j++]);}return q;}
 static void line(Shape q,int col,double w){g.setStroke(new BasicStroke((float)w,1,1));g.setColor(c(col));g.draw(q);}
 // Displace only the outer seam. The bell and its derivative vanish at the joins.
 static double bell(double y,double center,double span){
  double u=(y*1586/480-center)/span;
  return Math.abs(u)>=1?0:Math.pow(1-u*u,2);
 }
 static double shift(double x,double y,boolean sleeve){
  if(i==3 && x<120)return (4.4*bell(y,443,16)-3.25*bell(y,490,30)+(sleeve?-2.35*bell(y,498,28)+2.10*bell(y,570,41)+5.6*bell(y,634,29)+1.20*bell(y,592,17)-6.15*bell(y,723,32):0))*300/992;
  if(i==5 && x>170)return -(7.35*bell(y,440,32)+1.3*bell(y,426,15)+1.45*bell(y,445,17)-2.6*bell(y,511,30)+.72*bell(y,566,25)+1.74*bell(y,588,12)+5.55*bell(y,628,23)+1.85*bell(y,627,13)+1.45*bell(y,625,10)+(sleeve?-2.05*bell(y,487,21)-1.5*bell(y,520,18)+1.6*bell(y,702,21)+3.8*bell(y,754,21):0))*300/992;
  return 0;
 }
 static Path2D seam(double[] t){
  Path2D q=new Path2D.Double();double x=t[0],y=t[1];
  q.moveTo(x+shift(x,y,t.length>48),y);
  for(int j=2;j<t.length;){
   double a=t[j++];
   if(a!=-1){x=a;y=t[j++];
   if(i==5&&y==103&&j==t.length){q.quadTo(176,106,x,101.5);continue;}
   q.lineTo(x+shift(x,y,t.length>48),y);continue;}
   double b=t[j++],c=t[j++],d=t[j++],e=t[j++];
   double low=Math.min(y,e),high=Math.max(y,e);
   if((i==3&&x<120&&low<(t.length>48?227:158)&&high>128)||(i==5&&x>170&&((low<164&&high>123)||(low<(t.length>48?235:200)&&high>162)))){
    for(int k=1;k<=32;k++){
     double u=k/32.,v=1-u,X=v*v*x+2*u*v*b+u*u*d,Y=v*v*y+2*u*v*c+u*u*e;
     double h=(k-.5)/32.,l=1-h,M=l*l*x+2*h*l*b+h*h*d,N=l*l*y+2*h*l*c+h*h*e;
     var last=q.getCurrentPoint();double end=X+shift(X,Y,t.length>48);
     q.quadTo(2*(M+shift(M,N,t.length>48))-(last.getX()+end)/2,2*N-(last.getY()+Y)/2,end,Y);
    }
   }else q.quadTo(b,c,d,e);
   x=d;y=e;
  }
  return q;
 }
 static void draw(int col,double...t){paint(false,col,t);}
 static void paint(boolean outer,int col,double...t){Path2D q=p(t);q.closePath();Rectangle2D r=q.getBounds2D();if(outer){q=seam(t);q.closePath();}Color b=c(col);g.setPaint(new GradientPaint((float)r.getX(),(float)r.getY(),b,(float)r.getMaxX(),(float)r.getMaxY(),new Color(b.getRed()*9/10,b.getGreen()*9/10,b.getBlue()*9/10)));g.fill(q);line(q,ink,.53);}
 static void shade(double...t){g.setColor(new Color(32,29,76,51));g.fill(p(t));}
 static void dot(double x,double y,double r,int color){Shape h=new Ellipse2D.Double(x-r,y-r,2*r,2*r);g.setColor(c(color));g.fill(h);line(h,ink,.48);}
 static boolean near(int s){return m==0||m==4||s==(i<4?1:0);}
 // Project the diagonal limbs inward in screen space. Keep the torso and all y coordinates fixed.
 static double smooth(double t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 static double legShift(double y){return (i==3?6+2*(1-smooth((y-375)/53)):8)*smooth((y-284)/68);}
 static double armShift(double y){return 8*smooth((y-168)/70)+(i==3?6.45:4.35)*smooth((y-184)/45);}
 static double fan(double h,boolean left){
  double amount=i==3?(left?9:6):(left?12:8);
  return amount*smooth((h-242)/13)*(1-smooth((h-266)/10));
 }
 static void project(){
  a=pts[i].clone();if(i==7){a[10]+=2;a[12]+=2;} if(i==1){a[12]+=6;a[14]+=9;a[28]-=3;a[30]-=4;} if(m!=3)return;
  for(int s=0;s<2;s++){
   int j=8+s*16,sign=a[j]<150?1:-1;
   for(int k=0;k<16;k+=2)a[j+k]+=sign*(int)Math.round(k<8?armShift(a[j+k+1]):legShift(a[j+k+1]));
   a[j+6]-=sign*(int)Math.round(fan(a[j+7],sign>0)*300/992.);
   if(i==3){a[j+12]-=3;a[j+14]-=3;}
   if(i==5&&s==1){a[j+13]-=2;a[j+15]-=2;}
  }
  a[26]+=i==3?3:-5;
 }
 static double bell(double y,double a,double b,double c,double d){
  return smooth((y-a)/(b-a))*(1-smooth((y-c)/(d-c)));
 }
 static BufferedImage reference(BufferedImage input){
  BufferedImage src=previous(input);
  // Smooth local projection of the underdrawing. Positive dx moves the limb right.
  var out=empty();out.setRGB(0,0,992,1586,src.getRGB(0,0,992,1586,null,0,992),0,992);
  for(int y=630;y<850;y++)for(int j:new int[]{8,24}){
   if(m==2&&!near((j-8)/16))continue;
   int cx=(int)Math.round((a[j+4]-(i==7&&j==8?2:0))*992./300);boolean left=cx<495;
   double fore=bell(y,638,727,765,806),wrist=bell(y,766,792,810,843);
   double dx=switch(i){
    case 0 -> (left?-1:1)*(6*fore+(left?0:1)*wrist);
    case 1 -> left?-8*bell(y,697,758,770,797):11*bell(y,697,758,777,797)+3*bell(y,779,790,799,807);
    case 2 -> -8*bell(y,699,744,778,810);
    case 3 -> left?-4*bell(y,681,731,748,786):0;
    case 4 -> (left?1:-1)*(left?6:5)*bell(y,781,799,810,843);
    case 6 -> 7*bell(y,687,740,778,813);
    case 7 -> left?1*wrist:10.6*fore-2*wrist;
    default -> 0;};
   double widen=(i==0||i==4||i==7)?2*bell(y,781,796,814,843):0;
   if(dx==0&&widen==0)continue;
   for(int x=cx-82;x<=cx+82;x++){
    double dist=x-cx;
    double u=x-(dx+widen*Math.max(-1,Math.min(1,dist/16)))*(1-smooth((Math.abs(dist)-28)/53));
    out.setRGB(x,y,src.getRGB((int)Math.round(u),y));
   }
  }
  // Restrict the correction to the limb. Keep joint origins and wrist stations fixed.
  if(i==5)adjust(out,585,603,624,678,712,-8,20,56);
  if(i==0){
   adjust(out,304,827,851,872,899,9,18,53);
   adjust(out,688,827,851,872,899,-9,18,53);
  }
  if(i==7){
   adjust(out,508,304,324,340,363,12,6,53);
   adjust(out,600,549,586,603,645,10,9,46);
  }
  if(i==5)adjust(out,608,410,448,515,580,-9,8,45);
  if(i==2){
   adjust(out,488,624,670,728,778,15,17,52);
   adjust(out,477,308,328,351,369,-8,6,42);
  }
  if(i==1)adjust(out,475,313,327,337,352,-5,5,42);
  if(i==5)adjust(out,602,424,455,494,538,-5,8,40);
  if(i==3)adjust(out,609,833,850,865,888,-7,7,29);
  if(i==5){
   adjust(out,364,840,858,874,896,7,7,29);
   adjust(out,601,400,430,505,544,-3,5,32);
  }
  if(i==2)adjust(out,495,710,747,757,783,5,14,41);
  if(i==0){
   adjust(out,358,357,382,408,442,-7,12,48);
   adjust(out,634,357,382,408,442,7,12,48);
  }
  if(i==6)adjust(out,489,1385,1411,1427,1445,5,5,31);
  if(i==3){
   adjust(out,370,427,464,502,545,5,9,39);
   adjust(out,357,608,628,653,690,5,8,36);
  }
  if(i==5)adjust(out,599,382,403,500,558,-3,7,28);
  if(i==3){
   adjust(out,372,438,470,501,539,4,8,33);
   adjust(out,360,607,634,646,692,3,7,33);
  }
  if(i==5){
   adjust(out,597,413,445,506,547,-3,8,31);
   adjust(out,612,597,624,685,736,-6,10,36);
  }
  if(i==7){
   adjust(out,348,454,481,512,540,5,7,35);
   adjust(out,338,607,634,682,737,6,10,39);
   adjust(out,599,436,467,498,543,-4,8,39);
   adjust(out,629,620,650,705,747,-3,14,42);
  }
  if(i==5)adjust(out,608,611,630,699,742,-4,9,35);
  if(i==7){
   adjust(out,335,620,647,704,745,6,13,40);
   adjust(out,635,646,673,708,749,-3,14,39);
  }
  if(i==3)adjust(out,380,423,437,446,469,2,6,24);
  if(i==5){
   adjust(out,595,405,417,432,448,-1,5,21);
   adjust(out,605,599,619,652,687,-3,9,29);
  }
  if(i==7){
   adjust(out,600,445,478,512,545,-4,9,31);
   adjust(out,597,409,454,504,542,-3,12,38);
   adjust(out,338,620,655,694,733,3,13,40);
   adjust(out,338,622,646,690,721,3,10,34);
  }
  if(i==5)adjust(out,607,506,545,559,577,-1,14,41);
  if(i==5)adjust(out,614,572,592,609,627,-1,4,6);
  if(i==3)adjust(out,361,595,628,675,712,5,13,38);
  if(m==3||i==7)alignElbow(out);
  if(i==7)registerWrist(out);
  return out;
 }
 static void adjust(BufferedImage out,int x0,int a,int b,int c,int d,double move,int core,int radius){
  for(int y=a;y<d;y++){
   int[] row=out.getRGB(0,y,992,1,null,0,992);
   for(int x=x0-radius;x<=x0+radius;x++){
    double shift=move*bell(y,a,b,c,d)*(1-smooth((Math.abs(x-x0)-core)/(double)(radius-core)));
    out.setRGB(x,y,row[(int)Math.round(x-shift)]);
   }
  }
 }
 static BufferedImage previous(BufferedImage src){
  if(i==1){
   BufferedImage b=empty(); Graphics2D g2=gg(b);
   for(int y=0;y<1586;y++){
    double u=smooth((y-638)/143.),v=smooth((y-808)/53.);
    int l=(int)Math.round(20*u+10*v),r=(int)Math.round(10*smooth((y-673)/90.)+3*v);
    // Align the forearm and wrist silhouettes with fixed elbow and wrist guides.
    l+=(int)Math.round(7*smooth((y-580)/46.)*(1-smooth((y-651)/49.)));
    r-=(int)Math.round(6*smooth((y-778)/20.)*(1-smooth((y-810)/20.)));
    if(y>934){l=r=0;}
    int p=(int)Math.round(405-42*u),q=(int)Math.round(610-3*u);
    g2.drawImage(src,p,y,q,y+1,p,y,q,y+1,null);
    int widen=(int)Math.round(7*smooth((y-780)/14.)*(1-smooth((y-803)/15.)));
    if(widen>0){
     int mid=343-l;
     g2.drawImage(src,l,y,343,y+1,0,y,mid,y+1,null);
     g2.drawImage(src,343,y,p+l+widen,y+1,mid,y,p,y+1,null);
    }else g2.drawImage(src,l,y,p+l,y+1,0,y,p,y+1,null);
    g2.drawImage(src,q-r,y,992-r,y+1,q,y,992,y+1,null);
   }g2.dispose();return b;
  }
  if(m!=3)return src;
  BufferedImage target=empty();Graphics2D q=gg(target);
  for(int y=0;y<1586;y++){
   double h=y*480./1586;
   int arm=(int)Math.round(armShift(h)*992/300.),leg=(int)Math.round(legShift(h)*992/300.);
   if(h<284){
    int left=(int)Math.round((i==3?128-18*smooth((h-186)/38):124-15*smooth((h-180)/48))*992/300.);
    int right=(int)Math.round((i==3?169+19*smooth((h-173)/58):187)*992/300.);
    if(h>276){left=360;right=620;}
    int wrist=i==5?(int)Math.round(7*smooth((h-228)/11)*(1-smooth((h-242)/12))):0;
    if(i==3)wrist=(int)Math.round(3*smooth((h-229)/8)*(1-smooth((h-242)/8)));
    int ra=arm-wrist-(int)Math.round(fan(h,false)),la=arm-(int)Math.round(fan(h,true));
    q.drawImage(src,right-ra,y,992-ra,y+1,right,y,992,y+1,null);
    q.drawImage(src,left,y,right,y+1,left,y,right,y+1,null);
    q.drawImage(src,la,y,left+la,y+1,0,y,left,y+1,null);
   }else{
    if(i==3)leg+=(int)Math.round(2*smooth((h-355)/20)*(1-smooth((h-383)/21)));
    int split=(int)Math.round((i==3?148+5*smooth((h-300)/60)-5*smooth((h-420)/30):145-3*smooth((h-320)/35)+4*smooth((h-435)/13))*992/300.);
    for(int k=0;k<=1;k++){
     boolean l=(i==3)==(k==1);
     int x=l?0:split,z=l?split:992,d=(l?leg:-leg)-(i==3?(int)Math.round(10*smooth((h-382)/44)):0);
     int row=y+(i==5&&!l?(int)Math.round(7*smooth((h-385)/42)):0); q.drawImage(src,x+d,y,z+d,y+1,x,row,z,row+1,null);
    }
   }
  }
  q.dispose();return target;
 }
 // Smoothly narrow only the outside of the sleeve. Leave the undershirt edge at y=505 clear.
 static double sleeveInset(double y,boolean left){
  double py=y*1586/480;
  // The uniform bridges the ends of the short sleeves without following their flare.
  double cap,arm;
  if(i==4){
   cap=left?4.1*bell(py,421,462,484,540):6.05*bell(py,416,456,483,541);
   arm=left?5.0*bell(py,493,536,542,583):4.75*bell(py,491,537,548,586);
   cap+=(left?4.6:4.3)*bell(py,443,489,500,548);
  }else{
   cap=(left?5.55:5.15)*bell(py,416,449,487,544);
   arm=left?5.95*bell(py,489,541,550,587):2.8*bell(py,490,537,555,587);
   cap+=(left?1.1:.15)*bell(py,451,489,506,540);
  }
  double shoulder=left?(i==4?5.6:7.4)*bell(py,375,398,407,451)
                      :4.15*bell(py,381,405,416,449);
  double upper=i==4?3.12*bell(py,420,449,475,508)
                   :(left?2.1:0.74)*bell(py,421,451,467,494);
  return (left?1:-1)*300/992.0*(cap+arm+shoulder+upper);
 }
 static double[] refineSleeve(double[] p, boolean left){
  var result=new java.util.ArrayList<Double>();
  result.add(p[0]+(left?sleeveInset(p[1],true):0)); result.add(p[1]);
  for(int j=2;j<p.length;){
   if(p[j]!=-1){result.add(p[j++]);result.add(p[j++]);continue;}
   double x=p[j-2],y=p[j-1],cx=p[j+1],cy=p[j+2],ex=p[j+3],ey=p[j+4];
   boolean outer=left?j>=p.length-10:j>=7&&j<(i==4?22:17);
   if(!outer){for(int k=0;k<5;k++)result.add(p[j++]);continue;}
   for(int k=1;k<=12;k++){
    double t=k/12.,u=1-t,m=t-1/24.,n=1-m;
    double bx=u*u*x+2*t*u*cx+t*t*ex,by=u*u*y+2*t*u*cy+t*t*ey;
    double mx=n*n*x+2*m*n*cx+m*m*ex,my=n*n*y+2*m*n*cy+m*m*ey;
    bx+=sleeveInset(by,left); mx+=sleeveInset(my,left);
    int size=result.size();
    double qx=2*mx-(result.get(size-2)+bx)*.5,qy=2*my-(result.get(size-1)+by)*.5;
    java.util.Collections.addAll(result,-1.,qx,qy,bx,by);
   }
   j+=5;
  }
  return result.stream().mapToDouble(Double::doubleValue).toArray();
 }
 // Translate cuff and projected wrist together, easing back before the palm centre.
 static void registerWrist(BufferedImage b){
  for(int y=768;y<851;y++){
   double dx=6*bell(y,768,784,814,851);
   int[] row=b.getRGB(0,y,992,1,null,0,992);
   for(int x=277;x<409;x++){
    double t=x-dx*(1-smooth((x-371)/38.));
    int j=(int)t,p=row[j],q=row[j+1],rgb=0;
    if(p==q||t==j){b.setRGB(x,y,p);continue;}
    double l=(p>>>24)*(1-(t-j)),r=(q>>>24)*(t-j);
    if(l+r>0)for(int k=0;k<24;k+=8)rgb|=(int)Math.round((((p>>>k)&255)*l+((q>>>k)&255)*r)/(l+r))<<k;
    b.setRGB(x,y,rgb|((int)Math.round(l+r)<<24));
   }
  }
 }
 static void alignElbow(BufferedImage b){alignEdge(b,false);}
 static void alignEdge(BufferedImage b,boolean cuff){
  int c=cuff?317:i==7?370:i==3?390:582;
  for(int y=cuff?738:530;y<(cuff?780:i==7?690:650);y++){
   double dx=cuff?7*bell(y,738,760,765,780):i==7?5.85*bell(y,530,566,610,634)+2.55*bell(y,584,601,611,629)+3.55*bell(y,616,642,660,690):i==5?-6*bell(y,534,561,592,630)-11.3*bell(y,572,598,604,631):6.1*bell(y,529,566,612,637)+1.9*bell(y,593,606,610,624);
   int[] row=b.getRGB(0,y,992,1,null,0,992);
   for(int x=c-90;x<=c+90;x++){
    double t=x-dx*(cuff?1-smooth((x-329)/29.):1-smooth((Math.abs(x-c)-32)/54.));
    int j=(int)t,p=row[j],q=row[j+1],rgb=0;
    if(p==q||t==j){b.setRGB(x,y,p);continue;}
    double l=(p>>>24)*(1-(t-j)),r=(q>>>24)*(t-j);
    if(l+r>0)for(int k=0;k<24;k+=8)rgb|=(int)Math.round((((p>>>k)&255)*l+((q>>>k)&255)*r)/(l+r))<<k;
    b.setRGB(x,y,rgb|((int)Math.round(l+r)<<24));
   }
  }
 }
 // Separate the sleeve and band at the curved stitch line. Preserve silhouette alpha.
 static void cuffSeam(BufferedImage b){
  Graphics2D h=gg(b);h.setComposite(AlphaComposite.SrcAtop);
  Path2D seam=new Path2D.Double();seam.moveTo(329,783.9);
  seam.curveTo(338.8,780.6,356,780.3,366.7,785.5);
  Path2D cloth=(Path2D)seam.clone();
  cloth.lineTo(363.4,770);cloth.lineTo(352,765.5);cloth.lineTo(329,765.5);cloth.lineTo(328.2,774);cloth.closePath();
  h.setPaint(new GradientPaint(330,767,new Color(0x7ba7e1),364,783,new Color(0x709cd4)));
  h.fill(cloth);
  h.setStroke(new BasicStroke(1.65f,1,1));h.setColor(c(ink));h.draw(seam);
  h.dispose();
 }
 static void arm(int s,boolean cuffOnly){
  if(((m!=3||s!=1)&&(i!=7||s!=0))||hideArms){drawArm(s,cuffOnly);return;}
  Graphics2D save=g;BufferedImage layer=empty();setup(layer);drawArm(s,cuffOnly);g.dispose();g=save;alignElbow(layer);
  if(i==7){alignEdge(layer,true);registerWrist(layer);cuffSeam(layer);}
  Shape prior=g.getClip();Area clip=new Area(new Rectangle2D.Double(0,0,300,480));
  clip.subtract(new Area(new Rectangle2D.Double(0,530*480./1586,300,(i==7?160:120)*480./1586)));
  if(i==7)clip.subtract(new Area(new Rectangle2D.Double(0,738*480./1586,300,94*480./1586)));
  g.clip(clip);drawArm(s,cuffOnly);g.setClip(prior);
  AffineTransform old=g.getTransform();g.setTransform(new AffineTransform());
  g.drawImage(layer,0,530,992,i==7?690:650,0,530,992,i==7?690:650,null);
  if(i==7)g.drawImage(layer,0,738,992,832,0,738,992,832,null);
  g.setTransform(old);
 }
 static void drawArm(int s,boolean cuffOnly){
 int j=8+s*16;double h=a[j],e=a[j+2]-(i==7&&s==0?2:s==1&&m==3?(i==3?3:-5):0),w=a[j+4]-(i==7&&s==0?2:0),y=a[j+5],d=Math.signum(w-h);
 if(hideArms)return; if(!cuffOnly){
 double r=near(s)?9.6:8.6,b=near(s)?8.1:7.1;
 double v=w+(e-w)*.4;
 if(m==2)v+=i==2?1.75:-1.75;
 double bow=i==2?6.45:0, inset=i==5&&s==1?2.1:i==7&&s==1?1.79:0;
 double taper=i==5&&s==1?2.03:i==7&&s==1?.78:0;
 double edgeTrim=i==3&&s==1?3.12:i==7&&s==0?2.52:0;
 boolean straight=i==0||i==4;
 double left=straight&&d<0?1:0,right=straight&&d>0?1:0;
 double lower=i==0?3.18:1.86;
 if(i==1)v+=s==1?-1.45:.7;
 double upperTrim=i==0?1.65:left>0?.38:.75;
 double elbowTrim=i==0?1.35:.25;
 double foreTrim=i==0?1.05:left>0?.51:.24;
 double[] sleeve={h-12+left*(i==4?3.52:3.23)+(i==3&&s==1?4.69:0),121,-1,h-7,104,h+9-right*2.35-inset*.6,115,-1,h+15-right*(i==4?7.82:5.67)-inset*2.73+(i==2?4:0),120,h+13-right*(i==0?1.05:.84)-inset*2.73+(i==1||i==4?2:0),146,
 -1,h+12-right*(i==0?1.05:-.41)-inset*2.63,155,e+r-right*upperTrim+bow*.33-(i==5&&s==1?.65:0)-taper-(i==1&&s==1?1:m==3?-1:0),178,-1,e+r-right*elbowTrim+bow*.56-taper+(i==1&&s==1?-1:m==3?1.5:.5),184,(e+v)*.5+bow*.78+r-right*foreTrim-taper*(i==5?2.43:2.54),197,
 -1,v+bow*.86+r-right*lower-taper*(i==5?1.85:3.64),210,w+bow*1.48+b-right*4.80-(i==1&&s==1?1.4:0),y-17,-1,w+bow*1.28+b-right*2.55+(i==1&&s==1?-.3:1),y-11,w+5,y-8,w-5,y-8,
 -1,w+bow*1.03-b+left*2.55-1,y-11,w+bow*1.09-b+left*4.80,y-17,-1,v+bow-r+left*lower+edgeTrim*(i==7?2.95:.89),210,(e+v)*.5+bow*.78-r+left*foreTrim+edgeTrim*(i==7?2.03:1.05),197,
 -1,e+left*elbowTrim+bow*.56+edgeTrim*(i==3?.80:.85)-r-(i==1&&s==0?.8:.5),184,e+left*upperTrim+bow*.33+edgeTrim-r-(i==1&&s==1?.7:0),178,-1,h-13+edgeTrim+left*(i==0?1.28:-.37)-(i==7&&s==0?1.25:0),153,h-13+edgeTrim+left*(i==0?1.65:0)-(i==7&&s==0?1.1:0)-(i==1?1.5:0),143,-1,h+edgeTrim+left*(i==4?5.41:4.12)+(i==3&&s==1?3.28:0)-(i==6?18:14),129,h+left*(i==4?3.52:3.23)+(i==3&&s==1?4.69:0)-(i==6?15:12),121};
 // Hold the elbow contact point. Shape each side of the joint independently.
 if(i==3&&s==1){sleeve[50]+=1.65;sleeve[40]+=.87;}
 if(i==5&&s==1){sleeve[13]-=.45;sleeve[23]-=.55;}
 if(i==7&&s==0){sleeve[50]+=.72;sleeve[40]+=1.65;sleeve[37]+=2.25;sleeve[35]+=.8;}
 // Shoulder crowns and upper sleeve. Keep the cuff, elbow and torso fixed.
 if(i==3&&s==1){sleeve[0]+=.34;sleeve[57]=sleeve[0];sleeve[55]+=.17;}
 if(i==7&&s==0){sleeve[0]+=2.9;sleeve[57]=sleeve[0];sleeve[55]+=.46;}
 if(i==5&&s==1){sleeve[10]+=1.99;sleeve[8]-=3.35;}
 // Keep contact at the elbow and blend the outer seam into the cuff.
 if((i==3||i==5)&&s==1){
  // Split the upper arm quadratic. The middle point moves with both handles.
  int seg=i==3?49:12;
  double t=i==3?.37:.70,dx=i==3?.46:-.25;
  double[] q=new double[sleeve.length+5];
  System.arraycopy(sleeve,0,q,0,seg+1);
  System.arraycopy(sleeve,seg+5,q,seg+10,sleeve.length-seg-5);
  q[seg+5]=-1;
  for(int k=0;k<2;k++){
   double a0=sleeve[seg-2+k],a1=sleeve[seg+1+k],a2=sleeve[seg+3+k];
   q[seg+1+k]=(1-t)*a0+t*a1+(k==0?dx:0);
   q[seg+6+k]=(1-t)*a1+t*a2+(k==0?dx:0);
   q[seg+3+k]=(1-t)*q[seg+1+k]+t*q[seg+6+k];
   q[seg+8+k]=a2;
  }
  if(i==5){
   // Rejoin the previous seam before the elbow.
   double[] w2=new double[q.length+5];
   System.arraycopy(q,0,w2,0,13);
   System.arraycopy(q,17,w2,22,q.length-17);
   w2[17]=-1;
   double f=.73;
   for(int k=0;k<2;k++){
    double h0=q[10+k]-(k==0?1.99:0),h1=q[13+k]-(k==0?.30*1.99:0),h2=q[15+k]-(k==0?.09*1.99:0);
    w2[13+k]=(1-f)*h0+f*h1+(k==0?3.30:0);
    w2[18+k]=(1-f)*h1+f*h2;
    w2[15+k]=(1-f)*((1-f)*h0+f*h1)+f*w2[18+k];
    w2[20+k]=h2;
   }
   q=w2;
  }
  sleeve=q;
 }
 if(i==6&&s==0){sleeve[40]-=.14;sleeve[37]-=2.04;sleeve[35]-=3.45;}
 // Round the rear outside seam, preserving the original curves beyond the join.
 if(i==4&&right>0){
  double[] q=new double[sleeve.length+5];
  System.arraycopy(sleeve,0,q,0,8);
  System.arraycopy(sleeve,15,q,20,sleeve.length-15);
  q[12]=q[17]=-1;
  for(int k=0;k<2;k++){
   double a0=sleeve[5+k],a1=sleeve[8+k],a2=sleeve[10+k],a3=sleeve[13+k],a4=sleeve[15+k];
   double t=.79,u=.24;
   q[8+k]=(1-t)*a0+t*a1;
   q[10+k]=(1-t)*q[8+k]+t*((1-t)*a1+t*a2);
   q[13+k]=a2;
   q[18+k]=(1-u)*a3+u*a4;
   q[15+k]=(1-u)*((1-u)*a2+u*a3)+u*q[18+k];
  }
  sleeve=q;
 }
 if(straight)sleeve=refineSleeve(sleeve,left>0);
 paint((i==3||i==5)&&s==1,s==0?0x86b7f5:0xffab9a,sleeve);
 Shape detailClip=g.getClip();
 if((i==3||i==5)&&s==1)g.clip(seam(sleeve));
 shade(e-7*d,171,-1,e+2*d,176,e+5*d,189,-1,e-2*d,179,e-7*d,177);
 shade(w+bow*.47-6*d,y-12,-1,v+bow+2*d,216,v+bow+6*d,207,-1,v+bow*.7+3*d,225,w-3*d,y-11);
 shade(w+bow*.44-6,y-10,-1,w+bow*.85-1,y-19,w+6,y-11,-1,w,y-14,w-4,y-8);
 line(p(h+7*d,130,-1,e+8*d,162,e-4*d,179),0x65628a,.45);
 line(p(e-6*d,191,-1,e-2*d,183,e+4*d,182),0x65628a,.38);
 if((i==3||i==5)&&s==1)g.setClip(detailClip);
 }
 AffineTransform t=g.getTransform();g.translate(w,y);boolean alignCuff=(i==0&&s==1)||(i==4&&s==0)||(i==6&&s==0);
 boolean diagonalLeft=s==1&&(i==1||i==7);
 boolean center=(s==0&&(i==0||i==1||i==7))||(i==4&&s==1);
 g.rotate(center?(i==7?.075:.05):diagonalLeft?.025:i==2&&s==1?.05:alignCuff?(i==6?.065:.035):i==5?(s==1?.065:.025):i==3?(s==1?.08:.035):-d*.18);
 if(i==7&&s==0){
  // Cuff hem follows the dorsal wrist. Keep the top seam and button anchored.
  Path2D band=p(-5.65,-10,5.65,-10,5.65,0,-1,5.7,3.7,6.25,5.63,
   -1,.5,4.38,-5.65,5.67,-5.65,-10);
  band.closePath();
  g.setPaint(new GradientPaint(-5.65f,-10,c(0x4d86df),5.65f,2,c(0x4578c8)));
  g.fill(band);line(band,ink,.53);
 }else if(center)draw(s==0?0x4d86df:0xe76b84,-5.65,-10,5.65,-10,5.65,2,-5.65,2);else if(diagonalLeft)draw(0xe76b84,-5.65,-10,5.65,-10,5.65,2,-5.65,2);else if(alignCuff&&i!=6)draw(s==0?0x4d86df:0xe76b84,-5.5,-10,5.5,-10,5.5,2,-5.5,2);else if(i==3&&s==0)draw(0x4d86df,-6.4,-10,5.65,-10,-1,6.56,-8,6.56,-5,6.56,2,-6.4,2);else draw(s==0?0x4d86df:0xe76b84,-6.4,-10,6.4,-10,6.4,2,-6.4,2);dot(4,-4,1.1,0xfff6c2);g.setTransform(t);}
 static boolean hideArms=false; static void shirt(){
 int z=i>4?1:-1;boolean back=m>=3;
 if(!hideArms){
  if(i==6)draw(0x86b7f5,134,115,-1,123,115,124,130,134,137);
  if(i==2)draw(0xb5c8f4,133,160,-1,123,167,125,187,134,187);
  if(i==6)draw(0xb5c8f4,162,164,-1,169,170,169,187,162,187);
 }
 for(int s=0;s<2;s++)if(m!=2&&(!near(s)||m==0||m==4))arm(s,false);
 int x=a[6],r=m==0||m==4?38:m==2?25:35,mid=m==2?x+z*19:m==1?x+z*21:x;
 int h=a[2],u=m==2?17:r;
 Shape oldClip=g.getClip();
 if(m==3||i==7)g.clip(new Rectangle2D.Double(0,0,300,175));
 paint(i==3||i==5,back?0xaeabef:0xc5d9ff,h-10,103,x-u+(i==3?7.47:0),113,-1,x-u-8+(i==3?6.52:0),141,x-r+6,166,x-r+12,184,x-r+10,196,x-r+10,200,x-r+6,220,-1,x,232,x+r-6,220,x+r-10,200,x+r-10,196,x+r-12,184,x+r-6,166,-1,x+u+8-(i==5?8.67:i==7?8.18:0),141,x+u-(i==5?3.47:i==7?3.5:0),113,h+10,103);
 if(i==7)draw(0xffd1c4,mid,112,h+10,103,x+u-3.5,113,-1,x+u-.18,141,x+r-6,166,x+r-12,184,x+r-10,196,x+r-10,200,x+r-6,220,-1,(x+r-6)*(1-(x+r-6.-mid)/(2*(r-6)))+x*((x+r-6.-mid)/(2*(r-6))),220+12*((x+r-6.-mid)/(2*(r-6))),mid,226-6*Math.pow((mid-x)*1./(r-6),2));
 if(m==3||i==7){
  g.setClip(oldClip);g.clip(new Rectangle2D.Double(0,175,300,305));
 draw(back?0xaeabef:0xc5d9ff,h-10,103,x-u,113,-1,x-u-8,141,x-r+6,166,x-r+12,184,x-r+10,196,x-r+10,200,x-r+6,220,-1,x,232,x+r-6,220,x+r-10,200,x+r-10,196,x+r-12,184,x+r-6,166,-1,x+u+8,141,x+u,113,h+10,103);
  if(i==7)draw(0xffd1c4,mid,112,h+10,103,x+u,113,-1,x+u+8,141,x+r-6,166,x+r-12,184,x+r-10,196,x+r-10,200,x+r-6,220,-1,(x+r-6)*(1-(x+r-6.-mid)/(2*(r-6)))+x*((x+r-6.-mid)/(2*(r-6))),220+12*((x+r-6.-mid)/(2*(r-6))),mid,226-6*Math.pow((mid-x)*1./(r-6),2));
  g.setClip(oldClip);
 }
 if(!back&&m!=2&&i!=7)draw(0xffd1c4,mid,112,h+10,103,x+u,113,-1,x+u+8,141,x+r-6,166,x+r-12,184,x+r-10,196,x+r-10,200,x+r-6,220,-1,(x+r-6)*(1-(x+r-6.-mid)/(2*(r-6)))+x*((x+r-6.-mid)/(2*(r-6))),220+12*((x+r-6.-mid)/(2*(r-6))),mid,226-6*Math.pow((mid-x)*1./(r-6),2));
 if(i==7)g.setClip(oldClip);
 if(m==2)draw(0xb5c8f4,h,104,x+z*17,113,-1,x+z*38,140,x+z*27,156,x+z*18,184,x+z*21,196,x+z*21,219,x,225);
 if(m!=2)for(int d:new int[]{-1,1}){shade(x+d*(r-6),154,x+d*(r-12),183,x+d*12,192,x+d*(r-16),181);shade(x+d*(r-9),196,x+d*6,188,x+d*18,195);}
 for(int side:new int[]{-1,1}){
 double edge=x+side*(r-12),v=x+side*(r-8);
 shade(edge,169,-1,v+side*3,178,edge,183,-1,x+side*15,179,x+side*5,183,-1,x+side*12,176,edge,180);
 line(p(edge,175,-1,edge+side*2,179,edge,181,-1,x+side*15,177,x+side*7,182),0x756484,.38);
 }
 if(back)draw(0x947bd7,h-11,100,-1,h,104,h+11,100,h+14,109,-1,h,113,h-14,109);
 else if(m==2){
 // Continue the collar stand from the nape to the shoulder under the folded collar.
 double rear=h-z*(i==2?13.4:13.7);
 draw(0xc5d9ff,h-z*6,101.5,rear,101.1,-1,rear-z*(i==2?3.4:2.35),107.4,x-z*(i==2?18.6:21.7),118.6,
       x-z*12,120,h-z*7,108.8);
 int q=x+z*25;
 draw(i==2?0xa3d970:0x9480d9,q,122,q+z*4,137,q-z*3,141,q-z*5,124);
 draw(i==2?0xf179a0:0x47d4bf,q,120,-1,q-z*5,114,q-z*10,116,q-z*8,129,-1,q-z*4,131,q,124);
 shade(q,121,q-z*7,118,q-z*4,122,q-z*7,126);dot(q,122,2.6,0xffca55);draw(0xfff3c5,h-z*8,100,h+z*12,105,h+z*19,122,h+z*8,115,h-z*11,110);}
 else{
 draw(0xefe1ff,mid-2,113,mid+3,113,mid+3,m==1?222:225,mid-2,m==1?222:225);
 for(int k=135;k<=216;k+=16)dot(mid+.5,k,1.1,0xfffcdb);
 for(int d:new int[]{-1,1}){
 double l=m==1&&d==z?.61:1;
 draw(0xfff4cd,h+d*9,99,mid,114,mid+d*12*l,122,h+d*16,108);
 draw(d<0?0x9480d9:0xa3d970,mid,118,mid+d*15*l,137,mid+d*5*l,143,mid-d,123);
 draw(d<0?0x47d4bf:0xf179a0,mid,119,-1,mid+d*8*l,114,mid+d*17*l,117,mid+d*13*l,130,-1,mid+d*7*l,130,mid,123);
 shade(mid,121,mid+d*12*l,119,mid+d*7*l,123,mid+d*11*l,127);}
 draw(0xffca55,mid-3,117,mid+3,117,mid+3,124,mid-3,124);}
 if(m!=0&&m!=4)arm(i<4?1:0,false);
 }
 static double fold(int k){double n=(k-4)/4.;double f=m==2?.39:m==1||m==3?.30:.17;return n+f*n*(1-n*n);}
 static void skirt(){
 int x=a[6],r=m==2?23:m==0||m==4?29:27,b=m==2?37:m==0||m==4?47:43;
 int[] colors={0x7896ed,0x73bce9,0x58cec9,0x9dda8c,0xffdf80,0xffb476,0xf98398,0xd997ce,0xab8bea,0x9186cd,0x8bb2db,0x8ad9c6,0xb0d978,0xf4bf75,0xf68b75,0xdd8bd7};
 for(int k=0;k<8;k++){
 double n=fold(k),l=fold(k+1),u=x+r*n,v=x+r*l,w=x+b*n,h=x+b*l,y=272-6*n*n,t=272-6*l*l;
 draw(colors[(k+16-2*i)%16],u,187,v,187,-1,v+(h-v)*.74,218,h,t,w,y,-1,u+(w-u)*.74,218,u,187);
 shade(u,188,-1,u+(w-u)*.74,218,w,y,w+Math.min(2.8,(h-w)*.28),y-1);line(p(v-.6,193,-1,v+(h-v)*.74-.7,218,h-.8,t-1),0xffebc9,.29);}
 draw(0x585486,x-r,182,-1,x,185,x+r,182,x+r+1,191,-1,x,194,x-r-1,191);
 line(p(x-r+1,189,-1,x,192,x+r-1,189),0x9698c4,.45);
 if(m!=0&&m!=4){int j=i<4?24:8;double e=a[j+2],w=a[j+4],q=a[j+6];
 Shape save=g.getClip();if(m==3){Path2D edge=i==3?p(80,175,126.5,175,-1,126,194,123.7,200,-1,116.8,222,111.3,240,-1,111.8,250,106.8,261,106.8,273,80,273):p(80,175,122,175,-1,123,194,120,203,-1,115,228,111.5,241,-1,114,249,110,262,109,273,80,273);g.clip(AffineTransform.getTranslateInstance(i==3?6:4,0).createTransformedShape(edge));}else g.clip(p(e-10,176,e+10,176,w+6,240,q+11,260,q+8,288,q-10,288,q-11,255,w-6,239));g.drawImage(body,0,0,300,480,null);g.setClip(save);}
 }
 static void foot(int s,boolean shoe){
 int j=8+16*s,x=a[j+12],y=a[j+13],k=a[j+10];int d=m==0||m==4?1:i<4?-1:1;
 int b=m==2?31:m==0||m==4?0:m==3?13:18;
 int col=s==0?0x76b7f3:0xff9fa6,trim=s==0?0x3a69bb:0xc45683,toe=s==0?0x55d4c6:0xb98cec;
 AffineTransform t=g.getTransform();g.translate(x,y);g.scale(d,1);
 if(!shoe){int[][] calf={{128,172},{134,166},{155,155},{163,145},{172,128},{131,148},{140,140},{129,158}};
 double u=(calf[i][s]-x)*d,h=351-y;
 int[][] shin={{130,170},{135,165},{155,155},{162,145},{170,129},{131,148},{140,140},{129,157}};
 double v=(shin[i][s]-x)*d,r=i==7?15.2:m==0?12.8:m==4?14:m==2?14.2:13.6;
 draw(col,u-r,h,-1,u-r-.4,h+13,v-(i==3&&s==0?10.1:i==7?12.9:m==4?12.5:m==2?11.9:m==3?11.6:10.8),h+30,-1,-8,-24,-7.3,-10,-8,8,8+(i==6&&s==0?1.5:0),8,7.3+(i==6&&s==0?1.6:0),-10,-1,8,-24,v+(i==3&&s==1?10.7:i==7?12.9:m==4?12.5:m==2||m==3?11.6:10.8),h+30,-1,u+r+.4,h+13,u+r,h);
 draw(trim,u-r,h,-1,u,h+4,u+r,h,u+r,h+6,-1,u,h+10,u-r,h+6);
 shade(u-r+1,h+8,-1,v-8,h+31,-7,-10,-6,1,-4,-20,-1,u-6,h+25,u-r+4,h+9);
 line(p(u-r+2,h+4,-1,u,h+7,u+r-2,h+4),0xeceafa,.42);}
 if(b==0){
 draw(shoe?col:toe,-7,-1,-1,0,3,7,-1,9,15,-1,17,37,0,35,-1,-17,37,-9,15);
 if(shoe){
 draw(0x393550,-11,24,-1,0,30,11,24,11,32,-1,0,39,-11,32);
 if(m==0){draw(toe,-10,18,-1,0,13,10,18,-1,14,31,0,30,-1,-14,31,-10,18);
 draw(0xffd073,-9,10,-1,0,6,9,10,10,15,-1,0,12,-10,15);}
 else draw(trim,-9,12,-1,0,16,9,12,10,25,-1,0,30,-10,25);}
 else draw(trim,-10,22,-1,0,18,10,22,-1,14,34,0,34,-1,-14,34,-10,22);
 }else{
 double[][] reach={{0,0},{25,28},{37,37},{22,24},{0,0},{26,27.8},{39,39},{30,32}};
 double h=reach[i][s], a0=(m==2?462:m==3?(near(s)?462:460):near(s)?465:462)-y;
 double heel=m==2?12:m==3?11.4:11.5,tip=a0-6;
 if(m==3&&shoe)draw(trim,-8.4,3,8.4,3,-1,11,12,h*.6,tip-5,4,a0-4,-10,a0-4,-1,-13,14,-8.4,3);
 draw(col,-8,0,-1,0,4,8,0,-1,i==5&&s==0?14:9,i==5&&s==0?5:10,h-6,tip-8,-1,h+2,tip-6,h,tip+1,-1,h-1,a0+1,4,a0,-heel,a0-1,-1,-heel-1,15,-8,0);
 draw(trim,-9,9,-1,-3,12,1,11,4,a0-2,-heel,a0-2,-1,-heel-1,16,-9,9);
 draw(toe,h*.48,i==5&&s==0?tip-15:tip-11,-1,h+2,i==5&&s==0?tip-12:tip-8,h,tip+1,-1,h-1,a0+1,h*.39,a0-1,-1,h*.29,tip-6,h*.48,tip-11);
 if(shoe){
 if(m!=3){draw(0xffd073,6,9,11,11,-1,9,15,h*.35,tip-2,4,tip-3,-1,5,13,6,9);
 line(p(h*.49,tip-8,-1,h*.82,tip-6,h-2,tip),0xffebdd,.7);}
 else {draw(trim,-10,8,-1,-3,12,5,9,-1,10,16,10,a0-3,-heel,a0-4);line(p(-8,12,-1,-3,15,5,12),0xffe7d6,.6);}
 draw(0x393550,-heel-.6,a0-6,3,a0-6,-1,h*.8,a0-2,h+.4,a0-6,h+.4,a0-2,-1,h*.73,a0+2,3,a0-1,3,a0+1,-heel-.6,a0+1);
 line(p(3,a0-4,-1,h*.65,a0,h-1,a0-4),0x85819a,.55);}
 }g.setTransform(t);}
 static StringBuilder csv=new StringBuilder("view,side,joint,x,y,radius,farSide\n");
 static void guide(){
 for(int s=-1;s<2;s++){
 boolean far=s>=0&&!near(s);int col=s<0?0xffc64e:s==0?0x007abe:0xdc325d;
 for(int k=0;k<(s<0?4:8);k++){int j=s<0?2*k:8+s*16+2*k,h=s<0?j-2:k==0?2:k==4?6:j-2;
 if(j==0)continue;Shape l=p(a[h],a[h+1],a[j],a[j+1]);line(l,0xffffff,1.9);
 g.setStroke(new BasicStroke(.92f,1,1,1,far?new float[]{2,2}:null,0));g.setColor(c(s<0?0x905207:col));g.draw(l);}
 }
 for(int s=-1;s<2;s++)for(int k=0;k<(s<0?4:8);k++){int j=s<0?2*k:8+s*16+2*k;int x=a[j],y=a[j+1],r=s<0?7:new int[]{8,7,5,4,9,8,5,4}[k],col=s<0?0xffc64e:s==0?0x007abe:0xdc325d;
 Shape ring=new Ellipse2D.Double(x-r,y-r,2*r,2*r);g.setColor(new Color(col|0x42000000,true));g.fill(ring);line(ring,0xffffff,1.7);line(ring,col,.88);dot(x,y,2.3,col);
 csv.append(V[i]+","+(s<0?"C":s==0?"R":"L")+","+J[s<0?k:k+4]+","+Math.round(x*992./300)+","+Math.round(y*1586./480)+","+Math.round(r*992./300)+","+(s>=0&&!near(s))+"\n");}}
 static BufferedImage empty(){return new BufferedImage(992,1586,2);}
 static void write(BufferedImage b,String name)throws Exception{File f=new File(name+".png");f.getParentFile().mkdirs();ImageIO.write(b,"png",f);}
 static BufferedImage read(String n)throws Exception{return ImageIO.read(new File(n+".png"));}
 static void setup(BufferedImage b){g=gg(b);g.scale(992./300,1586./480);}
 static void render()throws Exception{
 m=Math.min(i,8-i);project();body=read("../base-body-v1/"+(i==0?"front-v1/idle":"idle-v1/"+V[i]));body=reference(body);write(body,"projection/"+V[i]);
 BufferedImage under=body;
 if(m==0||m==4||m==2){
  under=empty();Graphics2D inside=gg(under);inside.setComposite(AlphaComposite.Src);
  inside.drawImage(body,0,0,null);inside.setComposite(AlphaComposite.Clear);
  inside.dispose();
 }
 BufferedImage torso=empty();setup(torso);hideArms=true;shirt();hideArms=false;g.dispose();write(torso,"torso/"+V[i]);
 BufferedImage mark=empty();setup(mark);guide();g.dispose();write(mark,"joints/"+V[i]);
 for(int k=0;k<5;k++){
 BufferedImage plate=empty();setup(plate);
 if(k==4){shirt();skirt();if(m!=0&&m!=4)arm(i<4?1:0,false);}else if(k==0)shirt();else if(k==1)skirt();else{int s=i<4?0:1;if(m!=2)foot(s,k==3);foot(1-s,k==3);}
 g.dispose();
 if(k==0&&(m==0||m==4)){
  // Only suppress undershirt fragments outside the opaque uniform. Preserve the arm.
  for(int py=379;py<=515;py++)for(int px=310;px<682;px++){
   if(px>=365&&px<627)continue;
   int rgb=body.getRGB(px,py);
   int red=(rgb>>16)&255,green=(rgb>>8)&255,blue=rgb&255;
   if((plate.getRGB(px,py)>>>24)<255 &&
     !((rgb>>>24)>100 && red>175 && green>135 && red-blue>20))under.setRGB(px,py,0);
  }
  write(under,"under-shirt/"+V[i]);
 }
 if(k==0&&m==2){
  // Only the undershirt behind the rear collar is masked, never the source projection.
  for(int py=335;py<=398;py++)for(int px=i==2?516:397;px<(i==2?578:459);px++){
   int rgb=body.getRGB(px,py);
   int red=(rgb>>16)&255,green=(rgb>>8)&255,blue=rgb&255;
   if((plate.getRGB(px,py)>>>24)<255 &&
      !((rgb>>>24)>100 && red>175 && green>135 && red-blue>20))under.setRGB(px,py,0);
  }
  write(under,"under-shirt/"+V[i]);
 }
 BufferedImage b=empty();g=gg(b);g.drawImage(k==0||k==4?under:body,0,0,null);g.drawImage(plate,0,0,null);g.dispose();if(k==4)write(b,"waist/"+V[i]);else {write(b,"art/"+V[i]+"/"+K[k]);if(k==0)write(plate,"shirt-layer/"+V[i]);}}
 }
 public static void main(String[] args)throws Exception{for(i=0;i<Integer.parseInt(args[0]);i++)render();java.nio.file.Files.writeString(java.nio.file.Path.of("joints.csv"),csv.toString());}
}