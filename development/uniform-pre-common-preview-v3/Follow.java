import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Follow {
 static double waist,relax,reach,returning,w,b,h,m,arm,fit;
 static double ease(double u){u=min(1,max(0,u));return u*u*(3-2*u);}
 static Map<String,double[]> map=new HashMap<>();
 static void load(Path path)throws Exception{
  var lines=Files.readAllLines(path);var head=Arrays.asList(lines.get(0).split(" "));
  int ib=head.indexOf("ParamU_Lift_pleat00Band")+1,ih=head.indexOf("ParamU_Turn_head")+1,im=head.indexOf("ParamU_Shape_Lips")+1;
  for(String l:lines.subList(1,lines.size())){
   String[] a=l.split(" ");String id=a[0],s=id.split("-")[0];int f=Integer.parseInt(id.split("-")[1]);
   int end=switch(s){case "wave"->81;case "bow"->80;case "turn"->96;case "mouth"->62;case "shift"->102;default->84;};
   double u=ease(min(f,end-f)/18.);
   double arm=s.equals("wave")?ease((f-25)/14.)*ease((68-f)/15.):s.equals("explain")?ease((f-10)/15.)*ease((47-f)/16.):0;
   map.put(id,new double[]{u,Double.parseDouble(a[ib]),s.equals("turn")?Double.parseDouble(a[ih]):0,s.equals("mouth")?Double.parseDouble(a[im]):0,arm});
  }
 }
 static void use(String id){int f=Integer.parseInt(id.split("-")[1]);
   relax=id.startsWith("wave")?ease((f-38)/13.)*ease((66-f)/10.):0;
   reach=id.startsWith("explain")?ease((f-24)/11.)*ease((49-f)/12.):0;
   waist=id.startsWith("bow")?0:ease(min(f, (id.startsWith("wave")?81:id.startsWith("explain")?84:102)-f)/26.);
   returning=id.startsWith("bow")?ease((f-41)/27.)*ease((80-f)/12.):0;
   double[] a=map.get(id);w=a[0];b=a[1];h=a[2];m=a[3];arm=a[4];fit=id.startsWith("mouth")||id.startsWith("turn")?0:w;}
 static void adjust(Inspect.Patch p){
  int k=p.k;
  for(int i=0;i<p.pos.length;i+=2){
   double x=p.pos[i],y=p.pos[i+1],u=p.x+p.uv[i],v=p.y+p.uv[i+1];
   if(k>=55){
    double mid=max(0,1-pow((u-496)/97.,2));
    if(k==63&&b>0){
     y=v+b*(49-57*mid-28*(1-b));
    }
    if(k==63)x+=.026*b*(x-592);
    double skirt=ease((y-638)/265.);
    x-=.137*fit*(x-592)*ease((y-689)/174.);
    y+=fit*(skirt*(-26-11*b));
    y+=min(fit,waist)*28*(1-ease((y-625)/200.));
    x+=fit*(x-592)*.028*ease((y-691)/66.)*(1-ease((y-764)/54.));
   }else if(k>=18){
    double upper=ease((580-y)/154.);
    if(k==49||k==50||k>=52){
     if(b>0)y=v+5*b;
     y-=9*w+3*m;
     x+=5*h;
     double mid=427-9*w-3*m+5*b;
     y+=w*.19*(y-mid);
    }else{
     double core=1-ease((abs(x-592)-56)/107.);
     y-=upper*core*(52*b+3*m+5*w);
     x+=upper*core*5*h;
     if(k>=18&&k<=31){
      double edge=ease((abs(x-592)-118)/110.);
      x-=arm*.052*edge*(x-592);
      if(k<=24){
       double side=ease((475-x)/160.);
       double wave=arm*.06+.105*relax+.16*reach;
       x+=side*(475-x)*wave;
       y+=side*(34*relax+37*reach);
      }
     }
    }
    if(k>=32&&k<48){
     y+=min(fit,waist)*28*ease((y-496)/100.);
    }
   }else{
    double center=(k<5||k>=10&&k<14)?536:643;
    x+=(x-center)*fit*(k>=10?.115:.024);
    if(k<10)y-=fit*7*ease((1430-y)/215.);
   }
   p.pos[i]=x;p.pos[i+1]=y;
  }
 }
}
