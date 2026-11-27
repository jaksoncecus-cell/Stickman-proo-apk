/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

export const SAVE_BACKUP_VERSION = 1;
export const SAVE_CODE_PREFIX = 'STKM1:';
export const RESTORE_BANNER_DISMISSED_KEY = 'stickman_restore_banner_dismissed_v1';

export const GAME_SAVE_KEYS = [
  'stickman_combat_profile_v1',
  'stickman_coin_boost_4m_v1',
  'stickman_welcome_bonus_applied_v1',
  'stickman_unlocked_chars_v1',
  'stickman_selected_char_v1',
  'stickman_training_trials_v1',
  'stickman_galaxy_skin_v1',
  'stickman_retention_v1',
  'stickman_notifications_v1',
  'stickman_ranked_vote_match_index_v1',
  'stickman_gfx_quality_v1',
  'stickman_ui_preset',
  'stickman_ui_scale',
  'stickman_right_safe_pct',
  'stickman_screen_shake',
  'stickman_sfx_muted_v1',
  'stickman_welcome_banner_seen_v2',
] as const;

export type GameSaveKey = (typeof GAME_SAVE_KEYS)[number];

const ALLOWED_SAVE_KEY_SET = new Set<string>(GAME_SAVE_KEYS);

export interface SaveSummary {
  coins: number;
  xp: number;
  wins: number;
  losses: number;
  rankId: number;
  unlockedCount: number;
}

export interface SaveSnapshot {
  version: number;
  exportedAt: string;
  summary: SaveSummary;
  data: Record<string, string>;
}

export interface AndroidSaveBackupBridge {
  isAndroidApp?: () => boolean;
  syncAutoBackup?: (jsonPayload: string) => void;
  getNativeMirrorBackup?: () => string;
  exportToChosenFile?: (jsonPayload: string) => void;
  importFromChosenFile?: () => void;
  shareSaveCode?: (code: string) => void;
}

function getBridge(): AndroidSaveBackupBridge | null {
  if (typeof window === 'undefined') return null;
  const w = window as unknown as { AndroidSaveBackup?: AndroidSaveBackupBridge };
  return w.AndroidSaveBackup ?? null;
}

export function isAndroidSaveBridgeAvailable(): boolean {
  try {
    return Boolean(getBridge()?.isAndroidApp?.());
  } catch {
    return false;
  }
}

export function computeSummaryFromData(data: Record<string, string>): SaveSummary {
  let coins = 0;
  let xp = 0;
  let wins = 0;
  let losses = 0;
  let rankId = 1;
  let unlockedCount = 1;

  try {
    const rawProfile = data['stickman_combat_profile_v1'];
    if (rawProfile) {
      const parsed = JSON.parse(rawProfile) as Partial<SaveSummary>;
      if (typeof parsed.coins === 'number' && Number.isFinite(parsed.coins)) coins = parsed.coins;
      if (typeof parsed.xp === 'number' && Number.isFinite(parsed.xp)) xp = parsed.xp;
      if (typeof parsed.wins === 'number' && Number.isFinite(parsed.wins)) wins = parsed.wins;
      if (typeof parsed.losses === 'number' && Number.isFinite(parsed.losses)) losses = parsed.losses;
      if (typeof parsed.rankId === 'number' && Number.isFinite(parsed.rankId)) rankId = parsed.rankId;
    }
  } catch {
    // ignore malformed summary fields
  }

  try {
    const rawUnlocked = data['stickman_unlocked_chars_v1'];
    if (rawUnlocked) {
      const arr = JSON.parse(rawUnlocked);
      if (Array.isArray(arr)) {
        unlockedCount = Math.max(1, arr.length);
      }
    }
  } catch {
    // ignore malformed unlocked array
  }

  return { coins, xp, wins, losses, rankId, unlockedCount };
}

