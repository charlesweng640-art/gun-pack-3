import os, json, subprocess, wave, re
import numpy as np
from PIL import Image, ImageDraw

R = 'src/main/resources'; A = R + '/assets/armory'
def put(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w').write(data if isinstance(data, str) else json.dumps(data, indent=1))
def png(path, img):
    os.makedirs(os.path.dirname(path), exist_ok=True); img.save(path)

put(R + '/META-INF/mods.toml', '''modLoader="javafml"
loaderVersion="[47,)"
license="All Rights Reserved"
[[mods]]
modId="armory"
version="1.0.0"
displayName="Armory"
description="50 guns, gun bench, attachments, charms and skins"
[[dependencies.armory]]
modId="forge"
mandatory=true
versionRange="[47,)"
ordering="NONE"
side="BOTH"
[[dependencies.armory]]
modId="minecraft"
mandatory=true
versionRange="[1.20.1,1.21)"
ordering="NONE"
side="BOTH"
''')
put(R + '/pack.mcmeta', {"pack": {"pack_format": 15, "description": "Armory"}})

src = 'src/main/java/com/example/armory/'
guns = re.findall(r'^    (\w+)\("([^"]+)", Cat\.\w+, "(ammo_\w+)"', open(src+'GunType.java').read(), re.M)
parts = re.findall(r'(\w+)\(Slot\.(\w+), "([^"]+)"\)', open(src+'Part.java').read())

lang = {"itemGroup.armory": "Armory Guns", "block.armory.gun_bench": "Gun Bench",
        "key.categories.armory": "Armory", "key.armory.reload": "Reload", "key.armory.mode": "Switch fire mode", "key.armory.inspect": "Inspect weapon"}
display = {"parent": "builtin/entity", "gui_light": "front", "display": {
    "gui": {"rotation": [10, -90, 0]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "fixed": {"rotation": [0, 90, 0]},
    "firstperson_righthand": {"translation": [0, 2, 0], "scale": [0.8, 0.8, 0.8]},
    "firstperson_lefthand": {"translation": [0, 2, 0], "scale": [0.8, 0.8, 0.8]},
    "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0, 1, 2], "scale": [0.7, 0.7, 0.7]},
    "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0, 1, 2], "scale": [0.7, 0.7, 0.7]}}}
for i, name, ammo in guns:
    lang["item.armory." + i.lower()] = name
    put(f'{A}/models/item/{i.lower()}.json', display)

def flat(i, img):
    png(f'{A}/textures/item/{i}.png', img)
    put(f'{A}/models/item/{i}.json', {"parent": "item/generated", "textures": {"layer0": "armory:item/" + i}})

for a in sorted({g[2] for g in guns}):
    lang["item.armory." + a] = a[5:].upper() + " Ammo"
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    shell = (170, 40, 35) if a == 'ammo_12g' else (200, 160, 60)
    for x in (2, 7, 12):
        d.rectangle([x, 6, x+2, 14], fill=shell); d.rectangle([x, 4, x+2, 5], fill=(190, 110, 60))
        d.point((x+1, 3), fill=(190, 110, 60)); d.line([x, 14, x+2, 14], fill=(130, 100, 40))
    flat(a, im)

colors = dict(SIGHT=(60,60,70), MUZZLE=(40,40,44), GRIP=(90,80,60), MAGAZINE=(70,75,80), STOCK=(110,80,50), LASER=(170,40,40))
charm = {'CHARM_DICE':(240,240,240),'CHARM_SKULL':(215,210,185),'CHARM_HEART':(225,35,60),
         'CHARM_STAR':(255,200,40),'CHARM_CREEPER':(75,180,60),'CHARM_TAG':(140,145,155)}
for i, slot, name in parts:
    lang["item.armory." + i.lower()] = name
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im); c = charm.get(i, colors.get(slot))
    if slot == 'CHARM':
        d.ellipse([6,0,9,3], outline=(200,200,210)); d.line([7,4,8,7], fill=(200,200,210))
        d.rectangle([4,8,11,15], fill=c, outline=(30,30,30)); d.point((6,11), fill=(0,0,0)); d.point((9,11), fill=(0,0,0))
    elif slot == 'SIGHT':
        d.rectangle([2,5,13,9], fill=c); d.rectangle([1,4,3,10], fill=(20,20,20)); d.rectangle([6,10,9,13], fill=c)
        d.point((12,7), fill=(255,40,40))
    elif slot == 'MUZZLE':
        d.rectangle([1,6,14,10], fill=c)
        for x in range(4, 14, 3 if i != 'SUPPRESSOR' else 8): d.line([x,6,x,10], fill=(120,120,125))
    elif slot == 'GRIP':
        d.rectangle([3,3,12,5], fill=c)
        d.polygon([(6,6),(9,6),(9,14),(6,14)] if i == 'VERTICAL_GRIP' else [(4,6),(12,6),(9,12),(7,12)], fill=c)
    elif slot == 'MAGAZINE':
        if i == 'DRUM_MAG': d.ellipse([2,4,13,15], fill=c, outline=(30,30,30)); d.rectangle([6,1,9,5], fill=c)
        else: d.polygon([(5,1),(10,1),(12,15),(7,15)], fill=c, outline=(30,30,30))
    elif slot == 'STOCK':
        d.polygon([(1,6),(9,6),(14,4),(14,13),(9,9),(1,9)], fill=c)
    else:
        d.rectangle([4,6,12,10], fill=(30,30,32)); d.line([0,8,3,8], fill=(255,40,40) if i=='RED_LASER' else (40,255,70))
    flat(i.lower(), im)

png(A + '/textures/misc/white.png', Image.new('RGBA', (16, 16), (255,255,255,255)))
rng = np.random.default_rng(7)
def tex(base):
    n = rng.integers(-10, 10, (16,16,1))
    return Image.fromarray(np.clip(np.array(base) + n, 0, 255).astype(np.uint8).repeat(1, 2), 'RGB')
top = tex((70,74,80)); d = ImageDraw.Draw(top); d.rectangle([2,6,13,8], fill=(20,20,22)); d.rectangle([9,9,11,12], fill=(20,20,22)); d.rectangle([0,0,15,15], outline=(40,42,46))
side = tex((110,80,50)); d = ImageDraw.Draw(side); d.rectangle([0,0,15,2], fill=(70,74,80)); d.rectangle([2,5,13,13], outline=(60,42,28)); d.line([6,9,9,9], fill=(200,200,205))
png(A + '/textures/block/bench_top.png', top); png(A + '/textures/block/bench_side.png', side)
put(A + '/models/block/gun_bench.json', {"parent": "block/cube_bottom_top", "textures": {"top": "armory:block/bench_top", "side": "armory:block/bench_side", "bottom": "armory:block/bench_side"}})
put(A + '/blockstates/gun_bench.json', {"variants": {"": {"model": "armory:block/gun_bench"}}})
put(A + '/models/item/gun_bench.json', {"parent": "armory:block/gun_bench"})
put(R + '/data/armory/loot_tables/blocks/gun_bench.json', {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "armory:gun_bench"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
put(R + '/data/armory/recipes/gun_bench.json', {"type": "minecraft:crafting_shaped", "pattern": ["III", "PCP", "P P"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "P": {"tag": "minecraft:planks"}, "C": {"item": "minecraft:crafting_table"}},
    "result": {"item": "armory:gun_bench"}})
put(A + '/lang/en_us.json', lang)

# ---------- synthesised sounds ----------
SR = 44100
def t(sec): return np.arange(int(SR*sec)) / SR
def band(x, lo, hi):
    f = np.fft.rfft(x); fr = np.fft.rfftfreq(len(x), 1/SR)
    f *= 1/(1+(lo/(fr+1))**4) / (1+(fr/hi)**4)
    return np.fft.irfft(f, len(x))
def norm(x, peak=0.95): return x / np.abs(x).max() * peak

def shot(crack, body, thump, decay, tail, length):
    x = t(length); n = lambda: rng.standard_normal(len(x))
    s  = norm(band(n(), 1500, crack)) * np.exp(-x/0.006) * 1.3          # supersonic crack
    s += norm(band(n(), 120, body)) * np.exp(-x/decay)                  # propellant blast
    s += np.sin(2*np.pi*np.cumsum(thump*np.exp(-x/0.12)+35)/SR) * np.exp(-x/(decay*1.4))  # low thump
    s += norm(band(n(), 80, 1600)) * np.exp(-x/tail) * 0.28 * np.minimum(1, x/0.03)       # outdoor tail
    for delay, gain in ((0.09, 0.22), (0.19, 0.12), (0.33, 0.07)):      # echoes
        k = int(delay*SR); s[k:] += band(s, 100, 2500)[:-k] * gain
    s = np.tanh(s*1.8)
    s[-2000:] *= np.linspace(1, 0, 2000)
    return norm(s)

def click(length, hits):
    out = np.zeros(int(SR*length))
    for at, freq, amp in hits:
        x = t(0.06); c = (norm(band(rng.standard_normal(len(x)), freq*0.6, freq*1.8)) + 0.4*np.sin(2*np.pi*freq*x)) * np.exp(-x/0.008)
        i = int(at*SR); out[i:i+len(c)] += c*amp
    return norm(out, 0.7)

def save(name, data):
    w = f'/tmp/{name}.wav'
    with wave.open(w, 'wb') as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((data*32767).astype(np.int16).tobytes())
    os.makedirs(A + '/sounds', exist_ok=True)
    subprocess.run(['ffmpeg','-y','-loglevel','error','-i',w,'-c:a','libvorbis','-q:a','5',f'{A}/sounds/{name}.ogg'], check=True)

specs = dict(pistol=(9000,4500,170,0.045,0.18,0.8), magnum=(8000,3200,150,0.08,0.3,1.2),
    smg=(9000,4000,160,0.035,0.14,0.6), rifle=(12000,5000,160,0.055,0.3,1.2), heavy=(11000,3800,140,0.075,0.38,1.4),
    sniper=(13000,3200,120,0.13,0.65,2.4), shotgun=(6500,2600,130,0.11,0.4,1.4), lmg=(10000,3600,135,0.065,0.28,1.0))
sounds = {}
for name, p in specs.items():
    for v in (1,2,3): save(f'{name}{v}', shot(*p))
    sounds[name] = [f'armory:{name}{v}' for v in (1,2,3)]
for v in (1,2,3):
    x = t(0.35); s = norm(band(rng.standard_normal(len(x)), 200, 2200))*np.exp(-x/0.03)
    s += click(0.35, [(0.0, 2500, 1), (0.05, 1800, 0.6)])*0.6
    save(f'suppressed{v}', norm(s, 0.7))
sounds['suppressed'] = [f'armory:suppressed{v}' for v in (1,2,3)]
save('empty', click(0.15, [(0.0, 3200, 1)])); sounds['empty'] = ['armory:empty']
save('reload', click(1.5, [(0.05,2200,0.7),(0.12,900,0.5),(0.75,1100,0.9),(0.8,2600,0.6),(1.15,1900,1),(1.28,3000,1)]))
sounds['reload'] = ['armory:reload']
put(A + '/sounds.json', {k: {"sounds": v, "subtitle": "subtitle.armory.gun"} for k, v in sounds.items()})
lang["subtitle.armory.gun"] = "Gunfire"; put(A + '/lang/en_us.json', lang)
print(len(guns), 'guns', len(parts), 'parts')
