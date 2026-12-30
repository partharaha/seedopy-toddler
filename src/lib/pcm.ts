/**
 * Safely converts streaming 16-bit little-endian mono PCM chunks to normalized Float32 samples.
 * Carries over any dangling odd byte so chunk boundaries never cause audio static/clicks.
 */
export function int16PcmChunkToFloat32(
  incoming: Uint8Array,
  carryByte: Uint8Array | null = null,
): { samples: Float32Array; carry: Uint8Array | null } {
  let combined = incoming;
  if (carryByte && carryByte.length > 0) {
    combined = new Uint8Array(carryByte.length + incoming.length);
    combined.set(carryByte, 0);
    combined.set(incoming, carryByte.length);
  }

  const evenLength = combined.length - (combined.length % 2);
  const sampleCount = evenLength / 2;
  const samples = new Float32Array(sampleCount);
  const view = new DataView(combined.buffer, combined.byteOffset, evenLength);

  for (let i = 0; i < sampleCount; i += 1) {
    samples[i] = view.getInt16(i * 2, true) / 32768;
  }

  const carry =
    evenLength < combined.length ? combined.slice(evenLength) : null;

  return { samples, carry };
}

export function concatFloat32Chunks(chunks: Float32Array[]): Float32Array {
  const total = chunks.reduce((sum, c) => sum + c.length, 0);
  const out = new Float32Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    out.set(chunk, offset);
    offset += chunk.length;
  }
  return out;
}
