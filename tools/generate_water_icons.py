import os
import math
from PIL import Image, ImageDraw, ImageFilter

OUTPUT_DIR = "src/main/resources/assets/arcanaworld/textures/gui/skills/water"
os.makedirs(OUTPUT_DIR, exist_ok=True)

# BẢNG MÀU CHUYÊN NGHIỆP CÓ HUE-SHIFTING (6 BẬC RAMP)
C_TRANS = (0, 0, 0, 0)
C_DARK_OUTLINE = (6, 14, 30, 255)   # Viền đen chàm tương phản cực cao
C_SHADOW_DEEP   = (12, 35, 75, 255)  # Bóng sâu dưới đáy nước
C_BASE_BLUE     = (22, 85, 160, 255) # Màu thân khối nước chính
C_AQUA_MID      = (35, 145, 225, 255)# Vùng nhận ánh sáng
C_CYAN_GLOW     = (0, 235, 255, 255) # Lục lam phát quang ma lực
C_FOAM_WHITE    = (240, 252, 255, 255)# Bọt tuyết trắng / Tâm áp suất
C_ABYSS_PURPLE  = (55, 15, 80, 255)  # Hắc thủy tím vực sâu
C_VITAL_GREEN   = (30, 230, 150, 255)# Sinh mệnh ngọc bích
C_STEAM_CORE    = (255, 85, 45, 255) # Nhiệt lượng hơi nước sôi

def add_pixel_outline(img, outline_color=C_DARK_OUTLINE):
    """Tự động dập viền pixel 1px xung quanh toàn bộ sprite để tạo độ tương phản cho GUI Minecraft"""
    w, h = img.size
    orig_pixels = img.load()
    outlined = Image.new("RGBA", (w, h), C_TRANS)
    out_pixels = outlined.load()
    
    # Tạo lớp viền tối bằng cách nở pixel (dilation)
    for y in range(h):
        for x in range(w):
            if orig_pixels[x, y][3] > 40:
                for dx, dy in [(-1,0), (1,0), (0,-1), (0,1), (-1,-1), (1,1), (-1,1), (1,-1)]:
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h:
                        if orig_pixels[nx, ny][3] == 0:
                            out_pixels[nx, ny] = outline_color
    
    # Đè ảnh gốc lên trên viền
    outlined.paste(img, (0, 0), img)
    return outlined

def create_base():
    return Image.new("RGBA", (64, 64), C_TRANS)

# ==============================================================================
# BỘ RENDER MỚI: TẬP TRUNG KHỐI LƯỢNG - CHI TIẾT - NGHỆ THUẬT PIXEL ART
# ==============================================================================

def v2_water_jet():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Quầng sóng xung kích dẹt ở đuôi (Cavitation rings)
    d.ellipse([6, 36, 26, 58], outline=C_BASE_BLUE, width=3)
    d.ellipse([14, 28, 30, 46], outline=C_CYAN_GLOW, width=2)
    
    # 2. Thân ngọn giáo nước dày dặn, vặn xoắn khí động học
    blade_poly = [
        (16, 52), (28, 48), (44, 28), (56, 8),
        (52, 12), (32, 34), (12, 44)
    ]
    d.polygon(blade_poly, fill=C_BASE_BLUE)
    
    # 3. Lõi áp suất cực đại sáng trắng
    core_poly = [
        (22, 44), (36, 30), (55, 9), (48, 16), (30, 36)
    ]
    d.polygon(core_poly, fill=C_CYAN_GLOW)
    d.line([(24, 42), (56, 8)], fill=C_FOAM_WHITE, width=2)
    
    # 4. Đầu mũi khoan kết tinh nhọn hoắt
    d.polygon([(56, 8), (48, 6), (58, 16)], fill=C_FOAM_WHITE)
    
    # 5. Các tia nước xé gió văng xung quanh
    d.point([(42, 14), (43, 14), (50, 24), (34, 18), (20, 26)], fill=C_CYAN_GLOW)
    d.point([(48, 4), (60, 18), (38, 10)], fill=C_FOAM_WHITE)
    return add_pixel_outline(im)

