import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.util.*;
class Uniform{
 static final String[] V={"front","left45","left90","left135","back","right135","right90","right45"},K={"shirt","skirt","socks","shoes"},J={"頭","首","胸","腰","肩","肘","手首","手","股","膝","足首","足先"};
 // head neck chest waist, R then L shoulder elbow wrist palm hip knee ankle toe
 static int[][] pts={
 {150,61,150,102,150,144,150,190,114,123,110,184,94,244,92,261,130,227,132,319,132,430,131,460,186,123,190,184,206,244,208,261,170,227,168,319,168,430,169,460},
 {149,60,149,103,145,144,147,190,124,122,120,181,100,241,96,258,131,226,130,317,135,429,115,458,178,123,185,184,197,244,196,261,166,227,161,321,163,433,142,461},
 {150,58,149,103,144,145,148,190,149,122,148,181,142,239,140,256,148,226,144,318,151,429,121,458,156,123,154,183,147,243,146,261,154,227,148,320,154,432,123,460},
 {150,58,148,103,149,144,147,190,177,122,184,180,197,240,199,258,166,225,163,317,169,428,151,456,123,123,110,184,96,245,94,263,130,228,131,321,137,433,120,460},
 {150,59,150,102,150,144,150,190,186,123,190,184,206,244,208,261,170,227,168,319,168,430,169,460,114,123,110,184,94,244,92,261,130,227,132,319,132,430,131,460},
 {149,58,148,102,146,143,148,190,123,122,116,182,102,243,100,261,131,227,125,319,124,431,143,459,172,122,177,182,195,241,196,258,165,226,157,316,155,429,175,457},
 {147,58,145,103,150,145,149,190,140,123,141,184,146,244,147,261,144,227,151,320,141,432,173,459,146,122,147,181,151,240,152,257,150,226,154,319,144,430,176,457},
 {151,60,150,102,154,145,150,190,117,122,112,184,103,243,102,260,133,227,131,321,132,433,154,461,171,122,177,182,193,241,196,258,165,226,159,316,156,428,179,456}};
 static Graphics2D g;static int i,m;static int[] a;static BufferedImage body;
 static int ink=0x30354d;
 static Color c(int v){return new Color(v);}
 static Graphics2D gg(BufferedImage b){Graphics2D q=b.createGraphics();q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);q.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);return q;}
 static Path2D p(double...t){Path2D q=new Path2D.Double();q.moveTo(t[0],t[1]);for(int j=2;j<t.length;){double x=t[j++];if(x==-1)q.quadTo(t[j++],t[j++],t[j++],t[j++]);else q.lineTo(x,t[j++]);}return q;}
 static void line(Shape q,int col,double w){g.setStroke(new BasicStroke((float)w,1,1));g.setColor(c(col));g.draw(q);}
 static void draw(int col,double...t){Path2D q=p(t);q.closePath();Rectangle2D r=q.getBounds2D();Color b=c(col);g.setPaint(new GradientPaint((float)r.getX(),(float)r.getY(),b,(float)r.getMaxX(),(float)r.getMaxY(),new Color(b.getRed()*9/10,b.getGreen()*9/10,b.getBlue()*9/10)));g.fill(q);line(q,ink,.53);}
 static void shade(double...t){g.setColor(new Color(32,29,76,51));g.fill(p(t));}
 static void dot(double x,double y,double r,int color){Shape h=new Ellipse2D.Double(x-r,y-r,2*r,2*r);g.setColor(c(color));g.fill(h);line(h,ink,.48);}
 static boolean near(int s){return m==0||m==4||s==(i<4?1:0);}
 static void arm(int s,boolean cuffOnly){
 int j=8+s*16;double h=a[j],e=a[j+2],w=a[j+4],y=a[j+5],d=Math.signum(w-h);
 if(!cuffOnly){
 draw(s==0?0x86b7f5:0xffab9a,h-12,121,-1,h-6,103,h+10,116,-1,h+16,124,e+10,180,e+11,189,-1,w+10,218,w+10,y-12,w+6,y-5,w-7,y-6,-1,w-14,y-10,w-10,y-23,e-11,190,e-10,179,h-13,149);
 shade(e-9*d,170,e+7*d,188,e-5*d,181,e-9*d,201);
 shade(w-9*d,y-13,w+7*d,y-40,w-5*d,y-13);
 line(p(h+7*d,130,-1,e+9*d,166,e-6*d,180),0x65628a,.45);
 }
 AffineTransform t=g.getTransform();g.translate(w,y);g.rotate(-d*.18);
 draw(s==0?0x4d86df:0xe76b84,-6,-10,8,-10,8,2,-6,2);dot(5,-4,1.1,0xfff6c2);g.setTransform(t);}
 static void shirt(){
 int z=i>4?1:-1;boolean back=m>=3;
 for(int s=0;s<2;s++)if(m!=2&&(!near(s)||m==0||m==4))arm(s,false);
 int x=a[6],r=m==0||m==4?38:m==2?25:35,mid=m==2?x+z*19:m==1?x+z*21:x;
 int h=a[2],u=m==2?17:r;
 draw(back?0xaeabef:0xc5d9ff,h-10,103,x-u,113,-1,x-u-8,141,x-r+6,166,x-r+12,184,x-r+10,196,x-r+10,200,x-r+6,220,-1,x,232,x+r-6,220,x+r-10,200,x+r-10,196,x+r-12,184,x+r-6,166,-1,x+u+8,141,x+u,113,h+10,103);
 if(!back&&m!=2)draw(0xffd1c4,mid,112,h+10,103,x+u,113,-1,x+u+8,141,x+r-6,166,x+r-12,184,x+r-10,196,x+r-10,200,x+r-6,220,-1,(x+r-6)*(1-(x+r-6.-mid)/(2*(r-6)))+x*((x+r-6.-mid)/(2*(r-6))),220+12*((x+r-6.-mid)/(2*(r-6))),mid,226-6*Math.pow((mid-x)*1./(r-6),2));
 if(m==2)draw(0xb5c8f4,h,104,x+z*17,113,-1,x+z*38,140,x+z*27,156,x+z*18,184,x+z*21,196,x+z*21,219,x,225);
 if(m!=2)for(int d:new int[]{-1,1}){shade(x+d*(r-6),154,x+d*(r-12),183,x+d*12,192,x+d*(r-16),181);shade(x+d*(r-9),196,x+d*6,188,x+d*18,195);}
 if(back)draw(0x947bd7,h-11,100,-1,h,104,h+11,100,h+14,109,-1,h,113,h-14,109);
 else if(m==2){
 draw(0x4ec5be,x+z*18,116,x+z*29,121,x+z*29,130,x+z*25,130,x+z*29,140,x+z*22,138);
 dot(x+z*26,122,2.4,0xffca55);draw(0xfff3c5,h-z*8,100,h+z*12,105,h+z*19,122,h+z*8,115,h-z*11,110);}
 else{
 draw(0xefe1ff,mid-2,113,mid+3,113,mid+3,m==1?222:225,mid-2,m==1?222:225);
 for(int k=135;k<=216;k+=16)dot(mid+.5,k,1.1,0xfffcdb);
 for(int d:new int[]{-1,1}){
 double l=m==1&&d==z?.61:1;
 draw(0xfff4cd,h+d*9,99,mid,114,mid+d*12*l,122,h+d*16,108);
 draw(d<0?0x9480d9:0xa3d970,mid,118,mid+d*15*l,137,mid+d*5*l,143,mid-d,123);
 draw(d<0?0x47d4bf:0xf179a0,mid,119,-1,mid+d*8*l,114,mid+d*17*l,117,mid+d*13*l,130,-1,mid+d*7*l,130,mid,123);
 shade(mid,121,mid+d*12*l,119,mid+d*7*l,123,mid+d*11*l,127);}
 draw(0xffca55,mid-3,117,mid+3,117,mid+3,124,mid-3,124);}
 if(m!=0&&m!=4)arm(i<4?1:0,false);
 }
 static void skirt(){
 int x=a[6],r=m==2?23:m==0||m==4?29:27,b=m==2?37:m==0||m==4?47:43;
 int[] colors={0x7896ed,0x73bce9,0x58cec9,0x9dda8c,0xffdf80,0xffb476,0xf98398,0xd997ce,0xab8bea,0x9186cd,0x8bb2db,0x8ad9c6,0xb0d978,0xf4bf75,0xf68b75,0xdd8bd7};
 for(int k=0;k<8;k++){
 double n=(k-4)/4.,l=n+.25,u=x+r*n,v=x+r*l,w=x+b*n,h=x+b*l,y=272-6*n*n,t=272-6*l*l;
 draw(colors[(k+16-2*i)%16],u,187,v,187,-1,v+(h-v)*.74,218,h,t,w,y,-1,u+(w-u)*.74,218,u,187);
 shade(u,188,-1,u+(w-u)*.74,218,w,y,w+2.8,y-1);}
 draw(0x585486,x-r,182,-1,x,185,x+r,182,x+r+1,191,-1,x,194,x-r-1,191);
 if(m!=0&&m!=4){int j=i<4?24:8;double e=a[j+2],w=a[j+4],q=a[j+6];
 Shape save=g.getClip();g.clip(p(e-10,176,e+10,176,w+6,240,q+11,260,q+8,288,q-10,288,q-11,255,w-6,239));g.drawImage(body,0,0,300,480,null);g.setClip(save);}
 }
 static void foot(int s,boolean shoe){
 int j=8+16*s,x=a[j+12],y=a[j+13],k=a[j+10];int d=m==0||m==4?1:i<4?-1:1;
 int b=m==2?31:m==0||m==4?0:m==3?13:18;
 int col=s==0?0x76b7f3:0xff9fa6,trim=s==0?0x3a69bb:0xc45683,toe=s==0?0x55d4c6:0xb98cec;
 AffineTransform t=g.getTransform();g.translate(x,y);g.scale(d,1);
 if(!shoe){int[][] calf={{128,172},{134,166},{155,155},{171,137},{172,128},{123,156},{140,140},{129,158}};
 double u=(calf[i][s]-x)*d,h=351-y;
 draw(col,u-14,h,-1,u-16,h+19,-9,-24,-7,9,7,10,9,-23,-1,u+16,h+20,u+14,h);
 draw(trim,u-14,h,-1,u,h+4,u+14,h,u+14,h+7,-1,u,h+11,u-14,h+7);
 shade(u-11,h+10,-7,-20,-6,4,-3,-24);}
 if(b==0){
 draw(shoe?col:toe,-7,-1,-1,0,3,7,-1,9,15,-1,17,37,0,35,-1,-17,37,-9,15);
 if(shoe){
 draw(0x393550,-11,24,-1,0,30,11,24,11,32,-1,0,39,-11,32);
 if(m==0){draw(toe,-10,18,-1,0,13,10,18,-1,14,31,0,30,-1,-14,31,-10,18);
 draw(0xffd073,-9,10,-1,0,6,9,10,10,15,-1,0,12,-10,15);}
 else draw(trim,-9,12,-1,0,16,9,12,10,25,-1,0,30,-10,25);}
 else draw(trim,-10,22,-1,0,18,10,22,-1,14,34,0,34,-1,-14,34,-10,22);
 }else{
 double h=b+10;
 draw(col,-8,0,-1,0,4,8,0,-1,11,13,h-4,21,-1,h+6,27,h-1,31,-1,12,35,-12,31,-1,-15,23,-8,0);
 draw(trim,-10,10,0,11,3,30,-12,30);
 draw(toe,b*.6,16,-1,b+15,20,h,30,-1,b+4,35,b*.55,31);
 if(shoe){if(m!=3)draw(0xffd073,6,10,12,13,9,21,3,18);else draw(trim,-11,9,3,12,7,29,-12,28);draw(0x393550,-13,26,4,27,-1,h-4,32,h+1,26,h+1,32,-1,b,36,4,32,4,34,-13,34);}
 }g.setTransform(t);}
 static StringBuilder csv=new StringBuilder("view,side,joint,x,y,radius,farSide\n");
 static void guide(){
 for(int s=-1;s<2;s++){
 boolean far=s>=0&&!near(s);int col=s<0?0xffc64e:s==0?0x007abe:0xdc325d;
 for(int k=0;k<(s<0?4:8);k++){int j=s<0?2*k:8+s*16+2*k,h=s<0?j-2:k==0?2:k==4?6:j-2;
 if(j==0)continue;Shape l=p(a[h],a[h+1],a[j],a[j+1]);line(l,0xffffff,1.9);
 g.setStroke(new BasicStroke(.92f,1,1,1,far?new float[]{2,2}:null,0));g.setColor(c(s<0?0x905207:col));g.draw(l);}
 }
 for(int s=-1;s<2;s++)for(int k=0;k<(s<0?4:8);k++){int j=s<0?2*k:8+s*16+2*k;int x=a[j],y=a[j+1],r=s<0?7:new int[]{8,7,5,4,9,8,5,4}[k],col=s<0?0xffc64e:s==0?0x007abe:0xdc325d;
 Shape ring=new Ellipse2D.Double(x-r,y-r,2*r,2*r);g.setColor(new Color(col|0x42000000,true));g.fill(ring);line(ring,0xffffff,1.7);line(ring,col,.88);dot(x,y,2.3,col);
 csv.append(V[i]+","+(s<0?"C":s==0?"R":"L")+","+J[s<0?k:k+4]+","+Math.round(x*992./300)+","+Math.round(y*1586./480)+","+Math.round(r*992./300)+","+(s>=0&&!near(s))+"\n");}}
 static BufferedImage empty(){return new BufferedImage(992,1586,2);}
 static void write(BufferedImage b,String name)throws Exception{File f=new File(name+".png");f.getParentFile().mkdirs();ImageIO.write(b,"png",f);}
 static BufferedImage read(String n)throws Exception{return ImageIO.read(new File(n+".png"));}
 static void setup(BufferedImage b){g=gg(b);g.scale(992./300,1586./480);}
 static void render()throws Exception{
 a=pts[i];m=Math.min(i,8-i);body=read("../base-body-v1/"+(i==0?"front-v1/idle":"idle-v1/"+V[i]));
 BufferedImage mark=empty();setup(mark);guide();g.dispose();write(mark,"joints/"+V[i]);
 for(int k=0;k<5;k++){
 BufferedImage plate=empty();setup(plate);
 if(k==4){shirt();skirt();if(m!=0&&m!=4)arm(i<4?1:0,false);}else if(k==0)shirt();else if(k==1)skirt();else{int s=i<4?0:1;if(m!=2)foot(s,k==3);foot(1-s,k==3);}
 g.dispose();BufferedImage b=empty();g=gg(b);g.drawImage(body,0,0,null);g.drawImage(plate,0,0,null);g.dispose();if(k==4)write(b,"waist/"+V[i]);else {write(b,"art/"+V[i]+"/"+K[k]);if(k==0)write(plate,"shirt-layer/"+V[i]);}}
 }
 public static void main(String[] args)throws Exception{for(i=0;i<Integer.parseInt(args[0]);i++)render();java.nio.file.Files.writeString(java.nio.file.Path.of("joints.csv"),csv.toString());}
}