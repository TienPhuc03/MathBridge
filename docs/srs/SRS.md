# Đặc tả yêu cầu phần mềm (SRS) — MathBridge

| Thuộc tính | Nội dung |
|---|---|
| Hệ thống | MathBridge — hệ thống quản lý trung tâm Toán học |
| Phiên bản | **v0.1** (bản nháp đầu) |
| Ngày | 26/12/2026 |
| Trạng thái | Bản nháp, **chưa được nhóm duyệt** (xem mục 12) |
| Jira | Epic MB-5 (công khai, xác thực, thanh toán), MB-6 (portal học sinh và giáo viên). Story tạo ở MB-35 |
| Nguồn | Mã nguồn nhánh `main` (`mathbridge-backend`, `mathbridge-frontend`); Confluence MB-23 và MB-24 (phiên bản cập nhật 24/12/2026); quy tắc nghiệp vụ MB-28 chốt 23/12/2026 |

**Nhãn xác minh:**
- **[Đã xác minh]**: có bằng chứng trực tiếp trong code, tài liệu hoặc kết quả chạy thử.
- **[Suy luận]**: suy ra từ code, cần chạy hoặc hỏi chủ repo để xác nhận.
- **[Thiếu]**: chưa có thông tin, phải hỏi (xem mục 10).
- **[Đề xuất]**: yêu cầu nhóm đề xuất, chưa có trên Confluence và chưa có trong code.

**Quy ước:** đường dẫn file tương đối từ `MathBridge_-main/`. Mã yêu cầu theo Confluence MB-23 và MB-24, không dùng mã cũ trong `BAO_CAO_DANH_GIA_REPO.md` (xem mục 11).

---

## 0. Phạm vi của v0.1

- Phủ **32 yêu cầu** đã có trên Confluence: PUB (6), AUTH (7), PAY (4), STU (7), TEA (8).
- **Chưa phủ:** cố vấn (COV) và admin (ADM). Hai mục này chỉ là khung, sẽ viết ở Sprint 3 (MB-42, MB-43, MB-44).
- Quy tắc nghiệp vụ đã chốt ở MB-28 (mục 7) là **kết quả mong đợi** cho kiểm thử. Khi code khác với quy tắc này, đó là lỗi cần ghi Bug (mục 9), không sửa SRS cho khớp code.
- Sprint 2 và 3 không sửa code ứng dụng (`mathbridge-backend/src/main`, `mathbridge-frontend`), nên mục 9 chỉ ghi nhận lỗi.

---

## 1. Giới thiệu

### 1.1 Mục đích
Tài liệu mô tả các yêu cầu chức năng và phi chức năng của MathBridge để làm cơ sở cho việc thiết kế test case, kiểm thử và báo cáo lỗi của nhóm.

### 1.2 Phạm vi hệ thống
Gồm: website công khai (trang chủ, khóa học, giáo viên, liên hệ, tuyển dụng, chatbot); đăng ký lớp học; thanh toán bằng tiền mặt và MoMo; bốn cổng đăng nhập (học sinh, giáo viên, cố vấn, admin); REST API Spring Boot; cơ sở dữ liệu SQL Server.

**Ngoài phạm vi:** tab Tin nhắn (dữ liệu giả lập), tab Điểm danh (chưa có backend), triển khai production.

### 1.3 Đối tượng đọc
Nhóm kiểm thử, chủ repo, giảng viên hướng dẫn.

### 1.4 Thuật ngữ

| Thuật ngữ | Nghĩa |
|---|---|
| Lớp (LH, `courseId`) | Một lớp học của một chương trình, có trạng thái (mục 5.3) |
| Chương trình (CT) | Nhóm lớp theo khóa học, ví dụ Toán lớp 6 |
| Đăng ký chờ (pending) | Đăng ký lớp của khách chưa có tài khoản, tạo tài khoản và đăng ký ở trạng thái chờ thanh toán |
| IPN | Thông báo kết quả thanh toán từ MoMo gửi về server |
| JWT | Token xác thực gửi trong header `Authorization: Bearer` |
| R001 đến R005 | Mã vai trò: R001 học sinh, R002 giáo viên, R003 cố vấn, R005 admin. R004 chưa rõ (câu hỏi Q4) |
| Cố vấn (tutor) | Nhân viên theo dõi học sinh được phân công (portal `tutor`) |
| Portal | Cổng làm việc theo vai trò: học sinh, giáo viên, cố vấn, admin |

### 1.5 Tài liệu tham khảo
- Confluence MathBridge_Docs: MB-23 (yêu cầu công khai, xác thực, thanh toán; bản 24/12/2026), MB-24 (yêu cầu portal học sinh và giáo viên; bản 24/12/2026), MB-12 (Test Plan v1.0, 18/12/2026, nhóm viết ở Sprint 1).
- Confluence `Retrospective: MB Sprint 1` (23/12/2026): trang mẫu, chưa có nội dung.
- `BAO_CAO_DANH_GIA_REPO.md` (thư mục gốc dự án): đánh giá hiện trạng, danh sách lỗi C1–C5, H1–H10, M1–M11.
- `SPRINT_2_THE_VA_QUY_TAC.md`: quy tắc Sprint 2, danh sách thẻ.
- `MathBridge_-main/docs/TEST_DATA_ACCOUNTS.md`: tài khoản demo.
- `MathBridge_-main/docs/payments/momo-integration.md`: tích hợp MoMo.

---

## 2. Mô tả tổng quan

### 2.1 Kiến trúc
- **Backend:** Spring Boot 3.2.0, Spring Security với OAuth2 Resource Server (JWT HS256), Spring Data JPA, SQL Server. Khai báo Java 17, chạy và kiểm thử trên JDK 21 [Đã xác minh] `pom.xml`, `BAO_CAO` §0.2.
- **Frontend:** HTML, CSS, JavaScript thuần (ES module), không framework, gọi API bằng `fetch`, phục vụ bằng `python -m http.server 8000` [Đã xác minh] `run-frontend.bat`.
- **Tích hợp:** MoMo sandbox (thanh toán), Gemini API (chatbot).

### 2.2 Vai trò người dùng

