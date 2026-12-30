import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
import static java.nio.file.Files.*;

class UniformBones {
 static Path src=Path.of("../uniform-model-v45");
 static String[] views={"front","left45","left90","left135","back","right135","right90","right45"}, items={"shirt","skirt","socks","shoes"};
 static String[] marks="head neck chest waist Rshoulder Relbow Rwrist Rhand Rhip Rknee Rankle Rtoe Lshoulder Lelbow Lwrist Lhand Lhip Lknee Lankle Ltoe".split(" ");
 static double[] cx=new double[8];
 static int view;
 static double c(){return cos(view*PI/4);}
 static double s(){return sin(view*PI/4);}
 record V(double x,double y,double z){
  double u(){return cx[view]+x*c()-z*s();}
  double depth(){return x*s()+z*c();}
  V plus(double a,double b,double d){return new V(x+a,y+b,z+d);}
  V at(V q,double t){return plus((q.x-x)*t,(q.y-y)*t,(q.z-z)*t);}
  double dist(V q){return hypot(hypot(q.x-x,q.y-y),q.z-z);}
 }
 record Link(String from,String to,int group,double width,double thick){}
 static Map<String,V> p=new LinkedHashMap<>();
 static List<Link> bones=new ArrayList<>();
 static V v(String name){return p.get(name);}
 static int group=-1;
 static void add(String from,String to,V pos,double w,double d){
  if(p.putIfAbsent(to,pos)!=null||v(from)==null||v(from).dist(pos)<.01)throw new AssertionError(to);
  bones.add(new Link(from,to,group,w,d));
 }
 static String f(String t,Object...args){return String.format(Locale.ROOT,t,args);}
 static List<String> lines(String name)throws Exception{return readAllLines(src.resolve(name));}
 static List<String> csv(String header){var a=new ArrayList<String>();a.add(header);return a;}
 static void save(String name,List<String> rows)throws Exception{writeString(Path.of(name+".csv"),String.join("\n",rows)+"\n");}
 static Map<String,V> fit=new LinkedHashMap<>();
 static int row(int k){return 1+view*20+(view==5&&k>=4?(k<12?k+8:k-8):k);}
 static void build()throws Exception{
  var hem=lines("audit-v45/hem.csv");var j=lines("joints.csv");
  for(view=0;view<8;view++)cx[view]=Double.parseDouble(hem.get(view+1).split(",")[1]);
  for(int k=0;k<20;k++){
   double xx=0,xz=0,zz=0,bx=0,bz=0,h=0,n=0;
   for(view=0;view<8;view++){
    String[] a=j.get(row(k)).split(",");
    if(!a[0].equals(views[view]))throw new AssertionError();
    double w=(view==0||view==4)?2.5:(view==5?.65:1)*((view==5?k>=12:a[6].equals("true"))?.45:1),x=Double.parseDouble(a[3])-cx[view];
    xx+=w*c()*c();xz-=w*c()*s();zz+=w*s()*s();bx+=w*c()*x;bz-=w*s()*x;
    h+=w*Double.parseDouble(a[4]);n+=w;
   }
   double det=xx*zz-xz*xz;
   fit.put(marks[k],new V((bx*zz-bz*xz)/det,h/n,(bz*xx-bx*xz)/det));
  }
  p.put("waist",fit.get("waist"));
  add("waist","chest",fit.get("chest"),0,0);add("chest","neck",fit.get("neck"),0,0);add("neck","head",fit.get("head"),0,0);
  for(String a:new String[]{"R","L"}){
   String parent="chest";
   for(String b:"shoulder elbow wrist hand hip knee ankle toe".split(" ")){
    if(b.equals("hip"))parent="waist";
    add(parent,a+b,fit.get(a+b),0,0);parent=a+b;
   }
  }
  group=0;
  add("neck","collar",new V(0,351,25),86,74);
  add("collar","knot",new V(0,398,84),20,18);
  add("chest","placket",new V(0,484,78),17,5);
  add("placket","tuck",new V(0,606,63),16,5);
  add("tuck","shirtHem",new V(0,746,63),16,5);
  for(int sign:new int[]{-1,1}){
   String a=sign<0?"R":"L";
   add("collar",a+"lapel",new V(sign*37,392,61),27,8);
   add("knot",a+"loop",new V(sign*47,400,86),43,14);
   add("knot",a+"fold",new V(sign*20,432,90),28,9);
   add(a+"fold",a+"tail",new V(sign*33,463,88),37,6);
   V shoulder=v(a+"shoulder"),elbow=v(a+"elbow"),wrist=v(a+"wrist");
   add("collar",a+"yoke",shoulder.plus(0,-32,0),46,42);
   add(a+"shoulder",a+"sleeve",shoulder.at(elbow,.43),75,70);
   add(a+"sleeve",a+"bend",elbow,62,66);
   add(a+"bend",a+"forearm",elbow.at(wrist,.67),57,55);
   add(a+"forearm",a+"cuff",elbow.at(wrist,1-22/elbow.dist(wrist)),39,45);
   add(a+"cuff",a+"edge",elbow.at(wrist,1+17/elbow.dist(wrist)),39,45);
  }
  for(int k=0;k<8;k++){
   double t=k*PI/4;
   add("waist","seam"+k,new V(99*sin(t),606,62*cos(t)),12,6);
   add("seam"+k,"hidden"+k,new V(93*sin(t),746,56*cos(t)),12,6);
  }
  group=1;
  for(int k=0;k<16;k++){
   String a=f("pleat%02d",k);double t=k*PI/8,x=sin(t),z=cos(t);
   add("waist",a+"Band",new V(110*x,606,80*z),40,8);
   add(a+"Band",a+"Top",new V(114*x,640,86*z),41,7);
   add(a+"Top",a+"Hip",new V(135*x,748,105*z),48,6);
   add(a+"Hip",a+"Hem",new V((156+4*pow(sin(2*t),2))*x,891,(122.75+3.5*pow(sin(2*t),2))*z),55,5);
  }
  for(String a:new String[]{"R","L"}){
   V foot=v(a+"ankle"),toe=v(a+"toe"),knee=v(a+"knee");
   group=2;
   add(a+"knee",a+"welt",knee.at(foot,(1167-knee.y)/(foot.y-knee.y)),78,82);
   add(a+"welt",a+"calf",knee.at(foot,(1250-knee.y)/(foot.y-knee.y)),76,81);
   add(a+"calf",a+"hose",foot,48,51);
   add(a+"hose",a+"sockBall",foot.at(toe,.67).plus(0,10,0),69,46);
   add(a+"sockBall",a+"sockToe",toe,67,38);
   group=3;
   add(a+"ankle",a+"heel",foot.plus(0,76,-30),64,54);
   add(a+"heel",a+"heelBase",new V(foot.x,1525,foot.z-30),68,16);
   add(a+"ankle",a+"instep",foot.at(toe,.47),68,48);
   add(a+"instep",a+"strap",foot.at(toe,.60).plus(0,-8,0),70,14);
   add(a+"instep",a+"vamp",foot.at(toe,.80),76,46);
   add(a+"vamp",a+"shoeToe",toe.plus(0,0,13),73,33);
   add(a+"heelBase",a+"sole",new V(toe.x,1525,toe.z+13),75,14);
  }
 }
 static V sub(V a,V b){return a.plus(-b.x,-b.y,-b.z);}
 static V mul(V a,double d){return new V(d*a.x,d*a.y,d*a.z);}
 static V sum(V a,V b){return a.plus(b.x,b.y,b.z);}
 static V unit(V a){return mul(a,1/sqrt(dot(a,a)));}
 static double dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;}
 static V cross(V a,V b){return new V(a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x);}
 static V turn(V x,V a,V b){
  V k=cross(a,b);
  return sum(sum(x,cross(k,x)),mul(cross(k,cross(k,x)),1/(1+dot(a,b))));
 }
 static void adjust(String side,boolean arm,double dx,double dz,double endX,double endZ){
  V root=v(side+(arm?"elbow":"knee")),mid=v(side+(arm?"wrist":"ankle")),end=v(side+(arm?"hand":"toe"));
  V a=unit(sub(mid,root)),b=unit(sub(mid.plus(dx,0,dz),root));
  V next=sum(root,mul(b,mid.dist(root)));
  V da=unit(sub(end,mid)),db=unit(sub(end.plus(endX,0,endZ),next));
  for(String id:(arm?"wrist forearm cuff edge":"ankle welt calf hose").split(" ")){
   String k=side+id;p.put(k,sum(root,turn(sub(v(k),root),a,b)));
  }
  for(String id:(arm?"hand":"toe sockBall sockToe instep strap vamp shoeToe").split(" ")){
   String k=side+id;p.put(k,sum(next,turn(sub(v(k),mid),da,db)));
  }
  if(!arm)for(String id:"heel heelBase sole".split(" ")){
   String k=side+id;p.put(k,sum(next,sub(v(k),mid)));
  }
 }
 static void belt(){
  V w=v("waist");
  for(int k=0;k<16;k++){
   String key=f("pleat%02d",k);V a=v(key+"Band"),b=v(key+"Top"),h=v(key+"Hip");
   double t=k*PI/8,r=a.dist(w),len=a.dist(b),tail=h.dist(b);
   // Inward upper pleat. The hip and lower edge stay fixed.
   double x=102*sin(t),z=79*cos(t);
   V top=new V(x,h.y-sqrt(tail*tail-pow(h.x-x,2)-pow(h.z-z,2)),z);
   V axis=unit(sub(top,w));double d=w.dist(top);
   double u=(r*r-len*len+d*d)/(2*d);
   if(u>=r)throw new AssertionError(k);
   V pivot=sum(w,mul(axis,u));
   V off=sub(a,pivot);
   V band=sum(pivot,mul(unit(sub(off,mul(axis,dot(off,axis)))),sqrt(r*r-u*u)));
   p.put(key+"Band",band);p.put(key+"Top",top);
  }
 }
 static void refine()throws Exception{
  var obs=lines("joints.csv");
  BufferedImage[] feet=new BufferedImage[8],cloth=new BufferedImage[8];
  for(view=0;view<8;view++){
   String n=views[view];var base=read(src.resolve("projection/"+n+".png"));
   feet[view]=base;var im=read(src.resolve("art/"+n+"/skirt.png"));
   cloth[view]=new BufferedImage(992,700,2);
   for(int y=570;y<680;y++)for(int x=300;x<680;x++){
    int a=color(im,x,y),b=color(base,x,y);
    if(solid(a)&&(!solid(b)||max(abs((a&255)-(b&255)),max(abs((a>>8&255)-(b>>8&255)),abs((a>>16&255)-(b>>16&255))))>12))cloth[view].setRGB(x,y,-1);
   }
  }
  view=5;
  // Fit one in-plane camera rotation around the waist, without moving joints.
  double best=1e12;
  for(int step=0;step<=25;step++)for(int j=0;j<=180;j++){scaleFactor=1-step*.001;
   roll=j*PI/18000;
   double cost=0;
   for(int k=0;k<20;k++){
    var r=obs.get(row(k)).split(",");V a=screen(v(marks[k]));
    double e=hypot(a.u()-Double.parseDouble(r[3]),a.y-Double.parseDouble(r[4]));
    cost+=e+(e>Double.parseDouble(r[5])?8:0);
    if(!solid(feet[view].getRGB((int)round(a.u()),(int)round(a.y))))cost+=1000;
   }
   if(cost<best){best=cost;camera=roll;zoom=scaleFactor;}
  }
  System.out.println("roll "+toDegrees(camera)+" scale "+zoom);
  roll=0;scaleFactor=1;
  for(int i=0;i<16;i++){
   String key=f("pleat%02d",i);V w=v("waist"),a=v(key+"Band"),b=v(key+"Top"),h=v(key+"Hip");
   double r=a.dist(w),l=a.dist(b),m=b.dist(h);best=1e10;
   for(int j=-8;j<=12;j++)for(int k=-8;k<=8;k++){
    double theta=atan2(a.x,a.z)+k*.006,y=a.y+j*.5,rho=sqrt(r*r-pow(y-w.y,2));
    V A=new V(rho*sin(theta),y,rho*cos(theta));
    V axis=unit(sub(h,A));double d=h.dist(A),off=(l*l-m*m+d*d)/(2*d);
    if(abs(off)>l)continue;
    V pivot=sum(A,mul(axis,off)),q=sub(b,pivot);
    V B=sum(pivot,mul(unit(sub(q,mul(axis,dot(q,axis)))),sqrt(l*l-off*off)));
    double cost=A.dist(a)+B.dist(b);
    if(cost>10)continue;
    for(view=0;view<8;view++)for(int tier=0;tier<2;tier++){
     V old=tier==0?a:b,now=tier==0?A:B;
     if(!solid(cloth[view].getRGB((int)round(now.u()),(int)round(now.y))))
      cost+=solid(cloth[view].getRGB((int)round(old.u()),(int)round(old.y)))?1000:18;
    }
    if(cost<best){best=cost;p.put(key+"Band",A);p.put(key+"Top",B);}
   }
  }
  view=0;
 }
 static double roll,camera,scaleFactor=1,zoom;
 static V screen(V a){
  double dx=a.u()-cx[view],dy=a.y-628,shift=(cos(roll)-1)*dx-sin(roll)*dy;
  shift=(dx+shift)*scaleFactor-dx;return a.plus(c()*shift,(dx*sin(roll)+cos(roll)*dy)*scaleFactor-dy,-s()*shift);
 }
 static void common(){
  adjust("R",false,0,0,1,3);adjust("L",false,-2,1,-2,5);
  adjust("R",true,0,3,1,1);adjust("L",true,1,1,-1,2);
  belt();
 }
 static void pose(List<String> obs){
  if(view==0||view==4)return;
  for(String side:new String[]{"R","L"})for(boolean arm:new boolean[]{false,true}){
   int m=(side.equals("R")?4:12)+(arm?2:6);double[] move=new double[2];
   for(int k=0;k<2;k++){
    V j=v(marks[m+k]);var a=obs.get(row(m+k)).split(",");
    double err=Double.parseDouble(a[3])-j.u();
    move[k]=max(-30,min(30,.94*err));
   }
   if(!arm)move[1]=max(move[0]-8,min(move[0]+8,move[1]));
   adjust(side,arm,c()*move[0],-s()*move[0],c()*move[1],-s()*move[1]);
   if(!arm&&(view==3||view==5)){
    V origin=v(side+"ankle"),end=v(side+"toe");String[] r=obs.get(row(m+1)).split(",");
    double x=Double.parseDouble(r[3])-origin.u(), y=Double.parseDouble(r[4])-origin.y;
    double depth=-sqrt(pow(origin.dist(end),2)-x*x-y*y);
    V a=unit(sub(end,origin)),b=unit(new V(c()*x+s()*depth,y,-s()*x+c()*depth));
    for(String id:"toe sockBall sockToe instep strap vamp shoeToe".split(" ")){
     String key=side+id;p.put(key,sum(origin,turn(sub(v(key),origin),a,b)));
    }
   }
  }
 }

 // Closest feasible point on the sphere of the parent joint.
 // Search one common rest pose. Reject loss of any previously accepted guide.
 static List<String> cameraFit=csv("view,rollDeg,scale,dx,dy"),prior=csv("view,id,error,insideGuide,insideBody");
 static final double[] angles={0,.1,.2,-.3,0,1.54,-.2,0},zooms={1,1.006,1,.9925,1,.986,1.0015,1.0045},tx={0,3,-6,-1,0,3,0,-1},ty={0,0,-2,-2,0,-1,0,-1};
 static void register(List<String> obs,BufferedImage base){
  double[] x=new double[20],y=new double[20],r=new double[20],initial=new double[20];
  double angle=view==5?camera:0,size=view==5?zoom:1;
  roll=angle;scaleFactor=size;
  for(int k=0;k<20;k++){
   String[] row=obs.get(row(k)).split(",");
   x[k]=Double.parseDouble(row[3]);y[k]=Double.parseDouble(row[4]);r[k]=Double.parseDouble(row[5]);
   V a=screen(v(marks[k]));initial[k]=hypot(a.u()-x[k],a.y-y[k]);
   prior.add(f("%s,%s,%.3f,%b,%b",views[view],marks[k],initial[k],initial[k]<=r[k],solid(base.getRGB((int)round(a.u()),(int)round(a.y)))));
  }
  double br=toRadians(angles[view]),bs=zooms[view],bx=tx[view],by=ty[view];
  roll=br;scaleFactor=bs;
  for(String key:p.keySet())p.put(key,screen(v(key)).plus(c()*bx,by,-s()*bx));
  cameraFit.add(f("%s,%.4f,%.5f,%.2f,%.2f",views[view],toDegrees(br),bs,bx,by));
  roll=0;scaleFactor=1;
 }
 static List<String> local=csv("view,id,x,y,z,projectX,projectY,error,insideGuide,insideBody,rotationDegrees");
 static Map<String,V> anchor=new HashMap<>();
 static List<String> integrated=csv("view,id,x,y,z,projectX,projectY,depth"),scores=csv("view,id,error,insideGuide,insideBody"),shoes=csv("view,IoU,extra,missing,referencePixels,modelPixels"),sweep=csv("angle,handAngle,RfootAngle,LfootAngle,maxLengthError,minFaceArea");
 static double weight(double deg,int center){
  double d=abs(IEEEremainder(deg-center,360))/45;
  return d>=1?0:1-d*d*(3-2*d);
 }
 static double pivot(String key,String end,String[] children,double amount,V to){
  if(amount==0)return 0;
  V w=v(key),u=unit(sub(v(end),w)),t=unit(sub(to,w));
  double a=acos(max(-1,min(1,dot(u,t))));
  V b=unit(sum(mul(u,sin((1-amount)*a)),mul(t,sin(amount*a))));
  for(String k:children)p.put(k,sum(w,turn(sub(v(k),w),u,b)));
  return toDegrees(a)*amount;
 }
 static double heading;
 static double[] orient(Map<String,V> master,double deg){
  heading=deg;
  p.putAll(master);
  double[] angles3=new double[3];
  for(int k:new int[]{2,7})angles3[0]+=pivot("Rwrist","Rhand",new String[]{"Rhand"},weight(deg,k*45),anchor.get("hand"+k));
  int idx=1;
  for(String side:new String[]{"R","L"}){
   String[] parts="toe sockBall sockToe instep strap vamp shoeToe".split(" ");
   for(int i=0;i<parts.length;i++)parts[i]=side+parts[i];
   angles3[idx++]=pivot(side+"ankle",side+"toe",parts,weight(deg,135),anchor.get(side+"toe"));
  }
  return angles3;
 }
 static V proj(V q){return screen(q).plus(c()*tx[view],ty[view],-s()*tx[view]);}
 static double sqArea=1e10;
 static void triangle(V[] pts,int a,int b,int d,List<String> mesh,Graphics2D g){
  V n=cross(sub(pts[b],pts[a]),sub(pts[d],pts[a]));
  sqArea=min(sqArea,sqrt(dot(n,n))*.5);
  if(mesh==null)return;
  mesh.add(f("f %d %d %d",a+1,b+1,d+1));
  Path2D path=new Path2D.Double();
  for(int k:new int[]{a,b,d}){V q=proj(pts[k]);if(path.getCurrentPoint()==null)path.moveTo(q.u(),q.y);else path.lineTo(q.u(),q.y);}
  path.closePath();g.fill(path);
 }
 static long tested;
 static boolean apart(V axis,V a,V b,V c,V d,V e,V f){
  double aa=dot(axis,a),bb=dot(axis,b),cc=dot(axis,c),dd=dot(axis,d),ee=dot(axis,e),ff=dot(axis,f);
  double eps=1e-8*sqrt(dot(axis,axis));
  return max(aa,max(bb,cc))+eps<min(dd,min(ee,ff))||max(dd,max(ee,ff))+eps<min(aa,min(bb,cc));
 }
 static boolean overlap(V[] p,int[] x,int[] y){
  for(int i:x)for(int j:y)if(i==j)return false;
  V a=p[x[0]],b=p[x[1]],c=p[x[2]],d=p[y[0]],e=p[y[1]],f=p[y[2]];
  if(max(a.x,max(b.x,c.x))<min(d.x,min(e.x,f.x))||max(d.x,max(e.x,f.x))<min(a.x,min(b.x,c.x))
   ||max(a.y,max(b.y,c.y))<min(d.y,min(e.y,f.y))||max(d.y,max(e.y,f.y))<min(a.y,min(b.y,c.y)))return false;
  tested++;
  V[] u={sub(a,b),sub(b,c),sub(c,a)},v={sub(d,e),sub(e,f),sub(f,d)};
  V n=cross(u[0],u[1]),m=cross(v[0],v[1]);
  if(apart(n,a,b,c,d,e,f)||apart(m,a,b,c,d,e,f))return false;
  for(V l:u){
   if(apart(cross(n,l),a,b,c,d,e,f))return false;
   for(V r:v)if(apart(cross(l,r),a,b,c,d,e,f))return false;
  }
  for(V r:v)if(apart(cross(m,r),a,b,c,d,e,f))return false;
  return true;
 }
 static List<String> collisions=csv("deg,side,pairsAfterBoundingBoxes,intersections");
 static void inspect(V[] p,String side){
  int count=0;tested=0;List<int[]> last=new ArrayList<>();
  for(int i=-1;i<=32;i++){
   if(i>=0&&i<32){
    double high=-1e9,low=1e9;
    for(int j=0;j<32;j++){high=max(high,p[32*i+j].z);low=min(low,p[32*i+32+j].z);}
    if(high>=low)throw new AssertionError();
   }
   List<int[]> curr=new ArrayList<>();
   for(int j=0;j<32;j++){
    int a=32*max(0,i)+j,b=32*max(0,i)+(j+1)%32;
    if(i==-1)curr.add(new int[]{1056,a,b});
    else if(i==32)curr.add(new int[]{1057,b,a});
    else{curr.add(new int[]{a,a+32,b});curr.add(new int[]{b,a+32,b+32});}
   }
   for(int k=0;k<curr.size();k++){
    for(int q=0;q<k;q++)if(overlap(p,curr.get(k),curr.get(q)))count++;
    for(int[] other:last)if(overlap(p,curr.get(k),other))count++;
   }
   last=curr;
  }
  collisions.add(f("%.0f,%s,%d,%d",heading,side,tested,count));
 }
 static void boot(String side,Graphics2D g)throws Exception{
  final int N=32,M=32;
  V[] points=new V[(N+1)*M+2];
  V heel=v(side+"heelBase"),sole=v(side+"sole"),ankle=v(side+"ankle"),toe=v(side+"shoeToe"),instep=v(side+"instep"),vamp=v(side+"vamp");
  boolean left=side.equals("L");
  double rearL=weight(heading,135),rearR=weight(heading,225),rear=rearL+rearR;
  double axial=weight(heading,0)+weight(heading,180);
  double lateral=weight(heading,90);
  double profile=weight(heading,270);
  double frontDiag=weight(heading,45)+weight(heading,315);
  double heelShift=(left?rearR:rearL),toeShift=(left?rearL:rearR);
  double lead=left?weight(heading,315):weight(heading,45),other=frontDiag-lead;
  double active=rear+axial+frontDiag+profile+lateral;
  for(int i=0;i<=N;i++){
   double t=i/(double)N;
   V low=heel.at(sole,t);
   double z=low.z-12+27*t+heelShift*17*(1-t)+toeShift*(2-14*t)
    +lead*(left?(-3+14*t):(14-10*t))-profile*(9-8*t);
   V upper=t<.27?ankle:t<.58?ankle.at(instep,(t-.27)/.31):t<.78?instep.at(vamp,(t-.58)/.20):vamp.at(toe,(t-.78)/.22);
   double opening=exp(-pow((t-.215)/.18,4)),arch=exp(-pow((t-.59)/.18,2));
   double yTop=upper.y+10-22*t+11*pow(max(0,1-t/.18),2)-5*exp(-pow((t-.24)/.12,2))
     +heelShift*(left?19:7)*opening+toeShift*(left?17:6)*opening+(rearL*9+rearR*12)*arch-axial*(left?4:1)*opening
     +lead*((left?-6:0)*opening-6*arch-11*t)+other*((left?6:17)*opening+(left?-2:4)*arch)+lead*(left?2:4)*arch
     +profile*(15*opening+3*arch-10*pow(t,3)+57*pow(max(0,1-t/.09),2)-9*exp(-pow((t-.10)/.055,2))-11*exp(-pow((t-.37)/.075,2))-4*exp(-pow((t-.80)/.10,2))+6*pow(t,24));
   z-=lateral*(6-t);
   yTop+=lateral*(19*opening+5*arch-9*pow(t,4)+35*pow(max(0,1-t/.075),2)-12*exp(-pow((t-.36)/.08,2))+4*pow(t,20))
    +opening*(lead*4+other*(left?4:-1)+heelShift*3+toeShift*5);
   double width=(31+8*sin(PI*t)-rear*2)*sqrt(max(.04,1-pow(abs(2*t-1),5)));
   double mid=low.x+(left?9+4.3*axial:0)+(left?-6:6)*heelShift*(1-t)-lead*(left?3:9)*(1-t);
   double baseY=low.y-7+axial*4.5+heelShift*(left?10:1)*(1-t)
    -lead*(left?6:8)-lead*3*t+other*(left?1:4)-profile*(5+3*t)
    +toeShift*(4-3*t)+heelShift*rearR*4*t-toeShift*rearR*2*pow(t,5);
   baseY+=lateral*(-1-9*pow(t,5)-2*exp(-pow((t-.46)/.19,4)))+toeShift*(rearL*(2*t-3*pow(t,5))+rearR*(5-10*t))+heelShift*(rearR*(4-5*t)+rearL*(-3*exp(-pow((t-.57)/.23,2))))+lead*(left?-1:0)+other*(left?-1:-1);
   for(int j=0;j<M;j++){
    double a=j*2*PI/M,cs=cos(a),sn=sin(a);
    double height=sn< -1e-8?pow(-sn,.31-.235*opening*active):0;
    double y=baseY+(14+toeShift*(2-2*t)+heelShift*rearR*2*t)*pow(max(sn,0),.45)+height*(yTop-baseY-(12*active+5*frontDiag+5*rear)*cs*cs*opening);
    y-=height*opening*(lateral*10*pow(abs(t-.26)/.21,2)+16*(rear+frontDiag)*pow(max(0,(t-.23)/.18),2));
    double x=mid+(upper.x-low.x)*height+width*cs*(1-(.19+.09*axial+.035*rear+.05*frontDiag+.035*profile)*height);
    x+=rearR*height*opening*(left?0:7);
    // Local corrections to the collar, instep and heel above the sole.
    y-=lateral*height*11*exp(-pow((t-.082)/.056,2));
    if(left){
     y-=rearL*height*6*exp(-pow((t-.80)/.135,2));
     x-=rearR*pow(height,3)*7*exp(-pow((t-.085)/.105,2));
    }
    double heelInset=lateral*3.85*pow(height,4.5)*exp(-pow(t/.057,2));
    if(!left){
     x+=height*max(0,cs)*(rearL*12*exp(-pow((t-.32)/.13,2))+rearR*12*exp(-pow((t-.093)/.080,2)));
     y+=rearR*height*(7*exp(-pow((t-.42)/.097,2))-5.2*exp(-pow((t-.69)/.103,2)));
    }
    // Collar curvature in ankle-local diagonal sections.
    double uL=((ankle.x-x)+(ankle.z-z))/sqrt(2),uR=((ankle.x-x)+(z-ankle.z))/sqrt(2);
    double lip=pow(height,2)*exp(-pow((t-.215)/.24,4));
    double bendL=left?4*exp(-pow((uL+17)/10,2))-4*exp(-pow((uL+33)/7,2))-2*exp(-pow(uL/5,2))
      :3*exp(-pow((uL+26)/9,2))-3*exp(-pow((uL+42)/6,2))-2*exp(-pow((uL+10)/7,2));
    double bendR=left?3*exp(-pow((uR-18)/7,2))-3*exp(-pow((uR-3)/7,2))
      :2*exp(-pow((uR+21)/6,2))-3*exp(-pow((uR+8)/8,2))-4*exp(-pow((uR-12)/7,2))-4*exp(-pow((uR+37)/7,2));
    y+=lip*(rearL*bendL+rearR*bendR*(left?max(0,min(1,(uR+3)/6)):1));
    if(!left){
     x+=rearR*height*6*exp(-pow((t-.98)/.065,2));
     y-=rearR*height*3*exp(-pow((t-.89)/.08,2));
    }
    // Blend the heel wall into the outsole without changing its contact height.
    heelInset-=lateral*exp(-pow(t/.04,2))*(1.06*exp(-pow(height/.46,4))+.55*exp(-pow((height-.68)/.11,2)));
    if(left){
     x+=rearL*height*4.3*exp(-pow((uL+35)/10,2))*exp(-pow((t-.32)/.16,4));
     y-=rearL*lip*2.5*exp(-pow((uL+32)/6,2));
    }else{
     x+=rearL*height*3.4*exp(-pow(t/.165,2))*exp(-pow((height-.9)/.25,2))*max(0,min(1,(1445-y)/13));
     x+=rearR*4.9*exp(-pow((t-.96)/.066,2))*exp(-pow((y-baseY-3)/7,2));
     y+=rearR*1.6*max(0,sn)*exp(-pow((t-.84)/.1,2));
    }
    // Round the heel transition and toe cap above the fixed contact plane.
    heelInset+=lateral*exp(-pow(t/.04,2))*(.35*exp(-pow((height-.61)/.055,2))-.14*exp(-pow(height/.2,2)));
    if(left){
     y-=rearL*height*3*exp(-pow((uL+34)/4.5,2))*opening;
    }else{
     x+=rearL*height*1.25*exp(-pow(t/.2,2))*max(0,min(1,(1446-y)/20));
     double cap=rearR*exp(-pow((t-.965)/.06,2));
     x-=cap*1.55*exp(-pow((height-.61)/.09,2));
     y-=rearR*height*1.1*exp(-pow((t-.82)/.035,2));
    }
    points[i*M+j]=new V(x,y,z+heelInset);
   }
   if(i==0||i==N)points[points.length-(i==0?2:1)]=new V(mid,baseY,z);
  }

  if(g==null)inspect(points,side);
  List<String> mesh=g==null?null:new ArrayList<>();
  if(mesh!=null)for(V q:points)mesh.add(f("v %.8f %.8f %.8f",q.x,1525-q.y,q.z));
  for(int i=0;i<=N;i++)for(int j=0;j<M;j++){
   int a=i*M+j,b=i*M+(j+1)%M;
   if(i<N){triangle(points,a,a+M,b,mesh,g);triangle(points,b,a+M,b+M,mesh,g);}
   if(i==0)triangle(points,points.length-2,a,b,mesh,g);
   if(i==N)triangle(points,points.length-1,b,a,mesh,g);
  }
  if(mesh!=null)writeString(Path.of("combined/"+views[view]+"-"+side+".obj"),String.join("\n",mesh)+"\n");
 }
 static void output8(Map<String,V> master,List<String> obs,BufferedImage base,BufferedImage art)throws Exception{
  createDirectories(Path.of("combined"));
  orient(master,view*45);
  roll=toRadians(angles[view]);scaleFactor=zooms[view];
  for(String key:p.keySet()){
   V a=v(key),b=proj(a);
   integrated.add(f("%s,%s,%.10f,%.10f,%.10f,%.5f,%.5f,%.5f",views[view],key,a.x,a.y,a.z,b.u(),b.y,b.depth()));
  }
  for(int k=0;k<20;k++){
   V b=proj(v(marks[k]));String[] a=obs.get(row(k)).split(",");
   double e=hypot(b.u()-Double.parseDouble(a[3]),b.y-Double.parseDouble(a[4]));
   scores.add(f("%s,%s,%.5f,%b,%b",views[view],marks[k],e,e<=Double.parseDouble(a[5]),solid(base.getRGB((int)round(b.u()),(int)round(b.y)))));
  }
  var outline=new BufferedImage(992,1586,2);var sg=outline.createGraphics();sg.setColor(Color.WHITE);
  boot("R",sg);boot("L",sg);sg.dispose();
  var image=read(src.resolve("art/"+views[view]+"/shoes.png"));
  int common=0,extra=0,miss=0;
  for(int y=0;y<1586;y++)for(int x=0;x<992;x++){
   int a=image.getRGB(x,y),b=base.getRGB(x,y);
   boolean match=solid(a)&&(!solid(b)||max(abs((a&255)-(b&255)),max(abs((a>>8&255)-(b>>8&255)),abs((a>>16&255)-(b>>16&255))))>12);
   boolean seen=solid(outline.getRGB(x,y));
   if(match||seen){
    if(match&&seen)common++;else if(seen)extra++;else miss++;
    outline.setRGB(x,y,match&&seen?0xffd3e1eb:seen?0xffcf562f:0xff007e80);
   }
  }
  shoes.add(f("%s,%.5f,%d,%d,%d,%d",views[view],common/(double)(common+extra+miss),extra,miss,common+miss,common+extra));
  png(outline.getSubimage(268,1360,456,210),"combined/"+views[view]+"-shoe-diff");
  p.replaceAll((key,a)->proj(a));roll=0;scaleFactor=1;
  for(int i=0;i<4;i++){
   var panel=read(src.resolve("art/"+views[view]+"/"+items[i]+".png"));
   var ink=pen(panel);draw(ink,i);ink.dispose();png(panel,"combined/"+views[view]+"-"+items[i]);
  }
  var out=new BufferedImage(992,1586,2);var g=pen(out);g.drawImage(art,0,0,null);draw(g,-1);g.dispose();png(out,"combined/"+views[view]);
 }
 static void sweep8(Map<String,V> master)throws Exception{
  for(int i=0;i<=360;i++){
   double[] a=orient(master,i);double d=0;sqArea=1e10;
   for(Link l:bones)d=max(d,abs(v(l.from).dist(v(l.to))-master.get(l.from).dist(master.get(l.to))));
   boot("R",null);boot("L",null);
   if(!Double.isFinite(d)||d>1e-7||!(sqArea>1e-6))throw new AssertionError(i);
   sweep.add(f("%d,%.5f,%.5f,%.5f,%.3g,%.6f",i,a[0],a[1],a[2],d,sqArea));
  }
  save("combined/coordinates",integrated);save("combined/check",scores);save("combined/shoes",shoes);save("combined/sweep",sweep);save("combined/intersections",collisions);
 }
 static void rearFeet(Map<String,V> master,List<String> obs,BufferedImage base,BufferedImage art)throws Exception{
  p.putAll(master);var report=csv("side,id,x,y,z,angle,rawError,fixedError");
  for(String side:new String[]{"R","L"}){
   var a=obs.get(row(side.equals("R")?11:19)).split(",");
   double x=Double.parseDouble(a[3]),y=Double.parseDouble(a[4]);
   V w=v(side+"ankle"),h=v(side+"toe"),u=unit(sub(h,w)),best=u;
   double score=1e8,e0=0,e1=0;
   roll=toRadians(angles[view]);scaleFactor=zooms[view];
   for(int i=-100;i<=100;i++)for(int j=-100;j<=100;j++){
    V b=unit(sub(h.plus(c()*i*.25,j*.25,-s()*i*.25),w));
    V f=sum(w,mul(b,h.dist(w))),q=screen(f).plus(c()*tx[view],ty[view],-s()*tx[view]);
    double d=hypot(f.u()-x,f.y-y),e=hypot(q.u()-x,q.y-y);
    if(!solid(base.getRGB((int)round(f.u()),(int)round(f.y)))||!solid(base.getRGB((int)round(q.u()),(int)round(q.y))))continue;
    double penalty=f.dist(h)+100*max(0,max(d,e)-10);
    if(penalty<score){score=penalty;best=b;e0=d;e1=e;}
   }
   for(String id:"toe sockBall sockToe instep strap vamp shoeToe".split(" ")){
    V q=sum(w,turn(sub(v(side+id),w),u,best));p.put(side+id,q);
    report.add(f("%s,%s,%.10f,%.10f,%.10f,%.4f,%.4f,%.4f",side,side+id,q.x,q.y,q.z,toDegrees(acos(dot(u,best))),e0,e1));
   }
  }
  for(Link l:bones)if(abs(v(l.from).dist(v(l.to))-master.get(l.from).dist(master.get(l.to)))>1e-7)throw new AssertionError();
  save("ankle",report);anchor.put("Rtoe",v("Rtoe"));anchor.put("Ltoe",v("Ltoe"));
  for(int i=0;i<2;i++){
   if(i==1)p.replaceAll((key,q)->screen(q).plus(c()*tx[view],ty[view],-s()*tx[view]));
   var out=new BufferedImage(992,1586,2);var g=pen(out);g.drawImage(art,0,0,null);draw(g,-1);g.dispose();png(out,i==0?"ankle-raw":"ankle-fixed");
  }
  roll=0;scaleFactor=1;
 }
 static void localPose(Map<String,V> master,List<String> obs,BufferedImage base,BufferedImage art)throws Exception{
  p.putAll(master);
  double angle=0;
  if(view==2||view==7){
   V w=v("Rwrist"),h=v("Rhand"),ray=sub(h,w);
   V best=h;double cost=1e10;
   var a=obs.get(row(7)).split(",");
   roll=toRadians(angles[view]);scaleFactor=zooms[view];
   for(int i=-96;i<=96;i++)for(int j=-96;j<=96;j++){
    V q=sum(w,mul(unit(ray.plus(i*.25,0,j*.25)),h.dist(w)));
    V k=screen(q);
    double x=k.u()+tx[view],y=k.y+ty[view];
    double err=hypot(x-Double.parseDouble(a[3]),y-Double.parseDouble(a[4]));
    if(!solid(base.getRGB((int)round(x),(int)round(y))))continue;
    double score=100*max(0,err-(view==7?9.8:9.5))+q.dist(h)+.03*err;
    if(score<cost){cost=score;best=q;}
   }
   angle=toDegrees(acos(min(1,dot(unit(ray),unit(sub(best,w))))));
   p.put("Rhand",best);anchor.put("hand"+view,best);
  }
  for(Link l:bones)if(abs(v(l.from).dist(v(l.to))-master.get(l.from).dist(master.get(l.to)))>1e-7)throw new AssertionError();
  roll=toRadians(angles[view]);scaleFactor=zooms[view];
  for(int i=0;i<20;i++){
   V q=v(marks[i]),k=screen(q);var a=obs.get(row(i)).split(",");
   double x=k.u()+tx[view],y=k.y+ty[view];
   double e=hypot(x-Double.parseDouble(a[3]),y-Double.parseDouble(a[4]));
   local.add(f("%s,%s,%.10f,%.10f,%.10f,%.4f,%.4f,%.4f,%b,%b,%.4f",views[view],marks[i],q.x,q.y,q.z,x,y,e,e<=Double.parseDouble(a[5]),solid(base.getRGB((int)round(x),(int)round(y))),i==7?angle:0));
  }
  p.replaceAll((key,q)->screen(q).plus(c()*tx[view],ty[view],-s()*tx[view]));
  roll=0;scaleFactor=1;
  var out=new BufferedImage(992,1586,2);var g=pen(out);
  g.drawImage(art,0,0,null);draw(g,-1);g.dispose();png(out,"wrist/"+views[view]);
 }
 static void shared() throws Exception {
  var obs=lines("joints.csv");
  BufferedImage[] base=new BufferedImage[8];
  double[][][] goals=new double[8][20][3];
  for(view=0;view<8;view++){
   base[view]=read(src.resolve("projection/"+views[view]+".png"));
   for(int k=0;k<20;k++){
    String[] a=obs.get(row(k)).split(",");
    for(int j=0;j<3;j++)goals[view][k][j]=Double.parseDouble(a[3+j]);
   }
  }
  adjust("R",true,-.25,2,-.75,1.75);
  adjust("L",true,-1.25,1,4.25,0);
  adjust("R",false,-2,4.25,-1.25,.5);
  adjust("L",false,-8.5,4.5,-1.5,2.75);
  // v5 starting pose, before directional articulation.
  adjust("R",true,-.4375,.4375,-1,.9375);
  adjust("L",true,0,0,-.125,-.0625);
  adjust("R",false,0,-.875,-.9375,-1.125);
  adjust("L",false,-1.25,-1.1875,-3.4375,-4.8125);
  adjust("R",true,-.4375,.3125,-3.625,2.5625);
  adjust("R",false,0,0,.9375,4.4375);
  adjust("L",false,-.75,-.625,-2.5,-1);
  var rng=new Random(742);
  for(int m:new int[]{4,8,12,16}){
   boolean arm=m%8==4;
   String side=m<12?"R":"L";
   V root=v(arm?"chest":"waist");
   V[] srcP=new V[4];for(int h=0;h<4;h++)srcP[h]=v(marks[m+h]);
   double[][] limits=new double[8][4],priorLimit=new double[8][4];
   double best=Double.POSITIVE_INFINITY;
   V[] winner=srcP.clone();
   for(double step:new double[]{2,1,.5,.2,.08,.03}){
    for(int trial=0;trial<13000;trial++){
     V[] q=winner.clone();
     int start=rng.nextInt(4);
     double cost=0;
     for(int h=0;h<4;h++){
      V b=winner[h];
      if(trial>0&&(h==start||rng.nextDouble()<.22))
       b=b.plus(step*rng.nextGaussian(),step*rng.nextGaussian(),step*rng.nextGaussian());
      V from=h==0?root:q[h-1],old=h==0?root:srcP[h-1];
      q[h]=sum(from,mul(unit(sub(b,from)),srcP[h].dist(old)));
      double d=q[h].dist(srcP[h]);cost+=.03*d*d;
      if(d>(h<2?5:7))cost+=1e6;
     }
     for(view=0;view<8;view++){
      for(int h=0;h<4;h++){
       double[] g=goals[view][m+h];
       roll=view==5?camera:0;scaleFactor=view==5?zoom:1;
       V raw=screen(q[h]);double e=hypot(raw.u()-g[0],raw.y-g[1]);
       roll=toRadians(angles[view]);scaleFactor=zooms[view];
       V f=screen(q[h]);double x=f.u()+tx[view],y=f.y+ty[view],err=hypot(x-g[0],y-g[1]);
       boolean hand=m==4&&h==3&&(view==2||view==7);
       boolean toe=!arm&&h==3&&view==3;
       if(step==2&&trial==0){
        limits[view][h]=hand||toe?err:min(max(g[2]-.2,err),err+4);
        priorLimit[view][h]=toe?e:Math.max(e,g[2]);
       }
       if(!solid(base[view].getRGB((int)round(raw.u()),(int)round(raw.y))))cost+=1e6;
       if(err>limits[view][h]+1e-6||e>priorLimit[view][h]+1e-6||!solid(base[view].getRGB((int)round(x),(int)round(y))))cost+=1e6;
       cost+=err+.1*e;
       if(hand)cost+=2.0*err+10*pow(max(0,err-(view==2?19.7:17.6)),2);
       if(toe)cost+=2*e+err+8*pow(max(0,err-(m==8?10.9:9.6)),2);
      }
     }
     if(cost<best){best=cost;winner=q;}
    }
   }
   for(int h=0;h<4;h++)p.put(marks[m+h],winner[h]);
   String[] attached=arm?new String[]{"sleeve bend","forearm cuff edge",""}:new String[]{"","welt calf hose","sockBall sockToe instep strap vamp shoeToe"};
   for(int i=0;i<3;i++)if(!attached[i].isEmpty()){
    V a=unit(sub(srcP[i+1],srcP[i])),b=unit(sub(winner[i+1],winner[i]));
    for(String id:attached[i].split(" "))p.put(side+id,sum(winner[i],turn(sub(v(side+id),srcP[i]),a,b)));
   }
   if(!arm)for(String id:"heel heelBase sole".split(" "))p.put(side+id,sum(winner[2],sub(v(side+id),srcP[2])));
  }
  roll=0;scaleFactor=1;view=0;
 }
 static List<String> clothDepth=csv("view,id,x,y,depth,nearArm,armSurface,margin,mask,classification");
 static List<String> shell=csv("ring,sector,sample,x,y,z");
 static V ring(String suffix,int i){return v(f("pleat%02d",i&15)+suffix);}
 static V curve(String suffix,int i,double t){
  V a=ring(suffix,i),b=ring(suffix,i+1);
  V u=mul(sub(b,ring(suffix,i-1)),.5),w=mul(sub(ring(suffix,i+2),a),.5);
  return sum(a.at(b,t*t*(3-2*t)),sum(mul(u,t*(t-1)*(t-1)),mul(w,t*t*(t-1))));
 }
 static V surfacePoint(String layer,int i,int j){
  V q=curve(layer,i,j/8.);
  boolean band=layer.equals("Band");
  double x=band?95:102,z=band?75:79;
  double r=hypot(q.x/x,q.z/z);
  double ratio=min(1,1/r);
  double local=exp(-pow((8*i+j-37.5)/2.25,2));
  return new V(q.x*ratio-(band?0:4)*local,q.y,q.z*ratio+(band?4:0)*local);
 }
 static void cloth(BufferedImage mask){
  for(String layer:new String[]{"Band","Top"})for(int i=0;i<16;i++)for(int j=0;j<8;j++){
   V b=surfacePoint(layer,i,j);
   if(view==0)shell.add(f("%s,%d,%d,%.6f,%.6f,%.6f",layer,i,j,b.x,b.y,b.z));
   double front=-999;String near="none";
   for(String side:new String[]{"R","L"}){
    V elbow=v(side+"elbow"),fore=v(side+"forearm");
    double t=max(0,min(1,(b.y-elbow.y)/(fore.y-elbow.y)));
    V axis=elbow.at(fore,t);
    double r=33-6*t,dx=b.u()-axis.u();
    if(abs(dx)<=r){
     double depth=axis.depth()+sqrt(r*r-dx*dx);
     if(depth>front){front=depth;near=side;}
    }
   }
   boolean hit=solid(mask.getRGB((int)round(b.u()),(int)round(b.y)));
   String state=front>b.depth()?"behindArm":b.depth()<0?"rear":hit?"onCloth":"check";
   clothDepth.add(f("%s,pleat%02d%s-%d,%.3f,%.3f,%.3f,%s,%.3f,%.3f,%b,%s",views[view],i,layer,j,b.u(),b.y,b.depth(),near,front,front-b.depth(),hit,state));
  }
 }
 static void sleeve(BufferedImage mask,String side){
  if(view==7&&side.equals("R"))return;
  V a=v(side+"forearm"),b=v(side+"cuff"),h=v(side+"edge");
  V n=unit(sub(h,a)),o=sum(a,mul(n,dot(sub(b,a),n))),u=sub(b,o),w=cross(n,u);
  double score=0;
  for(int k=-85;k<=85;k++){
   double t=toRadians(k);V q=sum(o,sum(mul(u,cos(t)),mul(w,sin(t))));
   if(q.dist(b)>14||abs(q.u()-b.u())>5||!solid(mask.getRGB((int)round(q.u()),(int)round(q.y))))continue;
   double gain=hypot(q.u()-h.u(),q.y-h.y)-hypot(b.u()-h.u(),b.y-h.y);
   if(gain<0||q.y>b.y)continue;
   double value=b.y-q.y+.3*gain-.07*q.dist(b)-.1*abs(q.u()-b.u());
   if(value>score){p.put(side+"cuff",q);score=value;}
  }
 }
 static void contact(BufferedImage mask,String from,String to,double goal){
  V a=v(from),b=v(to),best=b;double r=a.dist(b),cost=1e8;
  for(int i=-56;i<=56;i++)for(int j=-56;j<=56;j++){
   double x=b.u()-a.u()+i*.5,y=b.y-a.y+j*.5,z2=r*r-x*x-y*y;
   if(z2<0)continue;
   int X=(int)round(a.u()+x),Y=(int)round(a.y+y);
   if(!solid(mask.getRGB(X,Y)))continue;
   double z=copySign(sqrt(z2),b.depth()-a.depth());
   V q=a.plus(x*c()+z*s(),y,-x*s()+z*c());
   double penalty=q.dist(b)+.12*hypot(i,j);
   if(goal>0){
    if(to.endsWith("edge")){
     if(hypot(x,y)<hypot(b.u()-a.u(),b.y-a.y)-1e-6||q.y<b.y-1e-6||abs(i)>16)continue;
     penalty+=6*abs(q.y-goal)+2*(39-hypot(x,y));
    }else penalty+=12*abs(q.y-goal);
   }
   if(penalty<cost){best=q;cost=penalty;}
  }
  p.put(to,best);
 }
 static BufferedImage read(Path file)throws Exception{return ImageIO.read(file.toFile());}
 static Graphics2D pen(BufferedImage b){
  var g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);return g;
 }
 static void png(BufferedImage b,String name)throws Exception{ImageIO.write(b,"png",Path.of(name+".png").toFile());}
 static int[] palette={0x006f92,0x8045c2,0x08735b,0xb24713};
 static void draw(Graphics2D g,int part){
  if(part==-1||part==1){
   g.setStroke(new BasicStroke(1.45f));g.setColor(new Color(0x764aaf));
   if(part==1){
    g.setStroke(new BasicStroke(1.7f));g.setColor(new Color(0x00766a));
    for(String level:new String[]{"Band","Top"})for(int k=0;k<128;k++){
     V a=surfacePoint(level,k/8,k%8),b=surfacePoint(level,((k+1)%128)/8,(k+1)%8);
     g.draw(new Line2D.Double(a.u(),a.y,b.u(),b.y));
    }
    g.setStroke(new BasicStroke(1.45f));g.setColor(new Color(0x764aaf));
   }
   for(String suffix:new String[]{"Band","Top","Hip","Hem"})for(int i=0;i<16;i++){
    V a=v(f("pleat%02d",i)+suffix),b=v(f("pleat%02d",(i+1)%16)+suffix);
    g.draw(new Line2D.Double(a.u(),a.y,b.u(),b.y));
   }
  }
  var sorted=new ArrayList<>(bones);sorted.sort(Comparator.comparingDouble(l->v(l.to).depth()));
  for(Link l:sorted){
   if(l.group>=0&&part>=0&&part!=l.group)continue;
   V a=v(l.from),b=v(l.to);boolean aux=l.group<0;
   boolean far=b.depth()<v("waist").depth()-4;
   float w=aux?1.7f:2.8f;
   var seg=new Line2D.Double(a.u(),a.y,b.u(),b.y);
   for(int k=0;k<2;k++){
    g.setColor(k==0?new Color(255,255,255,158):aux?new Color(50,62,86,174):new Color(palette[l.group]));
    g.setStroke(new BasicStroke(w+(k==0?2:0),1,1,10,far?new float[]{5,6}:null,0));g.draw(seg);
   }
   double r=aux?4:3;g.setColor(Color.WHITE);g.fill(new Ellipse2D.Double(b.u()-r,b.y-r,2*r,2*r));g.setStroke(new BasicStroke(1.6f));
   g.setColor(aux?Color.DARK_GRAY:new Color(palette[l.group]));g.draw(new Ellipse2D.Double(b.u()-r,b.y-r,2*r,2*r));
  }
 }
 static void export()throws Exception{
  var nodes=csv("id,x,y,z");var links=csv("parent,child,group,length,widthGuide,depthGuide");
  var obj=new ArrayList<String>();var keys=new ArrayList<>(p.keySet());
  for(String id:keys){var q=v(id);nodes.add(f("%s,%.9f,%.9f,%.9f",id,q.x,q.y,q.z));obj.add(f("v %.9f %.9f %.9f",q.x,1525-q.y,q.z));}
  for(Link l:bones){
   links.add(f("%s,%s,%s,%.9f,%.2f,%.2f",l.from,l.to,l.group<0?"support":items[l.group],v(l.from).dist(v(l.to)),l.width,l.thick));
   obj.add("g "+l.to);obj.add("l "+(keys.indexOf(l.from)+1)+" "+(keys.indexOf(l.to)+1));
  }
  if(p.size()!=bones.size()+1)throw new AssertionError();
  save("nodes",nodes);save("bones",links);writeString(Path.of("uniform.obj"),String.join("\n",obj)+"\n");
 }
 static int color(BufferedImage im,int x,int y){return im.getRGB(x,y);}
 static boolean solid(int c){return (c>>>24)>127;}
 static double gap(BufferedImage b,int x,int y){
  if(solid(color(b,x,y)))return 0;double d=200;
  for(int i=x-100;i<=x+100;i++)for(int j=max(0,y-100);j<=min(1585,y+100);j++)if(solid(color(b,i,j)))d=min(d,hypot(i-x,j-y));
  return d;
 }
 public static void main(String[] args)throws Exception{
  createDirectories(Path.of("wrist"));createDirectories(Path.of("fixed"));build();var rest=new LinkedHashMap<>(p);common();var neutral=new LinkedHashMap<>(p);refine();shared();export();var master=new LinkedHashMap<>(p);
  var masterNodes=csv("view,id,x,y,depth,guide");var poses=csv("view,id,x,y,z");var fixed=csv("view,id,error,insideGuide,insideBody");
  var surface=csv("view,id,axisX,axisY,visibleX,visibleY,offset,state");var overlap=csv("view,id,depth,zone,gapPx");createDirectories(Path.of("overlay"));createDirectories(Path.of("standing"));
  var marks2=lines("joints.csv");var refs=lines("README.md").stream().filter(l->l.contains("[参照]")).map(l->l.split("\\]\\(")[1].split("\\)")[0]).toList();
  var joints=csv("view,id,far,artX,artY,radius,boneX,boneY,depth,error,insideGuide,insideBody");
  var mapping=csv("sourceSide,sourceName,matchedBone,asLabelledPx,matchedPx,sourceFar,estimatedFar");
  var traces=csv("view,part,from,to,insideOf21,insideStandingOf21");
  var projected=csv("view,part,id,x,y,depth,projectedLength,unprojectedLength,delta,centerInCloth,nearestClothPx,centerInStanding");
  var summary=csv("view,part,clothPixels,observedX0,Y0,X1,Y1,width,height,controlPoints,onCloth,frontDepth,rearDepth");
  var check=csv("view,measure,observedPx,projectedPx,deltaPx");
  var parts=lines("audit-v45/parts.csv");var sections=lines("audit-v45/sections.csv");
  var sheet=new BufferedImage(1680,1540,1);var page=pen(sheet);
  double maxErr=0;
  for(view=0;view<8;view++){
   String name=views[view];var base=read(src.resolve("projection/"+name+".png"));
   p.putAll(master);register(marks2,base);
   var calibrated=new LinkedHashMap<>(p);
   for(int k=0;k<20;k++){
    var row=marks2.get(row(k)).split(",");var m=v(marks[k]);
    double err=hypot(m.u()-Double.parseDouble(row[3]),m.y-Double.parseDouble(row[4]));
    fixed.add(f("%s,%s,%.3f,%b,%b",name,marks[k],err,err<=Double.parseDouble(row[5]),solid(base.getRGB((int)round(m.u()),(int)round(m.y)))));
   }
   p.forEach((id,q)->masterNodes.add(f("%s,%s,%.4f,%.4f,%.4f,shared",name,id,q.u(),q.y,q.depth())));
   p.putAll(master);neutral.forEach((key,val)->{if(!key.startsWith("pleat"))p.put(key,val);});pose(marks2);
   // serialize after clothing contact
   //p.forEach((id,q)->poses.add(f("%s,%s,%.10f,%.10f,%.10f",name,id,q.x,q.y,q.z)));
   var ref=read(src.resolve(refs.get(view)));var art=new BufferedImage(992,1586,2);var h=pen(art);
   double scale=new double[]{1.5532831001076426,1.0204513399153738,1.019830028328612,.9965421853388658,1.0006939625260236,.9951590594744122,1.013380281690141,1.0219081272084805}[view];
   h.drawImage(ref,new int[]{0,-15,-3,-5,-1,7,0,-28}[view],new int[]{6,3,9,8,3,7,9,4}[view],(int)round(ref.getWidth()*scale),(int)round(ref.getHeight()*scale),null);
   for(int k=0;k<20;k++){
    var a=marks2.get(row(k)).split(",");V b=v(marks[k]);
    int x=Integer.parseInt(a[3]),y=Integer.parseInt(a[4]),r=Integer.parseInt(a[5]);
    double err=hypot(x-b.u(),y-b.y);
    if(view==5&&k>=4){
     var raw=v(marks[k<12?k+8:k-8]);
     mapping.add(f("%s,%s,%s,%.2f,%.2f,%s,%b",a[1],a[2],marks[k],hypot(x-raw.u(),y-raw.y),err,a[6],k>=12));
    }
    joints.add(f("%s,%s,%s,%d,%d,%d,%.3f,%.3f,%.3f,%.3f,%b,%b",name,marks[k],view==5&&k>=4?String.valueOf(k>=12):a[6],x,y,r,b.u(),b.y,b.depth(),err,err<=r,solid(color(base,(int)round(b.u()),(int)round(b.y)))));
   }
   for(int part=0;part<4;part++){
    String item=items[part];var image=read(src.resolve("art/"+name+"/"+item+".png"));
    var mask=new BufferedImage(992,1586,2);int count=0,x0=992,x1=0,y0=1586,y1=0;
    for(int y=0;y<1586;y++)for(int x=0;x<992;x++){
     int a=color(image,x,y),b=color(base,x,y);
     if(solid(a)&&(!solid(b)||max(abs((a&255)-(b&255)),max(abs((a>>8&255)-(b>>8&255)),abs((a>>16&255)-(b>>16&255))))>12)){
      mask.setRGB(x,y,-1);count++;x0=min(x,x0);x1=max(x,x1);y0=min(y,y0);y1=max(y,y1);
     }
    }
    for(String side:new String[]{"R","L"}){
     if(part==0){
      contact(mask,side+"cuff",side+"edge",0);
      V cuff=v(side+"cuff"),edge=v(side+"edge");
      int bottom=0;
      for(int x=(int)round(edge.u())-4;x<=round(edge.u())+4;x++){
       int end=0;
       for(int y=(int)round(cuff.y);y<=round(cuff.y)+43;y++)if(solid(mask.getRGB(x,y)))end=y;
       bottom=max(bottom,end);
      }
      if(view!=7||!side.equals("R"))contact(mask,side+"cuff",side+"edge",max(edge.y,min(cuff.y+38,bottom-1)));
      sleeve(mask,side);
     }
     if(part==3){
      double target=0;
      for(String line:sections)if(line.startsWith(name+","+side+","))target=Double.parseDouble(line.split(",")[13])-7;
      contact(mask,side+"heelBase",side+"sole",target);
     }
    }
    if(part==1)cloth(mask);
    if(part==3)p.forEach((id,q)->poses.add(f("%s,%s,%.10f,%.10f,%.10f",name,id,q.x,q.y,q.z)));
    int n=0,ok=0;double front=-1e5,rear=1e5;
    for(Link l:bones)if(l.group==part||part==0&&l.group<0){
     V a=v(l.from),b=v(l.to);double len=a.dist(b),xy=hypot(a.u()-b.u(),a.y-b.y),len3=hypot(xy,a.depth()-b.depth());maxErr=max(maxErr,abs(len-len3));
     if(l.group>=0){
      int coverage=0,standingHit=0;
      for(int z=0;z<=20;z++){
       V q=a.at(b,z/20.);int qx=(int)round(q.u()),qy=(int)round(q.y);
       if(solid(color(mask,qx,qy)))coverage++;
       if(solid(color(art,qx,qy)))standingHit++;
      }
      traces.add(f("%s,%s,%s,%s,%d,%d",name,item,l.from,l.to,coverage,standingHit));
     }
     if(abs(len-rest.get(l.from).dist(rest.get(l.to)))>1e-7)throw new AssertionError(l.to);
     int x=(int)round(b.u()),y=(int)round(b.y);boolean hit=solid(color(mask,x,y));
     if(part==1&&(l.to.endsWith("Band")||l.to.endsWith("Top"))){
      String zone=hit?"visibleColor":solid(base.getRGB(x,y))&&abs(x-cx[view])>45&&abs(x-v(view<4?"Lelbow":"Relbow").u())<45&&view%4!=0?"armCandidate":b.depth()<0?"rear":"review";
      if(!hit&&view%4==2&&solid(base.getRGB(x,y))&&abs(x-cx[view])<44)zone="sideArmCandidate";
      int dest=x;String state=zone;
      if(!hit&&zone.equals("review")){
       int step=x<cx[view]?1:-1;
       for(int stepX=1;stepX<=16;stepX++)if(solid(mask.getRGB(x+stepX*step,y))){
        dest=x+stepX*step;state="surfaceInset";break;
       }
      }
      surface.add(f("%s,%s,%d,%d,%d,%d,%d,%s",name,l.to,x,y,dest,y,abs(x-dest),state));
      overlap.add(f("%s,%s,%.3f,%s,%.2f",name,l.to,b.depth(),zone,gap(mask,x,y)));
     }
     if(l.group>=0){n++;if(hit)ok++;front=max(front,b.depth());rear=min(rear,b.depth());}
     projected.add(f("%s,%s,%s,%.4f,%.4f,%.4f,%.5f,%.8f,%.3g,%b,%.2f,%b",name,l.group<0?"support":item,l.to,b.u(),b.y,b.depth(),xy,len3,len3-len,hit,gap(mask,x,y),solid(color(art,x,y))));
    }
    summary.add(f("%s,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%.2f,%.2f",name,item,count,x0,y0,x1,y1,x1-x0+1,y1-y0+1,n,ok,front,rear));
    var g=pen(image);draw(g,part);
    for(int k=0;k<20;k++){
     var a=marks2.get(row(k)).split(",");V b=v(marks[k]);int x=Integer.parseInt(a[3]),y=Integer.parseInt(a[4]),r=Integer.parseInt(a[5]);
     g.setColor(hypot(x-b.u(),y-b.y)>r?Color.RED:new Color(0x976423));g.setStroke(new BasicStroke(1.4f));g.drawOval(x-r,y-r,2*r,2*r);
     g.drawLine(x,y,(int)round(b.u()),(int)round(b.y));
    }
    if(part==1)for(String entry:surface)if(entry.startsWith(name+",")&&entry.endsWith("surfaceInset")){
     String[] r=entry.split(",");int x=Integer.parseInt(r[2]),y=Integer.parseInt(r[3]),X=Integer.parseInt(r[4]);
     g.setColor(new Color(0x008080));g.setStroke(new BasicStroke(2));g.drawLine(x,y,X,y);g.fillOval(X-3,y-3,7,7);
    }
    g.dispose();png(image,"overlay/"+name+"-"+item);
   }
   var poseCopy=new LinkedHashMap<>(p);p.putAll(calibrated);
   var raw=new BufferedImage(992,1586,2);var rg=pen(raw);rg.drawImage(art,0,0,null);draw(rg,-1);rg.dispose();png(raw,"fixed/"+name);
   if(view==3)rearFeet(master,marks2,base,art);
   localPose(master,marks2,base,art);output8(master,marks2,base,art);p.putAll(poseCopy);draw(h,-1);h.dispose();png(art,"standing/"+name);
   int x=view%4*420,y=view/4*770;
   page.setColor(new Color(view%2==0?0xf0f5fa:0xfafafa));page.fillRect(x,y,420,770);
   page.setColor(new Color(0x21334a));page.setFont(new Font("SansSerif",1,22));page.drawString(name,x+22,y+34);
   page.drawImage(art,x+60,y+47,x+360,y+758,166,25,826,1586,null);
   double lo=1e5,hi=-1e5;
   for(int k=0;k<16;k++){double u=v(f("pleat%02dHem",k)).u();lo=min(lo,u);hi=max(hi,u);}
   measure(check,"skirtWidth",Double.parseDouble(parts.get(2+4*view).split(",")[6]),hi-lo);
   measure(check,"shirtUnderBand",140,v("shirtHem").y-v("tuck").y);
   for(String row:sections)if(row.startsWith(name+",")){
    var a=row.split(",");String side=a[1];double w=hypot(39*c(),45*s());
    measure(check,side+"cuffWidth",Double.parseDouble(a[5]),w);
    measure(check,side+"elbowWidth",Double.parseDouble(a[3]),hypot(62*c(),66*s()));
    measure(check,side+"calfSpan",Double.parseDouble(a[8]),hypot(76*c(),81*s()));
    measure(check,side+"soleY",Double.parseDouble(a[13]),v(side+"sole").y+7);
   }
  }
  sweep8(master);save("master_projection",masterNodes);save("poses",poses);save("wrist",local);save("fixed",fixed);save("prior",prior);save("camera",cameraFit);save("cloth-depth",clothDepth);save("shell",shell);
  var mesh=new ArrayList<String>();
  for(String row:shell.subList(1,shell.size())){
   var fields=row.split(",");
   mesh.add(f("v %s %.6f %s",fields[3],1525-Double.parseDouble(fields[4]),fields[5]));
  }
  for(int j=0;j<128;j++){int a=j+1,b=(j+1)%128+1;mesh.add(f("f %d %d %d %d",a,a+128,b+128,b));}
  writeString(Path.of("waist.obj"),String.join("\n",mesh)+"\n");save("surface",surface);save("belt",overlap);page.dispose();png(sheet,"overview");save("connections",joints);save("right135",mapping);save("traces",traces);save("projection",projected);save("coverage",summary);save("sections",check);
  System.out.println(f("%d nodes %d links rotation error %.9g",p.size(),bones.size(),maxErr));
 }
 static void measure(List<String> out,String id,double art,double estimate){out.add(f("%s,%s,%.2f,%.2f,%.2f",views[view],id,art,estimate,estimate-art));}
}