export function exportSaveSnapshot(nowMs = Date.now()): SaveSnapshot {
  const data: Record<string, string> = {};
  try {
    if (typeof localStorage !== 'undefined') {
      for (const key of GAME_SAVE_KEYS) {
        const val = localStorage.getItem(key);
        if (val !== null) {
          data[key] = val;
        }
      }
    }
  } catch {
    // ignore storage read error
  }
  return {
    version: SAVE_BACKUP_VERSION,
    exportedAt: new Date(nowMs).toISOString(),
    summary: computeSummaryFromData(data),
    data,
  };
}

export function serializeSaveSnapshot(snapshot: SaveSnapshot): string {
  return JSON.stringify(snapshot);
}

function utf8ToBase64(text: string): string {
  if (typeof TextEncoder !== 'undefined' && typeof btoa !== 'undefined') {
    const bytes = new TextEncoder().encode(text);
    let bin = '';
    for (let i = 0; i < bytes.length; i++) {
      bin += String.fromCharCode(bytes[i]);
    }
    return btoa(bin);
  }
  return Buffer.from(text, 'utf8').toString('base64');
}

function base64ToUtf8(b64: string): string {
  if (typeof TextDecoder !== 'undefined' && typeof atob !== 'undefined') {
    const bin = atob(b64);
    const bytes = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) {
      bytes[i] = bin.charCodeAt(i);
    }
    return new TextDecoder().decode(bytes);
  }
  return Buffer.from(b64, 'base64').toString('utf8');
}

export function encodeSaveCode(snapshot: SaveSnapshot): string {
  const json = JSON.stringify({
    version: snapshot.version,
    exportedAt: snapshot.exportedAt,
    data: snapshot.data,
  });
  return `${SAVE_CODE_PREFIX}${utf8ToBase64(json)}`;
}

export type ParseSaveResult =
  | { ok: true; snapshot: SaveSnapshot }
  | { ok: false; error: string };

export function parseSavePayload(rawInput: string): ParseSaveResult {
  const trimmed = (rawInput || '').trim();
  if (!trimmed) {
    return { ok: false, error: 'Save data is empty.' };
  }

  let jsonText = trimmed;
  if (trimmed.startsWith(SAVE_CODE_PREFIX)) {
    const encoded = trimmed.slice(SAVE_CODE_PREFIX.length).replace(/\s+/g, '');
    if (!encoded) {
      return { ok: false, error: 'Save code is incomplete.' };
    }
    try {
      jsonText = base64ToUtf8(encoded);
    } catch {
      return { ok: false, error: 'Invalid save code format.' };
    }
  }

  let parsed: unknown;
  try {
    parsed = JSON.parse(jsonText);
  } catch {
    return { ok: false, error: 'Save data is not valid JSON or save code.' };
  }

  if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
    return { ok: false, error: 'Invalid save structure.' };
  }

  const obj = parsed as Record<string, unknown>;
  const rawData =
    obj.data && typeof obj.data === 'object' && !Array.isArray(obj.data)
      ? (obj.data as Record<string, unknown>)
      : obj;

  const cleanData: Record<string, string> = {};
  for (const [k, v] of Object.entries(rawData)) {
    if (ALLOWED_SAVE_KEY_SET.has(k) && typeof v === 'string') {
      cleanData[k] = v;
    }
  }

  if (Object.keys(cleanData).length === 0) {
    return { ok: false, error: 'No Stickman Pro Combat save data found in file.' };
  }

  // Ensure profile JSON parses cleanly if present
  if (cleanData['stickman_combat_profile_v1']) {
    try {
      const p = JSON.parse(cleanData['stickman_combat_profile_v1']);
      if (!p || typeof p !== 'object') {
        return { ok: false, error: 'Corrupted profile data in save backup.' };
      }
    } catch {
      return { ok: false, error: 'Corrupted profile data in save backup.' };
    }
  }

  const exportedAt =
    typeof obj.exportedAt === 'string' && obj.exportedAt.length > 0
      ? obj.exportedAt
      : new Date().toISOString();

  return {
    ok: true,
    snapshot: {
      version: typeof obj.version === 'number' ? obj.version : SAVE_BACKUP_VERSION,
      exportedAt,
      summary: computeSummaryFromData(cleanData),
      data: cleanData,
    },
  };
}

