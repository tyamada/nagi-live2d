import java.io.*;
class Bare extends Wardrobe{
 static PrintWriter o;
 static void show(java.awt.image.BufferedImage im)throws Exception{
  if(o==null)o=new PrintWriter("projection.csv");
  for(String s:"Neck Head Chin Eye.R Eye.L Shoulder.R Shoulder.L Elbow.R Elbow.L Wrist.R Wrist.L Palm.R Palm.L Hip.R Hip.L Knee.R Knee.L Ankle.R Ankle.L".split(" ")){
   var v=proj(p(s));var q=proj(raw.get(s));o.printf("%s,%s,%.3f,%.3f,%.3f,%.3f%n",id,s,v.x(),v.y(),q.x(),q.y());
  }
  if(id.equals("mouth-062"))o.close();
 }
}
