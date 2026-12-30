import express from 'express';
import dotenv from 'dotenv';
import path from 'path';
import { fileURLToPath } from 'url';
import { GoogleGenAI } from '@google/genai';

dotenv.config();

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT) || 3000;
const app = express();
app.use(express.json({ limit: '1mb' }));

// Reuse singleton Gemini clients instead of allocating per request
let cachedTextAi: GoogleGenAI | null = null;
function getGeminiClient(): GoogleGenAI {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    throw new Error('GEMINI_API_KEY is not configured in the server environment.');
  }
  if (!cachedTextAi) {
    cachedTextAi = new GoogleGenAI({
      apiKey,
      httpOptions: { headers: { 'User-Agent': 'aistudio-build' } },
    });
  }
  return cachedTextAi;
}

// Audio TTS requires v1beta (SDK 3.0+ defaults to v1).
const audioAi = new GoogleGenAI({
  apiKey: process.env.GEMINI_API_KEY,
  apiVersion: 'v1beta',
  httpOptions: {
    headers: {
      'User-Agent': 'aistudio-build',
    },
  },
});

const VOICE_STYLES: Record<string, string> = {
  motherly:
    'Warm, soothing, gentle motherly voice speaking softly, lovingly, and unhurriedly to a 2-year-old toddler, with calm clear pronunciation',
  whisper:
    'Very soft, tender, comforting lullaby-like motherly voice, calm and slow, gentle bedtime warmth for a little toddler',
  smiling:
    'Warm, affectionate, gently smiling motherly voice with calm joyful curiosity for a 2-year-old learning first words, never loud or hyper',
};

const ALLOWED_VOICES = new Set(['Kore', 'Zephyr', 'Puck']);
const MAX_TTS_CACHE = 180;
const MAX_TEXT_CACHE = 40;

// Bounded true-LRU caches
const ttsCache = new Map<string, { audioBase64: string; mimeType: string }>();
const pcmCache = new Map<string, Buffer>();
const listingCache = new Map<string, Record<string, unknown>>();
const wordIdeasCache = new Map<string, Record<string, unknown>>();

// In-flight request coalescing maps prevent duplicate upstream API calls
const inFlightPcm = new Map<string, { promise: Promise<Buffer>; waiters: number }>();
const inFlightTts = new Map<string, Promise<{ audioBase64: string; mimeType: string }>>();
const inFlightListings = new Map<string, Promise<Record<string, unknown>>>();
const inFlightWordIdeas = new Map<string, Promise<Record<string, unknown>>>();

function lruGet<K, V>(cache: Map<K, V>, key: K): V | undefined {
  const value = cache.get(key);
  if (value === undefined) return undefined;
  cache.delete(key);
  cache.set(key, value);
  return value;
}

function lruSet<K, V>(cache: Map<K, V>, key: K, value: V, maxSize: number): void {
  if (cache.has(key)) {
    cache.delete(key);
  } else if (cache.size >= maxSize) {
    const oldestKey = cache.keys().next().value;
    if (oldestKey !== undefined) cache.delete(oldestKey);
  }
  cache.set(key, value);
}

interface UpstreamCooldown {
  until: number;
  status: number;
  code: string;
  error: string;
}

let ttsCooldown: UpstreamCooldown | null = null;
let textCooldown: UpstreamCooldown | null = null;

const RATE_LIMIT_MESSAGE =
  'Daily free-tier voice limit reached (10 requests/day). Upgrade to a billing-enabled API key in Settings > Secrets for unlimited soothing voice playback.';
const CREDITS_DEPLETED_MESSAGE =
  'Your AI Studio prepayment credits are depleted. Add funds at aistudio.google.com/billing or update your key in Settings > Secrets.';
const BILLING_ERROR_MESSAGE =
  'Voice playback is paused because the API key billing account needs verification. Check your billing details in Google AI Studio or update the key in Settings > Secrets.';

