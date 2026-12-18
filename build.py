import struct as st,hashlib as h,zlib,io,zipfile,os
from pathlib import Path
def pack(f,*a):return st.pack('<'+f,*a)
def i(*a):return pack('I'*len(a),*a)
def s(*a):return pack('H'*len(a),*a)
def u(x):return bytes([x]) if x<128 else bytes([128|x%128])+u(x>>7)
def pad(b):return b+bytes(-len(b)%4)
def join(it):return b''.join(it)
pkg='com.ukbuild.padlink'
attrs=dict(label=0x1010001,icon=0x1010002,name=0x1010003,permission=0x1010006,exported=0x1010010,minSdkVersion=0x101020c,targetSdkVersion=0x1010270,versionCode=0x101021b,versionName=0x101021c,allowBackup=0x1010280,theme=0x1010000)
def xml():
 a=list(attrs);N=0xffffffff
 def idx(x):
  if x not in a:a.append(x)
  return a.index(x)
 p=idx('android');ns=idx('http://schemas.android.com/apk/res/android')
 def node(t,d):return s(t,16)+i(16+len(d),1,N)+d
 def el(tag,*children,**kw):
  name=i(N,idx(tag));d=b''
  for k,v in sorted(kw.items(),key=lambda t:attrs.get(t[0],0)):
   typ,val=(3,idx(v)) if type(v)==str else (18,N if v else 0) if type(v)==bool else (16,v) if type(v)==int else v
   d+=i(ns if k in attrs else N,idx(k),val if typ==3 else N,8+(typ<<24),val)
  return node(258,name+s(20,20,len(kw),0,0,0)+d)+join(children)+node(259,name)
 def action(x):return el('action',name='android.'+x)
 b=node(256,i(p,ns))+el('manifest',el('uses-sdk',minSdkVersion=34,targetSdkVersion=35),el('uses-permission',name='android.permission.ACCESS_NETWORK_STATE'),el('uses-permission',name='android.permission.BLUETOOTH_CONNECT'),el('application',el('activity',el('intent-filter',action('intent.action.MAIN'),el('category',name='android.intent.category.LAUNCHER')),name='.Home',exported=True),el('service',el('intent-filter',action('service.quicksettings.action.QS_TILE')),name='.Quick',label='PadLink 키보드',icon=(1,0x1080052),permission='android.permission.BIND_QUICK_SETTINGS_TILE',exported=True),label='PadLink',allowBackup=False,theme=(1,0x1030241),icon=(1,0x1080052)),package=pkg,versionCode=9,versionName='0.4.5')+node(257,i(p,ns))
 data=b'';off=[]
 for x in a:off.append(len(data));data+=s(len(x))+x.encode('utf-16le')+s(0)
 start=28+4*len(a);data=pad(data)
 body=s(1,28)+i(start+len(data),len(a),0,0,start,0)+i(*off)+data+s(384,8)+i(8+4*len(attrs),*attrs.values())+b
 return s(3,8)+i(8+len(body))+body
strings=set();types=set();protos=set();methods=set();codes={};fields=set()
def typ(x):types.add(x);strings.add(x);return x
def short(r,args):return ''.join('L' if x.startswith('[') else x[0] for x in (r,)+args)
def met(c,n,r,*args):
 m=(typ(c),n,(typ(r),tuple(map(typ,args))));strings.update([n,short(r,args)]);protos.add(m[2]);methods.add(m);return m
