from PIL import Image
import sys
im=Image.new('RGBA',(256,256),(0,0,0,0)); P=im.load()
def h(s): s=s.lstrip('#'); return (int(s[0:2],16),int(s[2:4],16),int(s[4:6],16),255)
OUT=h('1f160c');DK=h('4a3720');BD=h('6e5230');B=h('8f7145');BL=h('b09560');HI=h('d0b883')
PAN=h('2b221a');WELL=h('17110c');WL=h('54432f');SL=h('221a13')
def px(x,y,c): P[x,y]=c
def rect(x,y,w,h_,c):
    for j in range(h_):
        for i in range(w): px(x+i,y+j,c)
def frame(x,y,w,hh,top,bot,left,right,fill,out=OUT):
    rect(x,y,w,hh,out); rect(x+1,y+1,w-2,hh-2,fill)
    rect(x+1,y+1,w-2,1,top); rect(x+1,y+1,1,hh-2,left)
    rect(x+1,y+hh-2,w-2,1,bot); rect(x+w-2,y+1,1,hh-2,right)
# frame 9-slice 16x16 border 5: outline, bevel, body, inner dark
frame(0,0,16,16,BL,BD,HI,BD,B)
rect(2,2,12,12,B)
rect(4,4,8,8,DK)  # inner groove corner
rect(4,4,8,8,B); rect(4,4,8,1,BD); rect(4,4,1,8,BD)  # inner shadow lines
rect(5,5,6,6,B)
# rivets in corners
for cx,cy in((2,2),(12,2),(2,12),(12,12)): pass
def rivet(x,y):
    px(x,y,HI);px(x+1,y,BL);px(x,y+1,BL);px(x+1,y+1,BD);px(x+2,y,BD);px(x,y+2,BD)
    px(x+2,y+1,DK);px(x+1,y+2,DK);px(x+2,y+2,DK)
# corners 5x5: put rivet at (1..) is within bevel; use (1,1)? place at 2,2 size 2
for (x,y) in((2,2),(11,2),(2,11),(11,11)):
    px(x,y,HI);px(x+1,y,BD);px(x,y+1,BD);px(x+1,y+1,DK)
# inner rim for edges (row 4 / col 4 and 11)
# panel well 9-slice (16,0) border 2
frame(16,0,16,16,OUT,WL,OUT,WL,PAN)
rect(17,1,14,1,OUT);rect(17,1,1,14,OUT)
rect(18,2,12,12,PAN)
rect(17,14,14,1,WL);rect(30,1,1,14,WL)
# slot 18x18 at (32,0)
rect(32,0,18,18,WL); rect(32,0,17,17,OUT); rect(33,1,16,16,SL)
rect(33,1,16,1,h('120d09')); rect(33,1,1,16,h('120d09'))
# slot hover ring 18x18 (50,0): translucent
for i in range(18):
    for j in range(18):
        edge=i in(0,17) or j in(0,17)
        if edge: px(50+i,j,(224,196,128,230))
        elif i in(1,16) or j in(1,16): px(50+i,j,(224,196,128,110))
        else: px(50+i,j,(255,240,200,64))
# search inset 9-slice (0,16) 16x16 border 2
frame(0,16,16,16,OUT,WL,OUT,WL,WELL)
rect(2,18,12,12,WELL); rect(1,17,14,1,OUT)
# scroll track (16,16) 12x16 border 2
frame(16,16,12,16,OUT,WL,OUT,WL,h('1d1610'))
def thumb(x,y,top,body,bot):
    w,hh=10,15
    rect(x,y,w,hh,OUT); rect(x+1,y+1,w-2,hh-2,body)
    rect(x+1,y+1,w-2,1,top); rect(x+1,y+1,1,hh-2,top); rect(x+1,y+hh-2,w-2,1,bot); rect(x+w-2,y+1,1,hh-2,bot)
    for k in range(3): rect(x+2,y+5+k*2,6,1,bot)
    for k in range(3): rect(x+2,y+4+k*2,6,1,top) if False else None
    for k in range(3): rect(x+2,y+6+k*2-1,6,1,bot if k%2==0 else bot)
