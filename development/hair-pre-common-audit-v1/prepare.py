from pathlib import Path
p=Path("Hair.java")
s=p.read_text().replace("if(!pose.startsWith(\"turn\")&&!pose.startsWith(\"bow\")&&abs(dx)+abs(dy)<.0001)return path;",'if(!Angle.test&&!pose.startsWith("turn")&&!pose.startsWith("bow")&&abs(dx)+abs(dy)<.0001){Angle.bypass++;return path;}')
assert "Angle.test" in s
p.write_text(s)
p=Path('Angle.java')
s=p.read_text().split(" public static void main")[0].replace('../../HairMotion','../../../HairMotion')
p.write_text(s+"""
 static boolean test;
 static int bypass;
 static long hash(){
 var crc=new java.util.zip.CRC32();var data=((DataBufferInt)canvas.getRaster().getDataBuffer()).getData();
 var b=java.nio.ByteBuffer.allocate(data.length*4);b.asIntBuffer().put(data);crc.update(b.array());return crc.getValue();
 }
 public static void main(String[] args)throws Exception{
 String v=args[0];init(v);Update.init(v);
 var blank=new BufferedImage(ww,H,2);
 try(var log=new PrintWriter(v+".csv");var out=new DataOutputStream(new BufferedOutputStream(new java.util.zip.DeflaterOutputStream(new FileOutputStream(v+".bin"))))){
 log.println("view,motion,f,dx,dy,bypass,crc,testCRC,cx,top,count");
 for(String row:Files.readAllLines(Path.of("motions.csv")).subList(1,7)){
 String[] a=row.split(",");
 for(int i=0;i<Integer.parseInt(a[3]);i++){
 String id=a[0]+String.format("-%03d",i);
 test=false;bypass=0;out(id,blank);
 long crc=hash();int skips=bypass;
 int top=H;int mask=0;
 for(int j=0;j<bits.length;j++)if(bits[j]!=0){top=min(top,j/ww);mask|=bits[j];}
 int[] mid=new int[15];double scale=1432./320;
 for(int k=0;k<15;k++){int y=top+(int)((7+k)*scale),l=ww,r=0;for(int x=0;x<ww;x++)if(bits[y*ww+x]!=0){l=min(l,x);r=max(r,x);}mid[k]=(l+r)/2;}
 Arrays.sort(mid);int cx=mid[7];
 for(int y=0;y<200;y++)for(int x=-128;x<128;x++){
 int b=0;
 for(int j=0;j<3;j++)for(int k=0;k<3;k++){
 int u=cx+(int)round((x+(k-1)*.32)*scale),t=top+(int)((y+.15+.33*j)*scale);
 if(u>=0&&u<ww&&t<H)b|=bits[t*ww+u];
 }
 out.writeInt(b);
 }
 if(v.equals("front")){
 var ref=ImageIO.read(Path.of("../front",id+".png").toFile());
 if(!Arrays.equals(canvas.getRGB(0,0,ww,H,null,0,ww),ref.getRGB(0,0,ww,H,null,0,ww)))throw new Error(id);
 }
 long alt=crc;
 if(skips>0&&v.equals("front")){test=true;out(id,blank);alt=hash();}
 log.printf("%s,%s,%d,%.9f,%.9f,%d,%d,%s,%d,%d,%d%n",v,a[0],i,dx,dy,skips,crc,v.equals("front")?Long.toString(alt):"",cx,top,Integer.bitCount(mask));
 }
 log.flush();System.out.println(v+" "+a[0]);
 }
 }
 }
}
""")
