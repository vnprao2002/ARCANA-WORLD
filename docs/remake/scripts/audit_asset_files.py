"""Static asset file/dependency inventory. Does not assert rights or visual quality."""
from pathlib import Path
import csv,hashlib,json,struct,os
root=Path(__file__).resolve().parents[3];base=root/'src/main/resources/assets';rows=[]
for p in sorted(base.rglob('*')):
 if not p.is_file():continue
 data=p.read_bytes();r=dict(Path=p.relative_to(root).as_posix(),SHA256=hashlib.sha256(data).hexdigest(),Bytes=len(data),Kind=p.suffix,Dimensions='',Parent='',TextureReferences='',MissingLocalReferences='',StaticStatus='FILE_PRESENT_NOT_VISUALLY_OR_RIGHTS_VERIFIED')
 if p.suffix.lower()=='.png':
  if data[:8]!=b'\x89PNG\r\n\x1a\n':r['StaticStatus']='INVALID_PNG_SIGNATURE'
  else:
   r['Dimensions']='x'.join(map(str,struct.unpack('>II',data[16:24])));r['Kind']=f'PNG_bitdepth{data[24]}_colortype{data[25]}'
 if p.suffix=='.json':
  try:
   j=json.loads(data);r['Parent']=str(j.get('parent',''));textures=j.get('textures',{});missing=[]
   r['TextureReferences']=' | '.join(str(v) for v in textures.values()) if isinstance(textures,dict) else 'NON_DICT'
   if isinstance(textures,dict):
    for ref in textures.values():
     if isinstance(ref,str) and ref.startswith('arcanaworld:'):
      target=base/'arcanaworld/textures'/(ref.split(':',1)[1]+'.png')
      if not target.is_file():missing.append(ref)
   parent=j.get('parent','')
   if parent.startswith('arcanaworld:') and not (base/'arcanaworld/models'/(parent.split(':',1)[1]+'.json')).is_file():missing.append(parent)
   r['MissingLocalReferences']=' | '.join(missing)
   if missing:r['StaticStatus']='MISSING_MOD_LOCAL_REFERENCE_REVIEW_REQUIRED'
  except (ValueError,AttributeError):r['StaticStatus']='JSON_PARSE_REVIEW_REQUIRED'
 rows.append(r)
out=root/'docs/remake/reaudit-evidence'
with (out/'asset-file-inventory.csv').open('w',newline='',encoding='utf-8') as f:
 w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
print(json.dumps(dict(ProductionAssetFiles=len(rows),MissingLocalReferenceFiles=sum(bool(r['MissingLocalReferences']) for r in rows),VisualOrRightsAccepted=0),indent=2))
