# Kiểm tra trọn nhóm 68 chiêu chủ động
Phạm vi là bản **`product/`**, không phải code legacy ở gốc. Ma trận đối chiếu 68 ID, ô, thời gian niệm, Mana và hồi với catalog File 03. Cả 68 ID có dữ liệu thực thi và đi tới một nhánh xử lý; điều đó không chứng minh từng chiêu đã đúng đặc tả hoặc đã chơi được đẹp trong game.

Cả **68 chiêu thuộc 17 hệ** có trình xử lý, VFX theo định danh và cue âm thanh riêng trong bản product. Đợt cuối nối 40 chiêu Kim, Độc, Quang, Ám, Âm Thanh, Huyết, Trọng Lực, Không Gian, Thời Gian và Hỗn Mang vào luồng server. Đây là mốc code và kiểm thử tự động, **chưa phải nghiệm thu hình ảnh, animation nhân vật 1P/3P hay gameplay trong Minecraft**. Nội tại theo dõi riêng trong [Innate playtest](INNATE_PLAYTEST.md).

## Các thay đổi gameplay cần thử cả nhóm
- **Thủy:** ba Water Needle là ba ray bị cắt bởi cùng mặt va chạm dùng cho hình; Ngục Bong Bóng chỉ gắn vỏ khi khống chế thật, boss có vành ở chân thay vì bị báo treo; Sóng chạy theo mặt nền, dừng ở bờ gãy/tường, không đẩy hoặc cleanse xuyên tường; chỉ burst hơi nước khi thực xóa cháy/ăn mòn. Leviathan hiện trong chính hình trụ kéo và tắt cùng vùng.
- **Băng:** ba mảnh có đầu khác nhau; dựng băng chỉ lóe ở ô đã đặt thật; Bão Tuyết dùng 12 tinh thể từ số khai báo; Tuyệt Đối Độ phát vỡ ở hit thứ hai thật, không báo hit HUD nếu không có đích.
- **Lôi:** nhánh điện tới đúng mục tiêu đã trúng, không nảy qua tường; Blink đánh dấu điểm rời/đến theo vị trí an toàn, không vẽ thân chạy; Pylon báo chân cắt lưới thật; Thiên Lôi báo điểm rơi, đi từ trên xuống, va mới gây sát thương và EMP. Tầm, Mana, Windup, cooldown và số damage catalog giữ nguyên; độ cao rơi 10 block là giá trị khởi điểm mới.
- **Thổ:** Nham Thạch quay từ đúng điểm phát; tường có hiệu ứng theo từng ô được dựng thật; kiểm 15 nhịp gai từ đoạn đầu tới đoạn cuối và giới hạn 8 đích toàn cast. Dựng tường giữa đường và ở mép vực để xác nhận gai dừng đúng, không xuyên vật cản. Địa Liệt nứt đồ họa, không đào block.
- **Phong:** Lưỡi Gió đẩy theo chiều đòn, không kéo về người cast. Đặt tường cách điểm lướt hai block và đứng mob phía sau: không có hit hay vệt đuôi ngoài đoạn đã di chuyển. Lốc mẹ tách đúng bốn tâm sát thương; lục giác hiện từng nhịp quét trong 20 nhịp server.
- **Mộc:** Kim Gai chỉ báo lá hồi nếu HP thực tăng. Xóa Root giữa chừng để kiểm rễ rút cùng trạng thái. Ra khỏi ô Gai phải hết chậm riêng của vùng; Grove chỉ phát lá hồi trên đồng minh thực nhận HP, không để lại cây/va chạm ở cuối hiệu lực.
- **Kim, Độc:** nam châm bám Root thật, vỏ Kim chỉ nên biểu thị khi hiệu lực đã nhận; Mưa Độc dùng đúng cột tác động. Độc Dịch chỉ vỡ khi đạt ngưỡng thật; cleanse, hết hạn, chuyển chiều và mất mục tiêu phải xóa dấu.
- **Quang, Ám:** ray Quang cắt ở vật cản; Trụ Quang đứng tại nền thật, lá chắn/hồi/giải chỉ có dấu khi thực xảy ra. Ám Nhẫn đi theo ray thật; ba ảnh Ám phát theo nhịp server, Nhật Thực phát vệt ở từng lần quét thật.
- **Âm Thanh, Huyết:** vòm Âm Thanh đi cùng caster; không báo gián đoạn khi server không hủy chiêu. Dây Huyết Chú nối đúng hai đầu, xung chỉ có sau khi chuyển sát thương thành công. Huyết Long đi theo lát quét; lực dạt hai bên mới có vệt sau khi va chạm được xác nhận.
- **Trọng Lực, Không Gian:** tên thật đổi hướng gần Điểm Kỳ Dị; vùng treo chỉ báo trên quái thường nhận hiệu ứng; thử mốc nổ Chân Trời sau Grounded. Hoán Vị thất bại không vẽ điểm đến; cổng chỉ mở tại nơi server thực bắn.
- **Thời Gian, Hỗn Mang:** Vùng Trì Hoãn làm chậm đạn; duy trì hướng và tốc độ mới khi ra vùng hợp lý, không để lại hiệu ứng treo. Nghịch Chuyển chỉ nổ khi mark chốt; Stasis hiện tín hiệu khác cho boss. Bẫy chỉ nổ khi trúng điều kiện, Nova tách đúng các tâm con, khối Genesis chỉ nhá ở ô đã đặt.
- Chạy ở 1P/3P, rồi thử lại lúc hình/âm Minecraft giảm hoặc tắt; tín hiệu gameplay quan trọng phải còn hình dạng độc lập màu và không có flash toàn màn.

