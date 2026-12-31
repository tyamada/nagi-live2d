import java.io.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.nio.file.*;
import static java.lang.Math.*;
import java.util.StringJoiner;class Check{
 static int W=260,H=320;
 static BufferedImage blank(int w,int h){var b=new BufferedImage(w,h,1);var g=b.createGraphics();g.setColor(Color.white);g.fillRect(0,0,w,h);g.dispose();return b;}
 static boolean ink(int c){return (c>>>24)>110&&((c>>16&255)+(c>>8&255)+(c&255))<707;}
 static BufferedImage fit(File f,int h)throws Exception{
 var a=ImageIO.read(f);int w=a.getWidth(),t=a.getHeight(),b=0,xl=w,xr=0;
 for(int y=0;y<a.getHeight();y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){t=min(t,y);b=max(b,y);xl=min(xl,x);xr=max(xr,x);}
 int l=w,r=0;
 for(int y=b-(b-t)/24;y<=b;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}
 var z=blank(W,H);var g=z.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 if(h==0){l=xl;r=xr;h=(int)min(320,254.*(b-t+1)/(r-l+1));}
 double scale=1.*h/(b-t+1);g.translate(130,0);g.scale(scale,scale);g.translate(-(l+r)/2.,-t);g.drawImage(a,0,0,null);g.dispose();return z;}
 static int[] profile(BufferedImage a,int y){
  int l=W,r=-1;
  for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=x;}
  return new int[]{l,r};
 }
 static int center(BufferedImage a){
  int[] c=new int[15];
  for(int i=0;i<c.length;i++){int[] z=profile(a,7+i);c[i]=(z[0]+z[1])/2;}
  java.util.Arrays.sort(c);return c[7];
 }
 static String[] u,b;
 static void load(String d)throws Exception{
 u=Files.readAllLines(Path.of(d,"component-imagegen-v1/uniform/manifest.csv")).toArray(String[]::new);
 b=Files.readAllLines(Path.of(d,"base-body-v1/imagegen-keys-v47/manifest.csv")).toArray(String[]::new);}
 static BufferedImage tile(String d,int id)throws Exception{
 if(id>0&&!Boolean.getBoolean("prior")&&Files.exists(Path.of("tiles",id+".png")))return ImageIO.read(new File("tiles/"+id+".png")).getSubimage(0,16,W,H);
 if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v10/tiles",id+".png")))return ImageIO.read(Path.of(d,"uniform-imagegen-v10/tiles",id+".png").toFile()).getSubimage(0,16,W,H);
 if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v9/tiles",id+".png")))return ImageIO.read(Path.of(d,"uniform-imagegen-v9/tiles",id+".png").toFile()).getSubimage(0,16,W,H);
 if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v7/tiles",id+".png"))&&!Boolean.getBoolean("original"))return ImageIO.read(Path.of(d,"uniform-imagegen-v7/tiles",id+".png").toFile()).getSubimage(0,16,W,H);if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v6/tiles",id+".png")))return ImageIO.read(Path.of(d,"uniform-imagegen-v6/tiles",id+".png").toFile()).getSubimage(0,16,W,H);if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v5/tiles",id+".png")))return ImageIO.read(Path.of(d,"uniform-imagegen-v5/tiles",id+".png").toFile()).getSubimage(0,16,W,H);if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v4/tiles",id+".png")))return ImageIO.read(Path.of(d,"uniform-imagegen-v4/tiles",id+".png").toFile()).getSubimage(0,16,W,H);if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v3/tiles",id+".png")))return ImageIO.read(Path.of(d,"uniform-imagegen-v3/tiles",id+".png").toFile()).getSubimage(0,16,W,H);if(id>0&&Files.exists(Path.of(d,"uniform-imagegen-v2/tiles",id+".png")))return fit(Path.of(d,"uniform-imagegen-v2/tiles",id+".png").toFile(),320);return fit(Path.of(d,id>0?"component-imagegen-v1":"base-body-v1/imagegen-keys-v47",id>0?u[id].split(",")[4]:b[-id].split(",")[2]).toFile(),320);}
 static void panel(String d,String name,int... ids)throws Exception{
 var out=blank(1560,ids.length*350);var g=out.createGraphics();g.setColor(Color.black);int y=0;
 for(int i:ids){
 for(int j=0;j<6;j++){int id=j==0?-i:i*5-5+j;
 var a=tile(d,id);g.drawImage(a,j*260,y+22,260,320,null);g.drawString((j==0?b[i].split(",")[0]+" "+b[i].split(",")[1]:""+id),j*260+55,y+13);}
 y+=350;}
 g.dispose();ImageIO.write(out,"png",new File(name+".png"));}
 static String dots(BufferedImage a){
 boolean[] seen=new boolean[W*H];int[] q=new int[W*H];StringJoiner out=new StringJoiner("|");
 for(int i=0;i<seen.length;i++){
 if(seen[i])continue;
 int n=0;seen[i]=true;if(!white(a,i))continue;q[n++]=i;int l=W,r=0,t=H,b=0;
 for(int j=0;j<n;j++){int v=q[j],x=v%W,y=v/W;l=min(l,x);r=max(r,x);t=min(t,y);b=max(b,y);
 for(int d:new int[]{1,-1,W,-W}){int p=v+d;if(p>=0&&p<W*H&&!seen[p]&&white(a,p)){seen[p]=true;q[n++]=p;}}}
 if(n>=6&&n<=100&&t>39&&b<305&&r-l>=2&&b-t>=2&&r-l<=11&&b-t<=11&&n>.46*(r-l+1)*(b-t+1))out.add((l+r)/2+":"+(t+b)/2);
 }return out.toString();}
 static boolean white(BufferedImage a,int i){int c=a.getRGB(i%W,i/W);return (c&255)>218&&(c>>8&255)>217&&(c>>16&255)>218;}
 static PrintWriter belts;
 static void scan(PrintWriter o,int id,BufferedImage a,BufferedImage ref,String joints){
 int k=(id-1)%5,cx=center(a);StringJoiner s=new StringJoiner(",");s.add(""+id).add(""+(cx-center(ref)));
 for(int[] band:new int[][]{{0,52},{52,145},{145,214},{214,320}}){
 int m=0,z=0;for(int y=band[0];y<band[1];y++)for(int x=0;x<W;x++){boolean u=ink(a.getRGB(x,y)),v=ink(ref.getRGB(x,y));if(u||v)z++;if(u!=v)m++;}
 s.add(""+round(1000.*m/max(1,z))/10.);}
 if(k==1){
 int top=320,bottom=-1,n=0;
 for(int y=62;y<150;y++)for(int x=0;x<W;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 if(r-b>76&&g-b>37&&g>120){top=min(top,y);bottom=max(bottom,y);n++;}}
 belts.println(id+","+top+","+bottom+","+n);}
 int start=0;
 if(k==3)for(int y=204;y<265;y++){
 int count=0;for(int x=0;x<W;x++){int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;if(r-b>76&&g-b>37&&g>120)count++;}
 if(count>=5){start=y;break;}}
 int[] tone=new int[6];int area=0,top=H,bot=-1,wide=0,over=0,sum=0;StringJoiner bands=new StringJoiner("|");
 for(int y=new int[]{40,103,40,204,279}[k];y<new int[]{194,205,110,320,320}[k];y++){
 int l=W,h=-1,n=0;for(int x=0;x<W;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 boolean gold=r-b>76&&g-b>37&&g>120;
 boolean blue=b-r>50&&b-g>20,cyan=b-r>44&&g-r>27&&g>115,red=r-g>63&&b-g>-40,pink=r-g>45&&b-g>6,purple=b-g>53&&b-r>13;
 int label=gold?1:cyan?2:blue?3:pink?4:red?5:purple?6:0;
 boolean keep=switch(k){
 case 0->gold||cyan&&b>g+5&&b>165||y<155&&(blue||pink||red);
 case 1->gold||y>116&&(b-r>65&&b-g>33&&b-g>g-r||b-g>65&&b-r>30||cyan&&b>g+12&&b>175);
 case 2->abs(x-cx)<25&&(gold||pink||cyan&&b-g<26||purple&&r>90);
 case 3->y>=start&&(gold||blue||pink||red||cyan&&b>g);
 default->y>291&&(blue||red||pink||gold||purple||max(r,max(g,b))<110);};
 if(!keep)continue;
 if(label>0)tone[label-1]++;l=min(l,x);h=max(h,x);n++;if(ink(ref.getRGB(x,y)))over++;
 }
 if(n>0){bands.add(y+":"+l+":"+h+":"+n);area+=n;sum+=n*(l+h)/2;wide=max(wide,n);if(n>=3){top=min(top,y);bot=y;}}
 }
 for(int v:new int[]{area,top==H?-1:top,bot,bot<0?0:bot-top+1,wide,sum/max(1,area),over})s.add(""+v);
 for(int v:tone)s.add(""+v);
 int score=-1,hem=-1;
 if(k<2)for(int y=(k==0?139:161);y<(k==0?188:213);y++){
 int n=0;for(int x=65;x<=195;x++){
 int c=a.getRGB(x,y-3),f=a.getRGB(x,y+3);
 int r=c>>16&255,g=c>>8&255,b=c&255;
 if(k==0?b>155&&b-r>28&&g-r>14:b>96&&b-r>14&&b-g>9){
 n+=min(155,abs(r-(f>>16&255))+abs(g-(f>>8&255))+abs(b-(f&255)));}}
 if(n>score){score=n;hem=y;}}
 o.println(s.add(""+hem).add(joints).add(dots(a)).add(bands.toString()));}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);ImageIO.setUseCache(false);
 if(args.length>1){panel(d,args[1],java.util.Arrays.stream(args).skip(2).mapToInt(Integer::parseInt).toArray());return;}
 try(var o=new PrintWriter("metrics.csv");var belt=new PrintWriter("belts.csv")){belts=belt;belt.println("id,top,bottom,gold");
 o.println("id,headDx,headDiff,upperDiff,hipDiff,lowerDiff,area,top,bottom,span,width,centerX,overlap,gold,cyan,blue,pink,red,purple,hem,bodyDots,dots,profile");
 for(int j=1;j<=776;j++){
 var a=tile(d,-j);String joints=dots(a);
 for(int i=j*5-4;i<=j*5;i++)scan(o,i,tile(d,i),a,joints);
 }}}
}
