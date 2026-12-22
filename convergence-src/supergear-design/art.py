from PIL import Image, ImageDraw, ImageFont
import os
OUT='/tmp/claude-1000/s/403244371587/scratchpad/supergear'
TEX=os.path.join(OUT,'textures'); os.makedirs(TEX+'/item',exist_ok=True); os.makedirs(TEX+'/models/armor',exist_ok=True)
P={'.':(0,0,0,0),
 'k':(22,14,26,255),   # outline
 'd':(44,32,54,255),   # void-black base (netherite / void metal)
 'm':(72,56,88,255),   # void mid
 't':(24,94,96,255),   # cursium/aeternium teal dark
 'T':(46,156,146,255), # teal
 'L':(146,228,206,255),# teal light / iesnium
 'g':(146,84,22,255),  # ignitium gold dark
 'G':(230,168,46,255), # gold
 'Y':(255,226,122,255),# gold light
 'r':(120,24,22,255),  # crimson
 'R':(226,84,30,255),  # ember
 'p':(118,50,170,255), # source violet
 'P':(196,98,228,255), # magenta
 'w':(246,240,255,255),# highlight
 's':(60,44,30,255),   # grip leather
}
def grid(rows):
    assert len(rows)==16,len(rows)
    im=Image.new('RGBA',(16,16))
    for y,r in enumerate(rows):
        assert len(r)==16,(y,r,len(r))
        for x,c in enumerate(r): im.putpixel((x,y),P[c])
    return im
ICONS={
'convergence_helmet':[
"................",
".k............k.",
".kGk........kGk.",
"..kGk.kkkk.kGk..",
"..kgGkmTTmkGgk..",
"...kgmTLLTmgk...",
"..kdmTTwPTTmdk..",
"..kdTTTPpTTTdk..",
".kdGGGGYYGGGGdk.",
".kdkkkkPPkkkkdk.",
".kdkRRkPPkRRkdk.",
".kdkkkkPPkkkkdk.",
".kmdTk.kk.kTdmk.",
".kmdTk....kTdmk.",
"..kGGk....kGGk..",
"...kk......kk...",],
'convergence_chestplate':[
"................",
".kkkk......kkkk.",
"kGGTk.kkkk.kTGGk",
"kGTTdkdPPdkdTTGk",
"kgTdmdmPPmdmdTgk",
".kkdmTTwPTTmdkk.",
"...kdTTPpTTdk...",
"...kGGGYYGGGk...",
"...kdmTLLTmdk...",
"...kdmTTTTmdk...",
"...kGgkRRkgGk...",
"...kdmTTTTmdk...",
"...kdmmTTmmdk...",
"...kgGGGGGGgk...",
"....kkkkkkkk....",
"................",],
'convergence_leggings':[
"................",
"..kkkkkkkkkkkk..",
"..kGGGGPPGGGGk..",
"..kgdmTPpTmdgk..",
"..kdmTTkkTTmdk..",
"..kdTLTk.kTLTdk.",
"..kdTTTk..kTTdk.",
"..kGdmk...kmdGk.",
"..kGdmk...kmdGk.",
"..kdTTk...kTTdk.",
"..kdLTk...kTLdk.",
"..kRTTk...kTTRk.",
"..kdmmk...kmmdk.",
"..kgGGk...kGGgk.",
"..kkkkk...kkkkk.",
"................",],
'convergence_boots':[
"................",
"................",
"................",
"..kkkk....kkkk..",
"..kGYk....kYGk..",
"..kdTk....kTdk..",
"..kdTk....kTdk..",
"..kGGk....kGGk..",
"..kdmk....kmdk..",
".kdmTk....kTmdk.",
".kdTTk....kTTdk.",
"kRdTLk....kLTdRk",
"kdmTTk....kTTmdk",
"kGGGGk....kGGGGk",
"kkkkkk....kkkkkk",
"................",],
'convergence_edge':[
".............kkk",
"............kwLk",
"...........kwLTk",
"..........kwLTk.",
".........kwLTk..",
"........kwLTk...",
".......kwLTk....",
"......kwPTk.....",
".kk..kwPpk......",
".kGkkwPpk.......",
"..kGkPpk........",
"...kGgk.........",
"..ksk Gk........".replace(' ','k'),
".kskk.kGk.......",
"kRk....kk.......",
"kk..............",],
'convergence_scepter':[
"..........kkkk..",
".........kTkkTk.",
"........kTkPPkTk",
"........kkPwPPkk",
"........kTPPPpTk",
".........kTkpkTk",
"........kGkkkk..",
".......kGgk.....",
"......kdk.......",
".....kmk........",
"....kGk.........",
"...kdk..........",
"..kmk...........",
".kGk............",
"kRk.............",
"kk..............",],
'convergence_codex':[
"................",
"..kkkkkkkkkkk...",
".kGGGGGGGGGGGk..",
".kGdddddddddGkk.",
".kgdmmmTmmmdgkwk",
".kgdmmTLTmmdgkwk",
".kgdmTPwPTmdgkwk",
".kgdTLwPpLTdgGGk",
".kgdmTPpPTmdgkwk",
".kgdmmTLTmmdgkwk",
".kgdmmmTmmmdgkwk",
".kGdddddddddGkwk",
".kGGGGGGGGGGGkwk",
"..kkkkkkkkkkkkwk",
"...kwwwwwwwwwwkk",
"....kkkkkkkkkkk.",],
'convergent_alloy':[
"................",
"................",
"................",
"................",
"........kkkk....",
"......kkLTGYkk..",
"....kkLwLTGGYGk.",
"..kkTLLTTPGGGYGk",
".kTLLTTTPpGGGGgk",
".kTTTTTPpGGGGgk.",
".ktTTTTPGGGggk..",
"..kkttTPgggkk...",
"....kkkkkkk.....",
"................",
"................",
"................",],
}
for n,rows in ICONS.items(): grid(rows).save(f'{TEX}/item/{n}.png')

