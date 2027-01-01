import java.awt.image.*;
import java.io.*;
import static java.lang.Math.*;
class Check extends Hair {
 static PrintWriter log;
 static void render(String id,BufferedImage plate)throws Exception{
  if(log==null){
   log=new PrintWriter("roots.csv");
   log.println("pose,leftV4,rightV4,leftV5,rightV5,earChanges,eyeChanges,browChanges,crownChanges,tipChanges,changedPixels,aboveEarV4,aboveEarV5");
  }
  if(!id.startsWith("turn-")){Angle.out(id,plate);return;}
  Root.baseline=true;Angle.out(id,plate);
  int[] before=Inspect.buffer(canvas),oldOwner=owner.clone(),oldBits=bits.clone();
  Root.baseline=false;PanelsT.active=false;Angle.out(id,plate);
  var legacy=canvas;PanelsT.active=true;Angle.out(id,plate);
  // Protect visible ear cartilage and spaces inside the original front locks.
  int cx=(int)round(592+Mix.hx);
  for(int side:new int[]{-1,1})for(int row=92;row<=240;row++){
   boolean inside=false;
   for(int k=140;k>0;k--){
    int i=row*ww+cx+side*k,n=Render.owner[i]-1;
    if((oldBits[i]&16383)!=0)inside=true;
    if(inside||n>=142&&n<=145||n>=173&&n<=189){
     legacy.setRGB(i%ww,i/ww,before[i]);Inspect.buffer(canvas)[i]=before[i];owner[i]=oldOwner[i];bits[i]=oldBits[i];
    }
   }
  }
  try(var out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("front/"+id+".bin")))){
   out.writeInt(cx);
   for(int y=40;y<340;y++)for(int x=442;x<742;x++){
    int i=y*ww+x;
    out.writeInt(before[i]);out.writeInt(canvas.getRGB(x,y));out.writeInt(legacy.getRGB(x,y));
    out.writeInt(Render.owner[i]-1);out.writeInt(oldBits[i]);out.writeInt(oldOwner[i]);
   }
  }
  javax.imageio.ImageIO.write(PanelsT.solo,"png",new File("front/"+id+".png"));
  int[] after=Inspect.buffer(canvas);
  int eyes=0,ear=0,brow=0,crown=0,tip=0,total=0;
  int[] l=new int[2],r=l.clone(),ext=l.clone();
  int x0=(int)round(592+Mix.hx);
  for(int i=0;i<after.length;i++){
   int y=i/ww,n=Render.owner[i]-1;
   if(after[i]==before[i])continue;
   total++;
   if(y<105)crown++;
   if(y>=230)tip++;
   if(oldOwner[i]!=0)continue;
   if(n>=142&&n<=145)ear++;
   if(n>=173&&n<=187)eyes++;
   if(n==188||n==189)brow++;
  }
  for(int side:new int[]{-1,1})for(int y=101;y<224;y++){
   boolean front=false;
   for(int k=130;k>=48;k--){
    int i=y*ww+x0+side*k,n=Render.owner[i]-1;
    if((oldBits[i]&16383)!=0)front=true;
    if(front||oldOwner[i]!=0||n<137)continue;
    for(int b=0;b<2;b++){
     int c=b==0?before[i]:after[i];
     if(c>=0||(c>>16&255)<185||(c>>16&255)-(c&255)<12)continue;
     if(y<204){if(side<0)l[b]++;else r[b]++;}
     if(n==162||n==163||n==146||n==147)ext[b]++;
    }
   }
  }
  log.println(id+","+l[0]+","+r[0]+","+l[1]+","+r[1]+","+ear+","+eyes+","+brow+","+crown+","+tip+","+total+","+ext[0]+","+ext[1]);
 }
}
