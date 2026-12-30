"""Runs an installed test server and the console commands the test player asks for. usage: server.py <server folder> <sync folder> <java>
The folder needs an accepted eula.txt, online-mode=false, server-ip=127.0.0.1 and server-port=25599. Then: run.py <name> dedicated|without --user Guest --sync <same>"""
import subprocess,sys,os,time,threading,re
V,sync,java=sys.argv[1:4]; os.makedirs(sync,exist_ok=True)
for f in os.listdir(sync): os.unlink(sync+"/"+f)
p=subprocess.Popen([java,"-Xmx" + os.environ.get("SERVER_HEAP", "4") + "g","-Xms1g","-Djava.awt.headless=true",*(["-Djdk.net.unixdomain.tmpdir=C:/nonexistent"] if os.name=="nt" else []),"@libraries/net/neoforged/neoforge/21.1.268/"+("win" if os.name=="nt" else "unix")+"_args.txt","nogui"],cwd=V,stdin=subprocess.PIPE,stdout=open(V+"/out.txt","w"),stderr=subprocess.STDOUT,text=True)
print("pid",p.pid,flush=True)
def log(): return open(V+"/out.txt",errors="replace").read()
def cmd(c): p.stdin.write(c+"\n"); p.stdin.flush(); time.sleep(.3)
end=time.time()+900
while "Done (" not in log():
    if p.poll() is not None or time.time()>end: print("server did not start",p.poll()); p.kill(); sys.exit(1)
    time.sleep(1)
print("server up",flush=True); open(sync+"/hosting","w").close()
# every file "cmd-*" from the client is a list of console commands; "ok-*" answers it
while time.time()<end and p.poll() is None and not os.path.exists(sync+"/left"):
    for f in sorted(os.listdir(sync)):
        if f.startswith("cmd-") and not os.path.exists(sync+"/ok-"+f[4:]):
            time.sleep(.2)
            n=len(log())
            for c in open(sync+"/"+f).read().splitlines(): cmd(c)
            time.sleep(1); open(sync+"/ok-tmp","w").write(log()[n:]); os.rename(sync+"/ok-tmp",sync+"/ok-"+f[4:])
    time.sleep(.2)
cmd("stop")
try: print("server exit",p.wait(60))
except Exception: p.kill(); print("killed")