def v2_aqueous_whip():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Chuôi cầm ma pháp bằng băng/tinh thể góc dưới trái
    d.polygon([(8, 54), (14, 48), (18, 52), (12, 58)], fill=C_SHADOW_DEEP)
    d.rectangle([11, 51, 15, 55], fill=C_CYAN_GLOW)
    
    # 2. Thân roi uốn lượn dạng sóng đại dương dày (4-8px)
    points = [
        (14, 50), (18, 38), (14, 24), (24, 14), 
        (38, 16), (46, 28), (42, 42), (50, 44), (56, 36)
    ]
    # Vẽ các khớp nước phồng to dần
    for i in range(len(points)-1):
        x1, y1 = points[i]
        x2, y2 = points[i+1]
        width = int(6 - (i * 0.4))
        d.line([(x1, y1), (x2, y2)], fill=C_BASE_BLUE, width=max(width, 3))
        d.line([(x1, y1), (x2, y2)], fill=C_CYAN_GLOW, width=max(width-2, 1))

    # 3. Ngọn roi nở tung bọt sóng và vung 3 mũi nước xé gió
    d.polygon([(52, 38), (58, 30), (54, 34)], fill=C_FOAM_WHITE)
    d.polygon([(54, 38), (60, 42), (54, 44)], fill=C_CYAN_GLOW)
    d.ellipse([50, 32, 58, 40], fill=C_FOAM_WHITE)
    
    # 4. Giọt nước văng theo quán tính
    d.rectangle([34, 10, 36, 12], fill=C_CYAN_GLOW)
    d.rectangle([48, 22, 50, 24], fill=C_FOAM_WHITE)
    d.rectangle([44, 48, 46, 50], fill=C_CYAN_GLOW)
    return add_pixel_outline(im)

def v2_bubble_shield():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Khối cầu mờ nền đệm
    d.ellipse([8, 8, 56, 56], fill=(15, 60, 120, 140))
    
    # 2. Vành ngoài nước sâu
    d.ellipse([8, 8, 56, 56], outline=C_BASE_BLUE, width=4)
    d.ellipse([10, 10, 54, 54], outline=C_CYAN_GLOW, width=2)
    
    # 3. Vệt phản quang lớn hình lưỡi liềm (Specular Crescent)
    d.arc([12, 12, 52, 52], start=190, end=275, fill=C_FOAM_WHITE, width=4)
    d.arc([14, 14, 50, 50], start=280, end=305, fill=C_FOAM_WHITE, width=3)
    
    # 4. Điểm sáng phụ góc đối diện (Bounce light)
    d.arc([16, 16, 48, 48], start=30, end=70, fill=C_CYAN_GLOW, width=3)
    
    # 5. Các bọt khí ma pháp nổi lơ lửng bên trong
    d.ellipse([20, 36, 26, 42], fill=C_CYAN_GLOW)
    d.point([(22, 38)], fill=C_FOAM_WHITE)
    d.ellipse([38, 20, 42, 24], fill=C_FOAM_WHITE)
    d.ellipse([34, 40, 37, 43], fill=C_CYAN_GLOW)
    return add_pixel_outline(im)