export function applySaveSnapshotToStorage(snapshot: SaveSnapshot): number {
  if (typeof localStorage === 'undefined') return 0;
  let written = 0;
  for (const key of GAME_SAVE_KEYS) {
    if (Object.prototype.hasOwnProperty.call(snapshot.data, key)) {
      localStorage.setItem(key, snapshot.data[key]);
      written++;
    } else {
      localStorage.removeItem(key);
    }
  }
  try {
    localStorage.setItem(RESTORE_BANNER_DISMISSED_KEY, '1');
  } catch {
    // ignore
  }
  return written;
}

export function hasMeaningfulProgress(snapshot?: SaveSnapshot): boolean {
  const snap = snapshot ?? exportSaveSnapshot();
  const s = snap.summary;
  if (s.xp > 0 || s.wins > 0 || s.losses > 0 || s.rankId > 1 || s.unlockedCount > 1) {
    return true;
  }
  // If user spent or earned coins away from initial 4,000,000 starter treasury
  if (snap.data['stickman_combat_profile_v1'] && s.coins !== 4_000_000 && s.coins !== 0) {
    return true;
  }
  try {
    const rawRet = snap.data['stickman_retention_v1'];
    if (rawRet) {
      const r = JSON.parse(rawRet) as {
        loginStreak?: number;
        claimedAchievements?: unknown[];
        career?: { totalMatches?: number };
      };
      if ((r.loginStreak ?? 0) > 0) return true;
      if ((r.claimedAchievements?.length ?? 0) > 0) return true;
      if ((r.career?.totalMatches ?? 0) > 0) return true;
    }
  } catch {
    // ignore
  }
  return false;
}

export function isRestoreBannerDismissed(): boolean {
  try {
    return typeof localStorage !== 'undefined' && localStorage.getItem(RESTORE_BANNER_DISMISSED_KEY) === '1';
  } catch {
    return false;
  }
}

export function dismissRestoreBanner(): void {
  try {
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem(RESTORE_BANNER_DISMISSED_KEY, '1');
    }
  } catch {
    // ignore
  }
}

export function syncDeviceSaveBackup(): void {
  try {
    const bridge = getBridge();
    if (!bridge?.syncAutoBackup) return;
    const snap = exportSaveSnapshot();
    if (Object.keys(snap.data).length === 0) return;
    bridge.syncAutoBackup(serializeSaveSnapshot(snap));
  } catch {
    // ignore Android bridge failures
  }
}

export function restoreFromNativeMirrorIfEmpty(): SaveSnapshot | null {
  try {
    if (hasMeaningfulProgress()) return null;
    const bridge = getBridge();
    const raw = bridge?.getNativeMirrorBackup?.();
    if (!raw) return null;
    const parsed = parseSavePayload(raw);
    if (!parsed.ok) return null;
    if (!hasMeaningfulProgress(parsed.snapshot)) return null;
    applySaveSnapshotToStorage(parsed.snapshot);
    return parsed.snapshot;
  } catch {
    return null;
  }
}

export function requestAndroidExportSaveFile(): boolean {
  try {
    const bridge = getBridge();
    if (!bridge?.exportToChosenFile) return false;
    const snap = exportSaveSnapshot();
    bridge.exportToChosenFile(JSON.stringify(snap, null, 2));
    return true;
  } catch {
    return false;
  }
}

export function requestAndroidImportSaveFile(): boolean {
  try {
    const bridge = getBridge();
    if (!bridge?.importFromChosenFile) return false;
    bridge.importFromChosenFile();
    return true;
  } catch {
    return false;
  }
}

export function requestAndroidShareSaveCode(code: string): boolean {
  try {
    const bridge = getBridge();
    if (!bridge?.shareSaveCode) return false;
    bridge.shareSaveCode(code);
    return true;
  } catch {
    return false;
  }
}
