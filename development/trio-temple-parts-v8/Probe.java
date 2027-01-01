import static java.lang.Math.*;
class Probe {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  Controller.load();
  int count=0;
  for(int side=0;side<2;side++)for(int i=-70;i<=70;i++)for(int j=0;j<=100;j++)for(int speed:new int[]{-60,-3,0,3,60}){
   var a=Controller.evaluate(side,i*.5,speed,j*.01);
   check(a.fade()>=0&&a.fade()<=1&&a.cover()>=0&&a.cover()<=1&&a.dark()>=.24&&a.dark()<=.38&&a.light()>=.24&&a.light()<=.38);
   if(j==100||i*(1-2*side)<=0)check(a.fade()==0&&a.cover()==0&&a.presence()==0);
   if(j<100)check(Controller.evaluate(side,i*.5,speed,(j+1)*.01).fade()<=a.fade()+1e-9);
   count++;
  }
  for(int side=0;side<2;side++){
   int sign=1-2*side;
   var a=Controller.evaluate(side,8*sign,30*sign,.4);
   var b=Controller.evaluate(side,8*sign,30*sign,.8);
   check(a.fade()>b.fade());
   System.out.println("T"+(side+1)+" @8deg occlusion 40/80%: "+a.fade()+" "+b.fade());
  }
  System.out.println("Passed "+count+" pose tests");
 }
}