def v2_water_prison():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Quả cầu nước đặc ngầu
    d.ellipse([8, 8, 56, 56], fill=C_SHADOW_DEEP)
    d.ellipse([10, 10, 54, 54], outline=C_BASE_BLUE, width=3)
    
    # 2. Bóng đen bí ẩn (Shadow Silhouette) vẫy vùng bên trong (KHÔNG PHẢI NGƯỜI QUE)
    # Đầu ma quái
    d.ellipse([27, 18, 37, 28], fill=C_DARK_OUTLINE)
    # Thân thể và đôi tay móng vuốt giãy giụa
    body = [(25, 28), (39, 28), (42, 42), (36, 46), (28, 46), (22, 42)]
    d.polygon(body, fill=C_DARK_OUTLINE)
    # Cánh tay bám vào thành vòm cầu
    d.line([(25, 30), (16, 24)], fill=C_DARK_OUTLINE, width=3)
    d.line([(39, 30), (48, 26)], fill=C_DARK_OUTLINE, width=3)
    # Mắt đỏ rực rỉ ma khí
    d.point([(30, 22), (34, 22)], fill=(255, 60, 60, 255))
    
    # 3. Vòng đai nước xoáy tốc độ cao khóa ngoài quả cầu
    d.arc([6, 14, 58, 50], start=0, end=180, fill=C_CYAN_GLOW, width=3)
    d.arc([6, 14, 58, 50], start=180, end=360, fill=C_FOAM_WHITE, width=2)
    # Dây xích nước đan chéo
    d.line([(12, 18), (52, 46)], fill=C_CYAN_GLOW, width=2)
    d.line([(12, 46), (52, 18)], fill=C_CYAN_GLOW, width=2)
    return add_pixel_outline(im)

def v2_hydro_pump():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Họng pháo cơ khí ma thuật (Arcane Nozzle) góc trái
    d.polygon([(6, 18), (20, 22), (20, 42), (6, 46)], fill=C_SHADOW_DEEP)
    d.rectangle([14, 20, 22, 44], fill=C_BASE_BLUE)
    d.rectangle([18, 24, 24, 40], fill=C_CYAN_GLOW)
    
    # 2. Luồng tia cao áp khổng lồ (rộng 18px) quét ngang
    beam_outer = [(22, 26), (58, 14), (60, 50), (22, 38)]
    d.polygon(beam_outer, fill=C_BASE_BLUE)
    beam_mid = [(23, 28), (58, 18), (60, 46), (23, 36)]
    d.polygon(beam_mid, fill=C_AQUA_MID)
    beam_core = [(24, 30), (58, 24), (60, 40), (24, 34)]
    d.polygon(beam_core, fill=C_CYAN_GLOW)
    # Lõi plasma nước trắng tinh
    d.polygon([(24, 31), (58, 29), (60, 35), (24, 33)], fill=C_FOAM_WHITE)
    
    # 3. Ba vòng sóng áp lực phản lực (Conical Shockwaves)
    d.arc([16, 12, 32, 52], start=90, end=270, fill=C_FOAM_WHITE, width=3)
    d.arc([26, 8, 44, 56], start=90, end=270, fill=C_CYAN_GLOW, width=2)
    d.arc([38, 4, 56, 60], start=90, end=270, fill=C_FOAM_WHITE, width=2)
    return add_pixel_outline(im)

def v2_deluge_barrier():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Chân đế vực nước gầm thét
    d.rectangle([8, 50, 56, 58], fill=C_SHADOW_DEEP)
    d.ellipse([10, 48, 54, 54], fill=C_BASE_BLUE)
    
    # 2. Màn tường nước đổ sầm từ trên xuống (Thác nước thẳng đứng)
    d.polygon([(12, 10), (52, 10), (54, 50), (10, 50)], fill=C_BASE_BLUE)
    
    # 3. Các cột áp lực nước chảy cuồn cuộn
    for x in range(16, 50, 6):
        d.line([(x, 10), (x, 48)], fill=C_AQUA_MID, width=2)
        d.line([(x+2, 12), (x+2, 46)], fill=C_CYAN_GLOW, width=2)
        d.point([(x+2, 20), (x+2, 34)], fill=C_FOAM_WHITE)
        
    # 4. Bọt sóng cuộn dữ dội ở đỉnh tường
    for bx in range(12, 52, 8):
        d.ellipse([bx-2, 6, bx+6, 14], fill=C_FOAM_WHITE)
        d.ellipse([bx, 8, bx+4, 12], fill=C_CYAN_GLOW)
        
    # 5. Mũi tên ma thuật va vào tường bị gãy làm đôi và bật ngược ra
    d.line([(4, 28), (11, 31)], fill=(210, 160, 80, 255), width=2) # Thân tên
    d.line([(10, 34), (6, 38)], fill=(160, 110, 50, 255), width=2) # Đoạn gãy
    d.ellipse([9, 29, 15, 35], fill=C_FOAM_WHITE) # Vết nổ bọt khi va chạm
    return add_pixel_outline(im)