function getActiveCooldown(cooldown: UpstreamCooldown | null): UpstreamCooldown | null {
  if (!cooldown) return null;
  if (Date.now() < cooldown.until) return cooldown;
  return null;
}

function classifyUpstreamError(
  err: unknown,
  kind: 'tts' | 'text',
): { status: number; code: string; error: string; cooldownMs: number } | null {
  const msg = err instanceof Error ? err.message : String(err);
  if (/402|credits are depleted|payment required/i.test(msg)) {
    return {
      status: 402,
      code: 'CREDITS_DEPLETED',
      error: CREDITS_DEPLETED_MESSAGE,
      cooldownMs: 5 * 60 * 1000,
    };
  }
  if (/429|RESOURCE_EXHAUSTED|rate limit|quota/i.test(msg)) {
    return {
      status: 429,
      code: 'RATE_LIMIT',
      error:
        kind === 'tts'
          ? RATE_LIMIT_MESSAGE
          : 'Rate limit reached. Please wait a moment or upgrade your API key in Settings > Secrets.',
      cooldownMs: 10 * 60 * 1000,
    };
  }
  if (/403|billing account|PERMISSION_DENIED|project-unavailable/i.test(msg)) {
    return {
      status: 403,
      code: 'BILLING_ERROR',
      error:
        kind === 'tts'
          ? BILLING_ERROR_MESSAGE
          : 'Access paused because the API key billing account needs verification. Check Google AI Studio billing or update your key in Settings > Secrets.',
      cooldownMs: 5 * 60 * 1000,
    };
  }
  return null;
}

function normalizeTtsParams(body: Record<string, unknown> | undefined) {
  const text = String(body?.text || '').trim().slice(0, 240);
  const language = String(body?.language || 'en-US').trim().slice(0, 12);
  const requestedVoice = String(body?.voice || 'Kore').trim();
  const voice = ALLOWED_VOICES.has(requestedVoice) ? requestedVoice : 'Kore';
  const requestedStyle = String(body?.style || 'motherly').trim();
  const styleKey = requestedStyle in VOICE_STYLES ? requestedStyle : 'motherly';
  const stylePrompt = VOICE_STYLES[styleKey];
  const cacheKey = `${language}::${voice}::${styleKey}::${text.toLowerCase()}`;
  return { text, language, voice, stylePrompt, cacheKey };
}

function sendPcmBuffer(res: express.Response, buf: Buffer, cacheHeader: string): void {
  res.setHeader('Content-Type', 'application/octet-stream');
  res.setHeader('X-TTS-Sample-Rate', '24000');
  res.setHeader('X-TTS-Cache', cacheHeader);
  res.setHeader('Cache-Control', 'no-store');
  res.end(buf);
}

app.get('/api/health', (_req, res) => {
  res.json({ ok: true, hasApiKey: Boolean(process.env.GEMINI_API_KEY) });
});

// ---- ElevenLabs Voice Lab (server-only proxy; key never exposed to browser) ----
const CURATED_ELEVENLABS_VOICES = [
  {
    id: 'EXAVITQu4vr4xnSDxMaL',
    name: 'Sarah',
    accent: 'American',
    character: 'Reassuring, warm, gentle motherly tone',
    source: 'curated',
  },
  {
    id: 'pFZP5JQG7iQjIQuC4Bku',
    name: 'Lily',
    accent: 'British',
    character: 'Soft, velvety picture-book storyteller',
    source: 'curated',
  },
  {
    id: '21m00Tcm4TlvDq8ikWAM',
    name: 'Rachel',
    accent: 'American',
    character: 'Calm, clear, soothing narration',
    source: 'curated',
  },
  {
    id: 'XrExE9yKIg1WjnnlVkGX',
    name: 'Matilda',
    accent: 'American',
    character: 'Warm, gentle educator clarity',
    source: 'curated',
  },
  {
    id: 'FGY2WhTYpPnrIDTdsKH5',
    name: 'Laura',
    accent: 'American',
    character: 'Light, smiling, friendly playfulness',
    source: 'curated',
  },
] as const;

