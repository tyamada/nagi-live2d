from pathlib import Path
import sys
s=Path('Draw.source').read_text().replace('W=1184,H=1586','W=260,H=320').replace('592+scale*(v.x*C-v.y*D),1529-scale*v.z','130+scale*(v.x*C-v.y*D)/4.5,318-scale*v.z/4.5')
Path('Draw.java').write_text(s)
s=(Path(sys.argv[1])/'uniform-motion-v16/Wardrobe.java').read_text()
s=s[:s.index('   solve();double drift')] + '''
   solve();
   byte[] bits=new byte[W*H];
   for(int j=0;j<4;j++){
    clear();
    switch(j){case 0->shirt();case 1->skirt();case 2->socks();case 3->boots();}
    for(int i=0;i<rgb.length;i++)if(rgb[i]!=0){
     int code=switch(rgb[i]){case 0xff47d4bf,0xfff179a0,0xff9480d9,0xffa3d970,0xffffbf47->4; default->new int[]{1,2,8,16}[j];};
     bits[i]|=code;
    }
   }
   stream.write(bits);
  }
  stream.close();
 }
}
'''
s=s[:s.index('  cloth=new PrintWriter(view')] + '''  var stream=new java.util.zip.GZIPOutputStream(new FileOutputStream(view+".gz"));
  boots(dir.resolve("combined"),view);
''' +s[s.index('  String[] names=Files.readString'):]
Path('Wardrobe.java').write_text(s)
Path('Wardrobe.java').write_text(s.replace('var stream=', 'cloth=new PrintWriter(Writer.nullWriter());var stream='))
# Extra views use v16 vertices. Only the projected cloth is adjusted.
p=Path('Draw.java')
p.write_text(p.read_text().replace(' static void tri(V a,V b,V c,int col){','''
 static int group;
 static V cut(V p,int col){
  double x=p.x(),y=p.y(),u=Follow.fit,b=Follow.b,h=Follow.h,m=Follow.m,w=Follow.w;
  if(group==0){
   double fall=Follow.ease((147-y)/57.);
   double top=Follow.ease((134-y)/42.);
   boolean bowTie=switch(col){case 0xff47d4bf,0xfff179a0,0xff9480d9,0xffa3d970,0xffffbf47->true;default->false;};
   // Move collar and upper fabric together. Avoid shifting the tucked edge.
   y-=fall*(10*w+15*b+1.15*m);
   x+=fall*(1.7*h*C-3.2*D*w);
   // Shared upper torso depth and a separate falloff for the tie.
   x-=D*w*fall*(6+2*b);
   if(bowTie){y-=4*w+8*b;x-=D*4*w;y+=.12*w*(y-78);}
   if(col==0xff86b7f5||col==0xff4d86df||col==0xfffaf4dc){
    double distal=Follow.ease((Math.abs(x-130)-27)/35.);
    x-=(x-130)*distal*(.07*Follow.arm+.09*Follow.relax+.12*Follow.reach);
    y+=distal*(6*Follow.relax+7*Follow.reach);
   }
   if(col==0xff86b7f5||col==0xff4d86df)x-=Follow.arm*.05*(x-130)*Follow.ease((Math.abs(x-130)-25)/25.);
  }else if(group==1){
   double f=Follow.ease((y-144)/43.);
   x-=u*(x-130)*(.064-.045*f);
   y+=u*f*(9-6*b);x-=u*.065*f*(x-130);
  }else if(group==2){
   x+=u*.04*(x-130);y-=u*1.8*Follow.ease((300-y)/43.);
  }else{
   x+=u*.065*(x-130);
  }
  return new V(x,y,p.z());
 }
 static void tri(V a,V b,V c,int col){
 a=cut(a,col);b=cut(b,col);c=cut(c,col);'''))
