/** Bounded LRU cache using Map insertion order for O(1) get/set/evict. */
export class LruCache<K, V> {
  private readonly maxSize: number;
  private readonly store = new Map<K, V>();

  constructor(maxSize: number) {
    this.maxSize = Math.max(1, Math.floor(maxSize));
  }

  get size(): number {
    return this.store.size;
  }

  get(key: K): V | undefined {
    const value = this.store.get(key);
    if (value === undefined) return undefined;
    // Promote to most-recently-used position
    this.store.delete(key);
    this.store.set(key, value);
    return value;
  }

  set(key: K, value: V): void {
    if (this.store.has(key)) {
      this.store.delete(key);
    } else if (this.store.size >= this.maxSize) {
      const oldestKey = this.store.keys().next().value;
      if (oldestKey !== undefined) {
        this.store.delete(oldestKey);
      }
    }
    this.store.set(key, value);
  }

  delete(key: K): boolean {
    return this.store.delete(key);
  }

  clear(): void {
    this.store.clear();
  }
}

export interface DebouncedWriter {
  schedule(key: string, serialized: string): void;
  prime(key: string, serialized: string): void;
  flushAll(): void;
  cancelAll(): void;
}

/**
 * Coalesces rapid state changes into a single write per key and skips
 * redundant disk writes when the serialized payload is unchanged.
 */
export function createDebouncedWriter(
  writeFn: (key: string, serialized: string) => void,
  delayMs: number = 300,
): DebouncedWriter {
  const lastWritten = new Map<string, string>();
  const pending = new Map<string, string>();
  let timer: ReturnType<typeof setTimeout> | null = null;

  const flushAll = () => {
    if (timer !== null) {
      clearTimeout(timer);
      timer = null;
    }
    if (pending.size === 0) return;
    const entries = Array.from(pending.entries());
    pending.clear();
    for (const [key, serialized] of entries) {
      if (lastWritten.get(key) === serialized) continue;
      lastWritten.set(key, serialized);
      writeFn(key, serialized);
    }
  };

  const schedule = (key: string, serialized: string) => {
    if (pending.get(key) === serialized) return;
    if (!pending.has(key) && lastWritten.get(key) === serialized) return;
    pending.set(key, serialized);
    if (timer !== null) {
      clearTimeout(timer);
    }
    timer = setTimeout(flushAll, delayMs);
  };

  const prime = (key: string, serialized: string) => {
    lastWritten.set(key, serialized);
  };

  const cancelAll = () => {
    if (timer !== null) {
      clearTimeout(timer);
      timer = null;
    }
    pending.clear();
  };

  return { schedule, prime, flushAll, cancelAll };
}
