const { test, expect } = require('@playwright/test');
const { AdminLoginPage } = require('../../pages/AdminLoginPage');
const { ACCOUNTS, INVALID_CREDENTIALS } = require('../../fixtures/accounts');

test.describe('Luồng đăng nhập Admin Portal (/portal/admin/login.html)', () => {
  test('AUTH-ADM-01: Admin đăng nhập thành công và vào Dashboard quản trị', async ({ page }) => {
    const adminLogin = new AdminLoginPage(page);
    await adminLogin.goto();

    await adminLogin.login(ACCOUNTS.admin.email, ACCOUNTS.admin.password);

    await expect(page).toHaveURL(/\/portal\/admin\/index_admin\.html$/);
    await expect(page.getByText('Tổng quan hoạt động')).toBeVisible();

    const authState = await page.evaluate(() => ({
      token: localStorage.getItem('MB_ACCESS_TOKEN'),
      roles: JSON.parse(localStorage.getItem('MB_ACCOUNT_ROLES') || '[]'),
      user: JSON.parse(localStorage.getItem('MB_AUTH_USER') || 'null'),
    }));

    expect(authState.token).toBeTruthy();
    expect(authState.roles).toContain(ACCOUNTS.admin.role);
    expect(authState.user?.email).toBe(ACCOUNTS.admin.email);
  });

  test('AUTH-ADM-02: Báo lỗi khi nhập sai mật khẩu Admin', async ({ page }) => {
    const adminLogin = new AdminLoginPage(page);
    await adminLogin.goto();

    await adminLogin.login(ACCOUNTS.admin.email, INVALID_CREDENTIALS.wrongPassword.password);

    await expect(adminLogin.errorBox).toBeVisible();
    await expect(adminLogin.errorBox).toContainText('Đăng nhập thất bại');
    await expect(page).toHaveURL(/\/portal\/admin\/login\.html/);
  });

  test('AUTH-ADM-03: Chặn tài khoản không có quyền Admin (Học sinh)', async ({ page }) => {
    const adminLogin = new AdminLoginPage(page);
    await adminLogin.goto();

    await adminLogin.login(ACCOUNTS.student.email, ACCOUNTS.student.password);

    await expect(adminLogin.errorBox).toBeVisible();
    await expect(adminLogin.errorBox).toHaveText(
      'Tài khoản này không có quyền truy cập trang Admin.'
    );

    const token = await page.evaluate(() => localStorage.getItem('MB_ACCESS_TOKEN'));
    expect(token).toBeNull();
  });

  test('AUTH-ADM-04: Tự động chuyển vào Dashboard khi đã có phiên Admin hợp lệ', async ({ page }) => {
    const adminLogin = new AdminLoginPage(page);
    await adminLogin.goto();

    await adminLogin.login(ACCOUNTS.admin.email, ACCOUNTS.admin.password);
    await expect(page).toHaveURL(/\/portal\/admin\/index_admin\.html$/);

    // Quay lại trang login Admin -> tự chuyển hướng sang index_admin.html
    await page.goto(adminLogin.url);
    await expect(page).toHaveURL(/\/portal\/admin\/index_admin\.html$/);
  });
});
