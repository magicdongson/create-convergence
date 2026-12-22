import zipfile,json,struct,sys,re
z=zipfile.ZipFile(sys.argv[1]); names=set(z.namelist())
def dims(p):
    b=z.read(p); return struct.unpack('>II',b[16:24])
def load(p):
    try: return json.loads(z.read(p).decode('utf-8-sig'))
    except Exception: return None
bad=[]
for n in sorted(names):
    m=re.match(r'assets/minecraft/optifine/cem/([a-z0-9_]+)\.jem$',n)
    if not m: continue
    j=load(n)
    if not j or 'textureSize' not in j: continue
    ts=j['textureSize']; ent=m.group(1)
    tex=j.get('texture')
    cands=[]
    if tex:
        t=tex if tex.endswith('.png') else tex+'.png'
        t=t.replace('minecraft:','')
        cands=['assets/minecraft/'+t if not t.startswith('assets') else t, 'assets/minecraft/textures/'+t.split('textures/')[-1]]
    base=re.sub(r'_(baby|head|saddle|armor|outer|inner|collar|decor)$','',ent)
    cands+= [f'assets/minecraft/textures/entity/{ent}.png', f'assets/minecraft/textures/entity/{base}/{base}.png', f'assets/minecraft/textures/entity/{base}/{ent}.png', f'assets/minecraft/textures/entity/{base}.png']
    hit=next((c for c in cands if c in names),None)
    if not hit: continue
    w,h=dims(hit)
    if abs(w/h - ts[0]/ts[1])>0.01: bad.append(f'{ent}: jem {ts} vs {hit.split("textures/")[1]} {w}x{h}')
print('\n'.join(bad) or 'no mismatches'); print(len(bad),'mismatched')