const ELEVENLABS_VOICE_ID_RE = /^[a-zA-Z0-9]{10,40}$/;
const ELEVENLABS_MODELS = new Set([
  'eleven_multilingual_v2',
  'eleven_flash_v2_5',
  'eleven_turbo_v2_5',
]);
const ELEVENLABS_FORMATS = new Set(['mp3_44100_64', 'mp3_44100_128', 'mp3_22050_32']);
const MAX_ELEVENLABS_CACHE = 120;
const elevenLabsCache = new Map<string, Buffer>();
const inFlightElevenLabs = new Map<string, Promise<Buffer>>();
let cachedAccountVoices: { at: number; voices: Array<{ id: string; name: string; accent: string; character: string; source: string }> } | null = null;

function clampNumber(value: unknown, min: number, max: number, fallback: number): number {
  const num = Number(value);
  if (!Number.isFinite(num)) return fallback;
  return Math.max(min, Math.min(max, num));
}

app.get('/api/elevenlabs/status', (_req, res) => {
  res.json({
    configured: Boolean(process.env.ELEVENLABS_API_KEY),
    voices: CURATED_ELEVENLABS_VOICES,
  });
});

app.get('/api/elevenlabs/voices', async (_req, res) => {
  const apiKey = process.env.ELEVENLABS_API_KEY;
  if (!apiKey) {
    res.status(503).json({
      code: 'MISSING_KEY',
      error: 'ELEVENLABS_API_KEY is not configured yet. Add it in Settings > Secrets.',
    });
    return;
  }

  if (cachedAccountVoices && Date.now() - cachedAccountVoices.at < 10 * 60 * 1000) {
    res.json({ voices: cachedAccountVoices.voices, cached: true });
    return;
  }

  try {
    const upstream = await fetch('https://api.elevenlabs.io/v1/voices', {
      headers: { 'xi-api-key': apiKey },
    });
    if (!upstream.ok) {
      const status = upstream.status === 401 ? 401 : upstream.status === 429 ? 429 : 502;
      res.status(status).json({
        error:
          upstream.status === 401
            ? 'ElevenLabs rejected the API key. Check ELEVENLABS_API_KEY in Settings > Secrets.'
            : 'Unable to fetch voices from ElevenLabs right now.',
      });
      return;
    }

    const data = (await upstream.json()) as {
      voices?: Array<{
        voice_id?: string;
        name?: string;
        labels?: { accent?: string; description?: string; gender?: string };
      }>;
    };
    const merged = new Map<string, { id: string; name: string; accent: string; character: string; source: string }>();
    for (const v of CURATED_ELEVENLABS_VOICES) {
      merged.set(v.id, { ...v });
    }
    for (const v of data.voices ?? []) {
      const id = String(v.voice_id || '');
      if (!ELEVENLABS_VOICE_ID_RE.test(id)) continue;
      if (!merged.has(id)) {
        merged.set(id, {
          id,
          name: String(v.name || 'Custom Voice').slice(0, 60),
          accent: String(v.labels?.accent || v.labels?.gender || 'Account').slice(0, 24),
          character: String(v.labels?.description || 'Custom voice from your ElevenLabs account').slice(0, 80),
          source: 'account',
        });
      }
    }
    const voices = Array.from(merged.values());
    cachedAccountVoices = { at: Date.now(), voices };
    res.json({ voices, cached: false });
  } catch {
    res.status(502).json({ error: 'Unable to reach ElevenLabs right now.' });
  }
});