# ---------------- worn armor (64x32, vanilla humanoid layout) ----------------
def put(im,x0,y0,rows):
    for y,r in enumerate(rows):
        for x,c in enumerate(r):
            if c!=' ': im.putpixel((x0+x,y0+y),P[c])
L1=Image.new('RGBA',(64,32)); L2=Image.new('RGBA',(64,32))
# helmet: head box at (0,0) 8x8x8
put(L1,8,0,["dmmGGmmd","mTTGGTTm","mTdPPdTm","GGPwPPGG","GGPpPPGG","mTdPPdTm","mTTGGTTm","dmmGGmmd"])  # top
put(L1,16,0,["dddddddd"]*8)                                           # bottom (unseen)
put(L1,8,8,["GGGYYGGG","dTTPPTTd","dkkdPkkd","dRkTTkRd","ddtTTtdd","tdd..ddt","tgd..dgt","tG....Gt"])  # front
for x0 in (0,16):                                                     # sides
    put(L1,x0,8,["GGGGGGGG","dTTTTTTd","dmTLLTmd","dmTTTTmd","ddmmmmdd","tddddddt","tgddddgt","tGGGGGGt"])
put(L1,24,8,["GGGGGGGG","dmmTTmmd","dmTLLTmd","dmmTTmmd","ddmTTmdd","tddTTddt","tgdPPdgt","tGGGGGGt"])  # back
# hat overlay: gold crest + horn tips at the top front corners
put(L1,40,8,["Y.YYYY.Y","G......G","........","........","........","........","........","........"])
put(L1,32,8,["G.......","g.......","........","........","........","........","........","........"])
put(L1,48,8,[".......G",".......g","........","........","........","........","........","........"])
# chest: body box at (16,16) 8x12x4
put(L1,20,16,["GGGGGGGG","dTTPPTTd","dTTPPTTd","GGGGGGGG"]) # top
put(L1,20,20,["GGddddGG","gTTddTTg","dTLTTLTd","ddTPPTdd","dTTPwTTd","ddTTTTdd","GGGYYGGG","dmTTTTmd","dmTRRTmd","dmTTTTmd","ddmmmmdd","gGGGGGGg"])  # front
put(L1,32,20,["GGddddGG","gTdmmdTg","dTdTTdTd","dddTTddd","dmdTTdmd","dddTTddd","GGGGGGGG","dmdTTdmd","dmdLLdmd","dmdTTdmd","ddmTTmdd","gGGGGGGg"])  # back
for x0 in (16,28):
    put(L1,x0,20,["GGGG","gTTg","dTTd","dmmd","dTTd","dmmd","GGGG","dmmd","dTTd","dmmd","dmmd","gGGg"])
