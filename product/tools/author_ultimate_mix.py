"""Synthesize mono climax and tail layers over original product attacks.
Requires numpy and ffmpeg (or imageio-ffmpeg). Existing stems remain editable.
"""
from pathlib import Path
import shutil, subprocess, json
import numpy as np
ffmpeg=shutil.which("ffmpeg")
if not ffmpeg:
    from imageio_ffmpeg import get_ffmpeg_exe
    ffmpeg=get_ffmpeg_exe()
root=Path(__file__).resolve().parents[1]/"src/main/resources"
assets=root/"assets/arcanaworld"
sounds=assets/"sounds/magic"
out=sounds/"finale"
out.mkdir(exist_ok=True)
catalog=json.loads((root/"data/arcanaworld/magic/catalog.json").read_text(encoding="utf8"))
manifest=(assets/"sounds.json").read_text()
# stem, fundamental, partial ratios, pulse offsets, damping, transient grit
voices=[
("fire/meteor_impact",58,[1,1.51,2.1],[0,.16,.31],3,.6),
("water/leviathan",102,[1,1.5,2],[.05,.29,.55],2,.18),
("earth/fracture",49,[1,1.37,2.01],[0,.11,.22,.42],4,.8),
("wind/tempest",196,[1,2,2.5],[.1,.32,.54],3,.24),
("plant/grove",165,[1,1.5,2,2.5],[0,.19,.36,.56],2,.07),
("lightning/thunder",73,[1,2.83,6.1],[0,.046,.13,.39],4,.93),
("ice/zero",523,[1,1.51,2.63],[.02,.29,.46],2,.12),
("metal",147,[1,2.71,4.17],[0,.08,.33],2.6,.4),
("poison",126,[1,1.06,1.51],[.02,.37,.49],3.4,.32),
("light",294,[1,1.5,2,3],[.04,.16,.32],1.8,.03),
("shadow",87,[1,1.059,2],[.01,.21,.42],3.6,.28),
("sound",220,[1,1.5,2.002],[0,.23,.46,.69],2,.04),
("blood",65,[1,1.19,2.05],[0,.14,.45,.59],4,.38),
("gravity",46,[1,1.03,1.5],[0,.48],2,.15),
("spatial",370,[1,1.49,2.06],[0,.12,.51],3.8,.15),
("chrono",440,[1,2.01,3.99],[0,.24,.48,.72],5,.05),
("chaos",110,[1,1.4,2.42,3.57],[0,.13,.37,.51],3,.53)]
rate=24000
raw=["-f","f32le","-ar",str(rate),"-ac","1"]
def decode(path):
    data=subprocess.check_output([ffmpeg,"-loglevel","error","-i",str(path),*raw,"pipe:1"])
    return np.frombuffer(data,dtype="<f4")
for i,(school,voice) in enumerate(zip(catalog["schools"],voices,strict=True)):
    key=school["skills"][3]["id"].split(":")[1]
    stem,hz,ratios,offsets,decay,grit=voice
    if i>=7:stem="authored/"+key
    dry=decode(sounds/(stem+".ogg"))
    t=np.arange(max(len(dry),int(rate*(offsets[-1]+1.25))))/rate
    mix=np.pad(dry,(0,len(t)-len(dry)))*.88
    rng=np.random.default_rng(1900+i)
    for j,offset in enumerate(offsets):
        u=np.maximum(t-offset,0)
        env=np.minimum(1,u*110)*np.exp(-decay*u)
        hz0=hz*ratios[j%len(ratios)]
        body=np.sin(2*np.pi*hz0*(u+.024*(1-np.exp(-u*18))))
        air=np.convolve(rng.standard_normal(len(t)),np.ones(6)/6,"same")
        mix+=env*(body*.19+air*grit*np.exp(-u*10))*(.84**j)
    mix*=np.clip((t[-1]-t)*5,0,1)
    mix*=.78/max(.74,abs(mix).max())
    path=out/(key+".ogg")
    subprocess.run([ffmpeg,"-loglevel","error","-y",*raw,"-i","pipe:0","-c:a","libvorbis","-q:a","5",str(path)],input=mix.astype("<f4").tobytes(),check=True)
    result=decode(path)
    assert .05<abs(result).max()<1 and np.isfinite(result).all()
    old="arcanaworld:magic/"+stem+'"'
    new="arcanaworld:magic/finale/"+key+'"'
    assert old in manifest or new in manifest
    manifest=manifest.replace(old,new)
    print(key,round(len(result)/rate,2),round(abs(result).max(),3))
(assets/"sounds.json").write_text(manifest,encoding="utf8")