p=Path('Wardrobe.java')
s=p.read_text().replace('  fitSequence(input,names);','''  fitSequence(input,names);
  Follow.load(Path.of(args[2]));
  var movie=new BufferedOutputStream(new java.util.zip.GZIPOutputStream(new FileOutputStream(view+".rgb.gz")));
  var report=new PrintWriter(view+"-bones.csv");report.println("pose,view,maxBoneError,hemLength");
''').replace('   solve();\n   byte[] bits','''   solve();
   Follow.use(id);
   double err=0;
   for(String[] l:links)err=max(err,abs(len(n(l[0]).sub(n(l[1])))*K-Double.parseDouble(l[3])));
   double hem=len(n("shirtHem").sub(n("tuck")))*K;
   if(err>1e-6||abs(hem-140)>1e-6)throw new AssertionError(id);
   report.println(id+","+view+","+err+","+hem);
   int[] colorsOut=new int[W*H];
   float[] near=new float[W*H];Arrays.fill(near,-999);
   byte[] bits''').replace('    switch(j){case 0->shirt();','    group=j;switch(j){case 0->shirt();').replace('     bits[i]|=code;', '''     bits[i]|=code;
     if(depth[i]>near[i]){near[i]=depth[i];colorsOut[i]=rgb[i];}''').replace('   stream.write(bits);','''   stream.write(bits);
   for(int i=0;i<colorsOut.length;i++){
    int col=colorsOut[i];
    if(col==0)col=-1;
    else if(colorsOut[i-1]==0||colorsOut[i+1]==0||colorsOut[i-W]==0||colorsOut[i+W]==0)col=0xff363a54;
    movie.write(col>>16);movie.write(col>>8);movie.write(col);
   }''').replace('  stream.close();','  stream.close();movie.close();report.close();')
p.write_text(s)
p.write_text(s.replace('if(depth[i]>near[i])','''boolean tucked=j==1&&(colorsOut[i]==0xffbce5ef||colorsOut[i]==0xff9cd4df||colorsOut[i]==0xffe6d9fb||colorsOut[i]==0xffffd568);
     if(tucked||depth[i]>near[i])''').replace('view+".gz"','(view.equals("front")?"skeleton":view)+".gz"').replace('view+".rgb.gz"','(view.equals("front")?"skeleton":view)+".rgb.gz"'))
p=Path('Draw.java')
p.write_text(p.read_text().replace('.065*f*(x-130)', '.105*f*(x-130)').replace('9-6*b','-9+2*b'))
p=Path('Wardrobe.java')
s=p.read_text().replace('if(tucked||depth[i]>near[i])','''// Tuck the shirt behind the near wall only. The far edge must not cover the torso.
     boolean nearWall=depth[i]>=proj(n("waist")).z()-.25;
     if((tucked&&nearWall)||depth[i]>near[i])''')
p.write_text(s)
s=s.replace(' static void shirt(){',' static boolean assembled; static void shirt(){').replace('  tube(w,w.sub(Z),','  if(!assembled)tube(w,w.sub(Z),').replace('    group=j;switch(j)', '    assembled=false;group=j;switch(j)').replace('   }\n   stream.write(bits);','''    if(j==0){
     // Keep full tuck geometry in the isolated part metrics, hidden in the dressed view.
     assembled=true;clear();shirt();
     System.arraycopy(rgb,0,colorsOut,0,W*H);
     System.arraycopy(depth,0,near,0,W*H);
    }
   }
   stream.write(bits);''')
p.write_text(s)
# The cuff piping and cloth share the same edge. Keep the same transform for both.
p=Path('Draw.java')
s=p.read_text().replace('static int group;', 'static int group; static boolean rightSleeve;').replace('if(col==0xff86b7f5||col==0xff4d86df||col==0xfffaf4dc)', 'if(rightSleeve)').replace('if(col==0xff86b7f5||col==0xff4d86df)x-=', 'if(rightSleeve)x-=')
s=s.replace('y+=.12*w*(y-78);','''y+=.12*w*(y-78);
     // The far side sits behind the chest when seen from behind.
     double rear=Follow.ease(-C*1.6)*w;
     x+=(130-x)*.35*rear;
     y+=10*rear;''')
s=s.replace('y+=u*f*(-9+2*b);','y+=u*f*(-9+2*b);')
p.write_text(s)
p=Path('Wardrobe.java')
s=p.read_text().replace('   link(a,b,4.65,3.74,col);','   rightSleeve=rt;link(a,b,4.65,3.74,col);').replace('   V side=torso(X.m(rt?-1:1));','   rightSleeve=false;V side=torso(X.m(rt?-1:1));')
p.write_text(s)
p=Path('Draw.java')
# Align the belt and hem to the v11 boundary. Preserve the original flare through the hip.
p.write_text(p.read_text().replace('x-=u*(x-130)*(.064-.045*f);','y-=u*(4.5-1.5*f);'))
