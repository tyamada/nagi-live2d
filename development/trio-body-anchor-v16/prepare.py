"""Stage v16 in a fresh sibling directory of Trio15."""
from pathlib import Path
import sys,shutil
dev=Path(sys.argv[1])
v=dev/'trio-body-anchor-v16'
base=Path('../Trio15')
names={base:'motions.csv fit.csv source.png guides.txt nodes.txt transforms.txt'.split()}
names[dev/'trio-body-anchor-v14']=['Temple14.java','PanelsT.java']
names[dev/'trio-body-anchor-v15']=['Track.java','Root.java','clips.py']
names[dev/'trio-temple-parts-v8']=['Controller.java']
names[v]='Mix.java Check.java Contact.java curves.csv edges.csv width.csv earMask.csv verify.py review.py Detail.java'.split()
assert not Path('all.mp4').exists()
for folder,files in names.items():
 for name in files:
  assert (folder/name).is_file() and not Path(name).exists(),name
for folder,files in names.items():
 for name in files:shutil.copyfile(folder/name,name)