| Vai trò | Mã | Quyền chính | Cổng vào |
|---|---|---|---|
| Khách | — | Xem thông tin công khai, đăng ký lớp chờ, liên hệ, nộp hồ sơ | Website |
| Học sinh | R001 | Xem lớp, lịch, điểm, bài tập; nộp bài; đánh giá; thanh toán; hỗ trợ | `pages/login.html` |
| Giáo viên | R002 | Quản lý bài tập, buổi học, điểm số của lớp đang dạy | `portal/LoginPortal.html` |
| Cố vấn | R003 | Theo dõi học sinh được phân công, tư vấn, thanh toán, hỗ trợ | `portal/LoginPortal.html` |
| Admin | R005 | Quản trị toàn bộ dữ liệu, tài khoản, phân quyền | `portal/admin/login.html` |
| Hệ thống MoMo | — | Gửi IPN và redirect kết quả thanh toán | API |

### 2.3 Môi trường vận hành (kiểm thử)
- SQL Server chạy bằng Docker, container `mathbridge-mssql`, cổng 1433 [Đã xác minh] `BAO_CAO` §0.2.
- Backend profile `local`. Cổng: MB-12 ghi 8080, `BAO_CAO` §0.2 ghi 8091. [Thiếu] xác nhận cổng thực tế.
- Frontend `http://localhost:8000` [Đã xác minh] `run-frontend.bat`.
- Trình duyệt kiểm thử: Chrome và Edge (MB-12), độ phân giải desktop 1366×768 và 1920×1080 (MB-12). Firefox và màn hình 375×812 thêm theo MB-41 [Đề xuất].

### 2.4 Ràng buộc
- Không sửa code ứng dụng trong Sprint 2 và 3 [Đã xác minh] `SPRINT_2_THE_VA_QUY_TAC.md` quy tắc 8.
- Dữ liệu test dùng SĐT và email giả, tiền tố `TEST_` [Đã xác minh] `BAO_CAO` §4.5.
- Chỉ kiểm thử bảo mật trên localhost và dữ liệu demo [Đã xác minh] MB-37.

### 2.5 Giả định
- Khóa MoMo sandbox và khóa Gemini có thể chưa được cấu hình (giá trị `CHANGE_ME`). Khi đó các luồng MoMo và chatbot phải kiểm bằng mock hoặc kiểm xử lý lỗi. `ChatService` có giá trị mặc định placeholder; `payment/*` bắt buộc có cấu hình MoMo, thiếu thì ứng dụng không khởi động [Đã xác minh] `BAO_CAO` §2.5.
- Dữ liệu mẫu trong `database/seed_demo.sql` là dữ liệu giả, không có bài tập, điểm, yêu cầu hỗ trợ đầy đủ [Đã xác minh] MB-24 mục 3.

### 2.6 Phụ thuộc
MoMo sandbox, Gemini API, SQL Server (Docker), JDK 21, Maven, Python (cho frontend).

---

## 3. Yêu cầu chức năng

Mỗi yêu cầu có mã `REQ-<PHÂN HỆ>-<STT>`. Cột **Đối chiếu code** ghi kết quả so sánh với mã nguồn. Tiêu chí chấp nhận đầy đủ dạng Given/When/Then nằm trên Confluence MB-23 và MB-24.

### 3.1 Trang công khai (PUB) — 6 yêu cầu

| Mã | Yêu cầu | Nguồn | Đối chiếu code |
|---|---|---|---|
| REQ-PUB-001 | Khách xem trang chủ và danh sách cơ sở đào tạo (tên, địa chỉ, hotline, giờ mở cửa) lấy từ CSDL, không lỗi console hay CORS. | MB-23 | Có endpoint `GET /api/public/centers`, trả HTTP 200 [Đã xác minh] |
| REQ-PUB-002 | Khách xem danh sách khóa học, lọc theo chương trình và điều kiện, xem chi tiết lớp và số học viên đã ghi danh. Không có kết quả thì hiển thị thông báo rỗng. | MB-23 | Có endpoint `CourseController` [Đã xác minh]. Chưa kiểm giao diện |
| REQ-PUB-003 | Khách xem danh sách giáo viên (họ tên, chuyên môn, kinh nghiệm) và các lớp của từng giáo viên. | MB-23 | Có endpoint `NhanVienController` [Đã xác minh] |
| REQ-PUB-004 | Khách gửi form liên hệ. Thành công thì trả HTTP 200 và lưu vào bảng `LienHeTuVan`. Thiếu trường hoặc email, SĐT sai định dạng thì báo lỗi và không tạo bản ghi. | MB-23 | Có endpoint `POST /api/public/contact` [Đã xác minh]. Chưa kiểm xác thực dữ liệu |
| REQ-PUB-005 | Khách xem tin tuyển dụng, xem chi tiết theo slug, nộp hồ sơ kèm CV (`multipart/form-data`). File hợp lệ thì lưu thành công. Thiếu trường hoặc file không hợp lệ thì báo lỗi rõ ràng. | MB-23 | Có endpoint `CareersController`. **Lệch:** file trùng tên bị ghi đè (M8) |
| REQ-PUB-006 | Khách hỏi chatbot. Nếu cấu hình Gemini hợp lệ thì có câu trả lời. Nếu khóa đang là `CHANGE_ME` thì xử lý lỗi êm, không làm sập trang. | MB-23 | Chatbot không yêu cầu đăng nhập, có endpoint `/test` và không giới hạn tần suất (H4) [Đã xác minh] |

### 3.2 Xác thực và phân quyền (AUTH) — 7 yêu cầu

