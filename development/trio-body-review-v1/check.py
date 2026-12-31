from pathlib import Path
import subprocess as sp
ms="wave explain bow shift turn mouth".split()
Path("list.txt").write_text("".join("file "+m+".mp4\n" for m in ms))
sp.run("ffmpeg -v error -y -f concat -i list.txt -c copy -movflags +faststart all.mp4".split(),check=True)
def check(m,n):
 b=sp.check_output(("ffmpeg -v error -xerror -i "+m+".mp4 -fps_mode passthrough -f framemd5 -").split())
 a=[l.split()[-1] for l in b.splitlines() if not l.startswith(b"#")]
 print(m,len(a),len(set(a)))
 assert len(a)==n and len(set(a))>1
 return a
assert sum([check(m,n) for m,n in zip(ms,[82,85,81,103,97,63])],[])==check("all",511)
