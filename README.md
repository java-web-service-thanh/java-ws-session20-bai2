# BT2 - Artwork Gallery

Dự án triển khai JWT Stateless với Access Token và Refresh Token cho hệ thống quản lý phòng tranh.

Tài khoản mẫu:

- `curator` / `123456` có quyền `ROLE_ADMIN`
- `artist1` / `123456` có quyền `ROLE_ARTIST`
- `artist2` / `123456` có quyền `ROLE_ARTIST`

Điểm chính của bài:

- Filter luôn kiểm tra JWT hợp lệ và kiểm tra thêm trạng thái phiên đăng nhập trong DB.
- API `/api/gallery/artworks` dùng Stream API để lọc dữ liệu theo vai trò.
- Khi logout, mọi phiên còn hiệu lực của tài khoản sẽ bị thu hồi bằng Stream API.
