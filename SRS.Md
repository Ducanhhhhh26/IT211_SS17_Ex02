Vận dụng cơ bản: Bảo mật API: Quản lý hàng tồn kho
Bối cảnh & Nghiệp vụ

Bạn đang phát triển hệ thống quản lý hàng tồn kho cho một chuỗi cửa hàng bán lẻ. Các API như thêm sản phẩm, cập nhật số lượng, xóa sản phẩm chỉ được phép truy cập bởi nhân viên đã đăng nhập và có quyền tương ứng. Bạn cần tích hợp JWT vào Spring Security để bảo vệ các API này.

Quy tắc nghiệp vụ

Mọi API quản lý hàng tồn kho phải yêu cầu xác thực bằng JWT (Bearer Token).
JwtAuthenticationFilter phải hoạt động trước UsernamePasswordAuthenticationFilter.
Vấn đề hiện tại

Sau khi triển khai JwtAuthenticationFilter và SecurityConfig, người dùng vẫn không thể truy cập các API được bảo vệ mặc dù đã gửi JWT hợp lệ. Hệ thống trả về lỗi 403 Forbidden hoặc không nhận diện được thông tin xác thực từ JWT.

Mã nguồn

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import com.example.project.jwt.JwtTokenProvider; // Giả sử có lớp này

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt, null)) { // Lỗi logic ở đây
                String username = tokenProvider.getUsernameFromJWT(jwt);
                // Đoạn code này sẽ không bao giờ được gọi nếu tokenProvider.validateToken(jwt, null) fails
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }
        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
Yêu cầu nộp bài

Phần 1 - Phân tích logic: Phân tích mã_nguồn_lỗi của JwtAuthenticationFilter và JwtTokenProvider (tham chiếu tài liệu Lesson 3). Chỉ ra điểm không nhất quán trong cách chúng tương tác với nhau, đặc biệt là với phương thức validateToken. Trong JwtAuthenticationFilter, phương thức tokenProvider.validateToken(jwt, null) được gọi. Tuy nhiên, theo JwtTokenProvider mẫu, phương thức validateToken yêu cầu một đối tượng UserDetails để so sánh username. Việc truyền null vào đây sẽ khiến phương thức validateToken (nếu được triển khai đúng như tài liệu gốc) không thể thực hiện kiểm tra username.equals(userDetails.getUsername()) và có thể trả về false hoặc ném ngoại lệ, ngăn cản việc thiết lập Authentication vào SecurityContextHolder. Do đó, người dùng không được xác thực đúng cách.
Phần 2 - Thực thi: Chỉnh sửa JwtAuthenticationFilter để giải quyết vấn đề. Đảm bảo rằng JWT được trích xuất, xác thực và ngữ cảnh bảo mật được thiết lập đúng cách. Bạn cần đảm bảo tokenProvider.validateToken nhận đủ tham số cần thiết sau khi UserDetails đã được tải.