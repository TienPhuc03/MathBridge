# MB-106 — Test Summary Report: MathBridge

| Thuộc tính | Giá trị |
| --- | --- |
| Hệ thống | MathBridge — ứng dụng quản lý trung tâm Toán học |
| Phiên bản kiểm thử | `baseline-2`, commit `b34e97291deddf224108901f384ff6ecf5e771dc` |
| Ngày chốt dữ liệu | 02/01/2027 |
| Trạng thái | Bản công khai để review; không phải kết luận phát hành đã phê duyệt |
| Tài liệu liên quan | [MB-105 — RTM](MB-105-RTM-baseline-2.md) |

Bản này tổng hợp từ Test Summary Report đã lập ngày 02/01/2027, đối chiếu lại với sheet RTM và Thống kê của Sprint 3. Các thông tin tài khoản, tên cá nhân khác, đường dẫn nội bộ, bằng chứng riêng và chi tiết tái hiện lỗi bảo mật không được công bố. Các chỉ số là snapshot của baseline-2, không phải kết quả kiểm thử phiên bản mới nhất.

## 1. Phạm vi và môi trường kiểm thử

- 34 yêu cầu: 32 yêu cầu ban đầu và 2 yêu cầu đề xuất về thanh toán (PAY-005, PAY-006).
- Kiểm thử chức năng, API, xác thực/phân quyền, kiểm thử tĩnh tài liệu, kiểm thử hồi quy E2E và xác nhận sửa lỗi.
- Kiểm thử mở rộng các luồng Cố vấn và Admin; ngoài phạm vi: giao dịch tiền thật, chức năng mock hoặc chưa có backend.
- Môi trường demo: Spring Boot 3.2.0, JDK 21, frontend HTML/CSS/JS, SQL Server 2022 trên Docker; Chrome/Chromium, Postman/Newman, Playwright. Dữ liệu kiểm thử giả.

## 2. Kết quả thực thi Test Case

| Chỉ số | Số lượng | Tỷ lệ trên tổng |
| --- | ---: | ---: |
| Tổng Test Case | 89 | 100% |
| Pass | 43 | 48,3% |
| Fail | 31 | 34,8% |
| Blocked | 0 | 0% |
| Chưa ghi nhận kết quả (Not Run trên sheet) | 15 | 16,9% |
| Đã ghi nhận kết quả | 74 | 83,1% |
| Fail chưa liên kết mã Bug | 0 | — |

Tỷ lệ Pass trên số test case đã ghi nhận kết quả: 43/74 = **58,1%**. Hai tỷ lệ Pass có mẫu số khác nhau.

| Thẻ thực thi | Tổng | Pass | Fail | Blocked | Chưa ghi nhận |
| --- | ---: | ---: | ---: | ---: | ---: |
| MB-95 | 1 | 1 | 0 | 0 | 0 |
| MB-100 | 33 | 21 | 12 | 0 | 0 |
| MB-104 | 25 | 17 | 8 | 0 | 0 |
| MB-99 | 15 | 0 | 0 | 0 | 15 |
| Khác (phần còn lại theo báo cáo gốc) | 15 | 4 | 11 | 0 | 0 |
| **Tổng** | **89** | **43** | **31** | **0** | **15** |

**Giới hạn dữ liệu:** MB-99 được ghi nhận Done trên Jira tại thời điểm rà soát, nhưng 15 Test Case chưa có trạng thái kết quả trong bảng thống kê. Không tự suy diễn Pass/Fail từ trạng thái của thẻ công việc; người phụ trách cần cập nhật minh chứng.

## 3. Requirement Traceability Matrix

- Requirement Coverage: **34/34 = 100%**.
- Có 17 yêu cầu Pass và 17 yêu cầu Fail theo số dòng RTM xuất ngày 02/01/2027 (50%/50%). Mọi yêu cầu Fail có mã Bug liên quan.
- Coverage chỉ phản ánh liên kết yêu cầu với Test Case, không bảo đảm mọi yêu cầu đã được thực thi hoặc đạt.
- Đối chiếu nguồn: bản báo cáo ban đầu ghi 16 Pass / 18 Fail; đếm lại từng dòng của RTM cho 17/17. Bản công khai sử dụng kết quả đếm lại và giữ lưu ý này để review.

