import java.io.*;
class Side extends Check{
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);javax.imageio.ImageIO.setUseCache(false);
 try(var o=new PrintWriter("side.csv")){
 o.println("id,blueN,redN,blueX,redX,order");
 for(int j=1;j<=776;j++)for(int k=0;k<3;k++){
 int id=5*j-(k==0?4:k==1?1:0);
 var a=tile(d,id);int B=0,R=0,X=0,Y=0;
 for(int y=new int[]{65,248,296}[k];y<new int[]{106,283,316}[k];y++)for(int x=0;x<W;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 if(b-r>54&&b-g>35&&g<156){B++;X+=x;}
 if(r-g>55&&r-b>12&&g<153&&b-g>-40){R++;Y+=x;}
 }
 X/=Math.max(B,1);Y/=Math.max(R,1);
 o.println(id+","+B+","+R+","+X+","+Y+","+(B<18||R<18||Math.abs(X-Y)<6?"unclear":X<Y?"BR":"RB"));
 }}}
}
