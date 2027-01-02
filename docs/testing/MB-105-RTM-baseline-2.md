# MB-105 — Requirement Traceability Matrix (RTM)

**Phiên bản:** `baseline-2`  
**Ngày chốt dữ liệu:** 02/01/2027  
**Trạng thái:** Bản công khai để review; chưa thay thế RTM chính thức của nhóm.

## Phạm vi và quy tắc

- Nguồn: sheet RTM của bộ test Sprint 3, xuất và đối chiếu ngày 02/01/2027.
- Phạm vi 34 yêu cầu: PUB (6), AUTH (7), PAY (6; gồm hai yêu cầu đề xuất PAY-005 và PAY-006), STU (7), TEA (8).
- Giữ nguyên mã yêu cầu, mã Test Case, kết quả tổng hợp và mã lỗi; không chứa dữ liệu đầu vào, thông tin tài khoản, liên kết tài liệu nội bộ hay hướng dẫn tái hiện lỗi bảo mật.
- Requirement Coverage = số yêu cầu có Test ID / tổng số yêu cầu. Coverage không đồng nghĩa với Pass Rate.
- Kết quả được giữ theo bảng RTM nguồn. Một số Test Case còn thiếu ghi nhận thực thi trên sheet thống kê; cần đối chiếu lại kết quả theo từng yêu cầu trước khi chốt phát hành.

## Tổng hợp

| Chỉ số | Kết quả |
| --- | ---: |
| Yêu cầu trong phạm vi | 34 |
| Yêu cầu có Test ID | 34 |
| Requirement Coverage | 100% |
| Pass (theo RTM) | 17 |
| Fail (theo RTM) | 17 |
| Yêu cầu Fail chưa liên kết mã Bug | 0 |

## Ma trận truy vết

