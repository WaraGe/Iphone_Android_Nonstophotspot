import zipfile,struct,hashlib,zlib,io
from cryptography import x509
from cryptography.hazmat.primitives import hashes,serialization
from cryptography.hazmat.primitives.asymmetric import padding
b=open('PadLink-0.2.apk','rb').read()
def read(data,p=0,n=4):return int.from_bytes(data[p:p+n],'little')
def split(d):
 n=read(d);assert len(d)>=n+4;return d[4:n+4],d[n+4:]
def unwrap(d):
 a,r=split(d);assert not r;return a
o=read(b,len(b)-6);assert b[o-16:o]==b'APK Sig Block 42'
a=o-8-read(b,o-24,8);assert read(b,a,8)==o-a-8 and read(b,a+16)==0x7109871a
sd,r=split(unwrap(unwrap(b[a+20:o-24])));sigs,pk=split(r);sig=unwrap(sigs);assert read(sig)==259
dg,r=split(sd);certs,attrs=split(r);assert unwrap(attrs)==b''
key=x509.load_der_x509_certificate(unwrap(certs)).public_key()
assert key.public_bytes(serialization.Encoding.DER,serialization.PublicFormat.SubjectPublicKeyInfo)==unwrap(pk)
key.verify(unwrap(sig[4:]),sd,padding.PKCS1v15(),hashes.SHA256())
sha=lambda x:hashlib.sha256(x).digest()
parts=[b[:a],b[o:-22],b[-22:-6]+struct.pack('<I',a)+b[-2:]]
assert unwrap(unwrap(dg)[4:])==sha(b'\x5a\x03\0\0\0'+b''.join(sha(b'\xa5'+struct.pack('<I',len(x))+x) for x in parts))
print('V2 signature and digest OK')
z=zipfile.ZipFile(io.BytesIO(b));assert not z.testzip()
x=z.read('AndroidManifest.xml');p=8;stack=[]
while p<len(x):
 t=read(x,p,2)
 if t==258:stack.append(read(x,p+20))
 if t==259:assert stack.pop()==read(x,p+20)
 p+=read(x,p+4)
assert not stack and p==len(x)
d=z.read('classes.dex');assert read(d,32)==len(d) and read(d,8)==zlib.adler32(d[12:]) and d[12:32]==hashlib.sha1(d[32:]).digest()
m=read(d,52);last=-1
for j in range(read(d,m)):
 t,n,o=struct.unpack_from('<III',d,m+4+j*12);assert last<o<len(d);last=o
 if t!=8193:continue
 for k in range(n):
  o=(o+3)&~3;regs,ins,outs,tries,debug,size=struct.unpack_from('<HHHHII',d,o);o+=16
  words=struct.unpack_from('<%dH'%size,d,o);p=0;starts=set();targets=[];needed=0;assert regs>=outs and regs>=ins
  while p<size:
   starts.add(p);op=words[p]&255
   if op in (41,50,51,52,53,56,57):targets.append(p+((words[p+1]+32768)%65536-32768))
   if op in (116,117,118,119,120):
    cnt=words[p]>>8
    assert words[p+2]+cnt<=regs
    needed=max(needed,cnt)
   if op in (110,111,112,113,114):
    cnt=words[p]>>12
    slots=[(words[p+2]>>(4*i))&15 for i in range(4)]+[(words[p]>>8)&15]
    assert all(v<regs for v in slots[:cnt])
    needed=max(needed,cnt)
    assert words[p+1]<read(d,88)
    assert words[p]>>12<=outs
   p+={22:2,118:3,79:2,216:2,32:2,7:1,35:2,77:2,84:2,91:2,96:2,114:3,116:3,50:2,57:2,12:1,10:1,13:1,14:1,20:3,26:2,28:2,31:2,34:2,41:2,51:2,52:2,53:2,56:2,98:2,110:3,111:3,112:3,113:3}[op]
  assert needed==outs;assert p==size and set(targets)<=starts
  o+=2*size
  if tries:
   o=(o+3)&~3;assert read(d,o) in starts;o+=10
   while d[o]&128:o+=1
   o+=1
 print('AXML and DEX structure, branch targets OK:',n,'methods')
