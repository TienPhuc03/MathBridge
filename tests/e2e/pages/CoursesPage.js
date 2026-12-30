class CoursesPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.url = '/pages/Courses.html';

    // Header & bộ lọc
    this.courseTitle = page.locator('#course-title');
    this.courseCount = page.locator('#course-count');
    this.teacherFilter = page.locator('#session-filter');
    this.dayFilter = page.locator('#day-filter');
    this.methodFilter = page.locator('#method-filter');

    // Danh sách lớp học
    this.courseCards = page.locator('[data-course-list] .course-card');
    this.emptyState = page.locator('[data-course-empty]');

    // Modal đăng ký lớp học (khách chưa đăng nhập)
    this.enrollModal = page.locator('#enroll-modal');
    this.enrollModalCourse = page.locator('#enroll-modal-course');
    this.enrollForm = page.locator('#enroll-form');
    this.loginForm = page.locator('#login-form');
    this.fullNameInput = page.locator('#ef-hoTen');
    this.phoneInput = page.locator('#ef-sdt');
    this.dobInput = page.locator('#ef-ngaySinh');
    this.genderSelect = page.locator('#ef-gender');
    this.addressInput = page.locator('#ef-diaChi');
    this.courseIdInput = page.locator('#ef-courseId');
    this.submitEnrollButton = page.locator('#enroll-form button[type="submit"]');
    this.enrollMessage = page.locator('#enroll-form-message');

    // Modal thông tin khóa học & modal thông báo đăng ký thành công (tài khoản mới)
    this.courseInfoModal = page.locator('#course-info-modal');
    this.credentialsModal = page.locator('#credentials-modal');
    this.credentialsTitle = page.locator('#cred-title');
    this.credentialsEmail = page.locator('#cred-email');
    this.credentialsPassword = page.locator('#cred-password');
  }

  gradeButton(grade) {
    return this.page.locator(`#grade-switcher [data-grade="${grade}"]`);
  }

  enrollButton(courseId) {
    return this.page.locator(`[data-enroll-btn][data-course-id="${courseId}"]`);
  }

  async goto(grade) {
    const targetUrl = grade ? `${this.url}?grade=${encodeURIComponent(grade)}` : this.url;
    await this.page.goto(targetUrl);
    await this.page.locator('[data-enroll-btn]').first().waitFor({ state: 'visible' });
  }

  async selectGrade(grade) {
    await this.gradeButton(grade).click();
    await this.page.locator('[data-enroll-btn]').first().waitFor({ state: 'visible' });
  }

  async filterByDay(dayValue) {
    await this.dayFilter.selectOption(dayValue);
  }

  async filterByTeacher(teacherValue) {
    await this.teacherFilter.selectOption(teacherValue);
  }

  async openEnrollModal(courseId) {
    await this.enrollButton(courseId).click();
    await this.enrollModal.waitFor({ state: 'visible' });
  }

  async fillAndSubmitEnrollment({
    hoTen,
    soDienThoai,
    ngaySinh = '2011-05-15',
    gioiTinh = 'male',
    diaChi = '123 Đường Kiểm Thử, TP.HCM',
  }) {
    await this.fullNameInput.fill(hoTen);
    await this.phoneInput.fill(soDienThoai);
    if (ngaySinh) {
      await this.dobInput.fill(ngaySinh);
    }
    if (gioiTinh) {
      await this.genderSelect.selectOption(gioiTinh);
    }
    if (diaChi) {
      await this.addressInput.fill(diaChi);
    }
    await this.submitEnrollButton.click();
  }
}

module.exports = { CoursesPage };