def v2_vital_surge():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Giọt nước sinh mệnh lớn bao phủ trọn khung hình
    drop_outer = [
        (32, 4), (46, 20), (54, 38), (46, 54), 
        (32, 60), (18, 54), (10, 38), (18, 20)
    ]
    d.polygon(drop_outer, fill=C_BASE_BLUE)
    drop_inner = [
        (32, 8), (43, 22), (50, 37), (43, 50), 
        (32, 56), (21, 50), (14, 37), (21, 22)
    ]
    d.polygon(drop_inner, fill=C_AQUA_MID)
    
    # 2. Trái tim sinh mệnh ngọc bích phát sáng ở trung tâm
    d.ellipse([21, 24, 32, 35], fill=C_VITAL_GREEN)
    d.ellipse([32, 24, 43, 35], fill=C_VITAL_GREEN)
    d.polygon([(21, 31), (43, 31), (32, 46)], fill=C_VITAL_GREEN)
    # Lõi tim sáng
    d.ellipse([25, 27, 29, 31], fill=C_FOAM_WHITE)
    d.ellipse([35, 27, 39, 31], fill=C_FOAM_WHITE)
    
    # 3. Vết nứt tím "Nợ Sinh Lực" (Vital Debt) rạch đôi trái tim
    crack_pts = [(32, 24), (30, 30), (34, 36), (31, 42), (32, 46)]
    d.line(crack_pts, fill=C_ABYSS_PURPLE, width=3)
    d.line(crack_pts, fill=(210, 80, 255, 255), width=1)
    
    # 4. Viền phản quang giọt nước ngoài cùng
    d.arc([14, 12, 42, 50], start=160, end=230, fill=C_FOAM_WHITE, width=2)
    return add_pixel_outline(im)

def v2_abyssal_grasp():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Hố xoáy hắc thủy sâu hun hút ở đáy
    d.ellipse([6, 42, 58, 60], fill=C_DARK_OUTLINE)
    d.ellipse([10, 44, 54, 58], fill=C_ABYSS_PURPLE)
    d.ellipse([18, 47, 46, 55], fill=C_SHADOW_DEEP)
    
    # 2. Cổ tay quái vật trồi lên mạnh mẽ
    d.polygon([(22, 36), (42, 36), (38, 52), (24, 52)], fill=C_ABYSS_PURPLE)
    
    # 3. Bàn tay móng vuốt khổng lồ chĩa lên
    # Ngón cái
    d.polygon([(22, 36), (14, 28), (12, 20), (18, 26), (24, 34)], fill=C_BASE_BLUE)
    # Ngón trỏ
    d.polygon([(26, 34), (24, 16), (26, 8), (30, 18), (30, 34)], fill=C_AQUA_MID)
    # Ngón giữa (dài nhất)
    d.polygon([(31, 34), (34, 12), (38, 6), (38, 18), (36, 34)], fill=C_BASE_BLUE)
    # Ngón áp út & út
    d.polygon([(36, 34), (46, 16), (50, 12), (46, 24), (40, 36)], fill=C_ABYSS_PURPLE)
    
    # 4. Móng vuốt sắc nhọn phát sáng lục lam ma mị
    for cl in [(12, 20), (26, 8), (38, 6), (50, 12)]:
        d.rectangle([cl[0]-1, cl[1]-1, cl[0]+2, cl[1]+2], fill=C_CYAN_GLOW)
        d.point([cl], fill=C_FOAM_WHITE)
        
    # 5. Giọt nước độc màu tím chảy ròng ròng
    d.line([(20, 32), (20, 38)], fill=C_ABYSS_PURPLE, width=2)
    d.line([(44, 30), (44, 40)], fill=C_ABYSS_PURPLE, width=2)
    return add_pixel_outline(im)

