# ARCANA WORLD — SƠ ĐỒ PHỤ THUỘC KỸ THUẬT GIAI ĐOẠN 1 (`04_PHASE_1_DEPENDENCY_MAP`)

**Phiên bản tài liệu:** `2.2.0-PLAN`  
**Giai đoạn:** Phase 1 — Technical Dependencies & Decoupling Strategy  
**Tài liệu tham chiếu SSOT:** `04_SYSTEM_DEPENDENCY_MAP.md`, `SYSTEM_ARCHITECTURE.md`

---

## 1. SƠ ĐỒ PHỤ THUỘC GIỮA CÁC THÀNH PHẦN TRONG PHASE 1

```mermaid
graph TD
    subgraph External_APIs["NỀN TẢNG NGOẠI VI (FABRIC API 1.21.1 & JAVA 21)"]
        JAVA["Java 21 Core & Records"]
        FAB_NET["Fabric Networking API v1"]
        FAB_RES["Fabric Resource Loader v0"]
        FAB_EVT["Fabric Lifecycle Events v1"]
        VAN_REG["Minecraft Vanilla Registries"]
    end

    subgraph Phase1_Foundation["HẠ TẦNG PHASE 1 (FOUNDATION & SECURITY)"]
        LOG["ThrottledLogger"]
        CONF["ArcanaServerConfig"]
        PROF["DebugAndProfilingConfig"]
        LIMIT["PacketRateLimiter"]
    end

    subgraph Phase1_Data["DỮ LIỆU & COMPONENT PHASE 1"]
        COMP["ArcanaDataComponents"]
        MIG["ArcanaDataMigration"]
        LOAD["ArcanaDataLoaders"]
        CMD["ArcanaDebugCommand"]
    end

    JAVA --> LOG
    JAVA --> CONF
    LOG --> CONF
    LOG --> LOAD
    LOG --> MIG
    LOG --> LIMIT

    CONF --> PROF
    PROF --> FAB_EVT
    CONF --> CMD
    CMD --> PROF

    LIMIT --> FAB_NET
    COMP --> VAN_REG
    LOAD --> FAB_RES
    LOAD --> MIG

    subgraph Downstream_Phases["CÁC PHASE TIẾP THEO (PHỤ THUỘC VÀO PHASE 1)"]
        P2["Phase 2: ArcanaPlayerComponent & Mana"]
        P3["Phase 3: Skill Engine & 17 Schools"]
        P5["Phase 5: Weapons & Forging"]
        P7["Phase 7: Magitech Machines"]
    end

    Phase1_Foundation -.-> Downstream_Phases
    Phase1_Data -.-> Downstream_Phases
```

---

## 2. CHIẾN LƯỢC THÁO GỠ ĐIỂM NGHẼN ĐƠN KHỐI (DECOUPLING STRATEGY)

### 2.1. Tháo Gỡ Phụ Thuộc Vào `ArcanaServerState.java`
- **Vấn đề cũ:** Mọi class hiện tại đều gọi `ArcanaServerState.getServerState(server)` để lấy hoặc ghi dữ liệu.
- **Giải pháp trong Phase 1:**
  1. `ArcanaServerConfig` là một Singleton quản trị độc lập, đọc từ `config/arcanaworld/server.json`, không thông qua `ArcanaServerState`.
  2. `ArcanaDataComponents` được đăng ký trực tiếp vào `Registries.DATA_COMPONENT_TYPE` của Minecraft 1.21.1 khi mod khởi tạo, lưu trạng thái trực tiếp trên `ItemStack`.
  3. `ArcanaDataLoaders` nạp tệp dữ liệu vào bộ nhớ đệm bất biến riêng biệt `ArcanaDataCache`, hoàn toàn không ghi đè vào `ArcanaServerState`.

### 2.2. Tháo Gỡ Phụ Thuộc Vào `FireBalance.java`
- **Vấn đề cũ:** `FireBalance.java` đang chứa các hàm nhân sát thương theo bậc Tier (`1.5x` đến `3.0x`), vi phạm trực tiếp quy tắc `IMP-006`.
- **Giải pháp trong Phase 1:**
  - `FireBalance` được cô lập hoàn toàn; không có class nào mới trong Phase 1 được phép import hay gọi phương thức của `FireBalance`.
  - Chuẩn bị sẵn hợp đồng `IDamagePipelineStep` cho Phase 2 để thay thế hoàn toàn `FireBalance`.

---

## 3. BẢNG PHÂN LOẠI PHỤ THUỘC (UPSTREAM & DOWNSTREAM)

| Hướng Phụ Thuộc | Thành Phần Liên Quan | Mức Độ Ràng Buộc | Biện Pháp Kiểm Soát Rủi Ro |
| :--- | :--- | :---: | :--- |
| **Upstream (Phụ thuộc nền tảng)** | Fabric Loader `0.16.5`, Fabric API `0.116.17+1.21.1`, Java `21` | **Bắt buộc** | Chỉ sử dụng các API Fabric chính thức, không can thiệp bằng bytecode mixin sâu nếu không cần thiết. |
| **Lateral (Ngang hàng trong Phase 1)** | `ThrottledLogger` $\to$ Các Manager khác | **Nhẹ** | `ThrottledLogger` là tiện ích phi trạng thái (stateless helper), không lưu giữ tham chiếu cứng tới bất kỳ thực thể hay thế giới game nào. |
| **Downstream (Hạ nguồn nhận kế thừa)** | Phase 2, 3, 5, 7, 8, 9, 10, 11 | **Tuyệt đối** | Phase 1 là nền móng của toàn bộ 10 Phase còn lại. Các interface của Phase 1 phải bất biến (immutable) và ổn định 100%. |
