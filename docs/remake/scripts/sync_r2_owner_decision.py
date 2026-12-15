"""Apply OAD-R2-02 to active spec + byte-identical mirrors; preserve historical reports."""
from pathlib import Path
import re, shutil
root=Path(__file__).resolve().parents[3]
base=root/'docs/integrated_rework'
decision='''### OAD-R2-02 — Last Stand là shield phòng thủ, không phải cứu mạng (Owner Approved, 2026-12-15)

Nguồn: quyết định trực tiếp của Owner trong chat R2 Completion Audit, ngày 2026-12-15.
Supersedes phần Last Stand của OAD-R1A-06, File 02 §6.2, File 03 §2.1,
File 04 §5.3 C5, Architecture §4.2, Technical Contract TC-06 và các mô tả trái tương ứng.

- Chỉ kích hoạt sau sát thương khi HP đi từ **>=20% xuống <20% Max HP** và người chơi vẫn sống.
- Shield = **15% Max HP**, tồn tại **80 ticks / 4 giây**, ICD riêng **3600 ticks / 180 giây**.
- Không hồi sinh, giữ 1 HP, hủy sát thương chí tử, cộng dồn hoặc làm mới trong ICD.
- Tháo giáp, đổi dimension, reconnect và restart không reset ICD. Dùng persisted logical ticks.
- Chỉ nhận typed infusion component trên giáp đang mặc, không display name.
- Shield đã có hấp thụ sát thương sau armor/effects, trước Vanilla absorption và HP;
  lượng shield riêng không ghi đè absorption của potion/Totem. Đây là thứ tự kỹ thuật hiện thực hóa absorption, không thêm nguồn cứu mạng.
- Fatal chain chính thức: **Light Passive → Phoenix → Vanilla Totem → Death**.
  Light/Phoenix giữ ICD riêng900s; Totem theo Vanilla; rescue grace200ticks giữ nguyên và không phải bất tử.
  Shield không tạo hoặc tiêu rescue grace, không phát sinh từ HP sau hồi sinh.

Quyết định đóng REC-31 về thiết kế; không tự đóng runtime, multiplayer, persistence/crash hay performance gates.

'''
notice='''> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority và evidence: `docs/remake/REMAKE_MASTER_INDEX.md` từ repository root. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

'''
for p in base.glob('*.md'):
    t=p.read_text(encoding='utf-8')
    if '> **OAD-R2-02 / Remake precedence' not in t:
        first,rest=t.split('\n',1);t=first+'\n\n'+notice+rest.lstrip('\n')
    t=t.replace('lifesaving4nguồn/200ticks grace/ICDriêng','lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02')
    t=t.replace('Chuỗi Ưu Tiên Cứu Mạng Nguyên Tử 4 Bước','Chuỗi Ưu Tiên Cứu Mạng Nguyên Tử 3 Nguồn')
    t=t.replace('Chuỗi cứu mạng 4 bước','Chuỗi cứu mạng 3 nguồn').replace('Cứu mạng 4 bước','Cứu mạng 3 nguồn')
    t=t.replace('cứu mạng 4 bước','cứu mạng 3 nguồn').replace('4 bước cứu mạng nguyên tử','3 nguồn cứu mạng nguyên tử')
    t=t.replace('Cứu Mạng Nguyên Tử 4 Bước','Cứu Mạng Nguyên Tử 3 Nguồn').replace('Sinh mệnh Nguyên tử 4 Bước','Sinh mệnh Nguyên tử 3 Nguồn')
    t=t.replace('light_last_bastion (ICD 900s) -> (2) Enchant Giáp Last Stand (ICD 180s) -> (3) phoenix_rebirth_feather_charm (ICD 900s) -> (4) Vanilla Totem of Undying','light_last_bastion (ICD 900s) -> (2) phoenix_rebirth_feather_charm (ICD 900s) -> (3) Vanilla Totem of Undying -> Death')
    t=t.replace('**`(1) light_last_bastion (ICD 900s)` $\\rightarrow$ `(2) Enchant Giáp Last Stand (ICD 180s)` $\\rightarrow$ `(3) phoenix_rebirth_feather_charm (ICD 900s)` $\\rightarrow$ `(4) Vanilla Totem of Undying`**','**Light Passive → Phoenix → Vanilla Totem → Death (OAD-R2-02); Last Stand chỉ là shield phòng thủ**')
    t=t.replace('đủ 4 nguồn cứu mạng','đủ 3 nguồn cứu mạng và Last Stand shield').replace('3 nguồn cứu mạng còn lại','2 nguồn cứu mạng còn lại')
    if p.name.startswith('02_'):
        t=re.sub(r'^2\. \*\*Bước 2 — Phụ gia Giáp `Last Stand`.*\n','',t,flags=re.M)
        t=t.replace('đúng thứ tự ưu tiên 4 bước cố định','đúng thứ tự ưu tiên 3 nguồn cố định')
        t=t.replace('3. **Bước 3 — Bùa','2. **Bước 2 — Bùa').replace('Nếu Bước 1 & 2 không kích hoạt','Nếu Bước 1 không kích hoạt')
        t=t.replace('4. **Bước 4 — `Totem','3. **Bước 3 — `Totem').replace('Nếu cả 3 bước của mod đều không khả dụng','Nếu hai nguồn của mod đều không khả dụng')
        t=t.replace('Khi cả 4 bước cứu mạng đều không kích hoạt','Khi cả 3 nguồn cứu mạng đều không kích hoạt')
    if p.name=='SYSTEM_ARCHITECTURE.md':
        t=re.sub(r'^2\. \*\*Ưu tiên 2 — Phụ gia Giáp.*\n','',t,flags=re.M)
        t=t.replace('3. **Ưu tiên 3 — Phụ kiện','2. **Ưu tiên 2 — Bùa').replace('4. **Ưu tiên 4 —','3. **Ưu tiên 3 —')
        t=t.replace('`schema_version: 220`','`schema_version: 221` (remake; 220 là legacy reference)')
    if p.name.startswith('04_'):
        t=re.sub(r'^\| \*\*C5\*\*.*$', '| **C5** | `last_stand` | **Last Stand** (`2 Slots`) | `stabilized_energy_core` (028) | Sau sát thương: HP từ `>=20%` xuống `<20% Max HP` và vẫn sống → shield `15% Max HP`, `4.0s`, ICD `180s`. | **OAD-R2-02:** Không cứu chí tử/giữ1HP; typed component trên giáp; không stack/refresh trong ICD; ICD giữ qua unequip/dimension/reconnect/restart. |',t,flags=re.M)
    if p.name=='DESIGN_DECISION_LOG.md':
        if '### OAD-R2-02 — Last Stand' not in t:t=t.replace('### OAD-R2-01',decision+'### OAD-R2-01',1)
        t=re.sub(r'^\| OAD-R1A-06 .*$', '| OAD-R1A-06 | Atomic lifesaving | PARTIALLY SUPERSEDED BY OAD-R2-02 | Current: Light Passive→Phoenix→Vanilla Totem→Death; grace200ticks không bất tử; Light/Phoenix ICD900s, Totem Vanilla. Last Stand là shield riêng ICD180s, không tham gia fatal rescue. Giữ persistence qua lifecycle. Lịch sử nguyên bản xem git6edfb34. |',t,flags=re.M)
    if p.name.startswith('11_'):t=t.replace('| Last Stand | Tạo lá chắn khi HP thấp | Không stack với Light passive/Totem/Phoenix |','| Last Stand | Shield sau HP crossing >=20% xuống <20%, vẫn sống | OAD-R2-02: 15%MaxHP/4s/ICD180s, không cứu chí tử, không refresh trong ICD |')
    p.write_text(t,encoding='utf-8');shutil.copyfile(p,root/'docs'/p.name)