def v2_boiling_steam_vent():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Van ma pháp kim loại nứt toác ở đáy
    d.polygon([(10, 48), (54, 48), (50, 58), (14, 58)], fill=C_DARK_OUTLINE)
    d.rectangle([16, 50, 48, 54], fill=C_SHADOW_DEEP)
    d.line([(18, 52), (46, 52)], fill=C_STEAM_CORE, width=2)
    
    # 2. Cụm mây hơi nước sôi bốc cuồn cuộn lấp đầy canvas
    # Tầng mây xanh biển đậm phía sau
    d.ellipse([10, 18, 38, 44], fill=C_BASE_BLUE)
    d.ellipse([26, 16, 54, 42], fill=C_BASE_BLUE)
    # Tầng mây sương trắng đục dâng trào
    d.ellipse([14, 12, 36, 34], fill=C_FOAM_WHITE)
    d.ellipse([28, 8, 50, 30], fill=C_FOAM_WHITE)
    d.ellipse([20, 20, 44, 42], fill=C_CYAN_GLOW)
    
    # 3. Lõi nhiệt lượng nung đỏ rực (Thermodynamic Core)
    d.ellipse([24, 26, 40, 40], fill=C_STEAM_CORE)
    d.ellipse([28, 30, 36, 36], fill=(255, 200, 60, 255))
    
    # 4. Tia áp lực phun xì ra ngoài
    d.line([(22, 48), (18, 36)], fill=C_STEAM_CORE, width=2)
    d.line([(42, 48), (46, 36)], fill=C_STEAM_CORE, width=2)
    d.point([(20, 10), (46, 6), (52, 22), (12, 16)], fill=C_FOAM_WHITE)
    return add_pixel_outline(im)

def v2_tidal_surge():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Đáy biển đen thẳm
    d.polygon([(6, 56), (58, 56), (58, 46), (6, 46)], fill=C_SHADOW_DEEP)
    
    # 2. Thân ngọn sóng khổng lồ hình móc câu (Đại hải ba đào)
    wave_body = [
        (6, 46), (16, 38), (28, 26), (44, 12), 
        (56, 14), (54, 26), (40, 34), (28, 42), (18, 46)
    ]
    d.polygon(wave_body, fill=C_BASE_BLUE)
    
    # 3. Các đường gân nước cuộn theo chiều sóng
    d.arc([10, 18, 52, 54], start=180, end=290, fill=C_CYAN_GLOW, width=3)
    d.arc([16, 24, 46, 52], start=180, end=290, fill=C_AQUA_MID, width=2)
    
    # 4. Ngọn sóng quặp xuống tạo thành bọt tuyết hình răng sói
    d.polygon([(44, 12), (48, 22), (42, 18), (40, 26), (36, 20)], fill=C_FOAM_WHITE)
    d.ellipse([46, 10, 58, 22], fill=C_FOAM_WHITE)
    d.ellipse([50, 14, 56, 20], fill=C_CYAN_GLOW)
    
    # 5. Bọt nước bắn tung tóe phía trước ngọn sóng
    for pt in [(34, 28), (30, 32), (48, 30), (56, 28), (58, 36)]:
        d.rectangle([pt[0], pt[1], pt[0]+2, pt[1]+2], fill=C_FOAM_WHITE)
    return add_pixel_outline(im)

