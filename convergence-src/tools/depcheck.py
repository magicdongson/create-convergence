import zipfile,io,os,re,sys,tomllib
def mods_in(z,out,src):
    for n in z.namelist():
        if n.startswith('META-INF/jarjar/') and n.endswith('.jar'):
            try: mods_in(zipfile.ZipFile(io.BytesIO(z.read(n))),out,src+'>'+n.split('/')[-1])
            except Exception: pass
    for t in ('META-INF/neoforge.mods.toml','META-INF/mods.toml'):
        if t in z.namelist():
            try: d=tomllib.loads(z.read(t).decode('utf-8','replace'))
            except Exception as e: print('TOMLERR',src,e); return
            for m in d.get('mods',[]): out.setdefault(m['modId'],[]).append((src,d))
            return
    if 'fabric.mod.json' in z.namelist():
        import json
        try: out.setdefault(json.loads(z.read('fabric.mod.json'),strict=False)['id'],[]).append((src,{}))
        except Exception: pass
have={'minecraft':1,'neoforge':1,'java':1}
dirs=sys.argv[1:]
allm={}
for d in dirs:
    for f in os.listdir(d):
        if f.endswith('.jar'):
            try: mods_in(zipfile.ZipFile(os.path.join(d,f)),allm,f)
            except Exception as e: print('BAD',f,e)
new=set(os.listdir(dirs[-1]))
for mid,lst in allm.items():
    src,d=lst[0]
    if src.split('>')[0] not in new: continue
    for dep in d.get('dependencies',{}).get(mid,[]):
        req=dep.get('type',('required' if dep.get('mandatory') else 'optional'))
        if req=='required' and dep['modId'] not in allm and dep['modId'] not in have:
            print('MISSING',mid,'needs',dep['modId'],dep.get('versionRange'))
        elif req=='incompatible' and dep['modId'] in allm:
            print('INCOMPAT',mid,'vs',dep['modId'])
    print('mod',mid,'from',src)
