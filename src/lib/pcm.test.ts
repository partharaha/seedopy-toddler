import test from 'node:test';
import assert from 'node:assert/strict';
import { concatFloat32Chunks, int16PcmChunkToFloat32 } from './pcm';

test('int16PcmChunkToFloat32 handles odd-byte TCP chunk boundaries without static', () => {
  const expected = new Int16Array([0, 16384, -16384, 32767]);
  const fullBytes = new Uint8Array(expected.buffer);

  // Split deliberately at odd byte offsets: 3 bytes, then 2 bytes, then 3 bytes
  const part1 = int16PcmChunkToFloat32(fullBytes.slice(0, 3));
  assert.equal(part1.samples.length, 1);
  assert.equal(part1.carry?.length, 1);

  const part2 = int16PcmChunkToFloat32(fullBytes.slice(3, 5), part1.carry);
  assert.equal(part2.samples.length, 1);
  assert.equal(part2.carry?.length, 1);

  const part3 = int16PcmChunkToFloat32(fullBytes.slice(5), part2.carry);
  assert.equal(part3.samples.length, 2);
  assert.equal(part3.carry, null);

  const merged = concatFloat32Chunks([part1.samples, part2.samples, part3.samples]);
  assert.equal(merged.length, 4);
  assert.equal(merged[0], 0);
  assert.ok(Math.abs(merged[1] - 0.5) < 0.001);
  assert.ok(Math.abs(merged[2] + 0.5) < 0.001);
  assert.ok(Math.abs(merged[3] - 1) < 0.001);
});