thumb(32,18,HI,B,BD); thumb(42,18,h('e6d2a0'),BL,B)
thumb(52,18,h('5a4a38'),h('3c3126'),h('2c231b'))
# buttons 12x12 at y=40: normal, hover, pressed, disabled
def button(x,top,body,bot,out=OUT):
    frame(x,40,12,12,top,bot,top,bot,body,out)
    px(x,40,(0,0,0,0));px(x+11,40,(0,0,0,0));px(x,51,(0,0,0,0));px(x+11,51,(0,0,0,0))
button(0,HI,B,BD); button(12,h('e6d2a0'),BL,B); button(24,BD,BD,B)
button(36,h('5a4a38'),h('3c3126'),h('2c231b'),h('1a130d'))

G=h('2a1c0c')
def icon(x,y,rows,c=G):
    for j,r in enumerate(rows):
        for i,ch in enumerate(r):
            if ch=='#': px(x+i,y+j,c)
icon(0,52,[".#..#...",".#..#...","########",".#..#...",".#..#...","########",".#..#...",".#..#..."])
icon(8,52,["...##...","..#..#..","..#..#..",".#....#.",".######.",".#....#.","#......#","#......#"])
icon(16,52,["..####..",".#....#.","#..##..#","#.#..#.#","#.#.##.#","#..#...#",".#.###..","..####.."])
icon(24,52,["...##...","...##...","...##...",".######.","..####..","...##...","#......#","########"])
icon(32,52,["#......#","##....##",".##..##.","..####..","..####..",".##..##.","##....##","#......#"])
icon(40,52,["..#..","..#..","#####",".###.","..#.."][:0] or [])
# tidy, store matching, restock, linked, not linked
icon(80,52,["######..","######..","........","####....","####....","........","##......","##......"])
icon(88,52,["...##...","..####..",".######.","...##...","...##...","#......#","#......#","########"])
icon(96,52,["...##...","...##...",".######.","..####..","...##...","#......#","#......#","########"])
icon(104,52,["........",".###....","#...#...","#..####.","#..##..#",".####..#","....###.","........"][:8])
icon(112,52,[".......#",".###..#.","#...##..","#..####.","#.###..#",".###...#",".#..###.","#......."])
icon(120,52,["...##...","..####..",".######.","...##...","..####..",".######.","...##...","########"])
# direction pips 5x3 at (56,52),(62,52)
icon(56,52,["..#..",".###.","#####"],G); icon(62,52,["#####",".###.","..#.."],G)
# crafting arrow 22x15 at (0,64)
A=[
"..........OOO.........",
"..........OBBO........",
"..........OBBBO.......",
"OOOOOOOOOOOBBBBO......",
"OHHHHHHHHHHBBBBBO.....",
"OHBBBBBBBBBBBBBBBO....",
"OHBBBBBBBBBBBBBBBBO...",
"OHBBBBBBBBBBBBBBBBBO..",
"OHBBBBBBBBBBBBBBBBO...",
"OHDDDDDDDDDDBBBBBO....",
"OOOOOOOOOOOBBBBO......",
"..........OBBBO.......",
"..........OBBO........",
"..........OOO.........",
]
cm={'O':OUT,'B':B,'H':HI,'D':BD}
for j,r in enumerate(A):
    for i,ch in enumerate(r):
        if ch in cm: px(i,64+j,cm[ch])
# output frame 26x26 at (24,64)
frame(24,64,26,26,WL,HI,OUT,HI,B)
rect(26,66,22,22,OUT)
rect(25,65,24,1,OUT)
frame(24,64,26,26,BD,HI,BD,HI,B)
rect(28,68,18,18,SL)
im.save(sys.argv[1])
