import java.io.*;import java.util.*;import java.nio.file.*;import java.awt.image.*;import javax.imageio.ImageIO;import static java.lang.Math.*;
class Render{
 static int W=1184,H=1586,N=W*H,inverted,overlap,covered,hidden;
 static int[] result=new int[N],owner=new int[N],fillAt=new int[N],coord=new int[N],queue=new int[N];
 static byte[] mask=new byte[N];
 static double[] t;
 static class Part{
 String name;int x,y,w,h;int[] tri,rgba;boolean fill;float[] uv,xy;
 Part(DataInputStream in)throws Exception{
 name=in.readUTF();x=in.readInt();y=in.readInt();w=in.readInt();h=in.readInt();fill=in.readBoolean();rgba=new int[w*h];for(int i=0;i<rgba.length;i++)rgba[i]=in.readInt();
 uv=new float[in.readInt()];xy=uv.clone();for(int i=0;i<uv.length;i++)uv[i]=in.readFloat();
 tri=new int[in.readInt()];for(int i=0;i<tri.length;i++)tri[i]=in.readInt();
 }
 }
 static double clip(double u){return max(0,min(1,u));}
 static double smooth(double u){u=clip(u);return u*u*(3-2*u);}
 static double bell(double u){return exp(-u*u);}
 static void warp(Part p){
  String n=p.name;boolean left=n.endsWith("L");
  int idx=left?6:3;
  boolean leg=n.matches(".*(Knee|Shin|Thigh|Foot|Heel|Toe|Ankle|Hip).*");
  boolean hand=n.matches(".*(Knuckles|Index|Little|Thumb|Middle|Ring|Palm|Web|Spread|Wrist).*");
  boolean arm=n.matches(".*(UpperArm|Sleeve|Shoulder|Elbow|Forearm|Crease|Cap).*")||hand;
  double w=t[0],bow=t[1];if(w==0)return;
  for(int i=0;i<p.xy.length;i+=2){
   double x=p.xy[i],y=p.xy[i+1];int anchor=0;double angle=0;
   if(leg){
    int k=2+5*(left?11:9);double side=left?1:-1;
    double center=t[k]+(t[k+5]-t[k])*clip((y-t[k+1])/(t[k+6]-t[k+1]));
    double width=.108*bell((y-1015)/160)+.175*bell((y-1260)/180)+.158*smooth((y-1330)/175);
    width+=.106*bell((y-1363)/78)-.034*bell((y-1210)/93)+.070*smooth((y-1400)/100);
    double lo=smooth((y-770)/(t[k+1]-770)),hi=clip((y-t[k+1])/(t[k+6]-t[k+1]));
    x+=(1-lo)*t[69]+lo*((1-hi)*(t[k+2]-t[k])+hi*(t[k+7]-t[k+5]));
    y+=lo*((1-hi)*(t[k+3]-t[k+1])+hi*(t[k+8]-t[k+6]));
    x-=t[69];
    x+=w*(width*max(-48,min(48,x-center))-side*bow*9*smooth((y-800)/350)*(1-smooth((y-1370)/125)));
   }else if(arm){
    anchor=idx;
    if(hand){anchor+=2;angle=t[left?68:67];}
    else if(n.contains("Forearm")||n.contains("Elbow")||n.contains("Crease")){anchor++;angle=t[2+(idx+2)*5+4];}
    else angle=t[2+(idx+1)*5+4];
    if(hand){int k=2+anchor*5;x+=(x-t[k])*(.042*w+(left?0:.22*t[71]));}
   }else if(y<380&&!n.contains("Shirt")&&!n.contains("Collar")&&!n.contains("Neck")){
    anchor=2;angle=t[16];
    double v=y-t[13];x-=(x-t[12])*w*(.061*bell((v-45)/48)+.041*bell((v-4)/19)+.066*bell((v-66)/19));
   }else{
    angle=t[11]*smooth((755-y)/240);
    if(y<390){anchor=1;angle=t[16];}
   }
   int k=2+5*anchor;double dx=x-t[k],dy=y-t[k+1];
   double fit=0;
   if(anchor==4 && t[72]!=0){
    double ax=t[k+5]-t[k],ay=t[k+6]-t[k+1];
    fit=t[72]*clip((ax*dx+ay*dy)/(ax*ax+ay*ay));
   }
   p.xy[i]=(float)(fit+t[k+2]+dx*cos(angle)-dy*sin(angle));
   p.xy[i+1]=(float)(t[k+3]+dx*sin(angle)+dy*cos(angle));
  }
 }
 static void paint(Part p,float alpha,int index){float[] xy=p.xy,uv=p.uv; for(int z=0;z<p.tri.length;z+=3){
 int a=p.tri[z]*2,b=p.tri[z+1]*2,c=p.tri[z+2]*2;
 double x=xy[a],y=xy[a+1],u=xy[b]-x,v=xy[b+1]-y,r=xy[c]-x,s=xy[c+1]-y,det=u*s-v*r;
 if(!Double.isFinite(det))throw new Error(p.name);
 if(det<=0){if(inverted++==0)System.err.println(p.name);continue;}
 int end=Math.min(W,(int)Math.ceil(x+Math.max(0,Math.max(u,r)))),bot=Math.min(H,(int)Math.ceil(y+Math.max(0,Math.max(v,s))));
 int start=Math.max(0,(int)Math.floor(x+Math.min(0,Math.min(u,r))));
 for(int j=Math.max(0,(int)Math.floor(y+Math.min(0,Math.min(v,s))));j<bot;j++)for(int i=start;i<end;i++){
 int k=j*W+i;if(owner[k]==index)continue;
 double l=((i+.5-x)*s-(j+.5-y)*r)/det,t=((j+.5-y)*u-(i+.5-x)*v)/det;
 if(l< -1e-7||t< -1e-7||l+t>1.0000001)continue;
 int ix=(int)Math.floor(uv[a]-p.x+l*(uv[b]-uv[a])+t*(uv[c]-uv[a])),iy=(int)Math.floor(uv[a+1]-p.y+l*(uv[b+1]-uv[a+1])+t*(uv[c+1]-uv[a+1]));
 if(ix<0||iy<0||ix>=p.w||iy>=p.h)continue;
 int col=p.rgba[iy*p.w+ix],opacity=Math.round((col>>>24)*alpha);
 if(opacity==0)continue;
 owner[k]=index;coord[k]=ix*1000+iy;
 if(opacity>=128){
 if(p.fill){mask[k]|=2;fillAt[k]=index;}
 else{if((mask[k]&1)>0&&(mask[k]&4)==0){overlap++;mask[k]|=4;}mask[k]|=1;}
 }
 int bg=result[k],under=bg>>>24;
 if(under==0||opacity==255)result[k]=(opacity<<24)|(col&0xffffff);
 else{
 double factor=under*(1-opacity/255.),weight=opacity/(opacity+factor);
 int out=(int)Math.round(opacity+factor)<<24;
 for(int h=0;h<=16;h+=8)out|=(int)Math.round(((col>>h)&255)*weight+((bg>>h)&255)*(1-weight))<<h;
 result[k]=out;
 }
 }
 }
 }
 static int[] holes(int bits,BufferedImage evidence){
 int count=0,area=0,max=0,tiny=0;
 int[] neighbors={-1,1,-W,W};
 for(int i=0;i<N;i++){
 if((mask[i]&(bits|8))!=0)continue;
 int size=1;queue[0]=i;mask[i]|=8;boolean open=false;
 for(int pos=0;pos<size;pos++){
 int k=queue[pos];if(k<W||k>=N-W||k%W==0||k%W==W-1)open=true;
 for(int d:neighbors){int h=k+d;if(h>=0&&h<N&&(mask[h]&(bits|8))==0){mask[h]|=8;queue[size++]=h;}}
 }
 if(!open){count++;area+=size;if(size<=100)tiny+=size;max=Math.max(max,size);if(evidence!=null)for(int j=0;j<size;j++)evidence.setRGB(queue[j]%W,queue[j]/W,0xffff0040);}
 }
 for(int i=0;i<N;i++)mask[i]&=7;
 return new int[]{count,area,max,tiny};
 }