## Ma trận chiêu (chưa nghiệm thu live)
| ID | Ô / kiểu chạy | Mana / niệm / hồi (tick) | Hình trong code | Kịch bản cần kiểm |
|---|---|---|---|---|
| `fire_spark_slash` | 1 / `BOX` | 14 / 4 / 24 | Có pha riêng trước đợt này | 1P nhìn rõ mép chém ngoài tâm ngắm; 3P xoay người sát lúc nhả, hướng vệt ăn theo hướng nhả; chém hụt không lóe trên mob. |
| `fire_thermal_vortex` | 2 / `SPHERE` | 42 / 10 / 160 | Có pha riêng trước đợt này | 1P nhắm lệch chân vẫn thấy tâm đúng; 3P đọc rõ chiều hút, giữ địa hình và mob nhìn thấy trong suốt 3 giây. |
| `fire_serpent_surge` | 3 / `SERPENT` | 70 / 8 / 280 | Có pha riêng trước đợt này | 1P nhìn đầu xà lướt qua đường ngắm; 3P bắn lên, xuống và vào tường, đầu bám hướng bắn; xung phụ không nổ trước nhịp. |
| `fire_meteor_cataclysm` | 4 / `SKYFALL` | 170 / 30 / 1100 | Có pha riêng trước đợt này | 1P thấy mốc trước khi vật rơi; 3P thấy đúng đường rơi. Ngắt cast không còn mốc; không rung/chớp toàn màn để báo đích. |
| `water_jet_needle` | 1 / `RAY_SEQUENCE` | 12 / 2 / 20 | Có pha riêng mới | 1P tách được ba lần bắn; 3P ray bám hướng, không tồn tại qua tường. |
| `water_bubble_prison` | 2 / `SINGLE` | 48 / 6 / 200 | Có pha riêng mới | 1P đọc được mob qua vỏ; 3P boss không có tín hiệu bay, vỏ biến mất khi mục tiêu hết hiệu lực. |
| `water_tidal_wave` | 3 / `WAVE` | 68 / 12 / 300 | Có pha riêng mới | 1P thấy mép sóng mà không che tâm; 3P bọt đi đúng chiều đẩy; đồng minh không cháy không có cue cleanse giả. |
| `water_leviathan_maelstrom` | 4 / `CYLINDER` | 180 / 25 / 1200 | Có pha riêng mới | 1P nhận được tâm và vành an toàn; 3P vây không báo thành thực thể triệu hồi đánh riêng; hết vùng không còn âm. |
| `earth_pebble_burst` | 1 / `ERUPTION_PROJECTILE` | 15 / 5 / 26 | Có pha riêng mới | 1P thấy viên đá rời mặt đất; 3P đạn dừng đúng collider, không có dăm trên mục tiêu hụt. |
| `earth_bulwark_wall` | 2 / `WALL` | 40 / 4 / 240 | Có pha riêng mới | 1P thử nền dốc hay ô bị chiếm; 3P số khối nhìn thấy và chặn đạn trùng thật, không báo sát thương. |
| `earth_spike_line` | 3 / `ERUPTION_LINE` | 65 / 8 / 280 | Có pha riêng mới | 1P thấy đường chạy, 3P chân mục tiêu ra khỏi vùng không bị báo hất; không vẽ gai xuyên địa hình chưa tải. |
| `earth_continental_fracture` | 4 / `SELF_SPHERE` | 185 / 20 / 1300 | Có pha riêng mới | 1P không che hết tầm nhìn; 3P đối chiếu rìa 14 m và mục tiêu kháng/giảm CC. |
| `wind_razor_blade` | 1 / `PROJECTILE` | 10 / 2 / 16 | Có pha riêng mới | 1P đọc hướng khi ngắm ngang; 3P phân biệt vệt hỗ trợ với phần tác dụng, không tạo chớp khi hụt. |
| `wind_slipstream_dash` | 2 / `DASH` | 28 / 0 / 120 | Có pha riêng mới | 1P gặp tường không thấy mình vượt tường; 3P thấy đường kết thúc và hiệu ứng slow chỉ đúng đối tượng. |
| `wind_typhoon_vortex` | 3 / `RECURSIVE_VORTEX` | 60 / 6 / 260 | Có pha riêng mới | 1P thấy lúc lốc tách, 3P đếm đủ bốn khi đủ tải; Low vẫn thấy tâm từng lốc. |
| `wind_vacuum_tempest` | 4 / `HEXAGON` | 170 / 18 / 1000 | Có pha riêng mới | 1P thấy cạnh sát mình; 3P phân biệt hướng gom với đẩy; so 20 nhịp trong 4 giây bằng log, không chỉ bằng số particle. |
| `plant_thorn_dart` | 1 / `ORGANIC_PROJECTILE` | 14 / 3 / 24 | Có pha riêng mới | 1P thấy gai và cue hồi khác nhau; 3P kiểm tra quái thật so với mục tiêu không cho hồi. |
| `plant_grasping_roots` | 2 / `ROOT_PATCH` | 38 / 5 / 180 | Có pha riêng mới | 1P nhìn rễ không che thân mob; 3P tháo root sớm thì nút không còn và không bám mục tiêu miễn nhiễm. |
| `plant_bramble_patch` | 3 / `RECTANGLE_ZONE` | 65 / 8 / 260 | Có pha riêng mới | 1P biết mép để tránh; 3P kiểm tra bốn góc và ra/vào vùng, không có tường vật lý giả. |
| `plant_primeval_grove` | 4 / `SELF_GROVE` | 180 / 22 / 1200 | Có pha riêng mới | 1P tán không chắn toàn cảnh; 3P phân biệt địch bị hất, đồng minh được hồi và người đứng ngoài. |
| `lightning_jolt` | 1 / `CHAIN` | 16 / 2 / 20 | Có pha riêng mới | 1P không thấy nhánh tự sinh khi hụt; 3P nhóm mục tiêu xác nhận đúng thứ tự, không xuyên vật che nếu server chặn. |
| `lightning_flash_step` | 2 / `BLINK` | 38 / 0 / 140 | Có pha riêng mới | 1P không rung góc nhìn; 3P đích bị từ chối không có vệt blink, hai đầu khớp vị trí thật. |
| `lightning_pylon_array` | 3 / `GRID` | 72 / 8 / 300 | Có pha riêng mới | 1P đọc cạnh vuông khỏi cần màu; 3P thử đứng sẵn và bước cắt biên, cue slow đi theo trạng thái thật. |
| `lightning_thunder_lance` | 4 / `SKYFALL` | 185 / 24 / 1100 | Có pha riêng mới | 1P xem mốc rõ khi không nhìn trời; 3P sét, va và choáng cùng sự kiện, không lóe màn hình. |
| `ice_shard_flurry` | 1 / `PROJECTILE_SEQUENCE` | 15 / 4 / 24 | Có pha riêng mới | 1P đếm ba nhịp phóng; 3P va từng mảnh riêng, vật cản chặn va tương ứng. |
| `ice_glacial_wall` | 2 / `WALL` | 42 / 5 / 200 | Có pha riêng mới | 1P thấy khối che lối thật; 3P thử địa hình dốc và biên, không có băng “ma” cản đường. |
| `ice_blizzard_nova` | 3 / `CONVERGENCE` | 75 / 10 / 320 | Có pha riêng mới | 1P thấy phần rỗng ở tâm trước hội tụ; 3P cue freeze và cue không trúng phân biệt ngay. |
| `ice_absolute_zero` | 4 / `SELF_SHATTER` | 190 / 25 / 1200 | Có pha riêng mới | 1P kiểm tra không phủ trắng toàn màn; 3P xem riêng hai pha và boss khi giảm CC. |
| `metal_shrapnel_needle` | 1 / `PROJECTILE` | 15 / 3 / 22 | Có hình theo chiêu | 1P phân biệt với mảnh băng qua mặt thép phẳng; 3P xuyên đúng mục tiêu hợp lệ và không báo xuyên giáp giả. |
| `metal_magnetic_grasp` | 2 / `CONE` | 40 / 6 / 160 | Có hình theo chiêu | 1P đọc được hướng, không có hình cầu quanh người; 3P mục tiêu ngoài nón hoặc hết giữ không còn ngàm. |
| `metal_sword_storm` | 3 / `BLADE_STORM` | 72 / 8 / 300 | Có hình theo chiêu | 1P không có bảng sáng lấp màn; 3P xác nhận thấy đợt vào vùng và đợt cắt kéo dài tách nhau. |
| `metal_colossus_aegis` | 4 / `SELF_CONE` | 180 / 20 / 1100 | Có hình theo chiêu | 1P giữ tay và tâm ngắm thoáng; 3P thấy đồng thời hướng đòn và thời điểm hết khiên, không giả triệu hồi robot. |
| `poison_acid_spit` | 1 / `EXPLODING_PROJECTILE` | 14 / 3 / 20 | Có hình theo chiêu | 1P nhìn được đường cong, 3P thử đánh trúng/hụt và vết rỗ tắt đúng thời gian. |
| `poison_miasma_veil` | 2 / `CLOUD` | 42 / 6 / 180 | Có hình theo chiêu | 1P trong vùng vẫn đọc địa hình; 3P xem biên và không lộ mục tiêu qua tường. |
| `poison_epidemic_burst` | 3 / `EPIDEMIC` | 70 / 8 / 280 | Có hình theo chiêu | 1P thấy khác nhau giữa mark và nổ; 3P thử giải trước ngưỡng: dấu tắt, không có nổ lan. |
| `poison_plague_deluge` | 4 / `RAIN` | 185 / 24 / 1100 | Có hình theo chiêu | 1P giữ được mục tiêu sau màn mưa; 3P mép trụ đúng, hết 5 giây không còn loop. |
| `light_beam_lance` | 1 / `RAY` | 15 / 2 / 20 | Có hình theo chiêu | 1P tia không delay bay; 3P thử undead, ray không tự tô mục tiêu miss, icon trạng thái hết đúng lúc. |
| `light_purifying_bloom` | 2 / `SELF_HEAL` | 48 / 6 / 180 | Có hình theo chiêu | 1P phân biệt dùng hụt hồi với hiệu lực thật; 3P thử người đầy máu, không debuff, ngoài phạm vi. |
| `light_solar_flare` | 3 / `CONSTELLATION_BURST` | 72 / 10 / 300 | Có hình theo chiêu | 1P đọc vụ nổ khi tắt flash; 3P quái miễn hiệu lực không có dấu blind giả. |
| `light_divine_retribution` | 4 / `PILLAR` | 190 / 24 / 1200 | Có hình theo chiêu | 1P trong trụ vẫn nhìn rõ; 3P chạy qua biên, dấu buff theo trạng thái thật; tắt shake/flash vẫn nhận rõ. |
| `shadow_dagger_strike` | 1 / `EMERGENCE` | 16 / 2 / 20 | Có hình theo chiêu | 1P thấy mũi dao dù nền tối; 3P phân biệt Ambush thật với cue mặc định. |
| `shadow_grave_grasp` | 2 / `ROOT_PATCH` | 45 / 6 / 180 | Có hình theo chiêu | 1P nhìn chân qua cụm bóng; 3P thử mob rời vùng và mob miễn Root; không kéo xuống tầng khác. |
| `shadow_mirage_slash` | 3 / `CLONE_SEQUENCE` | 78 / 8 / 320 | Có hình theo chiêu | 1P không lấp màn bởi bóng ở sát camera; 3P đọc ba góc phát và đếm đúng các nhát thật. |
| `shadow_eclipse_annihilation` | 4 / `ECLIPSE` | 195 / 20 / 1300 | Có hình theo chiêu | 1P còn nhìn được mob và HUD; 3P đọc đủ sáu nhịp trong thời lượng thật, vùng không rò qua dimension. |
| `sound_ripple_dart` | 1 / `CONE` | 15 / 2 / 18 | Có hình theo chiêu | 1P chơi tắt âm vẫn nhận xung; 3P thử mục tiêu đang cast và mục tiêu không cast. |
| `sound_barrier_wall` | 2 / `DOME` | 42 / 4 / 160 | Có hình theo chiêu | 1P nhìn xuyên vòm để chiến đấu; 3P đạn giảm sát thương đúng trạng thái, không hiểu là miễn đạn. |
| `sound_resonance_shatter` | 3 / `RESONANCE_BURST` | 75 / 8 / 300 | Có hình theo chiêu | 1P tắt nhạc vẫn có tín hiệu hình; 3P điểm rạn và debuff khớp mục tiêu trong vùng. |
| `sound_cacophony_ruin` | 4 / `SELF_SPHERE` | 190 / 22 / 1200 | Có hình theo chiêu | 1P đọc vùng khi tắt tiếng và flash; 3P không có “hit” ở các nhịp chuẩn bị, CC theo miễn trừ thật. |
| `blood_spike_lance` | 1 / `PROJECTILE` | 16 / 4 / 22 | Có hình theo chiêu | 1P thấy đầu nhọn và hướng xuyên; 3P thử hai mục tiêu và mục tiêu miễn Bleed, không có giọt giả. |
| `blood_tether_curse` | 2 / `TETHER` | 48 / 6 / 240 | Có hình theo chiêu | 1P thử mất liên kết khi xa; 3P hai đầu bám đúng thực thể, không tồn tại sau disconnect/đổi chiều không gian. |
| `blood_boiling_surge` | 3 / `ERUPTION_SPHERE` | 76 / 10 / 320 | Có hình theo chiêu | 1P thấy đường biên dưới chân; 3P địch rời vùng không có dấu mới; không tưởng là hồ chất lỏng thật. |
| `blood_crimson_dragon` | 4 / `DRAGON_RUSH` | 195 / 24 / 1300 | Có hình theo chiêu | 1P đọc hướng lao thay vì ảnh đầu đứng; 3P đặt mục tiêu hai bên kiểm tra đúng dấu hất, không dùng biểu tượng của Hỏa Xà. |
| `gravity_pulse_blast` | 1 / `CONE` | 16 / 3 / 24 | Có hình theo chiêu | 1P phân biệt đẩy với hút; 3P biên nón và hướng đẩy thực trùng, không rung camera bắt buộc. |
| `gravity_zero_field` | 2 / `GRAVITY_FIELD` | 50 / 6 / 220 | Có hình theo chiêu | 1P nhìn rìa trường và mục tiêu; 3P mob miễn treo không có cột giữ, đạn không giả bị treo. |
| `gravity_singularity_pull` | 3 / `SINGULARITY` | 82 / 10 / 340 | Có hình theo chiêu | 1P thử tên qua rìa, chỉ thấy đổi hướng thật; 3P đặt mob/tên ở nhiều góc, tâm và rìa ổn định. |
| `gravity_event_horizon` | 4 / `HORIZON` | 200 / 26 / 1400 | Có hình theo chiêu | 1P phân biệt pha ép và sụp không cần rung; 3P thử mob bay/boss và thời điểm hết Grounded. |
| `spatial_rift_blade` | 1 / `RIFT_LINE` | 18 / 3 / 24 | Có hình theo chiêu | 1P không dùng hiệu ứng méo fullscreen; 3P thử mép vết cắt và vật chắn, không lóe trúng giả. |
| `spatial_swap_matrix` | 2 / `SWAP` | 48 / 4 / 180 | Có hình theo chiêu | 1P không ép camera quay; 3P thử mất tầm nhìn và swap thành công, vụ nổ chỉ ở gốc. |
| `spatial_gate_barrage` | 3 / `PORTAL_BARRAGE` | 85 / 10 / 360 | Có hình theo chiêu | 1P đọc đích và thứ tự không bị cổng che; 3P kiểm tra đúng tám nguồn và tắt gọn khi chuỗi bị hủy. |
| `spatial_reality_severance` | 4 / `REALITY_CLEAVE` | 210 / 28 / 1500 | Có hình theo chiêu | 1P thấy vết cắt chạy qua cảnh mà không méo camera; 3P so cả hai rìa với chiều rộng/chiều dài tác dụng. |
| `chrono_velocity_arrow` | 1 / `DELAYED_RAY` | 16 / 6 / 20 | Có hình theo chiêu | 1P phân biệt chờ với ray đã đi; 3P thử hụt/trúng và xác nhận dấu charge không đoán. |
| `chrono_deceleration_zone` | 2 / `TIME_FIELD` | 50 / 6 / 200 | Có hình theo chiêu | 1P không đè crosshair; 3P xác định ra/vào vùng và tốc độ đạn thật, không có vệt “bóng ma”. |
| `chrono_paradox_reversal` | 3 / `PARADOX` | 85 / 8 / 360 | Có hình theo chiêu | 1P đọc được mark và echo là hai việc; 3P thử không có damage tích và chạm trần, không tạo cú nổ sớm. |
| `chrono_absolute_stasis` | 4 / `STASIS` | 215 / 30 / 1500 | Có hình theo chiêu | 1P không đóng băng camera; 3P so boss với mob thường và thử ngắt cast trước nhả. |
| `chaos_entropy_bolt` | 1 / `MORPHING_PROJECTILE` | 18 / 4 / 22 | Có hình theo chiêu | 1P thấy lõi và hướng dù đổi mặt; 3P kiểm tra bắn chạm tường, không lộ vệt sau khi mất đạn. |
| `chaos_rift_trap` | 2 / `TRAP` | 52 / 8 / 200 | Có hình theo chiêu | 1P người đặt đọc được vùng mà không phủ nền; 3P thử hết hạn/hủy và kích hoạt thật, không báo mục tiêu chưa dẫm. |
| `chaos_entropy_nova` | 3 / `CLUSTER_NOVA` | 88 / 12 / 360 | Có hình theo chiêu | 1P đọc lõi và tia bằng hình thay vì màu; 3P thử tâm và rìa, kiểm tra đủ tám nét nơi thật, không nhân hạt khi nhiều cast. |
| `chaos_genesis_collapse` | 4 / `GENESIS` | 220 / 35 / 1500 | Có hình theo chiêu | 1P đọc viền khi tắt rung/chớp; 3P hủy cast không còn mảng giả, vùng và block tạm hết đúng trạng thái. |