def dex(classes):
 S=sorted(strings);T=sorted(types);P=sorted(protos);F=sorted(fields);M=sorted(methods)
 sections=[S,T,P,F,M,classes];pos=112;header=b'';maps=[(0,1,0)]
 for j,(l,w) in enumerate(zip(sections,[4,4,12,8,8,32]),1):
  header+=i(len(l),pos if l else 0)
  if l:maps.append((j,len(l),pos))
  pos+=w*len(l)
 start=pos;data=b''
 def add(b):
  nonlocal data
  x=start+len(data);data+=b;return x
 def align():add(bytes(-len(data)%4))
 def mark(t,n):maps.append((t,n,start+len(data)))
 mark(8194,len(S));si=join(i(add(u(len(x))+x.encode()+b'\0')) for x in S)
 align();lists=sorted(set([p[1] for p in P if p[1]]+[c[2] for c in classes if c[2]]));mark(4097,len(lists));lo={():0}
 for l in lists:lo[l]=add(pad(i(len(l))+s(*map(T.index,l))))
 mark(8193,len(codes));co={}
 for m,(regs,ops,labels,catch) in codes.items():
  align();words=[]
  for op in ops:
   for x in op:
    if type(x)==int:words.append(x&65535)
    else:
     k,v=x;words.append((labels[v]-len(words)+1)&65535 if k=='b' else dict(t=T,m=M,f=F,a=S)[k].index(v))
  extra=b''
  if catch:
   a,b,c=map(labels.get,catch);extra=bytes(2*(len(words)%2))+i(a)+s(b-a,1)+u(1)+u(0)+u(c)
  outs=max([0]+[op[0]>>(8 if op[0]&255>=116 else 12) for op in ops if op[0]&255 in (110,111,112,113,114,116,117,118,119,120)])
  assert outs<=regs
  co[m]=add(s(regs,1+len(m[2][1]),outs,int(bool(catch)))+i(0,len(words))+s(*words)+extra)
 mark(8192,len(classes));ci=b''
 for c,base,it in classes:
  d=b''
  for direct in [True,False]:
   last=0
   for m in M:
    if m in codes and m[0]==c and (m[1]=='<init>')==direct:
     d+=u(M.index(m)-last)+u(65537 if direct else 1)+u(co[m]);last=M.index(m)
  ids=[j for j,val in enumerate(F) if val[0]==c]
  fs=join(u(v-(ids[k-1] if k else 0))+u(1) for k,v in enumerate(ids))
  ci+=i(T.index(c),1,T.index(base),lo[it],0xffffffff,0,add(bytes([0,len(ids),1,sum(m[0]==c for m in codes)-1])+fs+d),0)
 align();mark(4096,1);mo=add(i(len(maps))+join(s(t,0)+i(n,o) for t,n,o in maps))
 body=i(start+len(data),112,0x12345678,0,0,mo)+header+i(len(data),start)+si+join(i(S.index(x)) for x in T)+join(i(S.index(short(*p)),T.index(p[0]),lo[p[1]]) for p in P)+join(s(T.index(c),T.index(r))+i(S.index(n)) for c,n,r in F)+join(s(T.index(c),P.index(p))+i(S.index(n)) for c,n,p in M)+ci+data
 assert len(body)==start+len(data)-32
 body=h.sha1(body).digest()+body
 return b'dex\n035\0'+i(zlib.adler32(body))+body
def L(x):return 'L'+x+';'
H,Q=[L(pkg.replace('.','/')+'/'+x) for x in ['Home','Quick']]
A=L('android/app/Activity');TS=L('android/service/quicksettings/TileService');CL=typ(L('android/view/View$OnClickListener'))
K=L(pkg.replace('.','/')+'/Keys')
BP=L('android/bluetooth/BluetoothProfile');SL=typ(BP[:-1]+'$ServiceListener;');HD=L('android/bluetooth/BluetoothHidDevice');CB=HD[:-1]+'$Callback;'
own=(typ(K),'owner',typ(H));strings.add('owner');fields.add(own)
props={'proxy':(H,'proxy',typ(HD)),'target':(H,'target',typ(L('android/bluetooth/BluetoothDevice')))}
fields.update(props.values());strings.update(props)
classes=[(H,A,(SL,CL)),(K,CB,()),(Q,TS,())]
def begin(c,n,*args,regs=16,catch=None):
 global ops,labels
 ops=[];labels={};codes[met(c,n,'V',*args)]=(regs,ops,labels,catch)
def emit(*x):ops.append(x)
def label(x):labels[x]=sum(map(len,ops))
def string(r,x):strings.add(x);emit(26+r*256,('a',x))
def num(r,x):emit(20+r*256,x,x>>16)
def call(c,n,rs,ret='V',args=(),out=None,op=110):
 a=list(rs)+[0]*5;emit(op+len(rs)*4096+a[4]*256,('m',met(c,n,ret,*args)),sum(a[j]<<(4*j) for j in range(4)))
 if out!=None:emit((12 if ret.startswith(('L','[')) else 10)+out*256)
def new(r,c,rs=[],args=[]):
 emit(34+r*256,('t',typ(c)));call(c,'<init>',[r]+rs,args=args,op=112)
def branch(op,r,x):emit(op+r*256,('b',x))
def go(x):emit(41,('b',x))
def cast(r,c):emit(31+r*256,('t',typ(c)))
def field(r,c,n,t):
 fields.add((typ(c),n,typ(t)));strings.add(n);emit(98+r*256,('f',(c,n,t)))
