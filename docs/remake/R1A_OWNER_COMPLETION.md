# R1A — Owner approval và completion checkpoint

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Ngày2026-12-15. Owner duyệt trực tiếp tám đề xuất và yêu cầu tiếp tục R1B qua attachment092403b8-3cb3-4faa-af70-91a898577ed9. Decision IDs OAD-R1A-01..08 được ghi trong canonical và mirror Decision Log. Cả16cặp SSOT được thêm precedence notice thống nhất; các active clauses Phoenix,collar,insurance,dual-beast,taming,arena đã được sửa theo quyết định.

R1A đối soát hoàn tất, không có quyền tự biến policy phụ thành gameplay constants. REC05/06/07/08/10/22/28/29 chuyển OWNER_APPROVED; REC11/30 vẫn EVIDENCE_PENDING. REC14/16/17/18/26 chuyển sang thiết kế R1B. GatePhoenixSlot/DownedTimeout/arena insurance và recall còn được ghi trong contract, không bị đóng bởi quyết định cha.

Semantic review gồm: ICDriêng khác lock200ticks; grace không tạo invulnerability; Phoenix consumption chỉ khi được chọn; DOWNED khác actual death và không debitinsurance; reconnect không reset reviveUsed; dual-scale không heal; command24/36 khác recall128. Các ví dụ/legacy statements trái OAD bị supersede; không coi nhãn FINAL cũ có precedence hơn owner approval mới.

Validation commands: `docs/remake/scripts/Validate-R1A.ps1`, `docs/remake/scripts/Validate-OwnerDecisions.ps1`, `python docs/scripts/validate_docs.py`, `git diff --check`. Hash protection dựa R0manifest bảo toàn source/resources/assets/tools/build; không chạy Minecraft/build mới. Kết quả máy đọc tại r1a-evidence. Script cũ pass không chứng minh mọi semantic invariant ngoài assertions mới.

Checkpoint riêng R1A được tạo sau verification; R1BTechnicalContract commit sau đó. Không pushGitHub. Không xóa saves/baseline/assets/aliases; không rewrite skillJSON. Rollback docs theo checkpoint trước, không cần world migration vì không ghi world.
