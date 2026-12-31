import java.util.*;import java.io.*;import java.nio.file.*;import java.awt.*;import java.awt.image.*;import javax.imageio.*;import static java.lang.Math.*;
class Wardrobe extends Draw { static double len2(V v){return hypot(v.x(),v.y());}
 static final double K=9;
 static V vec(double x,double y,double z){return new V(x/K,-z/K,(1525-y)/K);}
 static V read(String[] a,int i){return new V(Double.parseDouble(a[i]),Double.parseDouble(a[i+1]),Double.parseDouble(a[i+2]));}
 static V convert(String[] a,int i){V v=read(a,i);return vec(v.x(),v.y(),v.z());}
 static double len(V a){return sqrt(a.dot(a));}
 static V rot(V a,V b,V q){V u=a.u(),v=b.u(),r=u.cross(v);return q.add(r.cross(q)).add(r.cross(r.cross(q)).m(1/(1+u.dot(v))));}
 static Map<String,V> rest=new LinkedHashMap<>(),pose=new LinkedHashMap<>(),raw=new HashMap<>(),idle=new HashMap<>();
 static V n(String k){return pose.get(k);}
 static V r(String k){return rest.get(k);}
 static V delta(String a,String b,String k,String j){return rot(idle.get(b).sub(idle.get(a)),raw.get(b).sub(raw.get(a)),r(j).sub(r(k)));}
 static V torso(V q){V a=idle.get("Collar").sub(idle.get("Lumbar")),b=raw.get("Collar").sub(raw.get("Lumbar"));return rot(a,b.add(b.sub(a).m(id.startsWith("bow")?((.165+.00135*exp(-pow((Integer.parseInt(id.split("-")[1])-28)/5.,4))-.0045*(1-depth())+.002*pow(depth(),3)+.0198*exp(-pow((Integer.parseInt(id.split("-")[1])-56)/5.,2)))-(.040+.0198*exp(-pow((Integer.parseInt(id.split("-")[1])-56)/5.,2)))*pow(min(1,abs(b.y()-a.y())/16.5),2)):0)),q);}
 static V root,frontPalm;
 static double depth(){return pow(min(1,abs(root.y()-r("waist").y())/6.06),4);}
 static V target(String j,String k){return r(j).add(raw.get(k).sub(idle.get(k)));}
 static V garment(String j,String k){
  V error=target(j,k).sub(n(j));
  // Sleeve slides along the forearm. Lateral motion stays tied to the seam.
  V bone=n("Rwrist").sub(n("Relbow")),axis=bone.u();
  double excess=len(target("Rwrist","Wrist.R").sub(target("Relbow","Elbow.R")))-len(bone);
  double ease=1-exp(-pow(excess*K/8,2));
  double lateral=.75*(1-exp(-pow(len(error)*K/6,2)));
  double slide=(1-lateral)*ease*.78;
  return error.m(lateral).add(axis.m(error.dot(axis)*slide));
 }
 static PrintWriter cloth;
 static V upper(V q){return root.add(torso(q.sub(r("waist"))));}
 static String[] sides={"R","L"};
 static String[] core={"waist","chest","neck","head","Rshoulder","Relbow","Rwrist","Rhand","Rhip","Rknee","Rankle","Rtoe","Lshoulder","Lelbow","Lwrist","Lhand","Lhip","Lknee","Lankle","Ltoe"};
 static String[] ref={"Lumbar","Chest","Neck","Head","Shoulder.R","Elbow.R","Wrist.R","Palm.R","Hip.R","Knee.R","Ankle.R","Toe.R","Shoulder.L","Elbow.L","Wrist.L","Palm.L","Hip.L","Knee.L","Ankle.L","Toe.L"};
 static Map<String,V[]> motion=new HashMap<>();
 static V filtered(String key,int i){
  int f=Integer.parseInt(id.split("-")[1]);
  String m=id.split("-")[0];
  V q=raw.get(key);
  double weight=m.equals("wave")?.24*exp(-pow((f-27)/4.,2)):.16*exp(-pow((f-10)/1.95,2));
  if(weight<.00001||f==0)return q;
  V[] l=motion.get(m+String.format("-%03d",f-1)),h=motion.get(m+String.format("-%03d",f+1));
  return h==null?q:q.add(l[i].add(h[i]).sub(q.m(2)).m(weight));
 }
 // Mean projected distance gradient over four opposite pairs of views.
 static V balanced(V q){
  double x=0,y=0,z=0,r=sqrt(q.dot(q)+.001);
  for(int i=0;i<4;i++){
   double a=i*PI/4,c=cos(a),d=sin(a),w=c*q.x()-d*q.y();
   double t=r/sqrt(.001+w*w+q.z()*q.z());
   x+=w*c*t;y-=w*d*t;z+=q.z()*t;
  }
  return new V(x,y,z).m(.38);
 }
 static V guideAxis;
 static V[] handPath;
 static V[] commonMove=new V[85];
 static V imageGradient(V v){
  V depthAxis=new V(D,C,0);
  if(len(r("Rhand").sub(r("Rwrist")).sub(frontPalm))>.001)return v.sub(depthAxis.m(.75*v.dot(depthAxis)));
  return v.add(Z.m(v.z()*.55)).m(.65);
 }
 // Minimize palm position error and the first two differences of that error.
 // Project every update onto the fixed wrist-to-palm sphere.
 static void fitSequence(java.util.List<String> lines,String[] names){
  handPath=null;
  int count=85;
  V[] wrist=new V[count];
  V[] base=new V[count],targetPalm=new V[count],axis=new V[count],err=new V[count],g=new V[count];
  for(String line:lines){
   String[] a=line.split(" ");id=a[0];
   if(!id.startsWith("explain")&&!idle.isEmpty())continue;
   for(int j=0;j<names.length;j++)raw.put(names[j],read(a,13+3*j));
   if(idle.isEmpty())idle.putAll(raw);
   if(!id.startsWith("explain"))continue;
   solve();int i=Integer.parseInt(id.split("-")[1]);
   wrist[i]=n("Rwrist");
   axis[i]=base[i]=n("Rhand").sub(n("Rwrist"));
   commonMove[i]=guideAxis;
   targetPalm[i]=target("Rhand","Palm.R").sub(n("Rwrist"));
  }
  for(int pass=0;pass<120;pass++){
   for(int i=0;i<count;i++){
    err[i]=imageGradient(axis[i].sub(targetPalm[i]));
    g[i]=err[i].add(new V(err[i].x(),0,err[i].z()).m((len(r("Rhand").sub(r("Rwrist")).sub(frontPalm))>.001?0:1.59)*exp(-pow((i-27)/4.0,2)))).add(axis[i].sub(base[i]).m(3.0-2.0*exp(-pow((i-34)/14.,4))));
    if(len(r("Rhand").sub(r("Rwrist")).sub(frontPalm))>.001)g[i]=g[i].add(axis[i].sub(commonMove[i]).m((view.equals("left90")?.6:.34)+.54*(1-exp(-pow((i-33)/14.,6)))));
   }
   for(int i=1;i<count;i++){
    V speed=err[i].sub(err[i-1]).m(6+3.7*exp(-pow((i-32)/9.,2)));
    g[i]=g[i].add(speed);g[i-1]=g[i-1].sub(speed);
    if(i>1){
     V acc=err[i].sub(err[i-1].m(2)).add(err[i-2]).m(4);
     V actual=axis[i].add(wrist[i]).add(axis[i-2]).add(wrist[i-2]).sub(axis[i-1].add(wrist[i-1]).m(2));
     acc=acc.add(actual.m((view.equals("right45")?1.78:2.25)*exp(-pow((i-11)/2.6,2))));
     g[i]=g[i].add(acc);g[i-1]=g[i-1].sub(acc.m(2));g[i-2]=g[i-2].add(acc);
    }
   }
   for(int i=1;i<count-1;i++)axis[i]=axis[i].sub(g[i].m(.012)).u().m(len(base[i]));
  }
  handPath=axis;
 }
 static void solve(){
  pose.clear();root=r("waist").add(raw.get("Pelvis").sub(idle.get("Pelvis")));
  boolean bow=id.startsWith("bow");
  if(bow){
   V shift=raw.get("Lumbar").sub(idle.get("Lumbar"));
   root=r("waist").add(new V(shift.x(),shift.y(),shift.z()*(1.12-.27*pow(min(1,abs(shift.y())/6.06),4))));
  }
  V move=root.sub(r("waist"));
  for(String key:rest.keySet())pose.put(key,key.startsWith("pleat")||key.startsWith("seam")||key.startsWith("hidden")?r(key).add(move):upper(r(key)));
  if(bow){
   V c=n("chest"),neck=n("neck"),target=r("neck").add(raw.get("Neck").sub(idle.get("Neck")));
   V guide=target.sub(c);
   double dist=len(guide)-len(neck.sub(c));
   double ease=1-pow(min(1,abs(move.y())/6.06),4);
   V offset=guide.add(Y.m(dist*((.19+.020*(1-exp(-pow((Integer.parseInt(id.split("-")[1])-56)/7.,2))))*ease+.025*pow(depth(),3)))).u().m(len(neck.sub(c))).add(c).sub(neck);
   for(String key:rest.keySet())if(key.matches("neck|collar|knot|[RL](lapel|loop|fold|tail|yoke)"))pose.put(key,n(key).add(offset));
   V axis=Z.add(move.m(1/14.));
   for(String key:rest.keySet())if(key.startsWith("pleat")||key.startsWith("seam")||key.startsWith("hidden")){
    String pivot=key.endsWith("Hem")?key.replace("Hem","Hip"):key;
    pose.put(key,root.add(rot(Z,axis,r(pivot).sub(r("waist"))).add(r(key).sub(r(pivot)))));
   }
  }
  pose.put("head",n("neck").add(delta("Neck","Head","neck","head")));
  if(bow){
   V target=r("head").add(raw.get("Head").sub(idle.get("Head")));
   V neck=n("neck");
   V aim=target.sub(neck);
   double slack=len(r("head").sub(r("neck")))-len(aim);
   double blend=1-pow(min(1,abs(move.y())/6.06),4);
   // Only use the remaining angular allowance on return from the bow.
   double recovery=exp(-pow((Integer.parseInt(id.split("-")[1])-56)/5.,2));
   aim=aim.add(Y.m(-slack*blend*(1-.25*pow(recovery,3))*(.254+.052*exp(-pow((Integer.parseInt(id.split("-")[1])-28)/7.,2))-.155*exp(-pow((Integer.parseInt(id.split("-")[1])-56)/5.,2)))));
   pose.put("head",neck.add(aim.u().m(len(r("head").sub(r("neck"))))));
  }
  pose.put("shirtHem",n("tuck").add(r("shirtHem").sub(r("tuck"))));
  for(String s:sides){
   String a=s+"shoulder",e=s+"elbow",w=s+"wrist",h=s+"hand",hip=s+"hip",ank=s+"ankle",k=s+"knee";
   String d="."+s;
   if(bow){
    V c=n("chest"),target=r(a).add(raw.get("Shoulder"+d).sub(idle.get("Shoulder"+d)));
    double blend=exp(-pow((Integer.parseInt(id.split("-")[1])-56)/5.,2))*min(1,len(move));
    blend+=.94*(1-blend)*pow(depth(),3);
    V axis=n(a).sub(c);
    pose.put(a,c.add(axis.add(target.sub(n(a)).m(blend)).u().m(len(axis))));
   }
   for(String j:new String[]{"elbow","bend","sleeve"})pose.put(s+j,n(a).add(delta("Shoulder"+d,"Elbow"+d,a,s+j)));
   for(String j:new String[]{"wrist","forearm","cuff","edge"})pose.put(s+j,n(e).add(delta("Elbow"+d,"Wrist"+d,e,s+j)));
   if(s.equals("R")&&(id.startsWith("wave")||id.startsWith("explain"))){
    V start=n(a),u=n(e).sub(start),v=n(w).sub(n(e)),upper0=u,lower0=v;
    V goal=r(w).add(filtered("Wrist.R",1).sub(idle.get("Wrist.R"))).sub(start);
    V mid=r(e).add(filtered("Elbow.R",0).sub(idle.get("Elbow.R"))).sub(start);
    V clav=start.sub(n("chest")),sh=clav;
    double weight=id.startsWith("wave")?1.14:.804-.041*exp(-pow((Integer.parseInt(id.split("-")[1])-36.5)/6.,2));
    boolean greeting=id.startsWith("wave");
    double gap=abs(len(goal.sub(mid))-len(v))*K;
    if(!greeting)weight=.782+.013*pow(min(1,gap/18.84),6)+.2696*max(0,1-gap/18.84);
    double gain=1.005*(1-pow(min(1,gap/18.79),8));
    double rate=greeting?1:(1-.68*gain)*.36;
    for(int it=0;it<(greeting?90:500);it++){
     V joint=sh.sub(clav).add(u);
     V err=goal.sub(joint).sub(v);
     V elbowError=mid.sub(joint);
     if(!greeting){
      V ew=balanced(err),ee=balanced(elbowError);
      err=err.add(Z.m(err.z()*.95));
      elbowError=elbowError.add(Z.m(elbowError.z()*.95));
      err=err.add(ew.sub(err).m(gain));
      elbowError=elbowError.add(ee.sub(elbowError).m(gain));
     }
     V pull=err.add(elbowError.m(weight));
     sh=sh.add(pull.add(clav.sub(sh).m(greeting?.50:.64-.51*pow(min(1,gap/18.84),5))).m(.18*rate)).u().m(len(clav));
     u=u.add(pull.add(upper0.sub(u).m(.002)).m(.18*rate)).u().m(len(upper0));
     v=v.add(err.add(lower0.sub(v).m(.002)).m(.25*rate)).u().m(len(lower0));
    }
    if(!greeting){
     // Near full extension, limit the largest projected residual with a small angular correction.
     V normal=Z.cross(goal.sub(mid)).u();
     double theta=round(atan2(normal.y(),normal.x())*4/PI)*PI/4;
     V side=new V(cos(theta),sin(theta),0);
     double factor=(.061+.046*exp(-pow(v.dot(side)*K/1.5,2)))*pow(cos(4*(theta-atan2(normal.y(),normal.x()))),2)*pow(min(1,gap/18.84),24);
     V trial=v.sub(side.m(v.dot(side)*factor)).u().m(len(v));
     V line=sh.add(u).add(v.sub(trial).m(.5)),axis=line.u();
     double t=(clav.dot(clav)+line.dot(line)-u.dot(u))/(2*len(line));
     sh=axis.m(t).add(sh.sub(axis.m(axis.dot(sh))).u().m(sqrt(max(0,clav.dot(clav)-t*t))));
     u=line.sub(sh);
     v=trial;
     // Refine elbow on a sphere about the fixed wrist, then close the shoulder chain.
     V wristPoint=sh.add(u).add(v);
     V residual=n("chest").add(wristPoint).sub(target(e,"Elbow.R")).sub(v);
     V gradient=new V(0,0,0);
     for(int m=0;m<4;m++){
      V ray=new V(sin(m*PI/4),cos(m*PI/4),0);
      V screenError=residual.sub(ray.m(residual.dot(ray)));
      gradient=gradient.add(screenError.m(1/sqrt(.01+screenError.dot(screenError))));
     }
     V desiredAxis=v.add(gradient.m(.043*(1-exp(-pow((Integer.parseInt(id.split("-")[1])-37)/1.45,2)))));
     V adjusted=v.add(desiredAxis.sub(v).m(.32)).u().m(len(v));
     // Reduce foreshortening near full reach without moving the wrist.
     double nearLimit=exp(-pow((Integer.parseInt(id.split("-")[1])-36.5)/2.4,4));
     adjusted=adjusted.sub(side.m(.068*nearLimit*adjusted.dot(side)*exp(-pow(adjusted.dot(side)*K/1.7,2)))).u().m(len(v));
     V reach=wristPoint.sub(adjusted);
     if(len(reach)<len(sh)+len(u)&&len(reach)>abs(len(sh)-len(u))){
      V z=reach.u();
      double alongZ=(sh.dot(sh)+reach.dot(reach)-u.dot(u))/(2*len(reach));
      V shoulderGoal=target(a,"Shoulder.R").sub(n("chest"));
      V shoulderRef=clav;
      for(int pass=0;pass<6;pass++){
       V candidate=z.m(alongZ).add(shoulderRef.sub(z.m(shoulderRef.dot(z))).u().m(sqrt(max(0,sh.dot(sh)-alongZ*alongZ))));
       V miss=candidate.sub(shoulderGoal);
       V grad=new V(0,0,0);
       for(int j=0;j<4;j++){
        V ray=new V(sin(j*PI/4),cos(j*PI/4),0);
        V diff=miss.sub(ray.m(miss.dot(ray)));
        grad=grad.add(diff.m(1/sqrt(.0002+diff.dot(diff))));
       }
       shoulderRef=candidate.sub(grad.m(.0056*exp(-pow(len(miss)*K/1.68,6))));
      }
      sh=z.m(alongZ).add(shoulderRef.sub(z.m(shoulderRef.dot(z))).u().m(sqrt(max(0,sh.dot(sh)-alongZ*alongZ))));
      u=reach.sub(sh);v=adjusted;
     }
    }
    if(greeting){
     V c=n("chest"),bone=c.sub(root);
     V offset=bone.add(X.m(.45*(sh.x()-clav.x()))).u().m(len(bone)).sub(bone);
     V line=sh.add(u).sub(offset),axis=line.u(),desired=clav.sub(offset);
     double along=(clav.dot(clav)+line.dot(line)-u.dot(u))/(2*len(line));
     V foot=axis.m(along),perp=desired.sub(axis.m(axis.dot(desired)));
     sh=foot.add(perp.u().m(sqrt(max(0,clav.dot(clav)-along*along))));
     u=line.sub(sh);
     V neck=n("neck").sub(c),lift=neck.sub(offset).u().m(len(neck)).add(offset).sub(neck);
     for(String key:rest.keySet())if(key.matches("neck|head|collar|knot|[RL](lapel|loop|fold|tail|yoke)"))pose.put(key,n(key).add(lift));
     for(String key:new String[]{"chest","placket","tuck","shirtHem"})pose.put(key,n(key).add(offset));
     V l=n("Lshoulder").sub(c);
     pose.put("Lshoulder",n("chest").add(l.sub(offset).u().m(len(l))));
    }

    pose.put(a,n("chest").add(sh));
    V old=n(e);
    for(String j:new String[]{"elbow","bend","sleeve"})pose.put(s+j,n(a).add(rot(upper0,u,n(s+j).sub(start))));
    for(String j:new String[]{"wrist","forearm","cuff","edge"})pose.put(s+j,n(e).add(rot(lower0,v,n(s+j).sub(old))));
   }
   // Bow clearance: move the forearm forward as the trunk bends.
   if(id.startsWith("bow")){
    double angle=-(.072-.023*depth()-.036*(1-pow(min(1,abs(move.y())/6.06),2)))*min(1,abs(torso(Z).y())/.47);
    for(String j:new String[]{"wrist","forearm","cuff","edge"}){
     V t=n(s+j).sub(n(e));
     pose.put(s+j,n(e).add(new V(t.x(),cos(angle)*t.y()-sin(angle)*t.z(),sin(angle)*t.y()+cos(angle)*t.z())));
    }
   }
   pose.put(h,n(w).add(delta("Wrist"+d,"Palm"+d,w,h)));
   if(id.startsWith("explain")&&s.equals("R")){
    V axis=n(h).sub(n(w));
    V goal=r(h).add(raw.get("Palm.R").sub(idle.get("Palm.R"))).sub(n(w));
    double mix=.68*(1-exp(-pow(len(n(w).sub(r(w)))/17,4)));
    V adjusted=axis.m(1-mix).add(goal.m(mix)).u().m(len(axis));
    // Guide with a common frontal palm axis when raised. Keep each rest offset at idle.
    V common=rot(idle.get("Palm.R").sub(idle.get("Wrist.R")),raw.get("Palm.R").sub(raw.get("Wrist.R")),frontPalm);
    V shared=common.m(1-mix).add(goal.add(frontPalm.sub(r(h).sub(r(w)))).m(mix)).u().m(len(axis));
    V corrected=shared.add(r(h).sub(r(w)).sub(frontPalm));
    V candidate=adjusted.add(corrected.sub(adjusted).m(.62)).add(goal.sub(adjusted).m(.30)).u().m(len(axis));
    // Limit the change by the individual projection and common displacement residuals.
    V best=adjusted;
    for(int i=10;i>0;i--){
     V trial=adjusted.add(candidate.sub(adjusted).m(i*.1)).u().m(len(axis));
     if(len(trial.sub(corrected))<=len(adjusted.sub(corrected)) &&
        len2(proj(trial).sub(proj(goal)))<=len2(proj(adjusted).sub(proj(goal)))){
      best=trial;break;
     }
    }
    // Approach the palm target tangentially without stretching the hand.
    V residual=goal.sub(best);
    double active=1-exp(-pow(len(n(w).sub(r(w)))/18,4));
    V screen=new V(C,-D,0);
    double local=Math.min(1,len(r(h).sub(r(w)).sub(frontPalm)));
    V correction=residual.m(1-local*.39).add(screen.m(local*.39*screen.dot(residual))).add(Z.m(local*.39*residual.z())).add(Z.m(residual.z()*.25)).m(.35*active*ease(Integer.parseInt(id.split("-")[1]),25,34,51,65));
    V palm=best.add(correction).u().m(len(axis));
    // Fit on the wrist sphere. The cuff can slide but cannot lengthen the hand.
    V miss=goal.sub(palm);
    double guide=active*.46*(1-.32*exp(-pow((Integer.parseInt(id.split("-")[1])-25)/2.4,2)));
    V delta=miss.add(screen.m(screen.dot(miss)*local)).add(Z.m(miss.z()*local));
    V commonGoal=goal.sub(r(h).sub(r(w))).add(frontPalm);
    double carry=.35*active*ease(Integer.parseInt(id.split("-")[1]),25,34,51,65);
    V refError=commonGoal.sub(shared);
    V base=shared.add(refError.add(Z.m(refError.z()*.25)).m(carry)).u().m(len(axis));
    V desired=base.add(commonGoal.sub(base).sub(base.u().m(commonGoal.sub(base).dot(base.u()))).m(guide)).u().m(len(axis)).add(r(h).sub(r(w)).sub(frontPalm));
    V tangent=delta.sub(palm.u().m(palm.u().dot(delta)));
    V next=palm.add(tangent.m(guide)).u().m(len(axis));
    if(local>0){
     V before=shared.add(refError.add(Z.m(refError.z()*.25)).m(carry)).u().m(len(axis)).add(r(h).sub(r(w)).sub(frontPalm));
     double radius=len(before.sub(palm));
     double need=min(1,len2(proj(miss).sub(proj(miss.m(0))))/10);
     radius+=active*(.048*pow(need,5)*exp(-pow(radius*K/6,2))-.18*radius*(1-need));
     double R=len(axis),dist=len(desired);
     V unit=desired.u();
     double boundary=min(R,(R*R+dist*dist-radius*radius)/(2*dist));
     double along=next.dot(unit);
     if(along<boundary){
      V planar=next.sub(unit.m(along));
      V limit=unit.m(boundary).add(planar.u().m(sqrt(max(0,R*R-boundary*boundary))));
      next=limit;
     }
    }
    guideAxis=desired;
    pose.put(h,n(w).add(handPath==null?next:handPath[Integer.parseInt(id.split("-")[1])]));
   }
   // Sphere intersection preserves hip offset and hip-to-ankle span.
   V u=r(ank).sub(root);double l=len(u),m=len(r(hip).sub(r("waist"))),b=len(r(ank).sub(r(hip)));
   double f=(m*m+l*l-b*b)/(2*l);
   V axis=u.u(),q=r(hip).sub(bow?root:r("waist"));
   V joint=root.add(axis.m(f)).add(q.sub(axis.m(axis.dot(q))).u().m(sqrt(m*m-f*f)));
   pose.put(hip,joint);
   for(String j:new String[]{"knee","welt","calf"})pose.put(s+j,r(ank).add(rot(r(hip).sub(r(ank)),joint.sub(r(ank)),r(s+j).sub(r(ank)))));
   for(String j:"ankle hose toe sockBall sockToe heel heelBase instep strap vamp shoeToe sole".split(" "))pose.put(s+j,r(s+j));
  }
  refine();Update.adjust();
  points.clear();points.putAll(raw);
  for(int i=0;i<20;i++)points.put(ref[i],n(core[i]));
  points.put("Collar",n("neck"));points.put("Pelvis",n("waist").add(new V(0,0,-12)));
  for(String k:raw.keySet()){
   if(k.startsWith("Ear")||k.startsWith("Eye")||k.equals("Chin")||k.equals("Crown"))points.put(k,n("head").add(raw.get(k).sub(raw.get("Head"))));
   if(k.matches("(Index|Thumb|Middle|Little|Ring).*")){String palm="Palm"+k.substring(k.length()-2);points.put(k,p(palm).add(k.endsWith(".R")?Update.fingers(handRotate(raw.get(k).sub(raw.get(palm)))):raw.get(k).sub(raw.get(palm))));}
  }
 }