app.post('/api/elevenlabs/tts', async (req, res) => {
  const apiKey = process.env.ELEVENLABS_API_KEY;
  if (!apiKey) {
    res.status(503).json({
      code: 'MISSING_KEY',
      error: 'ELEVENLABS_API_KEY is not configured yet. Add it in Settings > Secrets to generate ElevenLabs samples.',
    });
    return;
  }

  const text = String(req.body?.text || '').trim().slice(0, 240);
  if (!text) {
    res.status(400).json({ error: 'Sample text is required.' });
    return;
  }

  const voiceId = String(req.body?.voiceId || CURATED_ELEVENLABS_VOICES[0].id).trim();
  if (!ELEVENLABS_VOICE_ID_RE.test(voiceId)) {
    res.status(400).json({ error: 'Invalid voice ID.' });
    return;
  }

  const requestedModel = String(req.body?.modelId || 'eleven_multilingual_v2').trim();
  const modelId = ELEVENLABS_MODELS.has(requestedModel) ? requestedModel : 'eleven_multilingual_v2';

  const requestedFormat = String(req.body?.outputFormat || 'mp3_44100_64').trim();
  const outputFormat = ELEVENLABS_FORMATS.has(requestedFormat) ? requestedFormat : 'mp3_44100_64';

  const stability = Number(clampNumber(req.body?.stability, 0, 1, 0.72).toFixed(2));
  const similarityBoost = Number(clampNumber(req.body?.similarityBoost, 0, 1, 0.75).toFixed(2));
  const style = Number(clampNumber(req.body?.style, 0, 1, 0.18).toFixed(2));
  const speed = Number(clampNumber(req.body?.speed, 0.7, 1.2, 0.88).toFixed(2));

  const cacheKey = `${voiceId}::${modelId}::${outputFormat}::${stability}::${similarityBoost}::${style}::${speed}::${text}`;

  const cached = lruGet(elevenLabsCache, cacheKey);
  if (cached) {
    res.setHeader('Content-Type', 'audio/mpeg');
    res.setHeader('X-Voice-Cache', 'hit');
    res.setHeader('Cache-Control', 'no-store');
    res.end(cached);
    return;
  }

  const existing = inFlightElevenLabs.get(cacheKey);
  if (existing) {
    try {
      const buf = await existing;
      res.setHeader('Content-Type', 'audio/mpeg');
      res.setHeader('X-Voice-Cache', 'coalesced');
      res.setHeader('Cache-Control', 'no-store');
      res.end(buf);
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'ElevenLabs sample generation failed.';
      res.status(502).json({ error: msg });
    }
    return;
  }

  const task = (async () => {
    const endpoint = `https://api.elevenlabs.io/v1/text-to-speech/${encodeURIComponent(voiceId)}?output_format=${encodeURIComponent(outputFormat)}`;
    const upstream = await fetch(endpoint, {
      method: 'POST',
      headers: {
        'xi-api-key': apiKey,
        'Content-Type': 'application/json',
        Accept: 'audio/mpeg',
      },
      body: JSON.stringify({
        text,
        model_id: modelId,
        voice_settings: {
          stability,
          similarity_boost: similarityBoost,
          style,
          speed,
        },
      }),
    });

    if (!upstream.ok) {
      if (upstream.status === 401) {
        throw Object.assign(
          new Error('Invalid ELEVENLABS_API_KEY. Please verify it in Settings > Secrets.'),
          { httpStatus: 401 },
        );
      }
      if (upstream.status === 402 || upstream.status === 403) {
        throw Object.assign(
          new Error('ElevenLabs account quota or plan limit reached. Check your ElevenLabs subscription.'),
          { httpStatus: upstream.status },
        );
      }
      if (upstream.status === 429) {
        throw Object.assign(
          new Error('ElevenLabs rate limit reached. Wait a moment and try again.'),
          { httpStatus: 429 },
        );
      }
      throw Object.assign(
        new Error(`ElevenLabs returned an error (HTTP ${upstream.status}).`),
        { httpStatus: 502 },
      );
    }

    const buf = Buffer.from(await upstream.arrayBuffer());
    if (buf.length === 0) {
      throw Object.assign(new Error('ElevenLabs returned empty audio.'), { httpStatus: 502 });
    }
    lruSet(elevenLabsCache, cacheKey, buf, MAX_ELEVENLABS_CACHE);
    return buf;
  })();

  inFlightElevenLabs.set(cacheKey, task);
  try {
    const buf = await task;
    res.setHeader('Content-Type', 'audio/mpeg');
    res.setHeader('X-Voice-Cache', 'miss');
    res.setHeader('Cache-Control', 'no-store');
    res.end(buf);
  } catch (err) {
    const status =
      typeof (err as { httpStatus?: unknown })?.httpStatus === 'number'
        ? (err as { httpStatus: number }).httpStatus
        : 502;
    const message = err instanceof Error ? err.message : 'Unable to generate ElevenLabs audio.';
    res.status(status).json({ error: message });
  } finally {
    if (inFlightElevenLabs.get(cacheKey) === task) {
      inFlightElevenLabs.delete(cacheKey);
    }
  }
});

