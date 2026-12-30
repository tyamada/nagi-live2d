from pathlib import Path
import sys,json
dev=Path(sys.argv[1])
u=(dev/'uniform-model-v45/Uniform.java').read_text(encoding='utf8').splitlines()
nodes=json.loads((dev/'uniform-rig-v1/rig.json').read_text(encoding='utf8'))['nodes']
Path('grid.txt').write_text(' '.join(n['name'] for n in nodes[1:]))
marks={415:'side(s)+"Sleeve"',425:'side(s)+"Cuff"',449:'"Bodice"',477:'"Placket"',481:'side(d<0?0:1)+"Collar"',482:'side(d<0?0:1)+"Tail"',483:'side(d<0?0:1)+"Loop"',485:'"Knot"',494:'"Pleat"+k',496:'"Band"',510:'side(s)+"Stocking"',511:'side(s)+"Welt"',515:'side(s)+(shoe?"Upper":"Foot")',517:'side(s)+"Sole"',519:'side(s)+"Strap"'}
for i,expr in marks.items():u[i-1]='cut('+expr+');'+u[i-1]
u[435]=u[435].replace('dot(4,-4','cut(side(s)+"Snap");dot(4,-4')
u[477]=u[477].replace(')dot(mid','){cut("Button"+k);dot(mid')+'}'
u[517]=u[517].replace('if(m==0){','if(m==0){cut(side(s)+"Vamp");')
u[520]=u[520].replace('else draw','else {cut(side(s)+"SockToe");draw')+'}'
u.insert(7,'''static boolean slicing;
 static Map<String,BufferedImage> sheets=new LinkedHashMap<>();
 static String side(int s){return s==0?"R":"L";}
 static void cut(String id){
  if(!slicing)return;
  var tx=g.getTransform();g.dispose();var im=empty();sheets.put(id,im);setup(im);g.setTransform(tx);
 }''')
Path('Uniform.java').write_bytes(('\n'.join(u)+'\n').encode())