p=root/'docs/remake/R1B_TECHNICAL_CONTRACT.md';t=p.read_text(encoding='utf-8')
t=t.replace('Priority Light900s → LastStand180s → Phoenix900s → TotemVanilla.','**OAD-R2-02 supersedes prior priority:** Light900s → Phoenix900s → TotemVanilla → Death. Last Stand không phải nguồn cứu mạng: sau damage nonfatal, HP crossing >=20% xuống <20%MaxHP mới cấp shield15%MaxHP/80ticks/ICD3600ticks qua typed component trên giáp; không stack/refresh/resetICD bởi unequip/dimension/reconnect/restart. Shield riêng hấp thụ sau armor/effects và trước Vanilla absorption/health, không ghi đè potion absorption. Không trigger từ HP sau rescue.')
t=t.replace('khi Light/LastStand đã cứu','khi Light đã cứu')
if '## TC-11 — OAD-R2-02' not in t:t+='\n## TC-11 — OAD-R2-02 và completion audit\n\n'+decision+'Handshake revalidation dùng server-issued connection lease gắn session/revision/dimension; mỗi reload/dimension/reconnect phải ACK mới, stale intent bị reject. Store221 optional Last Stand fields default0 khi thiếu ở save R2 trước quyết định; values có mặt phải validate. Ghi NBT qua temp+force+atomic replace, backup previous; corrupt load quarantine-copy và fail closed, không auto-restore hoặc default. Đây là atomicity một file, không cam kết atomic transaction cùng Vanilla inventory.\n'
p.write_text(t,encoding='utf-8')

for name in ['R0_BASELINE_REPORT.md','R0_DISPOSITION.md','R0_RUNTIME_MAP.md','R0_VERSION_CONTROL.md','R1A_RECONCILIATION.md','R1A_OWNER_COMPLETION.md','R1_RECONCILIATION_BACKLOG.md','R1B_ACCEPTANCE_REPORT.md','R2_PRE_IMPLEMENTATION.md','R2_IMPLEMENTATION_REPORT.md']:
 p=root/'docs/remake'/name;t=p.read_text(encoding='utf-8')
 banner='> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.\n\n'
 if '> **Historical checkpoint:**' not in t:
  first,rest=t.split('\n',1);p.write_text(first+'\n\n'+banner+rest.lstrip('\n'),encoding='utf-8')

origin=Path('C:/Users/User/Downloads/REMAKE_PLAN_R0_R9.md')
destination=root/'docs/remake/REMAKE_PLAN_R0_R9_ORIGINAL.md'
if not destination.exists():shutil.copyfile(origin,destination)
print('OAD-R2-02 synchronized; historical text preserved; original roadmap imported byte-for-byte.')
