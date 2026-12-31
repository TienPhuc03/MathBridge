const { test, expect } = require('@playwright/test');
const { StudentLoginPage } = require('../../pages/StudentLoginPage');
const { PortalLoginPage } = require('../../pages/PortalLoginPage');
const { AdminLoginPage } = require('../../pages/AdminLoginPage');
const { CoursesPage } = require('../../pages/CoursesPage');

const FAKE_EMAIL = 'fake.sec.user@mathbridge.local';
const FAKE_PASSWORD = 'FakeSecPassword999';

function assertUrlHasNoCredentials(url, email, password) {
  const decoded = decodeURIComponent(url);
  expect(url).not.toContain(password);
  expect(decoded).not.toContain(password);
  expect(url).not.toContain(email);
  expect(decoded).not.toContain(email);
  expect(url).not.toContain('password=');
  expect(url).not.toContain('email=');
}

test.describe('Bảo mật form đăng nhập khi tắt JavaScript (MB-89 / TC-SEC-016)', () => {
  test.use({ javaScriptEnabled: false });

  test('SEC-URL-01: Trang đăng nhập Học sinh (/pages/login.html) không đưa email và mật khẩu lên URL', async ({
    page,
  }) => {
    const loginPage = new StudentLoginPage(page);
    await loginPage.goto();

    await expect(loginPage.form).toHaveAttribute('method', /post/i);

    await loginPage.emailInput.fill(FAKE_EMAIL);
    await loginPage.passwordInput.fill(FAKE_PASSWORD);

    const [response] = await Promise.all([
      page.waitForResponse((res) => res.request().method() === 'POST'),
      loginPage.submitButton.click(),
    ]);

    expect(response.request().method()).toBe('POST');
    assertUrlHasNoCredentials(page.url(), FAKE_EMAIL, FAKE_PASSWORD);
  });

  test('SEC-URL-02: Trang đăng nhập Portal GV/Cố vấn (/portal/LoginPortal.html) không đưa email và mật khẩu lên URL', async ({
    page,
  }) => {
    const portalLogin = new PortalLoginPage(page);
    await portalLogin.goto();

    await expect(portalLogin.form).toHaveAttribute('method', /post/i);

    await portalLogin.emailInput.fill(FAKE_EMAIL);
    await portalLogin.passwordInput.fill(FAKE_PASSWORD);

    const [response] = await Promise.all([
      page.waitForResponse((res) => res.request().method() === 'POST'),
      portalLogin.submitButton.click(),
    ]);

    expect(response.request().method()).toBe('POST');
    assertUrlHasNoCredentials(page.url(), FAKE_EMAIL, FAKE_PASSWORD);
  });

  test('SEC-URL-03: Trang đăng nhập Admin (/portal/admin/login.html) không đưa email và mật khẩu lên URL', async ({
    page,
  }) => {
    const adminLogin = new AdminLoginPage(page);
    await adminLogin.goto();

    await expect(adminLogin.form).toHaveAttribute('method', /post/i);

    await adminLogin.emailInput.fill(FAKE_EMAIL);
    await adminLogin.passwordInput.fill(FAKE_PASSWORD);

    const [response] = await Promise.all([
      page.waitForResponse((res) => res.request().method() === 'POST'),
      adminLogin.submitButton.click(),
    ]);

    expect(response.request().method()).toBe('POST');
    assertUrlHasNoCredentials(page.url(), FAKE_EMAIL, FAKE_PASSWORD);
  });

  test('SEC-URL-04: Form login-form trong /pages/Courses.html có thuộc tính method="post"', async ({
    page,
  }) => {
    const coursesPage = new CoursesPage(page);
    await page.goto(coursesPage.url);

    await expect(coursesPage.loginForm).toHaveCount(1);
    await expect(coursesPage.loginForm).toHaveAttribute('method', /post/i);
  });
});
