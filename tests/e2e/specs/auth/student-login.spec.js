const { test, expect } = require('@playwright/test');
const { StudentLoginPage } = require('../../pages/StudentLoginPage');
const { ACCOUNTS, INVALID_CREDENTIALS } = require('../../fixtures/accounts');

test.describe('Luồng đăng nhập Học sinh (/pages/login.html)', () => {
  test('AUTH-STU-01: Đăng nhập thành công với tài khoản học sinh hợp lệ', async ({ page }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await loginPage.login(ACCOUNTS.student.email, ACCOUNTS.student.password);

    await expect(page).toHaveURL(/\/index\.html$/);

    const authState = await page.evaluate(() => ({
      token: localStorage.getItem('mb_token'),
      email: localStorage.getItem('mb_user_email'),
      roles: JSON.parse(localStorage.getItem('mb_user_roles') || '[]'),
      hasAuthPayload: Boolean(localStorage.getItem('mb_auth')),
    }));

    expect(authState.token).toBeTruthy();
    expect(authState.email).toBe(ACCOUNTS.student.email);
    expect(authState.roles).toContain(ACCOUNTS.student.role);
    expect(authState.hasAuthPayload).toBe(true);
  });

  test('AUTH-STU-02: Báo lỗi khi bỏ trống email hoặc mật khẩu', async ({ page }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await loginPage.submitButton.click();

    await expect(loginPage.errorBox).toBeVisible();
    await expect(loginPage.errorBox).toHaveText('Vui lòng nhập email và mật khẩu.');
    await expect(page).toHaveURL(/\/pages\/login\.html/);
  });

  test('AUTH-STU-03: Báo lỗi khi nhập sai mật khẩu', async ({ page }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await loginPage.login(
      INVALID_CREDENTIALS.wrongPassword.email,
      INVALID_CREDENTIALS.wrongPassword.password
    );

    await expect(loginPage.errorBox).toBeVisible();
    await expect(loginPage.errorBox).toHaveText('Email hoặc mật khẩu không đúng.');
    await expect(page).toHaveURL(/\/pages\/login\.html/);
  });

  test('AUTH-STU-04: Báo lỗi khi email không tồn tại trong hệ thống', async ({ page }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await loginPage.login(
      INVALID_CREDENTIALS.nonExistentEmail.email,
      INVALID_CREDENTIALS.nonExistentEmail.password
    );

    await expect(loginPage.errorBox).toBeVisible();
    await expect(loginPage.errorBox).toHaveText('Email hoặc mật khẩu không đúng.');
  });

  test('AUTH-STU-05: Chặn tài khoản không phải học sinh (Giáo viên / Admin)', async ({ page }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await loginPage.login(ACCOUNTS.teacher.email, ACCOUNTS.teacher.password);

    await expect(loginPage.errorBox).toBeVisible();
    await expect(loginPage.errorBox).toHaveText('Trang này chỉ dành cho học sinh.');
    await expect(page).toHaveURL(/\/pages\/login\.html/);

    const token = await page.evaluate(() => localStorage.getItem('mb_token'));
    expect(token).toBeNull();
  });

  test('AUTH-STU-06: Chuyển tab Đăng nhập / Đăng ký tự xóa thông báo lỗi cũ', async ({ page }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await loginPage.submitButton.click();
    await expect(loginPage.errorBox).toBeVisible();

    await loginPage.registerTab.click();
    await expect(loginPage.registerPanel).toBeVisible();
    await expect(loginPage.errorBox).toBeHidden();

    await loginPage.loginTab.click();
    await expect(loginPage.loginPanel).toBeVisible();
    await expect(loginPage.errorBox).toBeHidden();
  });
});