 public static void main(String[]args)throws Exception{
 var map=new HashMap<String,double[]>();for(String l:Files.readAllLines(Path.of("transforms.txt"))){String[] f=l.split(" ");map.put(f[0],Arrays.stream(f,1,f.length).mapToDouble(Double::parseDouble).toArray());}
 var im=new BufferedImage(W,H,2);var small=new BufferedImage(592,794,5);var g=small.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 try(var in=new DataInputStream(new BufferedInputStream(new FileInputStream("source.bin"),1048576));var out=new BufferedOutputStream(new FileOutputStream("preview.bgr"));var log=new PrintWriter("mesh.csv")){
 var parts=new Part[in.readInt()];for(int i=0;i<parts.length;i++)parts[i]=new Part(in);
 log.println("pose,holes,area,largest,small,inversions");
 for(int j=-1;j<511;j++){
 String m=in.readUTF();int f=in.readInt();String id=j<0?"idle":m+String.format("-%03d",f);t=map.get(id);
 Arrays.fill(owner,0);Arrays.fill(result,0);Arrays.fill(mask,(byte)0);inverted=0;
 for(int i=0;i<parts.length;i++){
 Part p=parts[i];float alpha=in.readFloat();for(int k=0;k<p.xy.length;k++)p.xy[k]=in.readFloat();
 if(alpha<=0)continue;
 if(t!=null)warp(p);
 paint(p,alpha,i+1);}
 int[] a=holes(3,null);log.println(id+","+a[0]+","+a[1]+","+a[2]+","+a[3]+","+inverted);
 im.setRGB(0,0,W,H,result,0,W);
 if(j<0){ImageIO.write(im,"png",new File("idle.png"));continue;}
 g.setColor(java.awt.Color.WHITE);g.fillRect(0,0,592,794);g.drawImage(im,0,0,592,793,null);
 out.write(((DataBufferByte)small.getRaster().getDataBuffer()).getData());
 }
 }}
}
