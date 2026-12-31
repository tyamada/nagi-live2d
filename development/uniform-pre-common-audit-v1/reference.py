import sys
from pathlib import Path
s=(Path(sys.argv[1])/'uniform-imagegen-v11/Check.java').read_text()
s=s[:s.index(' static String[] u,b;')]+'''
 public static void main(String[] args)throws Exception{
 var dir=Path.of(args[0],"uniform-imagegen-v11");
 var rows=Files.readAllLines(dir.resolve("manifest.csv"));
 ImageIO.setUseCache(false);
 try(var stream=new java.util.zip.GZIPOutputStream(new FileOutputStream("ref.gz"))){
 byte[] mask=new byte[W*H];
 for(int id=1;id<=3880;id++){
 String file=rows.get(id).split(",")[4];File f=dir.resolve(file).toFile();
 var a=file.startsWith("tiles/")||file.matches("../uniform-imagegen-v(?:[3-9]|10)/tiles/.*")?ImageIO.read(f).getSubimage(0,16,W,H):fit(f,320);
 int k=(id-1)%5,cx=center(a);
 if(k==0)java.util.Arrays.fill(mask,(byte)0);
''' + s[s.index(' int start=0;'):s.index(' if(!keep)continue;')] + '''
 if(keep)mask[y*W+x]|=1<<k;
 }}
 if(k==4)stream.write(mask);
 }
 }
 }
}
'''
Path('Check.java').write_text(s)
