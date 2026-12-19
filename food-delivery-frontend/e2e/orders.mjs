import assert from 'node:assert/strict';
import { chromium } from 'playwright-core';
import { build, preview } from 'vite';
import { tmpdir } from 'node:os';
import { mkdtemp, rm } from 'node:fs/promises';
import { join } from 'node:path';

const url = 'http://localhost:3000';
// Never point a destructive order test at a configured production API.
process.env.VITE_API_BASE_URL = 'http://127.0.0.1:18127';
const outDir = await mkdtemp(join(tmpdir(), 'food-order-e2e-'));
let server;
let browser;
const button = (page, name) => page.getByRole('button', { name, exact: true }).first();
const pending = '**/api/orders/pending';
const clients = 4;
const pages = [];
const reads = [];
const errors = [];
let release;
const gate = new Promise(resolve => { release = resolve; });
const ready = new Set();
try {
  await build({ build: { outDir, emptyOutDir: false }, logLevel: 'warn' });
  server = await preview({ build: { outDir }, preview: { host: 'localhost', port: 3000, strictPort: true } });
  browser = await chromium.launch({ channel: 'msedge' });
  // Use a fresh local demo database. Hold the first reads until all clients arrive.
  for (let i = 0; i < clients; i++) {
    const page = await browser.newPage();
    page.setDefaultTimeout(12000);
    pages.push(page);
    page.on('pageerror', error => errors.push(error.message));
    await page.route(pending, async route => {
      if (route.request().method() === 'GET') {
        ready.add(i);
        if (ready.size === clients) release();
        await gate;
      }
      await route.continue();
    });
  }
  const emailCheck = pages[0];
  await emailCheck.goto(url + '/register');
  for (const [id, value] of Object.entries({
    name: 'QA', surname: 'Sample', username: 'lab' + Date.now(), password: 'exampleOnly123', email: 'abc'
  })) {
    await emailCheck.fill('#reg-' + id, value);
  }
  await button(emailCheck, 'Create Account').click();
  assert.equal(await emailCheck.locator('#reg-email-error').innerText(), 'Enter a valid email address.');
  await emailCheck.fill('#reg-email', 'lab' + Date.now() + '@example.com');
  await button(emailCheck, 'Create Account').click();
  await emailCheck.waitForURL('**/login');
  await Promise.all(pages.map(async page => {
    if (page !== emailCheck) await page.goto(url + '/login');
    const response = page.waitForResponse(r => r.url().endsWith('/api/orders/pending') &&
      r.request().method() === 'GET');
    await button(page, 'Customer (customer)').click();
    const result = await response;
    assert.equal(result.status(), 200);
    const order = await result.json();
    assert.equal(order.status, 'PENDING');
    assert.equal(order.dishes.length, 0, 'Start with empty demo data');
    reads.push(result.status());
  }));
  const first = pages[0];
  await first.goto(url + '/dishes');
  const card = first.locator('article').first();
  const dish = await card.locator('h2').innerText();
  const badge = card.locator('.pill').last();
  const stock = parseInt(await badge.innerText());
  assert(stock >= 2);
  await button(card, 'Add to Order').click();
  await card.getByText((stock - 1) + ' in stock', { exact: true }).waitFor();
  const sizes = [320, 360, 390, 1280];
  const layout = await Promise.all(pages.map(async (page, i) => {
    await page.setViewportSize({ width: sizes[i], height: 800 });
    await page.goto(url + '/order');
    const remove = button(page, 'Remove');
    await remove.waitFor();
    assert.equal(await page.locator('.order-table tbody tr').count(), 1);
    assert.equal(await page.locator('.order-table td strong').first().innerText(), dish);
    await page.getByText('Total (1 item)', { exact: true }).waitFor();
    const bounds = await remove.boundingBox();
    const overflow = await page.locator('.table-wrap').evaluate(el =>
      Math.max(el.scrollWidth - el.clientWidth, document.documentElement.scrollWidth - innerWidth));
    if (process.env.ORDER_SCREENSHOTS) {
      await page.screenshot({ path: process.env.ORDER_SCREENSHOTS + '/order-' + sizes[i] + '.png' });
    }
    assert.equal(overflow, 0);
    assert(bounds.x >= 0 && bounds.x + bounds.width <= sizes[i]);
    return { width: sizes[i], overflow };
  }));
  for (const page of pages.slice(0, 2)) {
    await button(page, 'Remove').click();
    await button(page, 'Remove').waitFor({ state: 'hidden' });
  }
  await first.goto(url + '/dishes');
  assert.equal(parseInt(await badge.innerText()), stock);
  for (const remaining of [stock - 1, stock - 2]) {
    await button(card, 'Add to Order').click();
    await card.getByText(remaining + ' in stock', { exact: true }).waitFor();
  }
  await first.goto(url + '/order');
  await first.getByText('Total (2 items)', { exact: true }).waitFor();
  await button(first, 'Cancel Order').click();
  await button(first.locator('dialog[open]'), 'Cancel Order').click();
  await first.getByText('CANCELED', { exact: true }).waitFor();
  await first.goto(url + '/dishes');
  assert.equal(parseInt(await badge.innerText()), stock);
  assert.deepEqual(errors, []);
  console.log(JSON.stringify({ browser: browser.version(), reads, emailValidation: true, dish, layout,
    afterRemoval: stock, afterCancellation: stock }));
} finally {
  release();
  await browser?.close();
  await server?.close();
  await rm(outDir, { recursive: true, force: true });
}
