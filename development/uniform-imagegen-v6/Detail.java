class Detail extends Check{
 public static void main(String[] args)throws Exception{
 load(args[0]);System.out.println("id,version,left,top,right,bottom,span,area");
 for(int i=2841;i<=3202;i++){
 boolean left=i%40==13;
 boolean ribbon=(left||i%40==33)&&i<3041;
 if(!(ribbon||i<3041&&i%40==7||i>3040&&i%40==2))continue;
 for(int ver=5;ver<=6;ver++){
 System.setProperty("original",""+(ver==5));var a=tile(args[0],i);
 int x0=260,y0=320,x1=-1,y1=-1,n=0;
 for(int y=ribbon?54:128;y<=(ribbon?91:173);y++){
 var e=profile(tileRef(args[0],i),y);
 int anchor=left?e[0]:e[1];
 for(int x=50;x<=210;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 boolean keep=ribbon?abs(x-anchor)<=16&&(b-g>35&&r>105&&b-r<90||b-r>70&&g>145&&b-g<40||r-g>40&&b-g>22):b-g>39&&b>110&&(b-r>42||r-g>40);
 if(keep){x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);n++;}}}
 System.out.println(i+","+ver+","+x0+","+y0+","+x1+","+y1+","+(x1-x0+1)+","+n);}}}
 static int abs(int x){return Math.abs(x);}
 static java.awt.image.BufferedImage ref;static int prev;
 static java.awt.image.BufferedImage tileRef(String d,int i)throws Exception{if(prev!=i){ref=tile(d,-((i+4)/5));prev=i;}return ref;}}