for c,b,_ in classes:
 begin(c,'<init>',regs=1);call(b,'<init>',[0],op=112);emit(14)
V=L('android/view/View');C=L('android/content/Context');I=L('android/content/Intent');PI=L('android/app/PendingIntent');S=L('java/lang/String');CS=L('java/lang/CharSequence');B=L('android/widget/Button');T=L('android/widget/TextView');E=L('android/widget/EditText');G=L('android/view/ViewGroup');LL=L('android/widget/LinearLayout');SC=L('android/widget/ScrollView')
CD=L('android/companion/CompanionDeviceManager');AR=L('android/companion/AssociationRequest');ARB=AR[:-1]+'$Builder;';BF=L('android/companion/BluetoothDeviceFilter');BFB=BF[:-1]+'$Builder;';IS=L('android/content/IntentSender');BA=L('android/bluetooth/BluetoothAdapter');BD=L('android/bluetooth/BluetoothDevice');TO=L('android/widget/Toast');LI=L('java/util/List')
def toast(r,msg):
 string(8,msg);num(9,1);call(TO,'makeText',[r,8,9],TO,[C,CS,'I'],10,113);call(TO,'show',[10]);emit(14)
def owner(a,b,write=False):emit((91 if write else 84)+256*a+4096*b,('f',own))
begin(Q,'onClick')
emit(28+256,('t',typ(H)));new(0,I,[15,1],[C,L('java/lang/Class')]);string(1,'com.ukbuild.padlink.LINK');call(I,'setAction',[0,1],I,[S]);num(1,0x14000000);call(I,'addFlags',[0,1],I,['I']);num(1,0);num(2,0x0c000000);call(PI,'getActivity',[15,1,0,2],PI,[C,'I',I,'I'],3,113);call(TS,'startActivityAndCollapse',[15,3],args=[PI]);emit(14)
def one(c,n,r,v,t='I'):call(c,n,[r,v],args=[t])
def setn(c,n,r,x):num(5,x);one(c,n,r,5)
def add(parent,child):one(G,'addView',parent,child,V)
def widget(txt,kind=T,id=0,size=16,color=0xff21415a):
 new(2,kind,[15],[C])
 if id:setn(V,'setId',2,id)
 if txt!=None:string(3,txt)
 one(T,'setHint' if kind==E else 'setText',2,3,CS)
 setn(T,'setTextColor',2,color)
 num(5,st.unpack('<I',st.pack('<f',size))[0]);one(T,'setTextSize',2,5,'F')
 if kind==B:one(V,'setOnClickListener',2,15,CL)
 if kind==E:
  setn(T,'setInputType',2,129 if id==12 else 524289);setn(T,'setHintTextColor',2,0xff647888)
 if kind==T:
  num(5,18);num(6,8);call(V,'setPadding',[2,6,5,6,5],args=['I']*4)
 add(1,2)
OBJ=L('java/lang/Object');SET=L('java/util/Set');IT=L('java/util/Iterator');EXEC=L('java/util/concurrent/Executor')
SD=L('android/bluetooth/BluetoothHidDeviceAppSdpSettings');QS=L('android/bluetooth/BluetoothHidDeviceAppQosSettings')
def data(key,r,self,write=False):
 emit((91 if write else 84)+256*r+4096*self,('f',props[key]))
def note(self,msg):
 string(10,msg);call(H,'status',[self,10],args=[S])
def stop(self,msg):
 note(self,msg);emit(14)
def adapter(r):call(BA,'getDefaultAdapter',[],BA,[],r,113)
def arr(r,n,temp):
 num(temp,n);emit(35+r*256+temp*4096,('t',typ('[B')))
def put(r,j,x):
 num(6,j);num(7,x);emit(0x074f,r+6*256)
