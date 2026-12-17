class StudentLoginPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.url = '/pages/login.html';
    this.form = page.locator('#mb-login-form');
    this.emailInput = page.locator('#email');
    this.passwordInput = page.locator('#password');
    this.submitButton = page.locator('#mb-login-form button[type="submit"]');
    this.errorBox = page.locator('#auth-error');
    this.loginTab = page.locator('#tab-login');
    this.registerTab = page.locator('#tab-register');
    this.loginPanel = page.locator('#panel-login');
    this.registerPanel = page.locator('#panel-register');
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

module.exports = { StudentLoginPage };
