# Phân tích Logic và Thực hiện

## Phần 1: Phân tích logic

Trong mã nguồn lỗi của `JwtAuthenticationFilter`, vấn đề chính nằm ở dòng code:
```java
if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt, null)) {
```
Phương thức `validateToken` trong `JwtTokenProvider` (theo thiết kế yêu cầu) cần một đối tượng `UserDetails` để thực hiện kiểm tra tính hợp lệ của token, bao gồm cả việc so sánh tên người dùng trong token với tên người dùng thực tế. Việc truyền `null` vào tham số thứ hai khiến:
1. Phương thức `validateToken` có thể ném ra ngoại lệ `NullPointerException` khi cố gắng truy cập `userDetails.getUsername()`.
2. Hoặc nếu có kiểm tra null bên trong, nó có thể trả về `false`, dẫn đến việc xác thực luôn thất bại.
3. Luồng xử lý không tải `UserDetails` trước khi xác thực token, điều này không đúng với quy trình xác thực JWT thông thường nơi chúng ta cần thông tin người dùng để thiết lập ngữ cảnh bảo mật (`SecurityContext`).

## Phần 2: Thực thi

Tôi đã thực hiện các thay đổi sau để giải quyết vấn đề:
1. **Cập nhật `JwtAuthenticationFilter`**:
   - Trích xuất `username` từ JWT trước.
   - Tải `UserDetails` từ `userDetailsService`.
   - Gọi `tokenProvider.validateToken(jwt, userDetails)` với đầy đủ thông tin.
   - Thiết lập `Authentication` vào `SecurityContextHolder` nếu xác thực thành công.
2. **Triển khai `JwtTokenProvider`**:
   - Phương thức `validateToken` hiện tại kiểm tra tính hợp lệ của chữ ký, thời hạn và so sánh tên người dùng.
3. **Cấu hình Bảo mật**:
   - Sử dụng `SecurityFilterChain` để cấu hình stateless session.
   - Đảm bảo `JwtAuthenticationFilter` chạy trước `UsernamePasswordAuthenticationFilter`.
   - Phân quyền cho các API quản lý sản phẩm chỉ dành cho `EMPLOYEE` hoặc `ADMIN`.
4. **API Quản lý hàng tồn kho**:
   - Triển khai `ProductController` với các chức năng thêm, sửa, xóa, liệt kê sản phẩm.
   - Triển khai `AuthController` để đăng ký và đăng nhập nhận JWT.