| Mã | Yêu cầu | Nguồn | Đối chiếu code |
|---|---|---|---|
| REQ-AUTH-001 | Đăng nhập bằng email và mật khẩu qua `POST /api/public/auth/login`. Tài khoản `active` hoặc `pending` đúng thông tin thì trả HTTP 200, `success = true`, JWT (HS256), `tokenType = Bearer`, `expiresIn > 0`, thông tin tài khoản và danh sách vai trò. Tài khoản `INACTIVE` hoặc `LOCKED`, sai email hoặc mật khẩu, thiếu trường thì trả HTTP 401 và `token = null`. | MB-23, MB-28 (BR-04, BR-06) | **Lệch:** so sánh mật khẩu dạng văn bản thường (C2); chỉ chặn `LOCK`, chưa chặn `LOCKED` và `INACTIVE` (H5) [Đã xác minh] `AuthService.java:52` |
| REQ-AUTH-002 | Cổng học sinh (`pages/login.html`): tài khoản R001 đăng nhập thành công, lưu phiên trong `localStorage` và về trang chủ. Tài khoản không có R001 bị báo "Trang này chỉ dành cho học sinh" và không đăng nhập. Để trống email hoặc mật khẩu thì báo lỗi trước khi gọi API. | MB-23 | [Suy luận] cần kiểm giao diện |
| REQ-AUTH-003 | Cổng giáo viên và cố vấn (`portal/LoginPortal.html`): R002 chuyển đến `portal/teacher`, R003 chuyển đến `portal/tutor`. R001 và R005 bị từ chối. | MB-23 | [Suy luận] cần kiểm giao diện |
| REQ-AUTH-004 | Cổng admin (`portal/admin/login.html`): R005 vào được dashboard quản trị. Tài khoản không có R005 bị từ chối. | MB-23 | [Suy luận] cần kiểm giao diện |
| REQ-AUTH-005 | Khách đăng ký tài khoản học sinh qua tab Đăng ký của `pages/login.html` (gọi `POST /api/public/enroll/pending`). Tạo tài khoản R001 trạng thái `pending`, ghi nhận đăng ký lớp. **Phản hồi không chứa mật khẩu.** SĐT phải là 10 số di động. Đăng ký trùng lớp trả HTTP 400. | MB-23, MB-28 (BR-05) | **Lệch:** trả mật khẩu khi SĐT đã có tài khoản (C1); in mật khẩu ra console (C3); ghi danh ngay, không chờ thanh toán (H5) |
| REQ-AUTH-006 | Mọi API `/api/portal/**` yêu cầu JWT hợp lệ. Không có token, token hết hạn hoặc giả mạo thì trả HTTP 401. Token đúng nhưng sai vai trò thì trả HTTP 403. Mỗi nhóm đường dẫn có quy tắc vai trò tương ứng. | MB-23, [Đã xác minh] `SecurityConfig` | **Lệch:** `/api/public/giaovien/**` và `/api/public/nhanvien/**` không cần token và ghi được dữ liệu (C4); `/api/portal/tutor/**` không có quy tắc vai trò, học sinh gọi được HTTP 200 (H5); IPN MoMo bị 401 (C5); quy tắc `/api/portal/covan/**` cho R003 không khớp đường dẫn thực tế `/api/portal/tutor/**` |
| REQ-AUTH-007 | Đăng xuất xóa toàn bộ khóa phiên trong `localStorage` (`mb_auth`, `mb_token`, `mb_user_id`, `mb_user_roles`…) và chuyển về trang đăng nhập. Truy cập lại portal phải đăng nhập lại. | MB-23 | [Thiếu] chưa có bằng chứng kiểm chứng |

### 3.3 Đăng ký lớp và thanh toán (PAY) — 4 yêu cầu trên Confluence, 2 yêu cầu đề xuất

| Mã | Yêu cầu | Nguồn | Đối chiếu code |
|---|---|---|---|
| REQ-PAY-001 | Khách chưa đăng nhập đăng ký lớp chờ xác nhận bằng `POST /api/public/enroll/pending` với họ tên, SĐT 10 số di động, email và `courseId`. Lớp **Đang mở** hoặc **Đang tuyển sinh** được nhận. Lớp **Tạm dừng** hoặc **Đã kết thúc** bị từ chối (HTTP 400). Không đăng ký trùng lớp (HTTP 400). Học sinh chỉ chính thức vào lớp sau khi thanh toán (BR-05). Phản hồi không chứa mật khẩu. | MB-23, MB-28 (BR-03, BR-05) | **Lệch:** chấp nhận trạng thái `Dự Kiến` và không có `Đang tuyển sinh` (BR-03); ghi danh ngay (H5); trả mật khẩu (C1) |
| REQ-PAY-002 | Học sinh đã đăng nhập (R001) tạo hóa đơn tiền mặt bằng `POST /api/portal/payment/cash`, số tháng ≥ 1. Không có JWT thì HTTP 401. Số tháng ≤ 0, thiếu trường hoặc lớp không nhận đăng ký thì HTTP 400. | MB-23 | Có endpoint `PaymentCashController` [Đã xác minh]. [Suy luận] cần kiểm quy tắc trạng thái lớp |
| REQ-PAY-003 | Học sinh tạo giao dịch MoMo bằng `POST /api/portal/payment/momo/create`. Thành công trả `payUrl`, `orderId`, `amount`, `deeplink`. Tổng tiền = giá tháng × số tháng. Không có JWT thì HTTP 401. Lớp không nhận đăng ký hoặc MoMo trả lỗi thì HTTP 400. | MB-23 | `PaymentMomo.createPayment` [Đã xác minh]. Khóa sandbox có thể chưa cấu hình, cần mock |
| REQ-PAY-004 | Khi MoMo gửi IPN (`POST /api/portal/payment/momo/ipn`), hoặc người dùng được redirect về `GET .../callback`, hoặc frontend gọi `GET .../status`: với `resultCode = 0` thì hóa đơn chuyển sang đã thanh toán và học sinh được ghi danh; với `resultCode` khác 0 hoặc thiếu `orderId` thì không đánh dấu thành công và redirect kèm `payment=error`. | MB-23 | **Lệch:** IPN bị chặn 401 vì không có JWT (C5) [Đã xác minh]. `/callback` và `/manual-update` đổi trạng thái theo tham số URL (C5) |
| REQ-PAY-005 *(đề xuất)* | IPN có chữ ký HMAC không hợp lệ (sai chữ ký hoặc sai số tiền) bị từ chối và không đổi trạng thái hóa đơn. | [Đề xuất] `BAO_CAO` mục 3 (C5) | Code có kiểm tra HMAC trong `handleIpn` [Suy luận]. Cần kiểm bằng cách sửa chữ ký |
| REQ-PAY-006 *(đề xuất)* | Trạng thái hóa đơn chỉ được đổi qua IPN đã xác minh chữ ký. Không có endpoint `manual-update` hoặc `callback` đổi trạng thái theo tham số URL ở môi trường không phải test. | [Đề xuất] `BAO_CAO` mục 3 (C5) | **Lệch:** `/manual-update` và `/callback` đang đổi trạng thái (C5) [Đã xác minh] |

### 3.4 Portal học sinh (STU) — 7 yêu cầu

Đường dẫn: `/api/portal/student/**` (R001). Hỗ trợ: `/api/portal/support/**`.

