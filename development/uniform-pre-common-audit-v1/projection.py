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
