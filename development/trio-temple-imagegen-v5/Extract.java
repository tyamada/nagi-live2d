import java.io.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
class Extract {
 public static void main(String[] args)throws Exception{
 int delta=args.length==0?0:Integer.parseInt(args[0]);
 var rows=Files.readAllLines(Path.of("refs.csv"));Files.createDirectories(Path.of("art"));
 try(var log=new PrintWriter("runs.csv")){
 log.println("id,hair,y,left,right,count");
 for(int a=0;a<2;a++){
 var im=ImageIO.read(new File(a==0?"idle.png":"turn.png"));
 for(int k=0;k<8;k++){
 int i=a*8+k,x=k%4*im.getWidth()/4,y=k/4*im.getHeight()/2,w=(k%4+1)*im.getWidth()/4-x,h=(k/4+1)*im.getHeight()/2-y;
 var v=rows.get(i+1).replace("\"","").split(",");
 var b=im.getSubimage(x,y,w,h);File f=new File("art/"+v[0]+"-"+v[1]+".png");
 ImageIO.write(b,"png",f);
 if(!Arrays.equals(b.getRGB(0,0,w,h,null,0,w),ImageIO.read(f).getRGB(0,0,w,h,null,0,w)))throw new Error();
 for(int t=1;t<=2;t++){
 boolean[][] m=new boolean[h][w];
 for(int j=1;j<330;j++)for(int l=1;l<w-1;l++){
 int c=b.getRGB(l,j),r=c>>16&255,g=c>>8&255,z=c&255;
 m[j][l]=t==1?g-r>43+delta&&z-r>40+delta&&g>68+delta:z-r>33+delta&&z-g>51+delta&&z>83+delta;
 }
 ArrayList<Integer> big=new ArrayList<>();
 for(int j=1;j<330;j++)for(int l=1;l<w-1;l++)if(m[j][l]){
 var q=new ArrayList<Integer>();q.add(j*w+l);m[j][l]=false;
 for(int r=0;r<q.size();r++){int u=q.get(r);for(int yy=u/w-1;yy<=u/w+1;yy++)for(int xx=u%w-1;xx<=u%w+1;xx++)if(m[yy][xx]){m[yy][xx]=false;q.add(yy*w+xx);}}
 if(q.stream().anyMatch(n->n/w<192)&&q.size()>big.size())big=q;
 }
 for(int j=0;j<330;j++){
 int lo=w,hi=-1,n=0;for(int u:big)if(u/w==j){lo=Math.min(lo,u%w);hi=Math.max(hi,u%w);n++;}
 if(n>0)log.println(i+",T"+t+","+j+","+lo+","+hi+","+n);
 }
 }
 }
 }
 }
 }
}