app.post('/api/ai/tts/stream', async (req, res) => {
  try {
    if (!process.env.GEMINI_API_KEY) {
      res.status(500).json({ error: 'Voice service is not configured yet (missing GEMINI_API_KEY).' });
      return;
    }

    const { text, language, voice, stylePrompt, cacheKey } = normalizeTtsParams(req.body);
    if (!text) {
      res.status(400).json({ error: 'Text is required for speech generation.' });
      return;
    }

    // 1. Instant LRU cache hit
    const cachedPcm = lruGet(pcmCache, cacheKey);
    if (cachedPcm) {
      sendPcmBuffer(res, cachedPcm, 'hit');
      return;
    }

    // 2. Coalesce onto an already in-flight stream for the exact same clip
    const existing = inFlightPcm.get(cacheKey);
    if (existing) {
      existing.waiters += 1;
      try {
        const buf = await existing.promise;
        if (!res.writableEnded) {
          sendPcmBuffer(res, buf, 'coalesced');
        }
      } catch (err) {
        const classified = classifyUpstreamError(err, 'tts');
        if (!res.headersSent) {
          if (classified) {
            res.status(classified.status).json({ code: classified.code, error: classified.error });
          } else {
            const message = err instanceof Error ? err.message : 'Failed to stream soothing voice audio.';
            res.status(500).json({ error: message });
          }
        }
      } finally {
        existing.waiters = Math.max(0, existing.waiters - 1);
      }
      return;
    }

    // 3. Fail fast if upstream TTS is in cooldown
    const activeCooldown = getActiveCooldown(ttsCooldown);
    if (activeCooldown) {
      res.status(activeCooldown.status).json({
        code: activeCooldown.code,
        error: activeCooldown.error,
      });
      return;
    }

    let clientClosed = false;
    res.on('close', () => {
      if (!res.writableEnded) {
        clientClosed = true;
      }
    });

    let resolveShared!: (buf: Buffer) => void;
    let rejectShared!: (err: unknown) => void;
    const sharedPromise = new Promise<Buffer>((resolve, reject) => {
      resolveShared = resolve;
      rejectShared = reject;
    });
    // Prevent unhandled rejection when no secondary waiter is attached
    sharedPromise.catch(() => {});

    const flight = { promise: sharedPromise, waiters: 0 };
    inFlightPcm.set(cacheKey, flight);

    try {
      const stream = await audioAi.interactions.create({
        model: 'gemini-3.8-flash-lite-tts',
        input: [
          {
            type: 'text',
            text,
            annotations: [
              {
                type: 'speech_metadata',
                style: stylePrompt,
              },
            ],
          },
        ],
        response_format: { type: 'audio' },
        generation_config: {
          speech_config: [
            {
              language,
              voice,
            },
          ],
        },
        stream: true,
        store: false,
      });

      if (!clientClosed) {
        res.setHeader('Content-Type', 'application/octet-stream');
        res.setHeader('X-TTS-Sample-Rate', '24000');
        res.setHeader('X-TTS-Cache', 'miss');
        res.setHeader('Cache-Control', 'no-store');
        res.flushHeaders?.();
      }

      const chunks: Buffer[] = [];
      for await (const event of stream) {
        if (clientClosed && flight.waiters === 0) break;
        if (event.event_type === 'step.delta' && event.delta.type === 'audio' && event.delta.data) {
          const buf = Buffer.from(event.delta.data, 'base64');
          chunks.push(buf);
          if (!clientClosed && !res.writableEnded) {
            res.write(buf);
          }
        }
      }

      const fullBuf = Buffer.concat(chunks);
      if (fullBuf.length > 0 && (!clientClosed || flight.waiters > 0)) {
        lruSet(pcmCache, cacheKey, fullBuf, MAX_TTS_CACHE);
      }
      resolveShared(fullBuf);

      if (!res.writableEnded) {
        res.end();
      }
    } catch (err) {
      rejectShared(err);
      throw err;
    } finally {
      if (inFlightPcm.get(cacheKey) === flight) {
        inFlightPcm.delete(cacheKey);
      }
    }
  } catch (err) {
    const classified = classifyUpstreamError(err, 'tts');
    if (classified) {
      ttsCooldown = {
        until: Date.now() + classified.cooldownMs,
        status: classified.status,
        code: classified.code,
        error: classified.error,
      };
      if (!res.headersSent) {
        res.status(classified.status).json({ code: classified.code, error: classified.error });
      } else if (!res.writableEnded) {
        res.end();
      }
      return;
    }

    const message = err instanceof Error ? err.message : 'Failed to stream soothing voice audio.';
    console.error('[TTS stream error]', message);
    if (!res.headersSent) {
      res.status(500).json({ error: message });
    } else if (!res.writableEnded) {
      res.end();
    }
  }
});

