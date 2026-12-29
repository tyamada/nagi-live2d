 static Shape[] raw=new Shape[24];
 static boolean probe(int i,Shape p){
  raw[i]=g.getTransform().createTransformedShape(p);
  g.setColor(new Color(i+1));g.fill(p);return true;
 }
 static String[] refs={"../nagi-fullbody-new-art-v3/art/idle.png","../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"};
 static BufferedImage read(String p)throws Exception{return ImageIO.read(new File(p));}
 static String folder="audit-v53/";
 static BufferedImage paper(int w,int h){
  var b=new BufferedImage(w,h,1);var c=b.createGraphics();c.setColor(Color.WHITE);c.fillRect(0,0,w,h);c.dispose();return b;
 }
 static void tile(BufferedImage sheet,int x,int y,BufferedImage im,String label,int w,int h){
  var c=sheet.createGraphics();quality(c);c.setFont(new Font("SansSerif",1,15));c.setColor(new Color(0x294061));
  c.drawString(label,x+10,y+18);
  double scale=im.getHeight()/1586.;
  int mid=im.getWidth()/2,d=(int)(225*scale);
  c.drawImage(im,x,y+24,x+w,y+h,mid-d,(int)(51*scale),mid+d,(int)(760*scale),null);c.dispose();
 }
 static int group(int i){return i<6?0:i<10?1:i<14?2:3;}
 static int at(BufferedImage im,int x,int y){return (im.getRGB(x,y)&0xffffff)-1;}
 public static void main(String[]args)throws Exception{
  Locale.setDefault(Locale.ROOT);
  var grid=paper(1464,3*500);
  var panel=paper(1440,8*400);var detail=paper(1500,3*494);
  var samples=Files.readAllLines(Path.of("locks.csv"));locks=new PrintWriter(Writer.nullWriter());
  try(var tab=new PrintWriter(folder+"locks-audit.csv");var sect=new PrintWriter(folder+"profiles.csv");var edges=new PrintWriter(folder+"outline.csv")){
   tab.println("view,id,rootX,rootY,tipX,tipY,chord,midline,peakRowWidth,area,soloArea,fullArea,visiblePct,tipPixels6,mainCover");
   sect.println("view,id,y,left,right,width,soloWidth,fullWidth,runs");
   edges.println("view,y,referenceLeft,referenceRight,refSpan,fullLeft,fullRight,fullSpan");
   for(view=0;view<8;view++){
    String v=names[view];q=min(view,8-view);flip=view>4?-1:1;
    var body=read(view==0?"../base-body-v1/front-v1/idle.png":"../base-body-v1/idle-v1/"+v+".png");
    var matte=new BufferedImage(W,H,2);
    for(int y=0;y<800;y++)for(int x=200;x<800;x++)if((body.getRGB(x,y)>>>24)>127)matte.setRGB(x,y,0xff000000);
    var ref=read(refs[view]);tile(panel,0,view*400,ref,v+" / ref",240,400);
    var layers=new BufferedImage[5];
    for(mode=0;mode<5;mode++){
     var im=read("art/"+v+"/"+modes[mode]+".png");
     tile(panel,(mode+1)*240,view*400,im,modes[mode],240,400);
     if(view>=3&&view<=5){
      int row=(view-3)*494;
      if(mode==0)tile(detail,0,row,ref,v+" / ref",300,494);
      if(mode>=2)tile(detail,(mode-1)*300,row,im,modes[mode],300,494);
     }
     g=(layers[mode]=new BufferedImage(W,800,1)).createGraphics();g.translate(496,0);g.scale(flip,1);
     if(q==0)drawFront(matte);else angled(matte);g.dispose();
    }
    var trace=paper(W,H);var t=trace.createGraphics();quality(t);
    for(int i=0;i<24;i++){
     String key=v+","+id(i)+",";var r=samples.stream().filter(s->s.startsWith(key)).findFirst().get().split(",");
     double rx=Double.parseDouble(r[3]),ry=Double.parseDouble(r[4]),tx=Double.parseDouble(r[5]),ty=Double.parseDouble(r[6]);
     var mask=new BufferedImage(W,800,1);var c=mask.createGraphics();c.setColor(Color.WHITE);c.fill(raw[i]);c.dispose();
     int area=0,solo=0,vis=0,peak=0,tip=0;int[] cover=new int[25];double len=0,px=rx,py=ry;
     var b=raw[i].getBounds();
     for(int y=b.y;y<=b.y+b.height;y++){
      StringBuilder runs=new StringBuilder();int last=-3;int l=W,h=0,n=0,a=0,f=0;
      for(int x=b.x;x<=b.x+b.width;x++)if(mask.getRGB(x,y)==-1){
       n++;l=min(x,l);h=max(x,h);int k=at(layers[4],x,y);
       if(at(layers[group(i)],x,y)==i)a++;
       if(k==i){if(x!=last+1)runs.append("M"+x+" "+y);runs.append("h1");last=x;f++;if(hypot(x-tx,y-ty)<=6)tip++;}else cover[k+1]++;
      }
      if(n==0)continue;
      area+=n;solo+=a;vis+=f;peak=max(peak,n);
      sect.printf("%s%d,%d,%d,%d,%d,%d,%s%n",key,y,l,h,n,a,f,runs.toString());
      if(y>ry&&y<ty&&y%5==0){double mid=(l+h)*.5;len+=hypot(mid-px,y-py);px=mid;py=y;}
     }
     len+=hypot(tx-px,ty-py);
     int best=0;for(int k=1;k<=24;k++)if(cover[k]>cover[best])best=k;
     tab.printf("%s%.1f,%.1f,%.1f,%.1f,%.1f,%.1f,%d,%d,%d,%d,%.2f,%d,%s%n",key,rx,ry,tx,ty,hypot(tx-rx,ty-ry),len,peak,area,solo,vis,100.*vis/area,tip,cover[best]==0?"-":best==0?"body_or_clip":id(best-1));
    }
    for(int y=60;y<755;y++){
     int l=999,h=-1,u=999,w=-1;
     for(int x=270;x<722;x++){
      int xx=ref.getWidth()/2+(int)round((x-496)*ref.getHeight()/1586.);
      int p=ref.getRGB(xx,(int)round(y*ref.getHeight()/1586.)),red=p>>16&255,green=p>>8&255,blue=p&255;
      if(y<480&&(p>>>24)>127&&red<114&&green<111&&blue>red+11&&blue>green+11&&abs(red-green)<17&&blue>55){
       l=min(l,x);h=max(h,x);
      }
      int i=at(layers[4],x,y);
      if(i>=0){u=min(u,x);w=max(w,x);}
      if(i>=0&&group(i)==3)trace.setRGB(x,y,0xe8dbe2);
      if(at(layers[2],x,y)>=0)trace.setRGB(x,y,i>=10&&i<14?0x392983:0xf28721);
     }
     if(y>=100&&y<=320&&h>=l&&w>=u)edges.printf("%s,%d,%d,%d,%d,%d,%d,%d%n",v,y,l,h,max(0,h-l+1),u,w,max(0,w-u+1));
    }
    if(view>=3&&view<=5){
     int off=(view-3)*500;
     var z=grid.createGraphics();quality(z);
     for(int j=0;j<2;j++){
      int x0=732*j;
      var pic=j==0?ref:read("tone/"+v+".png");
      double u=pic.getHeight()/1586.;
      int mid=pic.getWidth()/2,d=(int)round(170*u);
      z.drawImage(pic,x0+46,off+36,x0+726,off+496,mid-d,(int)round(510*u),mid+d,(int)round(740*u),null);
      z.setColor(new Color(0x17314d));z.drawString(v+(j==0?"   REF":"   NEW"),x0+47,off+14);
      for(int y=520;y<=730;y+=10){
       int yy=off+36+2*(y-510);z.setColor(new Color(18,133,149,y%20==0?96:44));z.drawLine(x0+46,yy,x0+726,yy);
       if(y%20==0){z.setColor(Color.DARK_GRAY);z.drawString(""+y,x0+12,yy+4);}
      }
      for(int x=340;x<666;x+=20){
       int xx=x0+46+2*(x-326);z.setColor(new Color(22,128,157,72));z.drawLine(xx,off+36,xx,off+496);
       z.setColor(Color.DARK_GRAY);z.drawString(""+x,xx-10,off+32);
      }
     }
     z.dispose();
     t.setColor(new Color(0x776faa));for(int i=10;i<14;i++)t.draw(raw[i]);t.dispose();
     tile(detail,1200,(view-3)*494,trace,"L / visible & hidden",300,494);
    }
   }
  }
  ImageIO.write(grid,"png",new File(folder+"tips.png"));ImageIO.write(panel,"png",new File(folder+"all.png"));ImageIO.write(detail,"png",new File(folder+"rear.png"));
 }
}