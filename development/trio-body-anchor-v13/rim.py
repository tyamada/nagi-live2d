from pathlib import Path
import csv
def inspect(path):
 data=Path(path).read_bytes()
 assert len(data)==97*220*104*9
 for f in range(97):
  total=seen=0
  for k in range(32,189):
   col=[((104*f+y)*220+k)*9 for y in range(68)]
   if any(data[i] in (138,139) and data[i+1]>=128 for i in col[10:]):continue
   line=max((j for j in range(18,61) if data[col[j]]==162 and data[col[j]+1]>=128 and data[col[j]+2]<116),default=0)
   if not line:continue
   for i in col[line+1:line+5]:
    if data[i] in (7,8,162) and data[i+1]>=128 and data[i+2]>165:
     total+=1
     if data[i+5]>=128 and data[i+6]>165:seen+=1
  yield (total,seen)
with open('rim.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow(['frame','rim12','exposed12','rim13','exposed13'])
 rows=[(*a,*b) for a,b in zip(inspect('../Trio12/jaw.bin'),inspect('jaw.bin'))]
 for i,row in enumerate(rows):w.writerow([i,*row])
 print('rim',list(map(sum,zip(*rows))),rows[24],rows[72],rows[48])
