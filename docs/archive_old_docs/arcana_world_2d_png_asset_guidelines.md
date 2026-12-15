# Arcana World --- Quy chuẩn Asset 2D PNG

**Phạm vi:** Quy chuẩn dành cho icon đại diện các hệ ma pháp và những
asset 2D tương tự trong mod Minecraft Java 1.21.1 Fabric.

## 1. Asset 2D thường là PNG

PNG phù hợp cho các asset 2D cần giữ pixel sắc nét và/hoặc độ trong
suốt:

  -----------------------------------------------------------------------
  Asset                   Định dạng khuyến nghị   Ghi chú
  ----------------------- ----------------------- -----------------------
  Icon hệ ma pháp         PNG                     Một biểu tượng riêng
                                                  cho mỗi hệ; không kèm
                                                  tên hoặc khung nếu dùng
                                                  trong game

  Icon kỹ năng            PNG                     Hình dễ nhận biết ở
                                                  kích thước nhỏ

  Icon vật phẩm           PNG                     Dùng cho item texture
                                                  hoặc icon giao diện

  Texture block/entity    PNG                     Minecraft đọc texture
                                                  từ tài nguyên của mod

  Texture GUI/HUD         PNG                     Có thể chứa nền, khung,
                                                  biểu tượng và chi tiết
                                                  trang trí

  Sprite particle         PNG                     Hình tàn lửa, tia điện,
                                                  khói, hạt sáng, v.v.

  Thanh mana/tiến độ      PNG hoặc vẽ bằng code   Nền/viền có thể là PNG;
                                                  phần lấp đầy động
                                                  thường vẽ bằng code

  Font đặc biệt           Không phải PNG đơn lẻ   Thường dùng TTF/OTF
                                                  hoặc font JSON kèm
                                                  texture glyph
  -----------------------------------------------------------------------

PNG là **tệp hình ảnh dùng khi chạy game**. Tệp dự án gốc có thể được
tạo hoặc chỉnh bằng Aseprite, Krita, Photoshop, GIMP hay công cụ đồ họa
tương đương.

## 2. Quy chuẩn icon hệ ma pháp

Mỗi hệ nên có **một PNG riêng**, chỉ chứa biểu tượng của hệ đó.

-   **Phong cách:** 2D pixel art lấy cảm hứng từ Minecraft.
-   **Nội dung:** một biểu tượng chính, silhouette rõ ràng, dễ nhận ra ở
    kích thước nhỏ.
-   **Không có:** chữ/tên hệ, khung trang trí, bảng nền, watermark hoặc
    nhiều icon trong cùng ảnh.
-   **Nền:** trong suốt (alpha). Nền đen trong ảnh xem trước không nên
    được giữ lại nếu icon cần đặt trên HUD hoặc giao diện có nền thay
    đổi.
-   **Pixel:** cạnh pixel rõ ràng; tránh làm mờ hoặc nội suy mượt khi
    thu nhỏ/phóng to.
-   **Màu sắc:** có bảng màu nhận diện riêng cho từng hệ, nhưng độ sáng
    và mật độ chi tiết nên nhất quán giữa các icon.
-   **Tỷ lệ:** hình vuông là lựa chọn mặc định.
-   **Kích thước nguồn khuyến nghị:** 64×64 hoặc 128×128 để thuận tiện
    chỉnh sửa. Kích thước hiển thị trong UI có thể là 16×16, 24×24 hoặc
    32×32.
-   **Lưu ý:** nếu asset cuối cùng là pixel art, hãy dùng chế độ scale
    gần nhất (*nearest-neighbor*) để giữ cạnh pixel.

### Icon đang tạo cho các hệ

Các hình Hỏa, Thủy, Thổ, Thực vật và Phong được tạo theo hướng icon đơn
lẻ, không khung và không chữ. Trước khi đưa vào mod, cần kiểm tra nền
alpha và chuẩn hóa kích thước, khoảng trống xung quanh, độ dày pixel
cùng mức chi tiết để cả bộ icon trông đồng nhất.

## 3. Cấu trúc thư mục đề xuất

``` text
src/main/resources/assets/arcanaworld/
└── textures/
    ├── gui/
    │   └── schools/
    │       ├── fire.png
    │       ├── water.png
    │       ├── earth.png
    │       ├── plant.png
    │       └── wind.png
    ├── item/
    ├── block/
    ├── entity/
    ├── particle/
    └── effect/
```

`textures/gui/schools/` là thư mục đề xuất để gom icon hệ ma pháp dùng
trong HUD hoặc màn hình tu luyện. Nếu icon được dùng làm texture của một
item Minecraft thực sự, hãy đặt bản texture tương ứng trong
`textures/item/` và khai báo model/item theo cấu trúc của mod.

## 4. Quy tắc đặt tên

Dùng ID ổn định, chữ thường và dấu gạch dưới khi cần:

  Hệ         Tên tệp
  ---------- ---------------
  Hỏa        `fire.png`
  Thủy       `water.png`
  Thổ        `earth.png`
  Thực vật   `plant.png`
  Phong      `wind.png`
  Băng       `ice.png`
  Kim        `metal.png`
  Âm thanh   `sound.png`
  Độc        `poison.png`
  Trị liệu   `healing.png`

Tên tệp nên khớp với ID hệ trong dữ liệu mod để việc tra cứu và tải
texture dễ quản lý.

## 5. Quy trình từ ảnh concept đến PNG dùng trong game

1.  Tạo icon riêng lẻ theo phong cách đã thống nhất.
2.  Xóa nền không trong suốt nếu có; giữ lại biểu tượng và các pixel
    hiệu ứng cần thiết.
3.  Chuyển nền thành alpha trong suốt, không thay nền đen bằng màu đen
    đặc.
4.  Cắt canvas vuông và căn biểu tượng vào giữa, chừa khoảng trống đồng
    đều.
5.  Chuẩn hóa kích thước và kiểm tra icon ở kích thước hiển thị thực tế.
6.  Lưu PNG theo ID của hệ.
7.  Đặt tệp vào
    `src/main/resources/assets/arcanaworld/textures/gui/schools/`.
8.  Nạp texture trong HUD hoặc `Screen` bằng code client-side của
    Fabric.

## 6. Những việc PNG không tự làm

PNG chỉ chứa hình ảnh. Nó không tự tạo ra:

-   Logic kích hoạt kỹ năng hoặc hệ ma pháp.
-   Animation theo thời gian.
-   Particle behavior.
-   Hiệu ứng ánh sáng hoặc shader.
-   Cooldown, mana hay trạng thái gameplay.

Những hành vi đó cần được triển khai bằng code, hệ thống particle,
renderer hoặc các tài nguyên liên quan. Với icon tĩnh trên HUD, PNG
thường là đủ.

## 7. Checklist trước khi chấp nhận một icon

-   [ ] Là PNG riêng cho đúng một hệ.
-   [ ] Không có chữ, tên hệ, khung hoặc watermark.
-   [ ] Nền alpha trong suốt.
-   [ ] Biểu tượng căn giữa, không bị cắt mất chi tiết.
-   [ ] Silhouette vẫn rõ khi hiển thị ở 16×16 hoặc 24×24.
-   [ ] Pixel không bị nhòe.
-   [ ] Màu sắc và mức độ chi tiết nhất quán với các icon khác.
-   [ ] Tên tệp khớp ID hệ.
-   [ ] Đã kiểm tra trên nền HUD sáng và tối.

**Nguyên tắc:** tạo ảnh concept trước, sau đó chuẩn hóa thành PNG trong
suốt, đồng nhất và đúng kích thước trước khi tích hợp vào Arcana World.
