# Huyết Long Bộc Phát: sửa hình thể thử nghiệm

- ID: `arcanaworld:blood_crimson_dragon`. Nguồn hình học gốc:
  `product/src/client/java/com/arcanaworld/client/vfx/CrimsonDragonMesh.java`.
- Thay mặt phẳng lớn và gai tam giác của thân rồng bằng khối pixel: trán,
  hai mắt hổ phách, mõm, hàm dưới tách, nanh và hai sừng ngắn. Thân lượn
  về đuôi nhỏ dần; các đốt sẫm hơn để đầu nổi rõ. Không dùng texture hoặc
  shader mới; giữ icon và OGG hiện tại. Low vẫn có đầu, sừng và đuôi.
- Pha niệm chỉ có hai nét tụ lực thấp. Thân/rồng chỉ xuất hiện khi nhận
  RELEASE hoặc UPDATE được máy chủ xác nhận, lấy hướng và gốc từ payload.
  Cảnh rất gần camera giảm độ đậm từng khối, không đắp thêm màn phủ.
- Cues riêng trên mục tiêu vẫn dựa vào sự kiện con có thực. Không đổi
  hitbox/quãng đường, thời gian, hồi chiêu, mana, sát thương, đẩy hay hồi máu.
  Hình thể bay không phải biên hitbox; vẫn xem preview ngắm để biết hướng
  và vùng ảnh hưởng.

## Kiểm trong Minecraft

So ảnh cùng seed, ánh sáng và FOV với ảnh Huyết Long của
`codex/anh-test-20261221`, đo tại cùng các mốc kể từ RELEASE. Giữ hướng
ngang rồi thử thêm khi nhìn chếch lên hoặc xuống.

1. F5 trước, bên và sau: phân biệt đầu–mõm–sừng và thân–đuôi; không thấy
   hai mặt sau xuyên qua màu vảy ở góc chuẩn. So chất lượng thường và Low.
2. 1P, cast nhìn thẳng và lướt qua camera: vẫn đọc được mục tiêu và tâm ngắm;
   fade gần không làm đổi đường bay hoặc phát sớm trong lúc ngắm.
3. Cast hụt và trúng: hình bay xuất hiện ở cả hai; chỉ mục tiêu trúng/đẩy
   thật nhận cue tương ứng. Xác nhận hết hiệu ứng khi server gửi END.
4. Quan sát nhiều cast cùng lúc: Low giảm lượng khối; ghi FPS/frame time
   nếu có điều kiện. Hình ảnh và hiệu năng cần xác nhận in-game.