begin(H,'status',S)
num(1,50);call(A,'findViewById',[14,1],V,['I'],2);branch(56,2,'done');cast(2,T);one(T,'setText',2,15,CS);label('done');emit(14)
begin(H,'onCreate',L('android/os/Bundle'))
call(A,'onCreate',[14,15],args=[L('android/os/Bundle')],op=111)
call(H,'layout',[14]);emit(14)
begin(H,'layout')
new(0,SC,[15],[C]);setn(V,'setBackgroundColor',0,0xfff3f7fa);new(1,LL,[15],[C]);setn(LL,'setOrientation',1,1)
num(5,48);num(6,104);call(V,'setPadding',[1,5,6,5,6],args=['I']*4);add(0,1)
widget('PADLINK     /     0.4.5',size=13,color=0xff00796b)
widget('아이폰 핫스팟',size=28)
widget('키보드를 시작한 뒤 아이폰을 선택하세요.',id=50,size=16,color=0xff00796b)
widget('키보드 시작  /  목록 갱신',B,4)
new(2,LL,[15],[C]);setn(LL,'setOrientation',2,1);setn(V,'setId',2,51);add(1,2)
widget('단축키',size=20)
widget('켬 버튼은 아이폰에 등록한 키에 맞춰 하나만 누르세요.',size=14)
widget('핫스팟 켬     F8',B,10)
widget('핫스팟 켬     Ctrl + Shift + 1',B,1)
widget('핫스팟 끔     Ctrl + Shift + 2',B,2)
widget('O+ Connect     Ctrl + Shift + 3',B,3)
widget('키보드 종료',B,5)
widget('블루투스 설정',B,6)
widget('처음 설정하는 법',size=23)
def guide(title,body):
 widget(title,size=17,color=0xff00796b)
 widget(body,size=15)
