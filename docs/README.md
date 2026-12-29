# Rừng Rêu - bộ asset luyện libGDX

Chép toàn bộ nội dung trong `assets/` vào thư mục `assets/` của project libGDX. Các thư mục còn lại không cần đưa vào game.

| Thư mục | Nội dung |
| --- | --- |
| `assets/atlas/` | 4 atlas: `hero`, `enemies` (quái + boss), `fx` (hiệu ứng + vật thể), `ui` (khung, nút, icon) |
| `assets/maps/` | `level1.tmx`, `tileset.tsx`, `tileset.png` (ô 16x16) - mở được bằng Tiled |
| `assets/bg/` | 4 lớp nền parallax 480x270 lặp ngang, 1 nền phòng boss |
| `assets/ui/` | `skin.json` cho Scene2D, `font8` và `font16` có đủ dấu tiếng Việt |
| `assets/sfx/` | 25 âm thanh WAV |
| `assets/data/` | số liệu nhân vật, quái, boss, vật phẩm, rớt đồ, animation |
| `sheets/` | mỗi animation là một dải ngang, để tập `TextureRegion.split` |
| `raw/` | từng frame rời, để tập TexturePacker hoặc sửa hình |
| `preview/` | GIF từng animation, hình mẫu màn chơi, bản đồ toàn màn |

Đề bài: `ASSIGNMENT.pdf` để đọc, `ASSIGNMENT.md` để đặt trong repo và tích từng việc. Hình `preview/cac_lop_trang_bi.png` cho thấy các lớp người, giáp, mũ, kiếm tách rời.

## Quy ước

- Mọi sprite đều quay mặt sang PHẢI. Muốn quay trái thì lật ngang.
- Điểm neo (chân nhân vật), tính từ góc dưới trái của frame gốc:
  - hero: frame 96x88, neo (48, 8)
  - quái: frame 80x64, neo (40, 8). Dơi cũng dùng neo này, thân nằm cao hơn điểm neo khoảng 26 px
  - boss: frame 208x160, neo (96, 8)
- Hitbox trong `animations.json` tính từ điểm neo khi quay phải: `x, y` là góc dưới trái, `w, h` là kích thước.
- Tên region: `body/run`, `giap_sat/run`, `kiem_lua/attack1`, `slime_reu/walk`, `thach_vuong_p2/slam`, `icon/kiem_go`...
- Thứ tự vẽ nhân vật: body -> giáp -> mũ -> vũ khí, cùng một chỉ số frame.
- Atlas đã cắt viền trong suốt, nên khi vẽ phải cộng `offsetX`, `offsetY`.

## Bản quyền

Hình, âm thanh và font được tạo riêng cho bài tập này. Bạn dùng, sửa và phát hành thoải mái, kể cả thương mại.