| Mã | Yêu cầu | Nguồn | Đối chiếu code |
|---|---|---|---|
| REQ-STU-001 | Học sinh xem dashboard tổng quan và danh sách lớp đã ghi danh qua `GET /api/portal/student/dashboard`. Không có JWT hoặc token vai trò khác thì HTTP 401 hoặc 403. | MB-24 | Có endpoint `StudentController` [Đã xác minh]. Phân quyền R001 có trong `SecurityConfig` [Đã xác minh] |
| REQ-STU-002 | Học sinh xem chi tiết bài tập, bắt đầu làm và nộp bài (`GET`, `POST .../start`, `POST .../submit`). Bài đã nộp có trạng thái và thời điểm nộp đúng trong CSDL. Mã bài không tồn tại hoặc nộp thiếu nội dung bắt buộc thì báo lỗi phù hợp. | MB-24 | Có endpoint [Đã xác minh]. [Thiếu] quy tắc hạn nộp (câu hỏi Q3) |
| REQ-STU-003 | Học sinh xem bảng điểm: điểm thành phần, điểm trung bình, xếp loại theo lớp và bài tập đã được chấm. Chưa có điểm thì hiển thị trạng thái rỗng, không vỡ giao diện. | MB-24 | Có endpoint `GET /grades` [Đã xác minh]. Xếp loại theo mục 7 (BR-01, BR-02) |
| REQ-STU-004 | Học sinh xem lịch học (ngày, giờ, ca, phòng, nội dung buổi học) và mở chi tiết buổi học. | MB-24 | Có endpoint `GET /schedule` [Đã xác minh] |
| REQ-STU-005 | Học sinh gửi đánh giá buổi học (`rate-session`) hoặc lớp học (`rate-class`) với số sao và nhận xét. Dữ liệu hợp lệ được lưu. Thiếu mã buổi hoặc lớp, số sao ngoài khoảng hợp lệ thì HTTP 400. | MB-24 | Có endpoint [Đã xác minh]. [Thiếu] khoảng số sao hợp lệ |
| REQ-STU-006 | Học sinh tạo, xem, sửa, xóa và lọc theo trạng thái các yêu cầu hỗ trợ. Yêu cầu mới xuất hiện bên cổng cố vấn để xử lý. | MB-24 | Có endpoint `SupportRequestController` [Đã xác minh]. Học sinh gọi được API cố vấn `/api/portal/tutor/support` (HTTP 200, H5) |
| REQ-STU-007 | Học sinh cập nhật hồ sơ cá nhân (họ tên, SĐT, địa chỉ, ngày sinh) qua `PUT /api/portal/student/profile`. Dữ liệu lưu vào bảng `HocSinh` và còn sau khi tải lại trang. | MB-24 | Có endpoint [Đã xác minh] |

**Kiểm thử cần thêm (IDOR):** học sinh A không được đọc hoặc sửa dữ liệu của học sinh B khi đổi `idHs`, `assignmentId`, `idYc` [Suy luận]. Chưa có yêu cầu riêng, sẽ bổ sung ở REQ-AUTH-006 sau khi chủ repo xác nhận.

### 3.5 Portal giáo viên (TEA) — 8 yêu cầu

Đường dẫn: `/api/public/giaovien/**` và `/api/public/nhanvien/**` theo code hiện tại (xem lệch bên dưới). Vai trò: R002.

| Mã | Yêu cầu | Nguồn | Đối chiếu code |
|---|---|---|---|
| REQ-TEA-001 | Giáo viên xem dashboard: số lớp, buổi học sắp tới, bài tập chưa chấm, khớp dữ liệu của giáo viên trong CSDL. | MB-24 | Có endpoint [Đã xác minh]. **Lệch:** không yêu cầu đăng nhập (C4) |
| REQ-TEA-002 | Giáo viên xem danh sách lớp phụ trách và danh sách học sinh của lớp (họ tên, email, SĐT, trạng thái). | MB-24 | Có endpoint `GET /lophoc/{idLh}/hocsinh` [Đã xác minh]. **Lệch:** không kiểm tra giáo viên có dạy lớp này không (IDOR, C4) |
| REQ-TEA-003 | Giáo viên tạo, sửa, xóa bài tập (loại: bài tập, kiểm tra 15 phút, 45 phút, thi học kỳ). Bài mới hiện trên portal học sinh. Thiếu trường hoặc hạn nộp sai thì báo lỗi rõ ràng. | MB-24 | Có endpoint `POST`, `PUT`, `DELETE /baitap` [Đã xác minh]. **Lệch:** ghi dữ liệu không cần đăng nhập (C4) |
| REQ-TEA-004 | Giáo viên xem bài nộp và chấm điểm, nhập nhận xét. Điểm được lưu và hiển thị lại sau khi tải trang. Điểm ngoài [0, 10] bị chặn. | MB-24 | Có endpoint `PUT /bainop/{idBn}/chamdiem` [Đã xác minh]. [Thiếu] bằng chứng chặn điểm ngoài thang |
| REQ-TEA-005 | Giáo viên nhập điểm 15 phút, 45 phút, thi học kỳ cho từng học sinh (trong [0, 10]). Điểm tổng kết = 15p × 20% + 45p × 30% + thi × 50%, làm tròn 2 chữ số. Xếp loại theo mục 7 (BR-01, BR-02, BR-08). Xuất báo cáo CSV khớp với bảng điểm trên màn hình, không lỗi font tiếng Việt. | MB-24, MB-28 | **Lệch:** code xếp loại theo điểm trung bình đơn giản (tổng ba điểm / 3) và trả `N` cho điểm 0 (MB-28, câu 1 và 2). Điểm nhập không bị chặn ngoài thang (C4). Trọng số tổng kết khớp `DiemSoServiceImpl` dòng 362–364 [Đã xác minh] |
| REQ-TEA-006 | Giáo viên xem lịch dạy, xem chi tiết buổi học, thêm, sửa, xóa buổi học. Các thao tác được lưu đúng vào CSDL. | MB-24 | Có endpoint `GET/POST/PUT/DELETE /buoihoc` [Đã xác minh]. **Lệch:** không yêu cầu đăng nhập (C4). Tab Lịch dạy chỉ hiển thị khi lớp có từ 2 học sinh trở lên (`Tongquan.md`), còn dữ liệu mẫu chỉ có 1 học sinh ở `LH001` |
| REQ-TEA-007 | Giáo viên xem đánh giá lớp học của học sinh (số sao, nhận xét, thời gian) của đúng lớp đó. | MB-24 | Có endpoint `GET /lophoc/{idLh}/danhgia` [Đã xác minh]. **Lệch:** không yêu cầu đăng nhập (C4) |
| REQ-TEA-008 | Giáo viên xem và cập nhật hồ sơ cá nhân. Dữ liệu lưu vào `NhanVien` và hiển thị đúng sau khi tải lại. | MB-24 | Có endpoint `GET/PUT /api/public/nhanvien/account/{idTk}` [Đã xác minh]. **Lệch:** không yêu cầu đăng nhập, sửa được hồ sơ của người khác (C4) |