guide('01   아이폰에서 단축어 만들기','단축어 앱에서 +를 누르고 ‘개인용 핫스팟 설정’을 찾으세요. 켬과 끔을 각각 다른 단축어로 저장하고 직접 실행해 확인하세요. O+ Connect의 ‘핫스팟 연결’은 필요할 때만 별도로 만드세요.')
guide('02   전체 키보드 접근 켜기','아이폰 설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근을 켜세요. 파란 테두리가 거슬리면 모양에서 자동 가리기 시간을 짧게 설정하세요.')
guide('03   패드를 키보드로 연결하기','두 기기를 블루투스로 페어링하세요. 위에서 키보드 시작을 누르고 주변 기기를 허용한 뒤 다시 시작을 누르세요. 목록에서 아이폰을 선택하고 연결될 때까지 이 앱을 열어 두세요.')
guide('04   아이폰에 키 등록하기','전체 키보드 접근 → 명령 → 단축어에서 저장한 명령을 선택하세요. 키 입력을 기다리는 화면에서 패드의 해당 버튼을 한 번 누르고 아이폰에서 완료를 누르세요. 이미 등록했다면 건너뛰세요.')
guide('05   연결하고 사용하기','처음에는 아이폰 잠금을 풀고 홈 화면에서 켬을 시험하세요. 패드의 Wi-Fi 목록에서 아이폰을 선택하고 암호를 입력하세요. 전송 안내는 아이폰이 단축어를 실행했다는 확인이 아닙니다.')
guide('다시 연결할 때','빠른 설정의 PadLink 키보드 타일로 앱을 열 수 있습니다. 앱을 벗어나 연결이 끊기면 키보드를 다시 시작하세요. 입력이 불편할 때는 키보드 종료를 누르세요.')
one(A,'setContentView',15,0,V);emit(14)
begin(H,'devices',catch=('start','end','fail'))
label('start');num(0,51);call(A,'findViewById',[15,0],V,['I'],1);cast(1,LL);call(G,'removeAllViews',[1]);adapter(3)
call(BA,'getBondedDevices',[3],SET,[],4);call(SET,'iterator',[4],IT,[],8,114);note(15,'키보드 등록됨 · 아래에서 아이폰을 선택하세요.')
call(IT,'hasNext',[8],'Z',[],9,114);branch(56,9,'no')
label('loop');call(IT,'next',[8],OBJ,[],7,114);cast(7,BD);call(BD,'getName',[7],S,[],3);branch(57,3,'name');call(BD,'getAddress',[7],S,[],3);label('name')
widget(None,B,9);one(V,'setTag',2,7,OBJ)
call(IT,'hasNext',[8],'Z',[],9,114);branch(57,9,'loop');label('end');emit(14)
label('fail');emit(13);stop(15,'목록을 불러오지 못했습니다. 주변 기기 권한을 확인하세요.')
label('no');stop(15,'페어링된 기기가 없습니다. 블루투스 설정에서 아이폰을 연결하세요.')
begin(H,'onServiceConnected','I',BP,catch=('start','end','fail'))
label('start');cast(15,HD);data('proxy',15,13,True)
desc=bytes.fromhex('05 01 09 06 a1 01 85 01 05 07 19 e0 29 e7 15 00 25 01 75 01 95 08 81 02 95 01 75 08 81 01 95 06 75 08 15 00 25 65 05 07 19 00 29 65 81 00 c0')
arr(4,len(desc),5)
for j,x in enumerate(desc):put(4,j,x)
string(4+1,'PadLink');string(6,'Shortcut keypad');string(7,'PadLink');num(8,64);emit(0x4907)
emit(34+4*256,('t',typ(SD)));emit(0x0676,('m',met(SD,'<init>','V',S,S,S,'B','[B')),4);emit(0x4307)
new(5,K);owner(13,5,True);num(6,0);call(C,'getMainExecutor',[13],EXEC,[],7)
emit(0xf007);emit(0x3107);num(2,0);num(3,0);emit(0x7407)
emit(0x0674,('m',met(HD,'registerApp','Z',SD,QS,QS,EXEC,CB)),0);emit(0x080a)
branch(56,8,'blocked');label('end');emit(14)
label('fail');emit(13);label('blocked');stop(13,'HID 등록 실패 · 다른 키보드 앱을 종료하고 키보드 종료 후 재시도하세요.')
begin(H,'onServiceDisconnected','I');num(0,0);data('proxy',0,14,True);stop(14,'키보드 서비스 연결이 해제됐습니다.')
begin(K,'onAppStatusChanged',BD,'Z')
owner(0,13);branch(56,15,'off');call(H,'devices',[0]);emit(14)
label('off');stop(0,'키보드 등록 해제됨 · 다시 시작하려면 키보드 종료 후 시작하세요.')
begin(K,'onConnectionStateChanged',BD,'I')
owner(0,13);num(1,2);branch(51,31,'next');stop(0,'HID 연결됨 · 아이폰에서 명령을 열고 키를 보내세요.')
label('next');branch(57,15,'done');stop(0,'HID 연결 해제됨 · 아이폰을 다시 선택하세요.')
label('done');emit(14)
begin(H,'closeKeys',catch=('start','end','fail'))
data('proxy',0,15);num(1,0);data('proxy',1,15,True);data('target',1,15,True)
branch(56,0,'end');label('start');call(HD,'unregisterApp',[0],'Z');adapter(2);num(3,19);call(BA,'closeProfileProxy',[2,3,0],args=['I',BP]);label('end');emit(14);label('fail');emit(13);emit(14)
begin(H,'onStop');call(H,'closeKeys',[15]);call(A,'onStop',[15],op=111);emit(14)
begin(H,'onClick',V,catch=('start','end','fail'))
label('start');call(V,'getId',[15],'I',[],0);data('proxy',1,14)
def test(j):num(2,j);branch(51,32,j)
test(6);string(3,'android.settings.BLUETOOTH_SETTINGS');new(4,I,[3],[S]);call(A,'startActivity',[14,4],args=[I]);emit(14);label(6)
test(5);call(H,'closeKeys',[14]);stop(14,'키보드 종료됨');label(5)
test(4);string(2,'android.permission.BLUETOOTH_CONNECT');call(C,'checkSelfPermission',[14,2],'I',[S],3);branch(56,3,'ready')
note(14,'주변 기기를 허용하고 시작을 다시 누르세요.');num(4,1);emit(0x4523,('t',typ('['+S)));num(6,0);emit(0x024d,0x0605);call(A,'requestPermissions',[14,5,4],args=['['+S,'I']);emit(14)
label('ready');branch(56,1,'init');call(H,'devices',[14]);emit(14)
label('init');adapter(3);branch(56,3,'bad');call(BA,'isEnabled',[3],'Z',[],4);branch(56,4,'bad')
num(4,19);call(BA,'getProfileProxy',[3,14,14,4],'Z',[C,SL,'I'],5);branch(56,5,'bad');stop(14,'HID 서비스 대기 중 · 계속 멈추면 기기 지원 여부를 확인하세요.')
label(4);branch(56,1,'first')
test(9);call(V,'getTag',[15],OBJ,[],3);cast(3,BD);data('target',3,14,True);call(HD,'getConnectionState',[1,3],'I',[BD],4);num(5,2);branch(50,84,'already')
call(HD,'connect',[1,3],'Z',[BD],4);branch(56,4,'refused');stop(14,'키보드 연결 요청됨 · 아이폰의 블루투스 화면을 확인하세요.')
label('already');stop(14,'선택한 기기에 키보드가 연결돼 있습니다.')
label(9);data('target',3,14);branch(56,3,'first');call(HD,'getConnectionState',[1,3],'I',[BD],4);num(5,2);branch(51,84,'refused')
def delay(ms):
 emit(0x0c16,ms);call(L('android/os/SystemClock'),'sleep',[12,13],args=['J'],op=113)
