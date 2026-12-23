import { afterEach, expect, it, vi } from 'vitest';
import { addDishToOrder, updateDish } from '../api/endpoints';

afterEach(() => vi.unstubAllGlobals());

it('MU-12 uses the same key for a network retry and a new key for another click', async () => {
  const send = vi.fn().mockRejectedValueOnce(new TypeError('connection lost'))
    .mockImplementation(() => Promise.resolve(Response.json({ dishes: [] })));
  vi.stubGlobal('fetch', send);
  await addDishToOrder(1);
  await addDishToOrder(1);
  const keys = send.mock.calls.map(([, init]) => init.headers['Idempotency-Key']);
  expect(keys).toHaveLength(3);
  expect(keys[0]).toBeTruthy();
  expect(keys[1]).toEqual(keys[0]);
  expect(keys[2]).not.toEqual(keys[0]);
});

it('MU-06 sends the version seen by the owner and never retries conflicts', async () => {
  const send = vi.fn().mockResolvedValue(Response.json({}, { status: 409 }));
  vi.stubGlobal('fetch', send);
  await expect(updateDish(1, { name: 'Soup', price: 3, quantity: 2,
    description: 'test', restaurantId: 1 }, 7)).rejects.toMatchObject({ status: 409 });
  expect(send).toHaveBeenCalledTimes(1);
  expect(send.mock.calls[0][1].headers['If-Match']).toBe('"7"');
});