### 3.6 Cố vấn (COV) — chưa có yêu cầu

Sẽ viết ở MB-42 (Sprint 3) với mã `REQ-TUT-<STT>`, Epic MB-7. Phạm vi dự kiến: tổng quan, học sinh được phân công, tư vấn, lịch tư vấn, thanh toán, tuyển dụng, hỗ trợ. Tab Tin nhắn nằm ngoài phạm vi.

Ghi nhận trước: `/api/portal/tutor/**` hiện cho mọi tài khoản đã đăng nhập (H5). Yêu cầu phân quyền R003 cho nhóm này phải được viết rõ trong MB-42.

### 3.7 Admin (ADM) — chưa có yêu cầu

- **MB-43 (Sprint 3), mã `REQ-ACA-<STT>`, Epic MB-8:** lớp học và chương trình, lịch học và lịch dạy (gồm tự động sinh lịch), học sinh và bài tập, phân công cố vấn.
- **MB-44 (Sprint 3), mã `REQ-OPS-<STT>`, Epic MB-9:** tổng quan, nhân sự, tài chính, tuyển dụng, tài khoản và phân quyền.

Ghi nhận trước: `/api/portal/admin/**` đã yêu cầu R005 trong `SecurityConfig` [Đã xác minh].

---

## 4. Yêu cầu giao diện bên ngoài

### 4.1 REST API

| Nhóm | Đường dẫn | Xác thực theo code | Ghi chú |
|---|---|---|---|
| Công khai | `/api/public/**` | Không cần JWT (`permitAll`) | Gồm cả các API ghi dữ liệu của giáo viên, nhân viên (C4) |
| Học sinh | `/api/portal/student/**`, `/api/portal/support/**` | JWT, vai trò R001 (`/support` chỉ cần JWT) | |
| Admin | `/api/portal/admin/**` | JWT, vai trò R005 | Đúng yêu cầu |
| Cố vấn | `/api/portal/tutor/**` | Chỉ cần JWT, không kiểm vai trò | Lệch (H5) |
| Thanh toán | `/api/portal/payment/**` | Cần JWT, kể cả IPN | Lệch (C5) |

Định dạng lỗi chưa thống nhất giữa các controller (M2). Yêu cầu chuẩn hóa sẽ được đề xuất ở NFR-MNT-02.

### 4.2 Giao diện người dùng
Website và portal là trang tĩnh, không có framework. Kiểm thử trên trình duyệt desktop và màn hình 375×812 (theo MB-41) [Đề xuất]. Tài khoản demo theo `docs/TEST_DATA_ACCOUNTS.md`, không ghi mật khẩu trong tài liệu này.

### 4.3 MoMo (sandbox)
Các điểm nối: `create`, `ipn`, `callback`, `status`, `query-status`. Khóa đối tác và khóa bí mật không được đưa vào repo (H6). Chi tiết ở `docs/payments/momo-integration.md`.

### 4.4 Gemini API
Chatbot gọi Gemini qua REST. Khóa lưu trong cấu hình cá nhân, mặc định `CHANGE_ME` [Đã xác minh].

### 4.5 Cơ sở dữ liệu
SQL Server 2022 chạy bằng Docker, cổng 1433, cơ sở dữ liệu `MathBridge` [Đã xác minh] MB-12 mục 4.1. Schema hiện có trong `database/schema.sql` là bản sinh từ entity, chưa đối chiếu với DDL gốc của chủ repo (H2, H10, M11).

### 4.6 Lưu trữ file
CV ứng viên lưu vào thư mục tương đối `uploads/careers` (M8).

---

## 5. Yêu cầu dữ liệu

### 5.1 Tổng quan
30 bảng, 37 khóa ngoại, 36 entity Java (có cả lớp khóa kép) [Đã xác minh] `BAO_CAO` §0.2. Tên bảng theo entity hoặc tài liệu Confluence.

### 5.2 Thực thể chính

| Thực thể (bảng) | Vai trò | Ghi chú |
|---|---|---|
| `TaiKhoan` | Tài khoản đăng nhập, mật khẩu, trạng thái | Mật khẩu đang là văn bản thường (C2) |
| `Role` | Vai trò R001 đến R005 | Bảng dữ liệu cụ thể [Thiếu] (Q4) |
| `HocSinh` | Hồ sơ học sinh | |
| `NhanVien` | Giáo viên, cố vấn, nhân viên | |
| `LopHoc` | Lớp học, có trạng thái | Mục 5.3 |
| `ChuongTrinh`, `CoSo` | Chương trình, cơ sở | |
| `DangKyLH` | Đăng ký học sinh vào lớp | Khóa kép `ID_HS` + `ID_LH`; không có cột trạng thái (H5) |
| `BuoiHoc`, `BaiTap`, `BaiNop` | Buổi học, bài tập, bài nộp | |
| `KetQuaHocTap` | Điểm 15p, 45p, thi, tổng kết | Scale 2 sau commit `80ccd06` (H10) |
| `HoaDon` | Hóa đơn, trạng thái thanh toán | Mục 5.3 |
| `CoVanHocSinh` / `CoVan_HocSinh` | Phân công cố vấn | Hai entity cùng bảng (H7) |
| `YeuCauHoTro` | Yêu cầu hỗ trợ | Không có dữ liệu mẫu (MB-24) |
| `LienHeTuVan` | Liên hệ tư vấn | |
| `TuyenDung`, `UngVien` | Tin tuyển dụng, hồ sơ ứng viên | Tên bảng [Suy luận] |

### 5.3 Giá trị trạng thái