from build import codes,classes,desc,H
for (c,name,proto),(r,ops,labels,catch) in codes.items():
 for op in ops:
  ins=op[0]&255
  if ins in (110,111,112,113,114,116,118):
   sig=op[1][1][2]
   assert sum(2 if t in ("D","J") else 1 for t in sig[1])+(ins!=113)==(op[0]>> (8 if ins in (116,118) else 12)),op
assert all(list(it)==sorted(it) for c,b,it in classes)
assert b'\x85\x01' in desc
ops=next(v[1] for k,v in codes.items() if k[:2]==(H,'onClick'))
labels=next(v[2] for k,v in codes.items() if k[:2]==(H,'onClick'))
pc={};off=0
for x in ops:pc[off]=x;off+=len(x)
for n in (1,2):
 reg=[0]*16;reg[0]=n;reports=[];times=[]
 pos=next(k for k,x in pc.items() if x[0]==0x5423)
 for _ in range(100):
  op=pc[pos];w=op[0];t=w&255;a=w>>8;pos+=len(op)
  if t==20:reg[a]=op[1]
  elif t==22:times.append(op[1])
  elif t==35:reg[a&15]=bytearray(8)
  elif t==79:reg[op[1]&255][reg[op[1]>>8]]=reg[a]
  elif t==216:reg[a]=reg[op[1]&255]+(op[1]>>8)
  elif t==10:reg[a]=1
  elif t==41 or (t==50 and reg[a&15]==reg[a>>4]) or (t==56 and reg[a]==0):pos=labels[op[1][1]]
  elif t==110 and op[1][1][1]=='sendReport':
   reports.append(bytes(reg[op[2]>>12]))
   if reports[-1]==bytes(8):break
 mod=bytes([3])+bytes(7)
 assert reports==([mod,bytes([3,0,n+29])+bytes(5),mod,bytes(8)])
 assert times==[40,85,35]
 print(n,'reports and timing OK')
def check_prototypes(d):
 def table(n,w):return [read(d,n+4)+j*w for j in range(read(d,n))]
 strings=[]
 for entry in table(56,4):
  p=read(d,entry)
  while d[p]&128:p+=1
  strings.append(d[p+1:d.index(b'\0',p+1)].decode())
 types=[strings[read(d,t)] for t in table(64,4)]
 errors=[]
 for i in table(72,12):
  ix,r,p=struct.unpack_from('<III',d,i)
  sig=[types[r]]+([types[read(d,p+4+j*2,2)] for j in range(read(d,p))] if p else [])
  expected=''.join(t if len(t)==1 else 'L' for t in sig)
  if strings[ix]!=expected:errors.append((strings[ix],expected))
 return errors
assert not check_prototypes(d)
print('All',read(d,72),'binary method prototypes valid')
if __import__('os').path.exists('PadLink-0.4.apk'):
 old=zipfile.ZipFile('PadLink-0.4.apk').read('classes.dex')
 print('0.4 invalid prototypes:',check_prototypes(old))
 assert len(check_prototypes(old))==3
 assert unwrap(certs) in open('PadLink-0.4.apk','rb').read()
 print('Same certificate')
# Exercise the two numeric version comparisons from the generated updater.
from build import U,ROOT,REPO
import json,re,pathlib
update=json.loads(pathlib.Path('update.json').read_text().splitlines()[0])
checks=[op for m,code in codes.items() if m[0]==U and m[1]=='run' for op in code[1] if op[0]&255==53]
def check_version(remote,queued):
 regs={2:remote,3:11,8:queued}
 for ins,(_,label) in checks:
  if regs[(ins>>8)&15]>=regs[ins>>12]:return label
 return 'download'
assert check_version(10,0)=='current' and check_version(11,0)=='current'
assert check_version(12,0)=='download' and check_version(12,12)=='queued'
assert update=={'versionCode':11,'version':'0.2'}
assert (ROOT+'/download/v0.2/PadLink-0.2.apk') in pathlib.Path('README.md').read_text()
assert 'Ctrl + Shift + 3'.encode() not in d and b'O+ Connect' not in d
print('Version comparisons and release link OK')
