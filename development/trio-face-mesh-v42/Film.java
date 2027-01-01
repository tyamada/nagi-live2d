import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Film{
 static BufferedImage atlas;
 static DataInputStream bin;
 static int n(String a){return Integer.parseInt(a);}
 static class Part{
  int[] tri;float[] uv,pos,last;float op,red,green,blue;int tx,ty,x,y,w,h;String id;
  Part(String r)throws Exception{
   var a=r.split(",");id=a[0];uv=new float[2*n(a[1])];tri=new int[3*n(a[2])];x=n(a[3]);y=n(a[4]);w=n(a[5]);h=n(a[6]);tx=n(a[7]);ty=n(a[8]);
   for(int i=0;i<uv.length;i++)uv[i]=bin.readFloat();
   for(int i=0;i<tri.length;i++)tri[i]=bin.readInt();
  }
  void read(boolean start)throws Exception{
   op=bin.readFloat();red=bin.readFloat();green=bin.readFloat();blue=bin.readFloat();last=pos;pos=new float[uv.length];
   for(int i=0;i<pos.length;i+=2){
    pos[i]=bin.readFloat();pos[i+1]=bin.readFloat();
    if(!start)step=max(step,hypot(pos[i]-last[i],pos[i+1]-last[i+1]));
   }
  }
  void paint(BufferedImage b){
   for(int i=0;i<tri.length;i+=3){
    int a=tri[i]*2,d=tri[i+1]*2,e=tri[i+2]*2;
    double X=pos[a],Y=pos[a+1],dx=pos[d]-X,dy=pos[d+1]-Y,ex=pos[e]-X,ey=pos[e+1]-Y,det=dx*ey-ex*dy;
    if(!(det>0))throw new Error(id);
    if(op<=0)continue;
    for(int j=(int)floor(Y+min(0,min(dy,ey)));j<ceil(Y+max(0,max(dy,ey)));j++)
    for(int k=(int)floor(X+min(0,min(dx,ex)));k<ceil(X+max(0,max(dx,ex)));k++){
     double s=((k+.5-X)*ey-(j+.5-Y)*ex)/det,t=((j+.5-Y)*dx-(k+.5-X)*dy)/det;
     if(s<0||t<0||s+t>1)continue;
     int u=(int)floor(uv[a]+s*(uv[d]-uv[a])+t*(uv[e]-uv[a]))-x,v=(int)floor(uv[a+1]+s*(uv[d+1]-uv[a+1])+t*(uv[e+1]-uv[a+1]))-y;
     if(u<0||u>=w||v<0||v>=h)continue;
     int stride=id.equals("LashContact")?5:1;int c=atlas.getRGB(tx+stride*u+stride/2,ty+stride*v+stride/2);if(id.equals("R_EarDetail")){
      int rx=(int)floor(4*(uv[a]+s*(uv[d]-uv[a])+t*(uv[e]-uv[a])-x));
      int ry=(int)floor(4*(uv[a+1]+s*(uv[d+1]-uv[a+1])+t*(uv[e+1]-uv[a+1])-y));
      c=atlas.getRGB(tx+rx,ty+ry);
     }
     double alpha=(c>>>24)*op/255.;
     if(alpha<=0)continue;
     if(red!=1||green!=1||blue!=1)c=(c&0xff000000)|(round((c>>16&255)*red)<<16)|(round((c>>8&255)*green)<<8)|round((c&255)*blue);
     if(alpha>=1)b.setRGB(k,j,c);else{
      int old=b.getRGB(k,j),z=0xff000000;for(int q=0;q<24;q+=8)z|=(int)round((old>>q&255)*(1-alpha)+(c>>q&255)*alpha)<<q;
      b.setRGB(k,j,z);
     }
    }
   }
  }
 }
 static double step;
 record Key(int frame,int x,int y,double scale){}
 static Key[] turn={new Key(12,566,494,.56),new Key(23,568,494,.56),new Key(24,189,61,3.65),new Key(36,191,60,3.85),new Key(48,199,66,4.15),new Key(60,203,62,3.75),new Key(72,608,492,.56),new Key(84,196,69,3.65)};
 static Key[] mouth={new Key(9,584,491,.56),new Key(13,584,491,.56),new Key(20,584,491,.56),new Key(28,260,194,1),new Key(36,260,194,1),new Key(45,260,194,1),new Key(48,260,194,1),new Key(53,260,194,1)};
 static int diff(int c,int d){int sum=0;for(int i=0;i<24;i+=8)sum+=abs((c>>i&255)-(d>>i&255));return sum;}
 static void draw(Graphics2D g,BufferedImage a,int x,String name,String sub){
  g.setColor(new Color(0x28334a));g.fillRoundRect(x,78,608,566,22,22);
  g.drawImage(a,x+24,94,x+584,594,120,60,400,310,null);
  g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",1,20));g.drawString(name,x+24,627);
  g.setFont(new Font("SansSerif",0,18));g.drawString(sub,x+22,684);
 }
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]);atlas=ImageIO.read(new File("atlas.png"));
  bin=new DataInputStream(new BufferedInputStream(new FileInputStream("motion.bin")));
  var parts=new ArrayList<Part>();for(String r:Files.readAllLines(Path.of("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
  boolean legacy=Arrays.asList(args).contains("legacy");if(legacy)turn[5]=new Key(60,195,62,3.75);
  var log=new PrintWriter(legacy?"legacy.csv":"frames.csv");log.println("motion,frame,reference,offset,matched,eyeMAE,noseMAE,mouthMAE,maxVertexStep,faceChange");
  BufferedImage prev=null,ref=null;String prevKey="";
  var base=ImageIO.read(dev.resolve("trio-face-parts-v2/states/053.png").toFile());
  for(String line:Files.readAllLines(Path.of("controls.csv")).subList(1,161)){
   var row=line.split(",");String m=row[0].split("-")[0];int f=n(row[0].split("-")[1]);
   parts.get(0).read(f==0);step=0;for(int i=1;i<parts.size();i++)parts.get(i).read(f==0);
   var b=new BufferedImage(520,462,2);
   for(int i=parts.size()-1;i>=2;i--)parts.get(i).paint(b);
   if(f==0){
    int bad=0;for(int y=0;y<462;y++)for(int x=0;x<520;x++)if(b.getRGB(x,y)!=base.getRGB(x,y))bad++;
    System.out.println(m+" rest "+bad);
   }
   var key=Arrays.stream(m.equals("turn")?turn:mouth).min(Comparator.comparingInt(k->abs(k.frame-f))).get();
   String name=m+"-"+String.format("%03d",key.frame);
   if(!prevKey.equals(name)){
    var raw=ImageIO.read(dev.resolve("trio-key-art-v6/full/"+name+"-front.png").toFile());
    ref=new BufferedImage(520,462,2);var gr=ref.createGraphics();gr.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    gr.translate(260,194);gr.scale(key.scale,key.scale);gr.translate(-key.x,-key.y);gr.drawImage(raw,0,0,null);gr.dispose();prevKey=name;
   }
   double change=0;for(int y=68;y<302;y++)for(int x=145;x<376;x++)if(f!=0)change+=diff(b.getRGB(x,y),prev.getRGB(x,y));
   log.print(m+","+f+","+name+","+(key.frame-f)+","+(key.frame==f));
   double sum=0;
   for(int[] r:new int[][]{{190,171,330,210},{213,210,307,241},{211,243,309,278}}){
    int total=0,num=0;for(int y=r[1];y<r[3];y++)for(int x=r[0];x<r[2];x++){
     int a=b.getRGB(x,y),c=ref.getRGB(x,y);if((a>>>24)>200&&(c>>>24)>200){total+=diff(a,c);num++;}
    }
    double value=total/(num*3.);sum+=value;log.printf(",%.4f",value);
   }
   log.println(f==0?",,":String.format(",%.5f,%.5f",step,change/(234*231*3)));
   prev=b;if(legacy)continue;if(args.length>1 && f!=84 && f!=60 && f!=72 && f!=23 && f!=24)continue;
   var film=new BufferedImage(1280,720,1);var g=film.createGraphics();g.setColor(new Color(0x151c2c));g.fillRect(0,0,1280,720);
   g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
   g.setFont(new Font("SansSerif",1,26));g.setColor(new Color(0x97e2cf));g.drawString("NAGI   /   FACE  42      "+m.toUpperCase()+"     F"+String.format("%03d",f)+"    /    "+String.format("%.3f s",f/30.),38,51);
   draw(g,b,22,"CUBISM MESH    /    F"+f,"Yaw  "+row[1]+"     Eye  "+row[2]+"     Mouth  "+row[3]);
   draw(g,ref,650,"IMAGEGEN    /    F"+key.frame,key.frame==f?"SAME FRAME":"NEAREST KEY    /    offset "+(key.frame-f)+" frames");
   ImageIO.write(film,"png",new File(row[0]+".png"));
   if(m.equals("turn")){
    var hair=new BufferedImage(520,462,2);
    hair.setData(b.getRaster());
    parts.get(1).paint(hair);parts.get(0).paint(hair);
    g.setColor(new Color(0x151c2c));g.fillRect(0,645,640,75);
    draw(g,hair,22,"CUBISM + FRINGE    /    F"+f,"Yaw  "+row[1]+"     ParamFringe  1");
    ImageIO.write(film,"png",new File("hair-"+row[0]+".png"));
   }
   g.dispose();
  }
  log.close();if(bin.read()!=-1)throw new Error();
 }
}