| Đối tượng | Giá trị (đã chốt theo MB-28) | Giá trị trong code hoặc tài liệu hiện tại |
|---|---|---|
| Lớp | `Đang mở`, `Đang tuyển sinh` (nhận đăng ký); `Tạm dừng`, `Đã kết thúc` (từ chối). Bỏ `Dự Kiến` | Code nhận `Đang mở` và `Dự Kiến`, thiếu `Đang tuyển sinh` (BR-03 lệch) |
| Tài khoản | `active`, `pending` (đăng nhập được); `INACTIVE`, `LOCKED` (không đăng nhập) | Code chặn `LOCK`; dữ liệu mẫu giữ `LOCK` đến Sprint 4 |
| Hóa đơn | Đã thanh toán: **chưa chốt** (Q2) | Code `"Da Thanh Toan"`, tài liệu `PAID` (BR-PAY-003) |
| Điểm | Thang [0, 10]; xếp loại Giỏi, Khá, Trung bình, Yếu, `N` (chưa có điểm) | Code trả `N` cho điểm 0 (lệch BR-02) |

### 5.4 Dữ liệu test
Tiền tố `TEST_`, SĐT và email giả, không có dữ liệu cá nhân thật. Mật khẩu chỉ nằm trong cấu hình cá nhân, không commit. Nạp dữ liệu: `database/schema.sql`, `database/seed_demo.sql` (xem `docs/TEST_DATA_ACCOUNTS.md`).

---

## 6. Yêu cầu phi chức năng

Các mục được đề xuất (ID `NFR-*`) chưa có trong code, cần nhóm duyệt. Cột **Hiện trạng** ghi kết quả đối chiếu.

| Mã | Nhóm | Yêu cầu | Cách kiểm | Hiện trạng |
|---|---|---|---|---|
| NFR-SEC-01 | Bảo mật | Mật khẩu được băm (BCrypt), không lưu văn bản thường | Đọc CSDL, kiểm cột mật khẩu | Lệch (C2) [Đã xác minh] |
| NFR-SEC-02 | Bảo mật | Không trả mật khẩu trong response, không in ra log | Gọi `enroll/pending` với SĐT đã có; đọc console | Lệch (C1, C3) [Đã xác minh] |
| NFR-SEC-03 | Bảo mật | Mọi API ghi có kiểm tra vai trò | Gọi từng API ghi không token và với token sai vai trò | Lệch (C4) [Đã xác minh] |
| NFR-SEC-04 | Bảo mật | IPN và callback kiểm chữ ký; không đổi trạng thái theo tham số URL | Gửi IPN sai chữ ký; gọi `manual-update` | Lệch (C5) [Đã xác minh] |
| NFR-SEC-05 | Bảo mật | Không XSS ở các ô nhập liệu | Nhập `<img src=x onerror=...>` vào họ tên, nhận xét, nội dung hỗ trợ | Chưa kiểm; 407 chỗ `innerHTML` (H8) |
| NFR-SEC-06 | Bảo mật | Upload CV giới hạn loại và kích thước, không ghi đè file trùng tên | Upload trùng tên, file sai định dạng, file lớn | Lệch (M8) [Đã xác minh] |
| NFR-SEC-07 | Bảo mật | Không đưa khóa, mật khẩu thật vào repo | Quét repo | Lệch (H6): khóa sandbox MoMo trong tài liệu |
| NFR-REL-01 | Khả dụng | Lỗi CSDL không làm sập trang công khai | Tắt SQL Server, mở trang chủ | [Suy luận] |
| NFR-REL-02 | Tin cậy | ID sinh ra không trùng khi tạo đồng thời | Tạo song song hai đăng ký | Lệch (H9): sinh ID bằng `count()` |
| NFR-PERF-01 | Hiệu năng | Trang danh sách khóa học phản hồi trong ngưỡng | Đo thời gian với dữ liệu test | [Thiếu] ngưỡng (Q7) |
| NFR-MNT-01 | Bảo trì | Log dùng SLF4J theo mức, không `System.out.println` | Đếm trong mã nguồn | Lệch (M3): 92 `println`, 266 `console.log` |
| NFR-MNT-02 | Bảo trì | Lỗi API theo định dạng thống nhất, không lộ thông báo nội bộ | Gọi API lỗi, đọc response | Lệch (M2) |
| NFR-CFG-01 | Cấu hình | Tách cấu hình dev, test; không hardcode `localhost` | Chạy với hai profile | Lệch (H3, M7) |
| NFR-TST-01 | Kiểm thử | Mỗi phân hệ có ít nhất một bộ test tự động | Đếm test trong CI hoặc `mvn test` | Lệch (H1): không có `src/test` |
| NFR-CMP-01 | Tương thích | Chạy và kiểm thử trên JDK 21 | Build và chạy trên JDK 21 | Đã xác minh (Spring Boot 3.2 chạy JDK 25 có lỗi Lombok) |

---

## 7. Quy tắc nghiệp vụ

Các quy tắc BR-01 đến BR-06 được **chốt ngày 23/12/2026** trong MB-28. Đây là kết quả mong đợi cho test case. Code khác thì tạo Bug, không sửa trong Sprint 2 và 3.

| Mã | Quy tắc | Nguồn | Ghi chú |
|---|---|---|---|
| BR-01 | Xếp loại theo điểm tổng kết trọng số: 15p 20% + 45p 30% + thi 50%, làm tròn 2 chữ số. Giỏi ≥ 8.0, Khá ≥ 6.5, Trung bình ≥ 5.0, Yếu còn lại. Ví dụ: 10, 10, 5 → 7.50, Khá | MB-28 câu 1 | Code dùng điểm trung bình đơn giản → 8.33, Giỏi (lệch) |
| BR-02 | Đủ 3 điểm và đều bằng 0 → Yếu (điểm 0 vẫn được tính). Thiếu điểm → `N` | MB-28 câu 2 | Code trả `N` cho điểm 0 (lệch) |
| BR-03 | Lớp `Đang mở` và `Đang tuyển sinh` nhận đăng ký. `Tạm dừng`, `Đã kết thúc` bị từ chối, áp dụng cho đăng ký, tiền mặt và MoMo. Bỏ `Dự Kiến` | MB-28 câu 3 | |
| BR-04 | Tài khoản `pending` đăng nhập được. `INACTIVE` và `LOCKED` không đăng nhập được | MB-28 câu 4 | Code chặn `LOCK` (lệch) |
| BR-05 | Học sinh chỉ vào lớp sau khi thanh toán (MoMo thành công hoặc cố vấn xác nhận tiền mặt) | MB-28 câu 5, MB-23 | Code ghi danh ngay (H5) |
| BR-06 | Trạng thái khóa thống nhất là `LOCKED`. Dữ liệu mẫu giữ `LOCK` đến Sprint 4 | MB-28 câu 6 | |
| BR-07 | Số tháng thanh toán ≥ 1 | [Đã xác minh] `MomoCreatePaymentRequest` `@Min(1)` | Giới hạn tối đa chưa chốt (Q1) |
| BR-08 | Điểm nhập trong [0, 10] | MB-24 | Code chưa có bằng chứng kiểm tra (C4) |
| BR-09 | Mỗi học sinh chỉ đăng ký một lần cho mỗi lớp | MB-23, [Đã xác minh] khóa kép `DangKyLhId` | |
| BR-10 | SĐT đăng ký là 10 số, đầu số di động Việt Nam | MB-23 | Biểu thức chính quy trong `DangKyLHService` [Suy luận] |