 static V de,dw0;static double angle,twist;
 static V spin(V v,V unit,double a){
  return v.m(cos(a)).add(unit.cross(v).m(sin(a))).add(unit.m(unit.dot(v)*(1-cos(a))));
 }
 static V handRotate(V v){return spin(spin(v,X,angle),Y,twist);}
 static double bell(double f,double t,double width){return exp(-pow((f-t)/width,2));}
 static void refine(){
  int f=Integer.parseInt(id.substring(id.indexOf('-')+1));
  angle=twist=0;
  double bow=id.startsWith("bow")?max(0,hy.z()/.707106781):0;
  double shift=id.startsWith("shift")?min(1,abs(root.x()-r("waist").x())/3.6):0;
  if(bow+shift>1e-6){
   var delta=new V(0,3.1*bow+1.15*shift,-.28*bow*bow-.045*shift*shift);
   var old=new HashMap<>(pose);
   for(String key:old.keySet())if(!key.matches("[LR](ankle|hose|toe|heel|heelBase|sole|sockBall|sockToe|instep|vamp|strap|shoeToe)"))pose.put(key,old.get(key).add(delta));
   root=n("waist");
   for(String side:sides){
    V a=n(side+"hip"),b=n(side+"ankle"),k=old.get(side+"knee"),u=b.sub(a).u();
    double l=len(b.sub(a)),m=len(k.sub(old.get(side+"hip"))),p=len(k.sub(b));
    double axial=(m*m+l*l-p*p)/(2*l);
    V ray=k.sub(b).add(Y.m(-3*bow-1.3*shift*(side.equals("R")== (root.x()>0)?1:.4)));
    V knee=a.add(u.m(axial)).add(ray.sub(u.m(ray.dot(u))).u().m(sqrt(max(0,m*m-axial*axial))));
    pose.put(side+"knee",knee);
    for(String j:new String[]{"welt","calf"})pose.put(side+j,b.add(rot(k.sub(b),knee.sub(b),old.get(side+j).sub(b))));
   }
   if(bow>0){
    V neck=n("neck");
    pose.put("head",neck.add(spin(n("head").sub(neck),X,.085*bow)));
   }
  }
  if(id.startsWith("wave")||id.startsWith("explain")){
   boolean hi=id.startsWith("wave");
   double weight=ease(f,hi?23:9,hi?38:21,hi?54:33,hi?66:57);
   angle=hi?.41*(bell(f,29,4)+bell(f,61,4))*ease(f,17,26,64,74):-.43*weight;
   twist=hi?.21*weight:.07*weight;
   if(!hi){de=spin(garment("Relbow","Elbow.R"),Y,twist);dw0=handRotate(garment("Rwrist","Wrist.R"));}
   V e=n("Relbow"),s=n("Rshoulder");
   for(String k:new String[]{"Relbow","Rsleeve","Rbend","Rforearm","Rcuff","Redge","Rwrist","Rhand"}){
    V v=n(k);
    if(!k.matches("Relbow|Rsleeve|Rbend"))v=e.add(spin(v.sub(e),X,angle));
    pose.put(k,s.add(spin(v.sub(s),Y,twist)));
   }
  }
  if(id.startsWith("turn")){
   double a=atan2(hx.y(),hx.x())*.36*max(0,signum(D*hy.x()));
   hx=spin(hx,Z,a);hy=spin(hy,Z,a);
   for(String k:new String[]{"Ear.R","Ear.L","Eye.R","Eye.L","Chin"})raw.put(k,raw.get("Head").add(spin(raw.get(k).sub(raw.get("Head")),Z,a)));
  }
 }
 static V[] shoe=new V[2116];static ArrayList<int[]> faces=new ArrayList<>();
 static void boots(Path dir,String view)throws Exception{
  faces.clear();int off=0;
  for(String s:sides){int i=off;
   for(String line:Files.readAllLines(dir.resolve(view+"-"+s+".obj"))){
    String[] a=line.split(" ");
    if(a[0].equals("v")){V q=read(a,1);double base=r(s+"sole").z()*K;
     double height=q.y()-base;
     double drop=min(1.1+3*((i-off)/32)/32.,max(0,height+.35))*min(1,max(0,(14-height)/8));
     shoe[i++]=vec(q.x(),1525-q.y()+drop,q.z());}
    if(a[0].equals("f"))faces.add(new int[]{off+Integer.parseInt(a[1])-1,off+Integer.parseInt(a[2])-1,off+Integer.parseInt(a[3])-1});
   }off+=1058;
  }
 }
 static void boots(){
  double stretch=(Update.size(4)-1)*.35;V[] pr=new V[shoe.length];for(int i=0;i<pr.length;i++)pr[i]=proj(shoe[i].add(X.m((shoe[i].x()-n(i<1058?"Rankle":"Lankle").x())*stretch)));
  for(int[] f:faces){int i=f[0],t=(i%1058)/32,j=i%32;boolean right=i<1058;
   int col=j<16?(right?0xff233b66:0xff5c345d):t>=14&&t<=16?0xfffee397:t>23?(right?0xff568cdb:0xffef8292):right?0xff386293:0xffb04b74;
   tri(pr[i],pr[f[1]],pr[f[2]],col);}
 }
 static void quad(V a,V b,V c,V d,int col){tri(proj(a),proj(b),proj(c),col);tri(proj(c),proj(d),proj(a),col);}
 static String[] ring={"Band","Top","Hip","Hem"};
 static int[] colors={0x7896ed,0x73bce9,0x58cec9,0x9dda8c,0xffdf80,0xffb476,0xf98398,0xd997ce,0xab8bea,0x9186cd,0x8bb2db,0x8ad9c6,0xb0d978,0xf4bf75,0xf68b75,0xdd8bd7};
 static double widthEase; static V pleat(int i,int j){V a=n("pleat"+((i%16)<10?"0":"")+(i%16)+ring[j]);return a.add(X.m((a.x()-n("waist").x())*j/3.*widthEase));}
 static void skirt(){widthEase=Update.size(2)-1;
  for(int i=0;i<16;i++)for(int j=0;j<3;j++){
   V a=pleat(i,j),b=pleat(i+1,j),c=pleat(i+1,j+1),d=pleat(i,j+1);
   V e=a.add(b.sub(a).m(.81)),f=d.add(c.sub(d).m(.81));
   quad(a,e,f,d,j==0?0xff575489:colors[i]|0xff000000);quad(e,b,c,f,j==0?0xff575489:new Color(colors[i]).darker().getRGB());
  }
 }
 static void shirt(){
  V w=n("waist"),neck=fit("neckline");int pale=0xffbce5ef;
  tube(w,neck,X,new double[][]{{-.025,11.4,8.2,pale},{.17,11.9,9.2,pale,-1},{.43,13.4,11.6,pale,-1.2},{.61,14,11.6,pale,-1.2},{.76,14.6,9.8,pale,-.9},{.84,14.2,8.5,pale},{.96,7.8,6.5,pale},{1,5.2,5.4,pale},{1,0,0,pale}});
  tube(w,w.sub(Z),X,new double[][]{{-1,11.5,8.45,pale},{6,12.5,9.5,pale},{13.111,14.4,10.4,0xff9cd4df},{13.111,0,0,pale}});
  V prev=null;
  for(double[] a:new double[][]{{0,8.55},{.17,10.4},{.43,13.1},{.61,13.1},{.76,11},{.84,8.9},{.96,6.9}}){
   V q=w.add(neck.sub(w).m(a[0])).add(torso(Y.m(-a[1])));
   if(prev!=null){
    link(prev,q,.79,.79,0xffe6d9fb);
    quad(prev,q,q.add(torso(Y.m(3.3))),prev.add(torso(Y.m(3.3))),pale);
   }
   if(a[0]<.76)link(q.add(torso(Y.m(-.8))),q.add(torso(Y.m(-.88))),.41,.41,0xffffd568);prev=q;
  }
  tube(neck,neck.add(torso(Z)),X,new double[][]{{-4.4,7.6,7.8,0xffffefb9},{-.3,6.4,6.5,0xffffefb9},{.5,5.4,5.4,0xffedc78a}});
  V knot=fit("knot");
  for(String s:sides){
   boolean rt=s.equals("R");int col=rt?0xff86b7f5:0xffffab9a,cuff=rt?0xff4d86df:0xffe76b84;
   V a=fit("Shoulder."+s),b=n(s+"bend"),e=n(s+"edge"),k=n(s+"forearm");
   if(rt&&id.startsWith("explain")){
    V db=de,dw=dw0;
    b=b.add(db);k=k.add(db.add(dw).m(.5));e=e.add(dw);
    V end=n("Rwrist").add(dw);
    cloth.printf("%s,%s,%.5f,%.5f,%.5f,%.5f,%.5f,%.5f%n",id,view,
      len2(proj(n("Relbow")).sub(proj(target("Relbow","Elbow.R")))),len2(proj(b).sub(proj(target("Relbow","Elbow.R")))),
      len2(proj(n("Rwrist")).sub(proj(target("Rwrist","Wrist.R")))),len2(proj(end).sub(proj(target("Rwrist","Wrist.R")))),
      K*len(db),K*len(dw));
   }
   double fit=Update.size(0);link(a,b,4.65*fit,3.74*fit,col);link(b,k,3.85*fit,3.58*fit,col);
   V ax=abs(e.sub(b).u().x())>.88?Y:X;
   double rim=1-.19*len(n(s+"edge").sub(n(s+"bend")))/len(e.sub(b));
   if(!rt||!id.startsWith("explain"))rim=.81;
   tube(b,e,ax,new double[][]{{0,3.8,3.8,col},{.36,4.3,4.2,col},{.66,3.86,3.86,col},{rim-.005,3.05,3.05,col},{rim,2.7,2.7,cuff},{.99,2.65,2.65,cuff},{1,2.55,2.55,0xfffaf4dc},{1,0,0,cuff}});
   V side=torso(X.m(rt?-1:1));
   V lap=knot.add(side.m(6.3)).sub(torso(Y.m(1.4))).add(torso(Z.m(3)));
   V tip=fit(s+"lapel").sub(torso(Y.m(4.9))).sub(torso(Z.m(2)));
   V high=neck.add(side.m(4.8)).sub(torso(Y.m(5.5)));
   quad(high,knot.add(torso(Z.m(2))),tip,lap,0xfffff0c4);
   link(high,lap,.14,.14,0xff4d86df);
   link(knot,knot.add(torso(Y.m(5))),1.1,1.6,0xffffefb9);
   V loop=knot.add(fit(s+"loop").sub(knot).m(Update.size(1))),tail=fit(s+"tail").sub(torso(Y.m(3.9)));
   link(knot,loop,1,2.45,rt?0xff47d4bf:0xfff179a0);
   link(knot,tail,.95,1.42,rt?0xff9480d9:0xffa3d970);
  }
  link(knot.sub(torso(Y.m(1.4))),knot.sub(torso(Y.m(1.6))),1.52,1.52,0xffffbf47);
 }
 static void socks(){
  for(String s:sides){
   boolean rt=s.equals("R");int col=rt?0xff4c92ba:0xffac71b5;
   V top=n(s+"welt"),ank=n(s+"ankle");
   tube(top,ank,X,new double[][]{{0,0,0,col},{0,5.15*Update.size(3),5.77,col},{.092,5.2,5.9,rt?0xff195695:0xff75397e},{.19,5,5.55,col},{.52,4,4.5,col},{.87,2.68,3,col},{1,2.7,3,col},{1.07,2.6,2.7,col}});
   link(ank,n(s+"heel"),2.6,2.65,col);link(n(s+"heel"),n(s+"sockBall"),2.6,2.75,col);link(n(s+"sockBall"),n(s+"sockToe"),2.75,1.7,col);
  }
 }
 static ArrayList<String[]> links=new ArrayList<>();
 static PrintWriter issues,log,coords,steps,dim;
 static String id,view;
 static int px(V a){return (int)round(a.x());}
 static int py(V a){return (int)round(a.y());}
 static void overlay(BufferedImage im){
  var g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  for(String[] row:links){
   V a=proj(n(row[0])),b=proj(n(row[1]));int x=px(b),y=py(b);
   int col=switch(row[2]){case "shirt"->0x0077bb;case "skirt"->0x7a329c;case "shoes"->0xea6300;case "socks"->0x007353;default->0x34375d;};
   boolean far=b.z()<proj(root).z();
   g.setColor(new Color(255,255,255,175));g.setStroke(new BasicStroke(4));g.drawLine(px(a),py(a),x,y);
   g.setColor(new Color(col));g.setStroke(far?new BasicStroke(2,1,1,1,new float[]{5,5},0):new BasicStroke(2));g.drawLine(px(a),py(a),x,y);
   int radius=row[2].equals("support")?6:4;g.fillOval(x-radius,y-radius,2*radius,2*radius);g.setColor(Color.WHITE);g.fillOval(x-2,y-2,4,4);
  }g.dispose();
 }
 static BufferedImage picture(){
  BufferedImage im=new BufferedImage(W,H,2);int[] dst=((DataBufferInt)im.getRaster().getDataBuffer()).getData();
  for(int i=W;i<rgb.length-W;i++)if(rgb[i]!=0){
   float z=depth[i],l=depth[i-1],r=depth[i+1],t=depth[i-W],d=depth[i+W];
   boolean edge=min(min(l,r),min(t,d))<z-1.07||((rgb[i]!=rgb[i+1]||rgb[i]!=rgb[i+W])&&rgb[i]!=0xfff8c6bb&&rgb[i]!=F);
   float light=(l-r+1.34f*(t-d))*4;int c=rgb[i];double k=light<-.58?.87:light<-.22?.94:light>.68?1.045:1;
   if(owner[i]==5&&Portrait.labels[i]!=0){
    dst[i]=min(min(l,r),min(t,d))<z-1.07?0xff583e43:c;
    continue;
   }
   dst[i]=edge?0xff38364c:0xff000000|(min(255,(int)((c>>16&255)*k))<<16)|(min(255,(int)((c>>8&255)*k))<<8)|min(255,(int)((c&255)*k));
  }return im;
 }
 static void mini(BufferedImage sheet,BufferedImage im,int j,int w,int h,String label){
  var g=sheet.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setColor(new Color(j%2==0?0xf6f8fc:0xe9eef6));g.fillRect(j*w,0,w,h);g.drawImage(im,j*w,22,w,h-22,null);g.setColor(new Color(0x233654));g.setFont(new Font("SansSerif",1,14));g.drawString(label,j*w+10,17);g.dispose();
 }
 static boolean rgbAtWaist(int c){return c==0xffbce5ef||c==0xff9cd4df||c==0xffe6d9fb||c==0xffffd568;}
 static int[] owner=new int[W*H];static String[] parts={"shirt","skirt","socks","shoes"};
 static void clear(){Arrays.fill(depth,-999);Arrays.fill(rgb,0);}

