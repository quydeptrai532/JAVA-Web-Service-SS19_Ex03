Phần 1 - Phân tích logic
1. Đánh giá cơ chế và phương thức hiện tại:

Giả định cơ chế cũ trong RefreshTokenRepository chỉ có hàm deleteByToken(String token).

Tính hiệu quả: Cơ chế này hoạt động được nhưng rất lỏng lẻo. Khi người dùng ấn "Đăng xuất" trên điện thoại, client gửi Refresh Token của điện thoại lên, server xóa nó. Xong! Nhưng server hoàn toàn "mù tịt" về việc người dùng này còn đang đăng nhập trên iPad hay PC. Do đó, các token trên thiết bị khác vẫn sống nhăn răng.

2. Các hạn chế hiện có:

Bảo mật kém khi rủi ro vật lý xảy ra: Nếu người dùng bị mất điện thoại, họ dùng PC để đổi mật khẩu hoặc đăng xuất, nhưng kẻ trộm cầm điện thoại vẫn có thể dùng Refresh Token cũ (chưa bị xóa) để lấy Access Token mới và thực hiện giao dịch.

Không định danh được nguồn gốc Token: Refresh Token hiện tại chỉ map với userId. Không có cách nào biết token nào thuộc về thiết bị nào để quản lý rủi ro hoặc hiển thị danh sách "Các thiết bị đang đăng nhập" cho người dùng xem.

Rác dữ liệu (DB Bloat): Token hết hạn nhưng không ai xóa, cứ nằm mãi trong Database. Với hệ thống hàng triệu giao dịch, bảng refresh_token sẽ phình to khổng lồ, làm chậm tốc độ query (SELECT, INSERT).

3. Đề xuất phương án cải tiến:

Gắn định danh (deviceId): Mỗi khi thiết bị xin cấp Refresh Token (lúc Login), nó phải gửi kèm một deviceId (có thể là UUID do client tự sinh và lưu ở LocalStorage/Secure Storage). Server sẽ lưu cặp (userId, deviceId, token) vào database.

Xây dựng "Kill Switch": Cung cấp API xóa token theo deviceId (Logout 1 thiết bị) và xóa toàn bộ theo userId (Logout All).

Quét rác tự động: Viết một hàm xóa token có điều kiện expiryDate < NOW(), dự định sẽ được gọi bởi một cron-job chạy ngầm (ví dụ: mỗi đêm 1 lần).