**Không phải yêu cầu:** mật khẩu mặc định của học sinh mới (`HS` + 4 số cuối SĐT) là hành vi hiện tại của code, gây lỗi bảo mật C2. Không đưa vào yêu cầu.

---

## 8. Use case chính

| Mã | Tác nhân | Tên | Tiền điều kiện | REQ liên quan |
|---|---|---|---|---|
| UC-01 | Khách | Xem và lọc khóa học | Không | REQ-PUB-002 |
| UC-02 | Khách | Đăng ký lớp và tạo tài khoản chờ | SĐT hợp lệ, lớp đang nhận đăng ký | REQ-PAY-001, REQ-AUTH-005 |
| UC-03 | Khách | Gửi liên hệ tư vấn | Không | REQ-PUB-004 |
| UC-04 | Khách | Ứng tuyển | Có tin tuyển dụng | REQ-PUB-005 |
| UC-05 | Người dùng | Đăng nhập | Có tài khoản `active` hoặc `pending` | REQ-AUTH-001 đến 004 |
| UC-06 | Học sinh | Thanh toán học phí qua MoMo | Đã đăng nhập, lớp đang nhận đăng ký | REQ-PAY-003, REQ-PAY-004 |
| UC-07 | Học sinh | Xem điểm, lịch, bài tập, nộp bài | Đã đăng nhập | REQ-STU-001 đến 005 |
| UC-08 | Giáo viên | Quản lý bài tập và chấm điểm | Đã đăng nhập, là giáo viên của lớp | REQ-TEA-003, 004, 005 |
| UC-09 | Giáo viên | Quản lý buổi học và lịch dạy | Đã đăng nhập | REQ-TEA-006 |
| UC-10 | Cố vấn | Theo dõi học sinh, tư vấn, hỗ trợ | Đã đăng nhập, có phân công | Sẽ có ở Sprint 3 (MB-42) |
| UC-11 | Admin | Quản lý lớp, nhân sự, lịch, tài chính, tài khoản | Đăng nhập với R005 | Sẽ có ở Sprint 3 (MB-43, MB-44) |
| UC-12 | Hệ thống | Nhận IPN từ MoMo và cập nhật hóa đơn | Có hóa đơn `PENDING` | REQ-PAY-004, 005, 006 |

---

## 9. Vấn đề đã biết (code lệch yêu cầu)

Mã lỗi giữ theo `BAO_CAO_DANH_GIA_REPO.md`. Mỗi lỗi cần được tái hiện và ghi Bug theo quy tắc Sprint 2 (không tự sửa code). Cập nhật đối chiếu theo phiên bản `baseline-2` (`MB-98`).

| Mã | Mức | Lệch với yêu cầu | Ảnh hưởng đến | Trạng thái | Mã Bug |
|---|---|---|---|---|---|
| C1 | Critical | Đăng ký chờ trả email và mật khẩu của tài khoản đã có | REQ-AUTH-005, REQ-PAY-001 | Đã sửa (`baseline-2`) | MB-88 |
| C2 | Critical | Mật khẩu lưu và so sánh dạng văn bản thường | REQ-AUTH-001, NFR-SEC-01 | Chưa sửa | — |
| C3 | Critical | Log mật khẩu ra console; giao diện hứa gửi email nhưng không có chức năng gửi | REQ-AUTH-005 | Chưa sửa | — |
| C4 | Critical | Ghi dữ liệu không cần đăng nhập (giáo viên, nhân viên, trạng thái ứng viên) | REQ-AUTH-006, REQ-TEA-001 đến 008 | Sửa một phần (`baseline-2`: API `giaovien` đã sửa; API `nhanvien` và trạng thái ứng viên chưa sửa) | MB-87, MB-120, MB-121 |
| C5 | Critical | IPN bị 401; `/callback` và `/manual-update` đổi trạng thái hóa đơn không kiểm chữ ký | REQ-PAY-004, 005, 006 | Chưa sửa | MB-122, MB-142, MB-118 |
| — | Critical | Form đăng nhập thiếu `method="post"`, đưa email và mật khẩu lên URL khi JS lỗi | REQ-AUTH-001, REQ-AUTH-002 | Đã sửa (`baseline-2`) | MB-89 |
| H1 | High | Không có test tự động | NFR-TST-01 | Chưa sửa | — |
| H3 | High | Chưa tách cấu hình test | NFR-CFG-01 | Chưa sửa | — |
| H4 | High | Chatbot không giới hạn tần suất; có endpoint `/test` | REQ-PUB-006 | Chưa sửa | — |
| H5 | High | `pending` đăng nhập được (đúng BR-04), nhưng tutor không kiểm vai trò; đăng ký ghi danh ngay | REQ-AUTH-001, 006; REQ-PAY-001 | Chưa sửa | MB-119, MB-130 |
| H7 | High | Hai entity cùng bảng `CoVan_HocSinh` | Phân công cố vấn (Sprint 3) | Chưa sửa | — |
| H8 | High | 407 chỗ `innerHTML`, nguy cơ XSS | NFR-SEC-05 | Chưa sửa | — |
| H9 | High | Sinh ID bằng `count()`, dễ trùng | NFR-REL-02 | Chưa sửa | — |
| H10 | High | Kiểu điểm bị làm tròn (đã sửa, cần đối chiếu DDL gốc) | REQ-TEA-005, BR-01 | Đã sửa (cần đối chiếu DDL gốc) | — |
| M2 | Medium | Định dạng lỗi API không thống nhất, lộ thông báo nội bộ | NFR-MNT-02 | Chưa sửa | MB-127, MB-138 |
| M3 | Medium | Log không thống nhất | NFR-MNT-01 | Chưa sửa | — |
| M8 | Medium | Upload CV ghi đè file trùng tên | REQ-PUB-005, NFR-SEC-06 | Chưa sửa | — |
| M11 | Medium | Cột khóa ngoại thiếu độ dài khi sinh schema | Mục 5.1 | Chưa sửa | — |
| — | Medium | Lịch dạy chỉ hiển thị khi lớp có từ 2 học sinh; dữ liệu mẫu có 1 | REQ-TEA-006 | Chưa sửa | — |
| — | Medium | `/api/portal/covan/**` trong `SecurityConfig` không khớp đường dẫn thực tế `/api/portal/tutor/**` | REQ-AUTH-006 | Chưa sửa | MB-119 |
| — | Medium | Lớp `Đang tuyển sinh` không nhận đăng ký; `Dự Kiến` còn được nhận | REQ-PAY-001, BR-03 | Chưa sửa | MB-129, MB-138 |