def v2_maelstrom_judgement():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Các vành đai sóng chấn xung kích đa tầng
    d.ellipse([4, 4, 60, 60], outline=C_SHADOW_DEEP, width=3)
    d.ellipse([8, 8, 56, 56], outline=C_BASE_BLUE, width=2)
    d.ellipse([14, 14, 50, 50], outline=C_CYAN_GLOW, width=3)
    
    # 2. Xoáy nước xoắn ốc hút vật chất vào tâm (Spiral Arms)
    for rot in range(4):
        angle = rot * (math.pi / 2)
        pts = []
        for step in range(12):
            r = 24 - step * 1.6
            a = angle + step * 0.35
            pts.append((32 + int(math.cos(a) * r), 32 + int(math.sin(a) * r)))
        for i in range(len(pts)-1):
            d.line([pts[i], pts[i+1]], fill=C_FOAM_WHITE if step > 6 else C_CYAN_GLOW, width=2)
            
    # 3. Hố đen kỳ dị áp suất âm ở trung tâm (Black-Hole Singularity)
    d.ellipse([22, 22, 42, 42], fill=C_DARK_OUTLINE)
    d.ellipse([25, 25, 39, 39], fill=C_ABYSS_PURPLE)
    d.ellipse([28, 28, 36, 36], fill=C_CYAN_GLOW)
    d.ellipse([30, 30, 34, 34], fill=C_FOAM_WHITE)
    return add_pixel_outline(im)

def v2_torrential_spear():
    im = create_base()
    d = ImageDraw.Draw(im)
    # 1. Cán thương nước dày dặn chéo từ góc (8, 56) đến (52, 12)
    d.line([(10, 54), (48, 16)], fill=C_BASE_BLUE, width=6)
    d.line([(12, 52), (46, 18)], fill=C_CYAN_GLOW, width=3)
    d.line([(14, 50), (44, 20)], fill=C_FOAM_WHITE, width=1)
    
    # 2. Mũi thương đại dương khổng lồ, góc cạnh kết tinh
    spear_head = [
        (58, 6), (44, 10), (42, 16), (50, 24), (54, 20)
    ]
    d.polygon(spear_head, fill=C_FOAM_WHITE)
    d.polygon([(54, 10), (46, 14), (50, 18)], fill=C_CYAN_GLOW)
    
    # 3. Hai lưỡi ngạnh phụ hai bên cán
    d.polygon([(40, 24), (34, 20), (38, 28)], fill=C_AQUA_MID)
    d.polygon([(46, 30), (50, 36), (42, 34)], fill=C_AQUA_MID)
    
    # 4. Vòng xoáy ốc bao bọc thân thương
    d.arc([18, 28, 36, 46], start=45, end=225, fill=C_CYAN_GLOW, width=3)
    d.arc([26, 20, 44, 38], start=225, end=405, fill=C_FOAM_WHITE, width=3)
    return add_pixel_outline(im)

# Danh sách cập nhật các kỹ năng trọng yếu cần cải tiến ngay
V2_GENERATORS = {
    "water_jet.png": v2_water_jet,
    "aqueous_whip.png": v2_aqueous_whip,
    "bubble_shield.png": v2_bubble_shield,
    "water_prison.png": v2_water_prison,
    "hydro_pump.png": v2_hydro_pump,
    "deluge_barrier.png": v2_deluge_barrier,
    "vital_surge.png": v2_vital_surge,
    "abyssal_grasp.png": v2_abyssal_grasp,
    "boiling_steam_vent.png": v2_boiling_steam_vent,
    "tidal_surge.png": v2_tidal_surge,
    "maelstrom_judgement.png": v2_maelstrom_judgement,
    "torrential_spear.png": v2_torrential_spear
}

if __name__ == "__main__":
    print(f"--- BẮT ĐẦU CẢI THIỆN ĐỒ HỌA PIXEL-ART V2 CHO HỆ THỦY ---")
    for filename, func in V2_GENERATORS.items():
        img = func()
        path = os.path.join(OUTPUT_DIR, filename)
        img.save(path, format="PNG")
        print(f"[NÂNG CẤP THÀNH CÔNG] -> {filename}")
    print("\nĐã đại tu xong các icon bị lỗi hình học thô!")