const { test, expect } = require('@playwright/test');
const { PortalLoginPage } = require('../../pages/PortalLoginPage');
const { ACCOUNTS, INVALID_CREDENTIALS } = require('../../fixtures/accounts');

test.describe('Luồng đăng nhập Portal Giáo viên & Cố vấn (/portal/LoginPortal.html)', () => {
  test('AUTH-POR-01: Giáo viên đăng nhập thành công và chuyển sang Teacher Portal', async ({ page }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await portalLogin.login(ACCOUNTS.teacher.email, ACCOUNTS.teacher.password);

    await expect(page).toHaveURL(/\/portal\/teacher\/index_teacher\.html$/);

    const authState = await page.evaluate(() => ({
      token: localStorage.getItem('mb_token'),
      email: localStorage.getItem('mb_user_email'),
      roles: JSON.parse(localStorage.getItem('mb_user_roles') || '[]'),
    }));

    expect(authState.token).toBeTruthy();
    expect(authState.email).toBe(ACCOUNTS.teacher.email);
    expect(authState.roles).toContain(ACCOUNTS.teacher.role);
  });

  test('AUTH-POR-02: Cố vấn đăng nhập thành công và chuyển sang Tutor Portal', async ({ page }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await portalLogin.login(ACCOUNTS.tutor.email, ACCOUNTS.tutor.password);

    await expect(page).toHaveURL(/\/portal\/tutor\/index_tutor\.html$/);

    const authState = await page.evaluate(() => ({
      token: localStorage.getItem('mb_token'),
      email: localStorage.getItem('mb_user_email'),
      roles: JSON.parse(localStorage.getItem('mb_user_roles') || '[]'),
    }));

    expect(authState.token).toBeTruthy();
    expect(authState.email).toBe(ACCOUNTS.tutor.email);
    expect(authState.roles).toContain(ACCOUNTS.tutor.role);
  });

  test('AUTH-POR-03: Báo lỗi khi bỏ trống email và mật khẩu', async ({ page }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await portalLogin.submitButton.click();

    await expect(portalLogin.errorBox).toBeVisible();
    await expect(portalLogin.errorBox).toHaveText('Vui lòng nhập email và mật khẩu.');
  });

  test('AUTH-POR-04: Báo lỗi khi nhập sai mật khẩu', async ({ page }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await portalLogin.login(ACCOUNTS.teacher.email, INVALID_CREDENTIALS.wrongPassword.password);

    await expect(portalLogin.errorBox).toBeVisible();
    await expect(portalLogin.errorBox).toHaveText('Email hoặc mật khẩu không đúng.');
    await expect(page).toHaveURL(/\/portal\/LoginPortal\.html/);
  });

  test('AUTH-POR-05: Chặn tài khoản Học sinh đăng nhập vào Portal Giáo viên/Cố vấn', async ({ page }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await portalLogin.login(ACCOUNTS.student.email, ACCOUNTS.student.password);

    await expect(portalLogin.errorBox).toBeVisible();
    await expect(portalLogin.errorBox).toHaveText(
      'Tài khoản này không có quyền truy cập. Trang này chỉ dành cho giáo viên và cố vấn.'
    );
    await expect(page).toHaveURL(/\/portal\/LoginPortal\.html/);
  });

  test('AUTH-POR-06: Chặn tài khoản Admin đăng nhập qua cổng Giáo viên/Cố vấn', async ({ page }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await portalLogin.login(ACCOUNTS.admin.email, ACCOUNTS.admin.password);

    await expect(portalLogin.errorBox).toBeVisible();
    await expect(portalLogin.errorBox).toHaveText(
      'Tài khoản này không có quyền truy cập. Trang này chỉ dành cho giáo viên và cố vấn.'
    );
  });
});
