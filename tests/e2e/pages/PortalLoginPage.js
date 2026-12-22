class PortalLoginPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.url = '/portal/LoginPortal.html';
    this.form = page.locator('#mb-login-portal-form');
    this.emailInput = page.locator('#email');
    this.passwordInput = page.locator('#password');
    this.submitButton = page.locator('#mb-login-portal-form button[type="submit"]');
    this.errorBox = page.locator('#auth-error');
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

module.exports = { PortalLoginPage };
