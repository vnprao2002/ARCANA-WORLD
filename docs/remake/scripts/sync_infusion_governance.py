"""OAD-R2-03: preserve all 38 described IDs; correct counts, never remove content."""
from pathlib import Path
import re,json,shutil
root=Path(__file__).resolve().parents[3]
historical={'REMAKE_PLAN_R0_R9_ORIGINAL.md','R0_BASELINE_REPORT.md','R0_DISPOSITION.md','R0_RUNTIME_MAP.md','R0_VERSION_CONTROL.md','R1A_RECONCILIATION.md','R1A_OWNER_COMPLETION.md','R1_RECONCILIATION_BACKLOG.md','R1B_ACCEPTANCE_REPORT.md','R2_PRE_IMPLEMENTATION.md','R2_IMPLEMENTATION_REPORT.md'}
pattern=re.compile(r'\b35(?=\s*(?:\*\*)?\s*(?:Magitech\s+Infusion|MAGITECH\s+INFUSION|Infusion|infusion|Enchant|enchant|Phụ [Gg]ia|phụ gia|PHỤ GIA))')
for p in [*(root/'docs').rglob('*.md'),root/'README.md',*(root/'docs').rglob('*.py')]:
 if p.name in historical or any(x in p.parts for x in ['baselines','r1a-evidence','r2-evidence','reaudit-evidence']):continue
 original=p.read_text(encoding='utf-8');t=pattern.sub('38',original)
 # Scalar count checks must inspect actual ID rows, not just a literal title.
 if p.name=='validate_docs.py':
  t=t.replace('`last_stand` -> ','').replace('100% STATIC_PASS','SCOPED STATIC CHECKS PASSED')
  if '# OAD-R2-03 exact infusion identity check' not in t:
   marker='    # Check File 04:'
   idx=t.find(marker)
   if idx!=-1:
    t=t[:idx]+'''    # OAD-R2-03 exact infusion identity check
    infusion_text=(rework_dir / "04_WEAPONS_TOOLS_FORGING_ENCHANTING.md").read_text(encoding="utf-8")
    infusion_ids=re.findall(r"^\\| \\*\\*[A-G]\\d\\*\\* \\| `([a-z0-9_]+)`",infusion_text,re.M)
    if len(infusion_ids)!=38 or len(set(infusion_ids))!=38:
        errors.append("[INFUSIONS] Expected 38 unique approved infusion IDs")
    if "OAD-R2-02" not in infusion_text:
        errors.append("[LIFESAVING] Missing Last Stand owner decision")

'''+t[idx:]
  t=t.replace('0 P0 contradictions','no failures in implemented assertions (not exhaustive semantic proof)')
 if t!=original:p.write_text(t,encoding='utf-8')
decision='''### OAD-R2-03 — Giữ toàn bộ 38 infusion ID (Owner Approved, 2026-12-15)

Owner chọn giữ đầy đủ **A5+B8+C5+D5+E5+F5+G5 = 38 ID** đang được mô tả trong File04 §5.3.
Supersedes tổng đếm35 trong các bản tổng hợp cũ, không loại bất kỳ ID nào.
Mỗi ID cần effect/condition/formula/cap/interaction và test requirement riêng; metadata không đồng nghĩa execution hoàn tất.
Khi danh mục khác lệch tổng, bảo toàn mọi nội dung đã thiết kế và lập conflict; không tự cắt ID để khớp headline.

### OAD-R2-04 — Tên theo chức năng và domain (Owner Approved, 2026-12-15)

Source/resource/tài liệu đặc tả lâu dài đặt tên theo trách nhiệm, không theo phase.
Java PascalCase; method/field camelCase; constant UPPER_SNAKE_CASE; package lowercase;
resource lowercase_snake_case theo Fabric. Không tự đổi registry/save/network identity hoặc asset được bảo vệ.
R0–R9 chỉ dùng cho báo cáo lịch sử, tracker, evidence, branch/tag. Không xóa tài liệu gốc.
Quy chuẩn hiện hành: `docs/remake/NAMING_AND_PROJECT_STRUCTURE_STANDARD.md` từ repository root.

'''
p=root/'docs/integrated_rework/DESIGN_DECISION_LOG.md';t=p.read_text(encoding='utf-8')
if '### OAD-R2-03 —' not in t:t=t.replace('### OAD-R2-02 —',decision+'### OAD-R2-02 —',1)
p.write_text(t,encoding='utf-8')
for p in (root/'docs/integrated_rework').glob('*.md'):shutil.copyfile(p,root/'docs'/p.name)
# Create typed catalog metadata from every authoritative row; keep original text and traceability.
p=root/'docs/integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md';entries=[]
for line in p.read_text(encoding='utf-8').splitlines():
 if not re.match(r'^\| \*\*[A-G]\d\*\* \|',line):continue
 cells=[c.strip() for c in line.strip('|').split('|')]
 group=re.search(r'[A-G]',cells[0])[0];id=re.search(r'`([a-z0-9_]+)`',cells[1])[1]
 cost=int(re.search(r'([12]) Slot',cells[2])[1])
 entries.append(dict(id='arcanaworld:'+id,group=group,slot_cost=cost,catalyst=cells[3],effect=cells[4],limits=cells[5],test_requirement='INFUSION-'+id.upper(),execution_status='LAST_STAND_ONLY' if id=='last_stand' else 'NOT_IMPLEMENTED'))
assert len(entries)==len({e['id'] for e in entries})==38
(root/'src/main/resources/infusion_catalog.json').write_text(json.dumps(entries,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
schema={'$schema':'https://json-schema.org/draft/2020-12/schema','title':'Owner-approved infusion catalog metadata','type':'array','minItems':38,'maxItems':38,'items':{'type':'object','required':['id','group','slot_cost','catalyst','effect','limits','test_requirement','execution_status'],'properties':{'id':{'type':'string','enum':[e['id'] for e in entries]},'group':{'enum':list('ABCDEFG')},'slot_cost':{'type':'integer','minimum':1,'maximum':2},**{k:{'type':'string','minLength':1} for k in ['catalyst','effect','limits','test_requirement','execution_status']}}}}
for folder in ['docs/schemas','docs/integrated_rework/schemas']:(root/folder/'infusion_catalog.schema.json').write_text(json.dumps(schema,indent=2)+'\n',encoding='utf-8')
print('38 distinct infusion IDs preserved; counts and schema synchronized; naming decision recorded.')
