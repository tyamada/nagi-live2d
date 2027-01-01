import java.awt.image.*;
import java.io.*;
import static java.lang.Math.*;
class Neck extends Hair{
 static PrintWriter report;
 static void join(String id,BufferedImage plate){
  if(!id.startsWith("turn-")||id.equals("turn-000")||id.equals("turn-096"))return;
  int[] p=Inspect.buffer(plate),o=Render.owner;
  int cy=(int)round(79+Mix.hy);
  // Read the neck edges from the plate, not the rotating head.
  for(int x=501;x<=683;x++){
   int jaw=-1,neck=-1;
   for(int y=cy+186;y<=cy+245;y++){
    int i=y*ww+x;
    if(p[i]<0&&o[i]==162)jaw=y;
    if(p[i]<0&&(o[i]==138||o[i]==139))neck=y;
   }
   if(jaw<0)continue;
   // Outside the neck, discard the lower skin rim duplicated beyond the jaw ink.
   // Never remove the vertical neck or collar. Fade near neutral.
   if(neck<=jaw && abs(x-592)>26 && jaw>=cy+194){
    double blend=Render.smooth(abs(Render.t[74])/10)*Render.smooth((abs(x-592)-26)/4.);
    int line=jaw;
    while(line>jaw-4&&o[line*ww+x]==162&&(p[line*ww+x]>>16&255)>115)line--;
    if(o[line*ww+x]==162&&(p[line*ww+x]>>16&255)<=115){
     for(int y=line+1;y<=jaw+6;y++){
      int i=y*ww+x;
      if(o[i]!=7&&o[i]!=8&&o[i]!=162)break;
      double w=blend*Render.smooth(((p[i]>>16&255)-105)/85.);
      p[i]=(p[i]&0xffffff)|((int)round((p[i]>>>24)*(1-w))<<24);
     }
    }
   }
   if(neck<=jaw)continue;
   int start=jaw+1;
   while(start<neck && ((o[start*ww+x]!=139&&o[start*ww+x]!=138)||p[start*ww+x]>=0))start++;
   int edge=p[start*ww+x];
   int r=0,g=0,b=0,count=0;
   for(int y=start+1;y<=Math.min(start+6,cy+245);y++)for(int xx=x-2;xx<=x+2;xx++){
    int i=y*ww+xx,v=p[i];
    if(o[i]==139&&v<0&&(v>>16&255)>165){r+=v>>16&255;g+=v>>8&255;b+=v&255;count++;}
   }
   int shade=count==0?0xffd69d89:0xff000000|((r/count)<<16)|((g/count)<<8)|(b/count);
   for(int y=jaw+1;y<neck;y++){
    int i=y*ww+x,n=o[i];
    if(p[i]<0&&n!=7&&n!=8)continue;
    if((n==7||n==8)&&y<start&&y==jaw+1&&abs(x-592)<28){
     p[i]=shade;continue;
    }
    int color=shade;
    if(y>=start&&abs(x-592)>=27)color=p[neck*ww+x]|0xff000000;
    else if((edge>>16&255)<100 && abs(x-592)>=27)color=edge|0xff000000;
    p[i]=color;
   }
  }
 }
 static PrintWriter track;
 static void locks(String id)throws Exception{
  if(track==null){track=new PrintWriter("locks.csv");track.println("pose,lock,area,visible,cx,cy,tipX,tipY,visibleX,visibleY");}
  int cx=(int)round(592+Mix.hx),cy=(int)round(79+Mix.hy);
  for(int k=6;k<10;k++){
   int area=0,v=0,sx=0,sy=0,vx=0,vy=0,tx=0,ty=-999,nt=0;
   for(int y=cy-90;y<cy+440;y++)for(int x=cx-305;x<=cx+305;x++){
    int i=y*ww+x;if(i<0||i>=bits.length||(bits[i]&(1<<k))==0)continue;
    area++;sx+=x-cx;sy+=y-cy;
    if(owner[i]==k+1){v++;vx+=x-cx;vy+=y-cy;}
    if(y-cy>ty){ty=y-cy;nt=0;tx=0;}
    tx+=x-cx;nt++;
   }
   track.printf(java.util.Locale.ROOT,"%s,S%d,%d,%d,%.3f,%.3f,%.3f,%d,%.3f,%.3f%n",id,k-5,area,v,sx/(double)area,sy/(double)area,tx/(double)nt,ty,vx/(double)v,vy/(double)v);
  }
  track.flush();
 }
 static void log(String id,BufferedImage plate)throws Exception{
  locks(id);if(!id.startsWith("turn-"))return;
  if(report==null){report=new PrintWriter("profiles.csv");report.print("pose,yaw,bodyWidth,visibleWidth,bodyL,bodyR,visibleL,visibleR");for(int a=1;a<=4;a++)report.print(",S"+a+"Area,S"+a+"Visible,S"+a+"Bottom,S"+a+"CoverFringe,S"+a+"CoverSide");report.println();}
  int x0=(int)round(592+Mix.hx),y0=(int)round(79+Mix.hy);
  int[] p=Inspect.buffer(plate),o=Render.owner;
  int[] sum=new int[4];int rows=0;
  for(int y=y0+180;y<y0+201;y++){
   int l=999,r=-999,u=999,v=-999;
   for(int x=-110;x<=110;x++){
    int i=y*ww+x0+x;if(p[i]>=0||o[i]<162||o[i]>192)continue;
    l=min(l,x);r=max(r,x);if(owner[i]==0){u=min(u,x);v=max(v,x);}
   }
   if(v<u)continue;
   rows++;sum[0]+=l;sum[1]+=r;sum[2]+=u;sum[3]+=v;
  }
  report.printf(java.util.Locale.ROOT,"%s,%.3f,%.3f,%.3f",id,Render.t[74],1+(sum[1]-sum[0])/(double)rows,1+(sum[3]-sum[2])/(double)rows);
  for(int n:sum)report.printf(java.util.Locale.ROOT,",%.3f",n/(double)rows);
  for(int k=6;k<=9;k++){
   int area=0,shown=0,bottom=-1,fringe=0,side=0;
   for(int y=y0+118;y<y0+252;y++)for(int x=x0-145;x<x0+145;x++){
    int i=y*ww+x;if((bits[i]&(1<<k))==0)continue;
    area++;if(owner[i]==k+1){shown++;bottom=y-y0;}else if(owner[i]>0&&owner[i]<=6)fringe++;else if(owner[i]>=7&&owner[i]<=10)side++;
   }
   report.print(","+area+","+shown+","+bottom+","+fringe+","+side);
  }
  int idx=java.util.List.of(0,4,5,16,17,18,24,31,48,62,72,73,78,79,84,92).indexOf(Integer.parseInt(id.substring(5)));
  if(idx>=0){
   var pic=new BufferedImage(780,176,2);
   for(int j=0;j<176;j++)for(int k=0;k<260;k++){
    int x=x0-130+k,y=y0+94+j,i=y*ww+x;
    pic.setRGB(k,j,p[i]);pic.setRGB(k+260,j,canvas.getRGB(x,y));
    int n=owner[i];
    pic.setRGB(k+520,j,n>=7&&n<=10?new int[]{0xff069776,0xffef9f18,0xff527ade,0xffdf416b}[n-7]:(bits[i]&960)!=0?0xffbbaecc:(n!=0?0xff37415a:0xfff4e6d9));
   }
   javax.imageio.ImageIO.write(pic,"png",new File("side"+idx+".png"));
  }
  report.println();report.flush();if(id.endsWith("096"))report.close();
 }
}