| Requirement ID | Mô tả | Test ID | Kết quả | Bug ID | Baseline |
| --- | --- | --- | --- | --- | --- |
| REQ-PUB-001 | Xem trang chủ và danh sách cơ sở đào tạo | TC-PUB-001 | Pass | — | baseline-2 |
| REQ-PUB-002 | Xem và lọc danh sách khóa học / chương trình | TC-PUB-002, TC-PUB-003 | Fail | MB-134 | baseline-2 |
| REQ-PUB-003 | Xem danh sách giáo viên và lớp học của giáo viên | TC-PUB-004 | Fail | MB-135 | baseline-2 |
| REQ-PUB-004 | Xem thông tin liên hệ và gửi yêu cầu tư vấn | TC-PUB-005, TC-PUB-006 | Fail | MB-136 | baseline-2 |
| REQ-PUB-005 | Xem tin tuyển dụng và nộp hồ sơ ứng tuyển | TC-PUB-007 | Pass | — | baseline-2 |
| REQ-PUB-006 | Tương tác với Chatbot tư vấn (tùy chọn Gemini API) | TC-PUB-008 | Pass | — | baseline-2 |
| REQ-AUTH-001 | Đăng nhập bằng email và mật khẩu | TC-AUTH-001, TC-AUTH-002, TC-SEC-016 | Pass | — | baseline-2 |
| REQ-AUTH-002 | Đăng nhập cổng Học sinh và kiểm tra vai trò R001 | TC-AUTH-003, TC-AUTH-004 | Pass | — | baseline-2 |
| REQ-AUTH-003 | Đăng nhập cổng Portal Giáo viên (R002) và Cố vấn (R003) | TC-AUTH-005, TC-AUTH-006 | Fail | MB-137 | baseline-2 |
| REQ-AUTH-004 | Đăng nhập cổng Quản trị viên (R005) | TC-AUTH-007, TC-AUTH-008 | Pass | — | baseline-2 |
| REQ-AUTH-005 | Đăng ký tài khoản học sinh mới (qua form đăng ký lớp) | TC-AUTH-009 | Fail | MB-138 | baseline-2 |
| REQ-AUTH-006 | Bảo vệ endpoint theo JWT và phân quyền theo vai trò | TC-AUTH-011, TC-AUTH-012, TC-AUTH-013, TC-SEC-001, TC-SEC-002, TC-SEC-003, TC-SEC-004, TC-SEC-005, TC-SEC-006, TC-SEC-007, TC-SEC-008, TC-SEC-009, TC-SEC-010, TC-SEC-011, TC-SEC-012, TC-SEC-013, TC-SEC-014, TC-SEC-015 | Fail | MB-117, MB-118, MB-119, MB-120, MB-121 | baseline-2 |
| REQ-AUTH-007 | Đăng xuất và xóa phiên đăng nhập trên trình duyệt | TC-AUTH-010 | Fail | MB-139 | baseline-2 |
| REQ-PAY-001 | Đăng ký lớp học chờ xác nhận (khách chưa đăng nhập) | TC-PAY-001, TC-PAY-002, TC-PAY-003, TC-PAY-004, TC-PAY-005, TC-PAY-006 | Fail | MB-141 | baseline-2 |
| REQ-PAY-002 | Tạo hóa đơn thanh toán tiền mặt cho học sinh | TC-PAY-007, TC-PAY-008 | Pass | — | baseline-2 |
| REQ-PAY-003 | Khởi tạo giao dịch thanh toán trực tuyến qua MoMo | TC-PAY-009 | Fail | MB-140 | baseline-2 |
| REQ-PAY-004 | Xử lý kết quả thanh toán MoMo (Callback / IPN) và kiểm tra trạng thái | TC-PAY-010 | Fail | MB-142 | baseline-2 |
| REQ-PAY-005 | (Đề xuất) IPN MoMo có chữ ký sai bị từ chối, hóa đơn không đổi | TC-PAY-011 | Pass | — | baseline-2 |
| REQ-PAY-006 | (Đề xuất) Trạng thái hóa đơn chỉ đổi qua IPN đã xác minh chữ ký | TC-PAY-012 | Fail | MB-118 | baseline-2 |
| REQ-STU-001 | Xem bảng điều khiển tổng quan và danh sách lớp học của học sinh | TC-01, TC-02 | Pass | — | baseline-2 |
| REQ-STU-002 | Xem chi tiết, bắt đầu làm và nộp bài tập | TC-03, TC-04 | Fail | MB-110 | baseline-2 |
| REQ-STU-003 | Xem bảng điểm và kết quả học tập | TC-05, TC-06 | Pass | — | baseline-2 |
| REQ-STU-004 | Xem lịch học cá nhân và chi tiết buổi học | TC-07, TC-08 | Pass | — | baseline-2 |
| REQ-STU-005 | Đánh giá buổi học và đánh giá lớp học | TC-09 | Pass | — | baseline-2 |
| REQ-STU-006 | Tạo, xem, cập nhật và xóa yêu cầu hỗ trợ | TC-10 | Pass | — | baseline-2 |
| REQ-STU-007 | Cập nhật thông tin hồ sơ cá nhân học sinh | TC-11 | Pass | — | baseline-2 |
| REQ-TEA-001 | Xem bảng điều khiển tổng quan của giáo viên | TC-12, TC-13 | Pass | — | baseline-2 |
| REQ-TEA-002 | Xem danh sách lớp phụ trách, chi tiết lớp và danh sách học sinh | TC-14, TC-15 | Fail | MB-120 | baseline-2 |
| REQ-TEA-003 | Quản lý bài tập (Xem, Tạo, Sửa, Xóa) | TC-16, TC-17 | Fail | MB-111 | baseline-2 |
| REQ-TEA-004 | Xem danh sách bài nộp và chấm điểm bài tập | TC-18, TC-19 | Fail | MB-112 | baseline-2 |
| REQ-TEA-005 | Xem, cập nhật điểm số, tự tính điểm TB/xếp loại và xuất báo cáo CSV | TC-20, TC-21 | Fail | MB-79, MB-80, MB-112 | baseline-2 |
| REQ-TEA-006 | Xem và quản lý lịch dạy / buổi học (CRUD và chi tiết buổi học) | TC-22, TC-23 | Fail | MB-113 | baseline-2 |
| REQ-TEA-007 | Xem danh sách đánh giá của học sinh về lớp học | TC-24 | Pass | — | baseline-2 |
| REQ-TEA-008 | Xem và cập nhật hồ sơ cá nhân giáo viên | TC-25 | Pass | — | baseline-2 |

## Lưu ý review

- Hai yêu cầu PAY-005 và PAY-006 là đề xuất bổ sung, không được xem là đã phê duyệt chỉ vì có Test Case.
- Đếm trực tiếp theo 34 dòng RTM cho kết quả 17 Pass / 17 Fail. Bản báo cáo ban đầu ghi 16 Pass / 18 Fail; cần reviewer xác nhận sự khác biệt này trước khi chốt.
- Bản gốc và bằng chứng chi tiết được giữ trong công cụ quản lý kiểm thử của nhóm.