# arms at (40,16) 4x12x4
put(L1,44,16,["GGGG","GTTG","GTTG","GGGG"]); put(L1,48,16,["dddd"]*4)
for x0,face in ((40,'out'),(44,'f'),(48,'in'),(52,'b')):
    pad=["GGGG","YTTG","GTLG","gGGg"] if face!='in' else ["dddd","dmmd","dmmd","dddd"]
    put(L1,x0,20,pad+["dmmd","dTTd","dmmd","dTTd","dmmd","dmmd","GRRG" if face=='out' else "gGGg","GGGG"])
# boots: lower part of leg box at (0,16) 4x12x4 (rows 26..31)
put(L1,8,16,["....","....","....","kkkk"])  # bottom = sole
for x0,face in ((0,'out'),(4,'f'),(8,'in'),(12,'b')):
    put(L1,x0,26,["GGGG","dTTd","dTLd" if face=='f' else "dTTd","dmmd","RddR" if face=='out' else "dddd","kkkk"])
# leggings layer 2: waist on body box rows 28..31, legs box 0..9
put(L2,20,28,["GGGPPGGG","gGGPpGGg","dmmmmmmd","dTTddTTd"])
put(L2,32,28,["GGGGGGGG","gGGGGGGg","dmmmmmmd","dTTddTTd"])
for x0 in (16,28): put(L2,x0,28,["GGGG","gGGg","dmmd","dTTd"])
put(L2,4,16,["dddd"]*4)
for x0,face in ((0,'out'),(4,'f'),(8,'in'),(12,'b')):
    if face=='f':  col=["dmmd","dTTd","dmmd","dTTd","GTLG","YLwG","GTTG","dmmd","dTTd","dmmd"]
    elif face=='out': col=["Gmmd","GTTd","Gmmd","GTTd","GTTd","GTLd","GTTd","Gmmd","RTTd","Gmmd"]
    elif face=='in': col=["dmmd","dmmd","dmmd","dmmd","dmmd","dmmd","dmmd","dmmd","dmmd","dmmd"]
    else: col=["dmmd","dmmd","dTTd","dmmd","gGGg","dTTd","dmmd","dmmd","dmmd","dmmd"]
    put(L2,x0,20,col)
L1.save(f'{TEX}/models/armor/convergence_layer_1.png'); L2.save(f'{TEX}/models/armor/convergence_layer_2.png')

# ---------------- preview ----------------
def face(tex,x,y,w,h,flip=False):
    f=tex.crop((x,y,x+w,y+h)); return f.transpose(Image.FLIP_LEFT_RIGHT) if flip else f
SK=(150,150,158,255); SH=(70,74,90,255); PN=(52,56,70,255)
def mannequin():
    b=Image.new('RGBA',(64,32))
    d=ImageDraw.Draw(b)
    d.rectangle((0,0,31,15),fill=SK); d.rectangle((16,16,39,31),fill=SH); d.rectangle((40,16,55,31),fill=SK); d.rectangle((0,16,15,31),fill=PN)
    d.rectangle((9,11,10,11),fill=(30,30,40,255)); d.rectangle((13,11,14,11),fill=(30,30,40,255))
    return b