 static int color(int c,int j){
  if(j==5)return switch(c){case 0xff217f86,0xff805f9f,0xff69baaa,0xffb59cd8->S;default->c;};
  if(j==4)return switch(c){case 0xff233b66,0xff5c345d->0xff31232b;case 0xfffee397->0xffad8881;default->0xff644540;};
  if(j==3)return c==0xff195695||c==0xff75397e?0xff28263b:0xff38364b;
  if(j==2){for(int t:colors)if((c&0xffffff)==t)return 0xff403e54;return 0xff2c293e;}
  return switch(c){case 0xffffbf47->0xff1e475f;case 0xff47d4bf,0xfff179a0,0xff9480d9,0xffa3d970->0xff286580;case 0xff4d86df,0xffe76b84,0xff9cd4df->0xffbcb1cc;case 0xffffefb9,0xfffff0c4,0xfffaf4dc->0xfff7effb;default->0xffdfd5e8;};
 }
 static Map<String,Map<String,V>> fits=new HashMap<>();
 static V fit(String key){return fits.get(id).get(key);}
 static Map<String,double[]> profile=new HashMap<>();
 static void renderPose()throws Exception{
  if(fits.isEmpty())for(String line:Files.readAllLines(Path.of("fit.csv"))){
   String[] a=line.split(",");
   if(a[0].equals(view))fits.computeIfAbsent(a[1],t->new HashMap<>()).put(a[2],read(a,3));
  }
  for(String n:"Head Neck Collar Shoulder.R Shoulder.L Eye.R Eye.L Ear.R Ear.L Chin Crown".split(" "))points.put(n,fit(n));
  for(String n:"Head Eye.R Eye.L Ear.R Ear.L Chin".split(" "))points.put(n,fit(n).add(fit("faceShift")));
  Arrays.fill(owner,0);clear();dressed=true;
  if(profile.isEmpty())for(String line:Files.readAllLines(Path.of("profile.csv")).subList(1,513)){
   String[] t=line.split(",");
   profile.put(t[0],Arrays.stream(t,1,t.length).mapToDouble(Double::parseDouble).toArray());
  }
  if(!profile.containsKey("eidle"))for(String row:Files.readAllLines(Path.of("expression.csv")).subList(1,513)){
   String[] a=row.split(",");profile.put("e"+a[0],new double[]{Double.parseDouble(a[3]),Double.parseDouble(a[4])});
  }
  double[] control=profile.get(id);
  lid=control[0];lower=control[1];Hair.sideShift=control[2];Hair.lift=control[3];
  cheek=control[4];taper=control[5];Hair.cheekHair=control[6];
  Arrays.fill(Portrait.labels,(byte)0);
  var e4=profile.get("e"+id);
  open=e4[0];blink=e4[1];lid=2*hy.z()*hy.z()*blink;
  if(Boolean.getBoolean("bare"))dressed=false;
  model();
  for(int i=0;i<rgb.length;i++)if(rgb[i]!=0)owner[i]=5;
  if(Boolean.getBoolean("bare")){Bare.show(picture());return;}
  int[] atop=rgb;float[] front=depth;
  for(int j=0;j<4;j++){
   rgb=layer;depth=plane;clear();
   switch(j){case 0->shirt();case 1->skirt();case 2->socks();case 3->boots();}
   for(int i=0;i<rgb.length;i++)if(rgb[i]!=0){
    if((j==1&&(owner[i]==1&&rgbAtWaist(atop[i])||atop[i]==B||atop[i]==0xff217f86||atop[i]==0xff805f9f))||(j==3&&owner[i]==3)||depth[i]>front[i]){atop[i]=rgb[i];front[i]=depth[i];owner[i]=j+1;}
   }
  }
  depth=front;rgb=atop;
  for(int i=0;i<rgb.length;i++)if(owner[i]!=0)rgb[i]=color(rgb[i],owner[i]);
  Angle.out(id,picture());
 }
 static int[] layer=new int[W*H];static float[] plane=new float[W*H];
  public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.US);ImageIO.setUseCache(false);
  Path dir=Path.of(args[0]);view=args[1];Angle.init(view);Update.init(view);for(String row:Files.readAllLines(Path.of("targets.txt"))){String[] fields=row.split(" ");Update.path.put(Integer.parseInt(fields[0]),Arrays.stream(fields,1,7).mapToDouble(Double::parseDouble).toArray());}int idx=Arrays.asList(views).indexOf(view);
  C=cos(idx*PI/4);D=sin(idx*PI/4);
  for(String l:Files.readAllLines(dir.resolve("combined/coordinates.csv"))){String[] a=l.split(",");if(a[0].equals(view))rest.put(a[1],convert(a,2));}
  for(String l:Files.readAllLines(dir.resolve("bones.csv")))if(!l.startsWith("parent"))links.add(l.split(","));
  Map<String,V> front=new HashMap<>();
  for(String l:Files.readAllLines(dir.resolve("combined/coordinates.csv"))){String[] a=l.split(",");if(a[0].equals("front"))front.put(a[1],convert(a,2));}
  frontPalm=front.get("Rhand").sub(front.get("Rwrist"));
  cloth=new PrintWriter((args.length>2?"partial-":"")+view+"-cloth.csv");
  boots(dir.resolve("combined"),view);
  issues=new PrintWriter((args.length>2?"partial-":"")+view+"-issues.csv");log=new PrintWriter((args.length>2?"partial-":"")+view+"-check.csv");dim=new PrintWriter((args.length>2?"partial-":"")+view+"-parts.csv");coords=new PrintWriter((args.length>2?"partial-":"")+view+"-xyz.csv");steps=new PrintWriter((args.length>2?"partial-":"")+view+"-steps.csv");
  String[] names=Files.readString(Path.of("names.txt")).strip().split(" ");
  Map<String,V> prev=null,vel=new HashMap<>();
  var input=Files.readAllLines(Path.of("input.txt"));
  for(String line:input){
   String[] f=line.split(" ");
   motion.put(f[0],new V[]{read(f,13+3*Arrays.asList(names).indexOf("Elbow.R")),read(f,13+3*Arrays.asList(names).indexOf("Wrist.R"))});
  }
  fitSequence(input,names);
  for(String line:input){
   String[] a=line.split(" ");id=a[0];int frame=Integer.parseInt(id.split("-")[1]);
   boolean draw=a[1].equals("1")&&(args.length==2||Arrays.asList(args).contains(id));
   open=Double.parseDouble(a[2]);blink=Double.parseDouble(a[3]);hx=read(a,4);hy=read(a,7);hz=read(a,10);
   wave=id.startsWith("wave")?ease(frame,31,40,53,63):0;reach=id.startsWith("explain")?ease(frame,17,24,26,33):0;
   for(int i=0;i<names.length;i++)raw.put(names[i],read(a,13+3*i));
   if(idle.isEmpty())idle.putAll(raw);
   if(frame==0){prev=null;vel.clear();}
   solve();double drift=0,speed=0,acc=0,gap=0,restErr=0;String fast="-",jerk="-";
   for(String[] l:links)drift=max(drift,abs(len(n(l[0]).sub(n(l[1])))*K-Double.parseDouble(l[3])));
   for(String side:sides)for(String[] pair:new String[][]{{"bend","elbow"},{"hose","ankle"},{"sockToe","toe"}})gap=max(gap,K*len(n(side+pair[0]).sub(n(side+pair[1]))));
   for(String key:rest.keySet()){
    V v=n(key);restErr=max(restErr,len(v.sub(r(key)))*K);
    if(true){V p=proj(v);coords.printf("%s,%s,%s,%.5f,%.5f,%.5f,%.3f,%.3f,%.3f%n",id,view,key,v.x()*K,1525-v.z()*K,-v.y()*K,p.x(),p.y(),p.z()*K);}
    if(prev!=null){V d=v.sub(prev.get(key));if(len(d)*K>speed){speed=len(d)*K;fast=key;}
     if(vel.containsKey(key)&&len(d.sub(vel.get(key)))*K>acc){acc=len(d.sub(vel.get(key)))*K;jerk=key;}vel.put(key,d);}
   }
   double hem=len(n("shirtHem").sub(n("tuck")))*K;
   if(!(drift<1e-6&&gap<1e-5&&abs(hem-140)<1e-6))throw new AssertionError(id+" "+drift+" "+gap);
   steps.printf("%s,%s,%.10f,%.10f,%.6f,%.4f,%s,%.4f,%s,%.5f%n",id,view,drift,gap,hem,speed,fast,acc,jerk,restErr);
   prev=new HashMap<>(pose);
   if(args.length==2||Arrays.asList(args).contains(id))renderPose();
  }
  for(PrintWriter writer:new PrintWriter[]{cloth,issues,log,dim,coords,steps})writer.close();
 }
}
