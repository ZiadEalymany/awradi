"""Bundle only full, exact matching recitations; never substitute a longer prayer."""
import json, pathlib, urllib.request, unicodedata, subprocess, re, shutil
ROOT=pathlib.Path("android/app/src/main/res/raw")
ROOT.mkdir(parents=True,exist_ok=True)
WORDS=["أستغفر الله العظيم","اللهم صل وسلم على نبينا محمد","سبحان الله وبحمده","الحمد لله","لا إله إلا الله","الله أكبر","لا حول ولا قوة إلا بالله"]
def norm(s):
    s=''.join(c for c in unicodedata.normalize('NFKD',s) if not unicodedata.category(c).startswith('M'))
    return re.sub(r'[^\w]','',s.replace('ٱ','ا'))
def walk(x):
    if isinstance(x,dict):
        yield x
        for v in x.values(): yield from walk(v)
    elif isinstance(x,list):
        for v in x: yield from walk(v)
def fetch(url):
    with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'Awradi Android build/1.1.1'}),timeout=30) as r: return r.read()
def valid(p):
    return subprocess.run(['ffprobe','-v','error','-select_streams','a:0','-show_entries','stream=codec_name','-of','csv=p=0',str(p)],capture_output=True,text=True).stdout.strip()=='mp3'
if not shutil.which('ffprobe'):
    raise SystemExit('ffprobe is required; refusing to create an APK without audio validation')
found={}
try:
    data=json.loads(fetch('https://opendua.org/v0.0.4/catalogue.json'))
    for step in walk(data):
        items=step.get('items',[])
        if not isinstance(items,list) or len(items)!=1 or not isinstance(items[0],dict): continue
        dua=items[0].get('dua',{})
        if not isinstance(dua,dict): continue
        ar=dua.get('arabic','')
        for i,w in enumerate(WORDS):
            if norm(ar)!=norm(w): continue
            for rec in step.get('recordings',[]):
                url=rec.get('url','')
                if rec.get('reciterId')=='reciter-0001' and re.fullmatch(r'https://audio\.opendua\.org/hisn/v0\.0\.2/[A-Za-z0-9_-]+\.mp3',url):
                    found.setdefault(i,url)
except Exception as e:
    print('::warning::OpenDua catalogue unavailable: '+str(e))
for i,w in enumerate(WORDS):
    p=ROOT/('dhikr_%d.mp3'%i)
    if i in found:
        try:
            p.write_bytes(fetch(found[i]))
            if not valid(p): raise ValueError('Invalid MP3')
            print('Bundled',i,w,found[i])
        except Exception as e:
            p.unlink(missing_ok=True)
            print('::warning::Audio download failed: '+str(e))
    else:
        print('::warning::No verified exact recording for '+w)
# Preserve attribution inside the APK.
required = set(range(1,7))
actual = {i for i in range(7) if (ROOT/('dhikr_%d.mp3'%i)).exists()}
print('Recorded audio available:',len(actual),'/ 7')
if not required <= actual:
    raise SystemExit('Required recorded audio missing: '+str(sorted(required-actual)))