def figure(texs,back=False):
    # 16 wide x 32 tall orthographic figure (4px arms each side)
    img=Image.new('RGBA',(16,32))
    for t in texs:
        if not back:
            parts=[((8,8,8,8),(4,0),False),((20,20,8,12),(4,8),False),((44,20,4,12),(0,8),False),((44,20,4,12),(12,8),True),((4,20,4,12),(4,20),False),((4,20,4,12),(8,20),True)]
        else:
            parts=[((24,8,8,8),(4,0),False),((32,20,8,12),(4,8),False),((52,20,4,12),(12,8),False),((52,20,4,12),(0,8),True),((12,20,4,12),(8,20),False),((12,20,4,12),(4,20),True)]
        for (x,y,w,h),pos,fl in parts:
            img.alpha_composite(face(t,x,y,w,h,fl),pos)
        if not back:  # hat overlay front
            img.alpha_composite(face(t,40,8,8,8),(4,0))
        else:
            img.alpha_composite(face(t,56,8,8,8),(4,0))
    return img
font=ImageFont.load_default()
try: font=ImageFont.truetype('/usr/share/fonts/TTF/DejaVuSans.ttf',15); small=ImageFont.truetype('/usr/share/fonts/TTF/DejaVuSans.ttf',12)
except Exception: small=font
names=[('convergence_helmet','Helm of Convergence'),('convergence_chestplate','Aegis of Convergence'),('convergence_leggings','Greaves of Convergence'),('convergence_boots','Treads of Convergence'),
       ('convergence_edge','Convergence Edge'),('convergence_scepter','Scepter of the Nine Paths'),('convergence_codex','Codex of Convergence'),('convergent_alloy','Convergent Alloy (ingot)')]
S=8; cell=16*S; pad=44
W=4*(cell+pad)+pad + 2*(16*12+pad) + pad
H=60+2*(cell+50)+ 200
sheet=Image.new('RGBA',(W,max(H,32*12+140)),(38,36,44,255)); d=ImageDraw.Draw(sheet)
d.text((pad,14),'Convergence super gear - preview (16x16 icons x8, worn armor front/back x12)',fill=(240,230,200),font=font)
for i,(n,label) in enumerate(names):
    im=Image.open(f'{TEX}/item/{n}.png').resize((cell,cell),Image.NEAREST)
    x=pad+(i%4)*(cell+pad); y=50+(i//4)*(cell+50)
    d.rectangle((x-2,y-2,x+cell+1,y+cell+1),fill=(58,56,66,255))
    sheet.alpha_composite(im,(x,y)); d.text((x,y+cell+6),label,fill=(230,230,230),font=small)
    d.text((x,y+cell+22),n+'.png',fill=(150,150,160),font=small)
A=12; ax=pad+4*(cell+pad)+pad
man=mannequin()
for j,back in enumerate((False,True)):
    fig=figure([man,L2,L1],back).resize((16*A,32*A),Image.NEAREST)
    x=ax+j*(16*A+pad); sheet.alpha_composite(fig,(x,50)); d.text((x,50+32*A+6),'back' if back else 'front',fill=(230,230,230),font=small)
# raw layers
y0=50+2*(cell+50)+10
for k,(t,lab) in enumerate(((L1,'convergence_layer_1.png (64x32)'),(L2,'convergence_layer_2.png (64x32)'))):
    bg=Image.new('RGBA',(64,32),(58,56,66,255)); bg.alpha_composite(t)
    x=pad+k*(64*4+pad*2); sheet.alpha_composite(bg.resize((64*4,32*4),Image.NEAREST),(x,y0)); d.text((x,y0+130),lab,fill=(180,180,190),font=small)
sheet=sheet.crop((0,0,W,max(y0+150,50+32*A+30)))
sheet.save(os.path.join(OUT,'preview.png'))
print(sheet.size)