---

## 10. Câu hỏi còn mở

Các câu đã trả lời trong MB-28 (23/12/2026) không liệt kê ở đây. Câu 7 của MB-28 còn chờ giảng viên.

| Mã | Câu hỏi | Liên quan | Giả định đang dùng |
|---|---|---|---|
| Q1 | Số tháng thanh toán tối đa là bao nhiêu? Tài liệu cũ nói 1 đến 3 | REQ-PAY-002, 003; BR-07 | Chưa có giới hạn trên |
| Q2 | Trạng thái hóa đơn đã thanh toán là `"Da Thanh Toan"` hay `PAID`? | BR-PAY-003, UC-12 | Giữ giá trị trong code |
| Q3 | Bài tập có hạn nộp không? Nộp muộn có được không? | REQ-STU-002 | Không có hạn |
| Q4 | R004 là vai trò gì? Bảng `Role` có những dòng nào? | Mục 1.4, 2.2, 5.2 | Bỏ qua R004 |
| Q5 | Tài khoản `pending` chuyển sang `active` bằng cách nào: admin duyệt, email hay thanh toán? | REQ-AUTH-001, BR-04 | Thanh toán thành công thì chuyển `active` [Suy luận] |
| Q6 | Ngưỡng hiệu năng cho trang danh sách khóa học là bao nhiêu? | NFR-PERF-01 | Không đo |
| Q7 | Mỗi thành viên có bắt buộc tự thiết kế test case không? (MB-28 câu 7) | Quy trình | Phân theo vai trò |
| Q8 | Chủ repo có cung cấp DDL gốc (chỉ cấu trúc) không? Phiên bản SQL Server là gì? | Mục 4.5, 5.1 | Dùng `database/schema.sql` |
| Q9 | Chủ repo sửa lỗi C1–C5 khi nào, hay nhóm chỉ ghi Bug? | Mục 9 | Chỉ ghi Bug |
| Q10 | MB-12 (R3, 18/12) ghi `register.api.js` gọi `/api/public/auth/register` nhưng backend chưa có endpoint này. MB-23 bản 24/12 ghi file này không được dùng ở đâu. Hai nguồn mâu thuẫn, SRS theo MB-23 bản mới. Cần xác nhận | REQ-AUTH-005 | Form thực tế dùng `POST /api/public/enroll/pending` |
| Q11 | Cổng backend local là 8080 (MB-12) hay 8091 (`BAO_CAO`)? | Mục 2.3 | Chưa chốt |

---

## 11. Truy vết mã cũ

Mã yêu cầu trong `BAO_CAO_DANH_GIA_REPO.md` mục 5.3 là bản nháp cũ, đã được đánh lại theo Confluence. Không dùng mã cũ trong test case và Jira.

| Mã cũ (BAO_CAO) | Mã mới (SRS v0.1) | Ghi chú |
|---|---|---|
| REQ-PUB-002 (đăng ký khóa học) | REQ-PAY-001 | Mã PUB-002 nay là xem và lọc khóa học |
| REQ-PUB-003 đến 007 (cũ) | REQ-PUB-002 đến 006 (mới) | Đánh lại theo MB-23 |
| REQ-AUTH-001 đến 003 (cũ) | REQ-AUTH-001 đến 005 (mới) | Mã AUTH-001 giữ nguyên nghĩa |
| REQ-PAY-001 đến 003 (cũ) | REQ-PAY-001 đến 004 (mới) | |
| REQ-STU-001 đến 005 (cũ) | REQ-STU-001 đến 007 (mới) | |
| REQ-TCH-001 đến 005 (cũ) | REQ-TEA-001 đến 008 (mới) | Đổi tiền tố TCH thành TEA |
| REQ-COV-*, REQ-ADM-* (cũ) | REQ-TUT-*, REQ-ACA-*, REQ-OPS-* | Sprint 3 |
| REQ-CHAT-001 (cũ) | REQ-PUB-006 | |

---

## 12. Duyệt và lịch sử thay đổi

| Phiên bản | Ngày | Nội dung | Người thực hiện |
|---|---|---|---|
| v0.1 | 26/12/2026 | Bản nháp đầu, 32 yêu cầu từ Confluence MB-23, MB-24; bổ sung quy tắc MB-28; đối chiếu với mã nguồn | Nhóm MB |
| v0.1 (bổ sung) | 26/12/2026 | Đối chiếu Test Plan MB-12 (cổng, SQL Server 2022, trình duyệt, rủi ro R1–R6); thêm Q10, Q11. Retrospective Sprint 1 là trang mẫu, trống | Nhóm MB |

| Vai trò duyệt | Trạng thái |
|---|---|
| Trưởng nhóm (kiểm soát nhất quán) | Chưa duyệt |
| Người cùng cặp kiểm tra chéo | Chưa duyệt |
| Chủ repo xác nhận quy tắc (mục 7, câu hỏi mục 10) | Chưa xác nhận |

**Điều kiện chuyển sang v1.0:** mọi `[Thiếu]` trong mục 10 có câu trả lời; mọi REQ có ít nhất một test case; Story trên Jira khớp với mã REQ.