Xem [ma trận MB-105](MB-105-RTM-baseline-2.md).

## 4. Kiểm thử tự động

| Bộ kiểm thử | Lượt chạy | Kết quả theo báo cáo gốc |
| --- | --- | --- |
| Playwright E2E (MB-97) | 1 | 25/25 Pass |
| Playwright E2E (MB-97) | 2 | 24/25 Pass, 1 Fail |
| Playwright E2E (MB-97) | 3 | 25/25 Pass |
| Newman API (MB-101) | 1 | 46 request, 58 assertion: 37 Pass, 21 Fail |
| Newman API (MB-101) | 2 | 46 request, 58 assertion: 37 Pass, 21 Fail |

Newman cho kết quả lặp lại đồng nhất, không đồng nghĩa toàn bộ assertion Pass. Playwright chưa đạt tiêu chí ổn định 3/3 lượt. Kết quả automation là số liệu riêng, không cộng trực tiếp vào 89 test case trong bảng thống kê.

## 5. Kiểm thử luồng mở rộng

Theo báo cáo MB-102: Portal Cố vấn đạt 4/5 bước; Portal Admin đạt 4/4 bước. Đây là kết quả kiểm thử luồng trong phạm vi demo, không phải xác nhận toàn bộ chức năng của hai vai trò đã đạt.

## 6. Kiểm thử xác nhận sửa lỗi

Báo cáo ghi nhận ba lỗi nghiêm trọng đã sửa và kiểm lại trên baseline-2 (MB-87, MB-88, MB-89). Xem các thay đổi mã nguồn đã merge trong [PR #14](https://github.com/TienPhuc03/MathBridge/pull/14), [PR #15](https://github.com/TienPhuc03/MathBridge/pull/15) và [PR #16](https://github.com/TienPhuc03/MathBridge/pull/16). Bằng chứng retest chi tiết được giữ trong công cụ nội bộ của nhóm.

## 7. Tình trạng lỗi và rủi ro

Snapshot theo báo cáo gốc: 37 lỗi ghi nhận, 3 lỗi đã sửa và kiểm lại, 34 lỗi còn mở (1 High, 33 Medium). Các nhóm rủi ro chính gồm xác thực/phân quyền, đăng ký và thanh toán, nghiệp vụ giáo viên/học sinh và các chức năng giao diện. Không công bố dữ liệu thực hoặc chi tiết tái hiện lỗi đang mở trong bản này.

## 8. Đối chiếu Exit Criteria (Test Plan mục 5.3)

| Tiêu chí | Kết quả tại baseline-2 | Đánh giá |
| --- | --- | --- |
| 100% yêu cầu có Test Case và được thực thi | 34/34 có Test ID; 74/89 có kết quả trên sheet | Đạt một phần |
| Pass Rate tổng thể ≥ 90% | 48,3% trên tổng Test Case | Chưa đạt |
| Không còn Critical hoặc High đang mở, trừ khi có lý do chấp nhận | Theo báo cáo còn 1 High | Chưa đạt |
| Kiểm thử tự động ổn định | Newman đồng nhất; Playwright chưa ổn định 3/3 lượt | Chưa đạt |
| Hoàn tất RTM và Test Summary Report | Có tài liệu MB-105 và MB-106; chờ review | Đạt về sản phẩm tài liệu, cần xác nhận review |

## 9. Kết luận và đề xuất

**Chưa đề xuất Go-Live** cho baseline-2 vì chưa đạt Exit Criteria. Ưu tiên xử lý rủi ro bảo mật và lỗi nghiệp vụ chính; đối chiếu 15 Test Case còn thiếu kết quả; chạy confirmation testing và regression testing sau khi sửa lỗi; đồng bộ báo cáo, RTM và dữ liệu quản lý kiểm thử trước khi đánh giá lại.

Bản báo cáo này không thay đổi trạng thái Jira và không thay thế bằng chứng hoặc tài liệu gốc đã gửi reviewer.