app.post('/api/ai/tts', async (req, res) => {
  try {
    if (!process.env.GEMINI_API_KEY) {
      res.status(500).json({ error: 'Voice service is not configured yet (missing GEMINI_API_KEY).' });
      return;
    }

    const { text, language, voice, stylePrompt, cacheKey } = normalizeTtsParams(req.body);
    if (!text) {
      res.status(400).json({ error: 'Text is required for speech generation.' });
      return;
    }

    const cached = lruGet(ttsCache, cacheKey);
    if (cached) {
      res.json({ ...cached, cached: true });
      return;
    }

    const existing = inFlightTts.get(cacheKey);
    if (existing) {
      const payload = await existing;
      res.json({ ...payload, cached: true });
      return;
    }

    const activeCooldown = getActiveCooldown(ttsCooldown);
    if (activeCooldown) {
      res.status(activeCooldown.status).json({
        code: activeCooldown.code,
        error: activeCooldown.error,
      });
      return;
    }

    const task = (async () => {
      const interaction = await audioAi.interactions.create({
        model: 'gemini-3.8-flash-lite-tts',
        input: [
          {
            type: 'text',
            text,
            annotations: [
              {
                type: 'speech_metadata',
                style: stylePrompt,
              },
            ],
          },
        ],
        response_format: { type: 'audio' },
        generation_config: {
          speech_config: [
            {
              language,
              voice,
            },
          ],
        },
        store: false,
      });

      const audio = interaction.output_audio;
      if (!audio?.data) {
        throw new Error('No audio returned from the voice service.');
      }

      const payload = {
        audioBase64: audio.data,
        mimeType: audio.mime_type || 'audio/wav',
      };
      lruSet(ttsCache, cacheKey, payload, MAX_TTS_CACHE);
      return payload;
    })();

    inFlightTts.set(cacheKey, task);
    try {
      const payload = await task;
      res.json({ ...payload, cached: false });
    } finally {
      if (inFlightTts.get(cacheKey) === task) {
        inFlightTts.delete(cacheKey);
      }
    }
  } catch (err) {
    const classified = classifyUpstreamError(err, 'tts');
    if (classified) {
      ttsCooldown = {
        until: Date.now() + classified.cooldownMs,
        status: classified.status,
        code: classified.code,
        error: classified.error,
      };
      res.status(classified.status).json({ code: classified.code, error: classified.error });
      return;
    }
    const message = err instanceof Error ? err.message : 'Failed to generate soothing voice audio.';
    res.status(500).json({ error: message });
  }
});

