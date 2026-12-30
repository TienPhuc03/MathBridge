const { test, expect } = require('@playwright/test');
const { CoursesPage } = require('../../pages/CoursesPage');

let phoneSeq = 0;

/**
 * Sinh SĐT di động Việt Nam giả (10 chữ số, đầu số 090) duy nhất cho mỗi lần chạy
 * để không bị báo đăng ký trùng khi chạy lại nhiều lần mà không nạp lại database.
 */
function generateUniqueVnPhone() {
  phoneSeq += 1;
  const nowPart = String(Date.now()).slice(-5);
  const seqPart = String((Math.floor(Math.random() * 90) + 10 + phoneSeq) % 100).padStart(2, '0');
  return `090${nowPart}${seqPart}`;
}

test.describe('Luồng đăng ký lớp học (/pages/Courses.html)', () => {
  test.describe.configure({ mode: 'serial' });

  test('ENROLL-01: Mở trang khóa học, lọc lớp theo ngày học, đăng ký thành công và thấy thông báo', async ({
    page,
  }) => {
    const coursesPage = new CoursesPage(page);
    await coursesPage.goto();

    await expect(coursesPage.courseTitle).toHaveText('Lớp 9');
    await expect(coursesPage.courseCount).toHaveText('2');

    // Lọc theo ngày học 2-4-6 -> còn đúng lớp LH001 (Toán 9 demo - Lớp 1, Đang mở)
    await coursesPage.filterByDay('2-4-6');
    await expect(coursesPage.courseCount).toHaveText('1');
    await expect(coursesPage.courseCards).toHaveCount(1);
    await expect(coursesPage.courseCards.first()).toContainText('Toán 9 demo - Lớp 1');

    // Chọn lớp LH001 -> mở modal đăng ký
    await coursesPage.openEnrollModal('LH001');
    await expect(coursesPage.enrollModalCourse).toHaveText('Toán 9 demo - Lớp 1');
    await expect(coursesPage.courseIdInput).toHaveValue('LH001');

    // Điền thông tin với SĐT giả duy nhất và gửi đăng ký
    const phone = generateUniqueVnPhone();
    await coursesPage.fillAndSubmitEnrollment({
      hoTen: 'Nguyễn Minh Test',
      soDienThoai: phone,
    });

    // Modal đăng ký đóng, hiện modal thông báo đăng ký thành công kèm email (không hiện mật khẩu theo MB-88)
    await expect(coursesPage.enrollModal).toHaveAttribute('aria-hidden', 'true');
    await expect(coursesPage.credentialsModal).toBeVisible();
    await expect(coursesPage.credentialsTitle).toHaveText('Chúc mừng bạn đã đăng ký thành công!');
    await expect(coursesPage.credentialsEmail).toHaveValue(/@mathbridge\.vn$/);
    await expect(coursesPage.credentialsPassword).toHaveCount(0);
    await expect(coursesPage.credentialsModal).toContainText('Liên hệ trung tâm để nhận mật khẩu.');
    await expect(coursesPage.credentialsModal).not.toContainText(`HS${phone.slice(-4)}`);
  });

  test('ENROLL-02: Báo lỗi khi nhập số điện thoại 9 số không hợp lệ', async ({ page }) => {
    const coursesPage = new CoursesPage(page);
    await coursesPage.goto();

    await coursesPage.openEnrollModal('LH001');
    await coursesPage.fillAndSubmitEnrollment({
      hoTen: 'Trần Văn Sai Số',
      soDienThoai: '090123456',
    });

    await expect(coursesPage.enrollMessage).toBeVisible();
    await expect(coursesPage.enrollMessage).toHaveText(
      'Số điện thoại không hợp lệ. Vui lòng dùng số di động Việt Nam (10 số).'
    );
    await expect(coursesPage.enrollModal).toBeVisible();
    await expect(coursesPage.credentialsModal).toBeHidden();
  });

  test('ENROLL-03: Chuyển sang Lớp 10, lọc ngày học 2-4-6 và đăng ký lớp Toán 10 - Nâng cao thành công', async ({
    page,
  }) => {
    const coursesPage = new CoursesPage(page);
    await coursesPage.goto();

    await coursesPage.selectGrade('10');
    await expect(coursesPage.courseTitle).toHaveText('Lớp 10');
    await expect(coursesPage.courseCount).toHaveText('2');

    // Lọc ngày 2-4-6 -> còn đúng lớp LH005 (Toán 10 - Nâng cao, Đang mở)
    await coursesPage.filterByDay('2-4-6');
    await expect(coursesPage.courseCount).toHaveText('1');
    await expect(coursesPage.courseCards.first()).toContainText('Toán 10 - Nâng cao');

    await coursesPage.openEnrollModal('LH005');
    await expect(coursesPage.courseIdInput).toHaveValue('LH005');

    const phone = generateUniqueVnPhone();
    await coursesPage.fillAndSubmitEnrollment({
      hoTen: 'Lê Hoàng Kiểm Thử',
      soDienThoai: phone,
      gioiTinh: 'female',
    });

    await expect(coursesPage.credentialsModal).toBeVisible();
    await expect(coursesPage.credentialsTitle).toHaveText('Chúc mừng bạn đã đăng ký thành công!');
    await expect(coursesPage.credentialsEmail).toHaveValue(/@mathbridge\.vn$/);
    await expect(coursesPage.credentialsPassword).toHaveCount(0);
    await expect(coursesPage.credentialsModal).toContainText('Liên hệ trung tâm để nhận mật khẩu.');
    await expect(coursesPage.credentialsModal).not.toContainText(`HS${phone.slice(-4)}`);
  });

  test('ENROLL-04: Báo lỗi khi dùng cùng SĐT đăng ký trùng một lớp học', async ({ page }) => {
    const coursesPage = new CoursesPage(page);
    const duplicatePhone = generateUniqueVnPhone();

    // Lần 1: đăng ký lớp LH001 thành công
    await coursesPage.goto();
    await coursesPage.openEnrollModal('LH001');
    await coursesPage.fillAndSubmitEnrollment({
      hoTen: 'Phạm Trùng Lớp',
      soDienThoai: duplicatePhone,
    });
    await expect(coursesPage.credentialsModal).toBeVisible();
    await expect(coursesPage.credentialsEmail).toHaveValue(/@mathbridge\.vn$/);
    await expect(coursesPage.credentialsPassword).toHaveCount(0);

    // Lần 2: tải lại trang và đăng ký lại chính lớp LH001 với cùng SĐT -> phải bị chặn
    await coursesPage.goto();
    await coursesPage.openEnrollModal('LH001');
    await coursesPage.fillAndSubmitEnrollment({
      hoTen: 'Phạm Trùng Lớp',
      soDienThoai: duplicatePhone,
    });

    await expect(coursesPage.enrollMessage).toBeVisible();
    await expect(coursesPage.enrollMessage).toHaveText('Học sinh đã đăng ký lớp học này rồi.');
    await expect(coursesPage.credentialsModal).toBeHidden();
  });

  test('ENROLL-05: Từ chối đăng ký lớp đang ở trạng thái Tạm dừng (LH004)', async ({ page }) => {
    const coursesPage = new CoursesPage(page);
    await coursesPage.goto();

    // Lọc ngày 3-5-7 trên Lớp 9 -> còn đúng lớp LH004 (Toán 9 - Lớp B, Tạm dừng)
    await coursesPage.filterByDay('3-5-7');
    await expect(coursesPage.courseCount).toHaveText('1');
    await expect(coursesPage.courseCards.first()).toContainText('Toán 9 - Lớp B');

    await coursesPage.openEnrollModal('LH004');
    await coursesPage.fillAndSubmitEnrollment({
      hoTen: 'Đỗ Lớp Tạm Dừng',
      soDienThoai: generateUniqueVnPhone(),
    });

    await expect(coursesPage.enrollMessage).toBeVisible();
    await expect(coursesPage.enrollMessage).toHaveText(
      'Lớp học này hiện không nhận đăng ký. Trạng thái: Tạm dừng'
    );
    await expect(coursesPage.credentialsModal).toBeHidden();
  });
});
