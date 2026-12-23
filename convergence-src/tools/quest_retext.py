"""Replace the description of quests in place: retext({key: text}, file)."""
import ast
def retext(new, path):
    src=open(path,encoding='utf-8').read(); lines=src.splitlines(keepends=True)
    off=[0]
    for l in lines: off.append(off[-1]+len(l.encode()))
    b=src.encode(); edits=[]; left=dict(new)
    for n in ast.walk(ast.parse(src)):
        if isinstance(n,ast.Call) and getattr(n.func,'id','')=='Q' and isinstance(n.args[0],ast.Constant) and n.args[0].value in left:
            d=n.args[3]; t=left.pop(n.args[0].value)
            edits.append((off[d.lineno-1]+d.col_offset, off[d.end_lineno-1]+d.end_col_offset, t))
    assert not left,left.keys()
    for a,z,t in sorted(edits,reverse=True):
        parts=t.split('\n'); lit='\n      '.join('"'+(p+('\\n' if i<len(parts)-1 else '')).replace('"','\\"')+'"' for i,p in enumerate(parts))
        b=b[:a]+lit.encode()+b[z:]
    open(path,'wb').write(b)