app.post('/api/ai/store-listing', async (req, res) => {
  try {
    const appName = String(req.body?.appName || 'TinySprout').trim().slice(0, 60);
    const focus = String(req.body?.focus || 'calm early learning for 2-year-olds').trim().slice(0, 300);
    const languages = String(req.body?.languages || 'English, Spanish, Hindi, French').trim().slice(0, 120);
    const cacheKey = `${appName.toLowerCase()}::${focus.toLowerCase()}::${languages.toLowerCase()}`;

    const cached = lruGet(listingCache, cacheKey);
    if (cached) {
      res.json(cached);
      return;
    }

    const existing = inFlightListings.get(cacheKey);
    if (existing) {
      res.json(await existing);
      return;
    }

    const activeCooldown = getActiveCooldown(textCooldown);
    if (activeCooldown) {
      res.status(activeCooldown.status).json({
        code: activeCooldown.code,
        error: activeCooldown.error,
      });
      return;
    }

    const task = (async () => {
      const ai = getGeminiClient();
      const interaction = await ai.interactions.create({
        model: 'gemini-helium',
        system_instruction:
          'You are a Google Play Store Families Policy copywriter. Write warm, factual, zero-hype copy for parents of toddlers (ages 1 to 3). Strictly avoid promotional spam words like "best", "#1", "free download", or ALL CAPS. Keep title <= 30 characters and shortDescription <= 80 characters.',
        input: `Draft a Google Play Store listing for "${appName}". Focus: ${focus}. Languages: ${languages}. Mention zero ads, calm picture-book design, and parent gate.`,
        store: false,
        response_format: {
          type: 'text',
          mime_type: 'application/json',
          schema: {
            type: 'object',
            properties: {
              title: { type: 'string', description: 'Google Play app title, maximum 30 characters.' },
              shortDescription: { type: 'string', description: 'Google Play short description, maximum 80 characters.' },
              fullDescription: {
                type: 'string',
                description: 'Clear Google Play full description for parents, concise bullet points, no markdown asterisks.',
              },
              policyNote: {
                type: 'string',
                description: 'One concise tip about Google Play Families Policy compliance for this listing.',
              },
            },
            required: ['title', 'shortDescription', 'fullDescription', 'policyNote'],
          },
        },
      });

      const raw = interaction.output_text?.trim();
      if (!raw) {
        throw new Error('Empty response received from the listing service.');
      }
      const parsed = JSON.parse(raw) as Record<string, unknown>;
      lruSet(listingCache, cacheKey, parsed, MAX_TEXT_CACHE);
      return parsed;
    })();

    inFlightListings.set(cacheKey, task);
    try {
      res.json(await task);
    } finally {
      if (inFlightListings.get(cacheKey) === task) {
        inFlightListings.delete(cacheKey);
      }
    }
  } catch (err) {
    const classified = classifyUpstreamError(err, 'text');
    if (classified) {
      textCooldown = {
        until: Date.now() + classified.cooldownMs,
        status: classified.status,
        code: classified.code,
        error: classified.error,
      };
      res.status(classified.status).json({ code: classified.code, error: classified.error });
      return;
    }
    const message = err instanceof Error ? err.message : 'Failed to generate store listing.';
    res.status(500).json({ error: message });
  }
});