def report(r,out):
 call(HD,'sendReport',[1,3,5,r],'Z',[BD,'I','[B'],out)
arr(4,8,5);arr(8,8,5);num(5,1)
num(2,10);branch(50,32,'f8')
put(4,0,3);report(4,9);branch(56,9,'clear');delay(40)
num(6,2);emit(0x07d8,29*256);emit(0x074f,0x0604)
report(4,9);delay(85);put(4,2,0);report(4,11);delay(35);go('clear')
label('f8');put(4,2,65);report(4,9);delay(100);go('clear')
label('clear');report(8,11);branch(56,11,'release');branch(56,9,'sendfail')
stop(14,'단축키를 보냈습니다. 아이폰에서 실행 결과를 확인하세요.')
label('sendfail');stop(14,'HID 키 전송 요청이 거부됐습니다. 키보드를 종료하고 다시 시작하세요.')
label('release');call(HD,'sendReport',[1,3,5,8],'Z',[BD,'I','[B']);stop(14,'키 해제 재시도 · 입력이 이상하면 키보드를 종료하세요.')
label('first');stop(14,'키보드를 시작하고 목록에서 아이폰을 선택하세요.')
label('bad');stop(14,'블루투스가 꺼져 있거나 기기가 HID 장치 모드를 지원하지 않습니다.')
label('refused');stop(14,'HID 연결이 안 됐습니다. 아이폰에서 패드 연결을 확인하세요.')
label('end');label('fail');emit(13);stop(14,'요청 실패 · 주변 기기 권한과 블루투스 상태를 확인하세요.')
def lp(b):return i(len(b))+b
def digest(parts):
 chunks=[h.sha256(b'\xa5'+lp(p)).digest() for p in parts]
 return h.sha256(b'\x5a'+i(len(chunks))+join(chunks)).digest()
def apk():
 from cryptography.hazmat.primitives.asymmetric import rsa,padding
 from cryptography.hazmat.primitives import hashes,serialization as ser
 from cryptography import x509
 import datetime as dt
 k=Path('private.pem')
 if not k.exists():
  key=rsa.generate_private_key(65537,2048);k.write_bytes(key.private_bytes(ser.Encoding.PEM,ser.PrivateFormat.PKCS8,ser.NoEncryption()));k.chmod(0o600)
 key=ser.load_pem_private_key(k.read_bytes(),None);name=x509.Name([x509.NameAttribute(x509.NameOID.COMMON_NAME,'PadLink local')])
 cert=x509.CertificateBuilder().issuer_name(name).subject_name(name).serial_number(1).not_valid_before(dt.datetime(2024,1,1)).not_valid_after(dt.datetime(2055,1,1)).public_key(key.public_key()).sign(key,hashes.SHA256())
 f=io.BytesIO()
 with zipfile.ZipFile(f,'w',8) as z:
  z.writestr('AndroidManifest.xml',xml());z.writestr('classes.dex',dex(classes))
 b=f.getvalue();o=int.from_bytes(b[-6:-2],'little');parts=[b[:o],b[o:-22],b[-22:]]
 algo=i(0x103);sd=lp(lp(algo+lp(digest(parts))))+lp(lp(cert.public_bytes(ser.Encoding.DER)))+lp(b'')
 sig=key.sign(sd,padding.PKCS1v15(),hashes.SHA256())
 signer=lp(sd)+lp(lp(algo+lp(sig)))+lp(key.public_key().public_bytes(ser.Encoding.DER,ser.PublicFormat.SubjectPublicKeyInfo))
 pair=i(0x7109871a)+lp(lp(signer));p=pack('Q',len(pair))+pair;sz=pack('Q',len(p)+24);block=sz+p+sz+b'APK Sig Block 42'
 Path('PadLink-0.4.5.apk').write_bytes(parts[0]+block+parts[1]+parts[2][:16]+i(o+len(block))+parts[2][-2:])
if __name__=='__main__':apk()
