import assert from 'node:assert/strict';
import test from 'node:test';
import { createDebouncedWriter, LruCache } from './cache.ts';

test('LruCache evicts least-recently-used entries and promotes hits', () => {
  const cache = new LruCache<string, number>(2);
  cache.set('a', 1);
  cache.set('b', 2);

  // Touch 'a' so 'b' becomes least-recently-used
  assert.equal(cache.get('a'), 1);

  cache.set('c', 3);
  assert.equal(cache.size, 2);
  assert.equal(cache.get('b'), undefined);
  assert.equal(cache.get('a'), 1);
  assert.equal(cache.get('c'), 3);
});

test('createDebouncedWriter batches rapid updates and skips unchanged payloads', async () => {
  const writes: Array<[string, string]> = [];
  const writer = createDebouncedWriter((key, val) => writes.push([key, val]), 20);

  writer.prime('settings', '{"sound":true}');
  // Unchanged payload must not trigger a write
  writer.schedule('settings', '{"sound":true}');

  // Rapid burst should coalesce into a single write with the final value
  writer.schedule('progress', '{"taps":1}');
  writer.schedule('progress', '{"taps":2}');
  writer.schedule('progress', '{"taps":3}');

  assert.equal(writes.length, 0);
  await new Promise((r) => setTimeout(r, 45));

  assert.deepEqual(writes, [['progress', '{"taps":3}']]);

  // Scheduling the exact same value again is skipped
  writer.schedule('progress', '{"taps":3}');
  writer.flushAll();
  assert.equal(writes.length, 1);
});

test('createDebouncedWriter flushAll writes immediately without waiting for timer', () => {
  const writes: Array<[string, string]> = [];
  const writer = createDebouncedWriter((key, val) => writes.push([key, val]), 5000);

  writer.schedule('plan', '{"ready":true}');
  assert.equal(writes.length, 0);
  writer.flushAll();
  assert.deepEqual(writes, [['plan', '{"ready":true}']]);
});
