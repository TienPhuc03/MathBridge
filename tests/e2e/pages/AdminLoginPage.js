class AdminLoginPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.url = '/portal/admin/login.html';
    this.form = page.locator('#admin-login-form');
    this.emailInput = page.locator('#admin-login-email');
    this.passwordInput = page.locator('#admin-login-password');
    this.submitButton = page.locator('#admin-login-submit');
    this.errorBox = page.locator('#admin-login-error');
  }

  async goto() {
    await this.page.goto(this.url);
    await this.form.waitFor({ state: 'visible' });
  }

  async login(email, password) {
    await this.emailInput.fill(email);
    await this.passwordInput.fill(password);
    await this.submitButton.click();
  }
}

module.exports = { AdminLoginPage };