app.post('/api/ai/word-ideas', async (req, res) => {
  try {
    const theme = String(req.body?.theme || 'bedtime routine').trim().slice(0, 120);
    const cacheKey = theme.toLowerCase();

    const cached = lruGet(wordIdeasCache, cacheKey);
    if (cached) {
      res.json(cached);
      return;
    }

    const existing = inFlightWordIdeas.get(cacheKey);
    if (existing) {
      res.json(await existing);
      return;
    }

    const activeCooldown = getActiveCooldown(textCooldown);
    if (activeCooldown) {
      res.status(activeCooldown.status).json({
        code: activeCooldown.code,
        error: activeCooldown.error,
      });
      return;
    }

    const task = (async () => {
      const ai = getGeminiClient();
      const interaction = await ai.interactions.create({
        model: 'gemini-helium',
        system_instruction:
          'You are an early childhood educator designing vocabulary packs for 2-year-olds. Suggest calm, real-world everyday words and parent-child talk prompts. No fictional violence, no scary themes.',
        input: `Suggest 5 simple toddler vocabulary items for the theme: "${theme}". Include gentle sound cue or action prompt for parents.`,
        store: false,
        response_format: {
          type: 'text',
          mime_type: 'application/json',
          schema: {
            type: 'object',
            properties: {
              packTitle: { type: 'string' },
              parentTip: { type: 'string' },
              items: {
                type: 'array',
                items: {
                  type: 'object',
                  properties: {
                    word: { type: 'string' },
                    soundOrAction: { type: 'string' },
                    talkPrompt: { type: 'string' },
                  },
                  required: ['word', 'soundOrAction', 'talkPrompt'],
                },
              },
            },
            required: ['packTitle', 'parentTip', 'items'],
          },
        },
      });

      const raw = interaction.output_text?.trim();
      if (!raw) {
        throw new Error('Empty response received from the word ideas service.');
      }
      const parsed = JSON.parse(raw) as Record<string, unknown>;
      lruSet(wordIdeasCache, cacheKey, parsed, MAX_TEXT_CACHE);
      return parsed;
    })();

    inFlightWordIdeas.set(cacheKey, task);
    try {
      res.json(await task);
    } finally {
      if (inFlightWordIdeas.get(cacheKey) === task) {
        inFlightWordIdeas.delete(cacheKey);
      }
    }
  } catch (err) {
    const classified = classifyUpstreamError(err, 'text');
    if (classified) {
      textCooldown = {
        until: Date.now() + classified.cooldownMs,
        status: classified.status,
        code: classified.code,
        error: classified.error,
      };
      res.status(classified.status).json({ code: classified.code, error: classified.error });
      return;
    }
    const message = err instanceof Error ? err.message : 'Failed to generate curriculum ideas.';
    res.status(500).json({ error: message });
  }
});

async function start() {
  const isProd = process.env.NODE_ENV === 'production';
  if (!isProd) {
    process.env.DISABLE_HMR = 'true';
    app.get('/@vite/client', (_req, res) => {
      res.setHeader('Content-Type', 'application/javascript; charset=utf-8');
      res.setHeader('Cache-Control', 'no-store');
      res.send(`
const sheetsMap = new Map();
export function updateStyle(id, content) {
  let style = sheetsMap.get(id);
  if (!style) {
    style = document.createElement('style');
    style.setAttribute('type', 'text/css');
    style.setAttribute('data-vite-dev-id', id);
    document.head.appendChild(style);
    sheetsMap.set(id, style);
  }
  style.textContent = content;
}
export function removeStyle(id) {
  const style = sheetsMap.get(id);
  if (style) {
    style.remove();
    sheetsMap.delete(id);
  }
}
export function injectQuery(url, query) {
  if (!url) return url;
  const sep = url.includes('?') ? '&' : '?';
  return url + sep + query;
}
export function createHotContext() {
  return {
    data: {},
    accept() {},
    acceptExports() {},
    dispose() {},
    prune() {},
    invalidate() {},
    on() {},
    off() {},
    send() {},
  };
}
export class ErrorOverlay extends HTMLElement {}
`);
    });
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: {
        middlewareMode: true,
        hmr: false,
        ws: false,
        watch: null,
      },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(__dirname, 'dist');
    app.use(
      express.static(distDir, {
        maxAge: '7d',
        setHeaders(res, filePath) {
          if (filePath.endsWith('.html')) {
            res.setHeader('Cache-Control', 'no-cache');
          }
        },
      }),
    );
    app.get('*', (_req, res) => {
      res.setHeader('Cache-Control', 'no-cache');
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`TinySprout server listening on http://localhost:${PORT}`);
  });
}

start().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
