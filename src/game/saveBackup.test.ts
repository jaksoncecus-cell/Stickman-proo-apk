/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { describe, it, beforeEach, afterEach } from 'node:test';
import assert from 'node:assert/strict';
import {
  GAME_SAVE_KEYS,
  SAVE_CODE_PREFIX,
  applySaveSnapshotToStorage,
  encodeSaveCode,
  exportSaveSnapshot,
  hasMeaningfulProgress,
  parseSavePayload,
  serializeSaveSnapshot,
} from './saveBackup';

function installMockLocalStorage() {
  const store = new Map<string, string>();
  const prev = (globalThis as Record<string, unknown>).localStorage;
  (globalThis as Record<string, unknown>).localStorage = {
    getItem: (k: string) => (store.has(k) ? store.get(k)! : null),
    setItem: (k: string, v: string) => {
      store.set(k, String(v));
    },
    removeItem: (k: string) => {
      store.delete(k);
    },
    clear: () => {
      store.clear();
    },
  };
  return () => {
    if (prev === undefined) {
      delete (globalThis as Record<string, unknown>).localStorage;
    } else {
      (globalThis as Record<string, unknown>).localStorage = prev;
    }
  };
}

describe('saveBackup snapshot & code round-trip', () => {
  let restoreStorage: () => void;

  beforeEach(() => {
    restoreStorage = installMockLocalStorage();
  });

  afterEach(() => {
    restoreStorage();
  });

  it('exports all game keys, serializes JSON and STKM1 save code, and restores after wipe', () => {
    localStorage.setItem(
      'stickman_combat_profile_v1',
      JSON.stringify({ xp: 1450, coins: 3500000, wins: 12, losses: 3, winStreak: 4, rankId: 5 })
    );
    localStorage.setItem('stickman_unlocked_chars_v1', JSON.stringify(['white', 'crag', 'beachdude']));
    localStorage.setItem('stickman_selected_char_v1', 'beachdude');
    localStorage.setItem('stickman_retention_v1', JSON.stringify({ loginStreak: 3 }));

    const snap = exportSaveSnapshot(1_700_000_000_000);
    assert.equal(snap.summary.xp, 1450);
    assert.equal(snap.summary.coins, 3500000);
    assert.equal(snap.summary.wins, 12);
    assert.equal(snap.summary.unlockedCount, 3);
    assert.equal(hasMeaningfulProgress(snap), true);

    const jsonText = serializeSaveSnapshot(snap);
    const parsedJson = parseSavePayload(jsonText);
    assert.equal(parsedJson.ok, true);
    if (parsedJson.ok) {
      assert.equal(parsedJson.snapshot.data['stickman_selected_char_v1'], 'beachdude');
    }

    const code = encodeSaveCode(snap);
    assert.ok(code.startsWith(SAVE_CODE_PREFIX));

    // Simulate uninstall -> fresh install empty storage
    localStorage.clear();
    assert.equal(hasMeaningfulProgress(), false);

    const parsedCode = parseSavePayload(code);
    assert.equal(parsedCode.ok, true);
    if (!parsedCode.ok) return;

    const written = applySaveSnapshotToStorage(parsedCode.snapshot);
    assert.equal(written, 4);
    assert.equal(localStorage.getItem('stickman_selected_char_v1'), 'beachdude');
    assert.equal(hasMeaningfulProgress(), true);
  });

  it('rejects empty, malformed, or unrelated save payloads cleanly', () => {
    assert.equal(parseSavePayload('').ok, false);
    assert.equal(parseSavePayload('STKM1:!!!bad_base64!!!').ok, false);
    assert.equal(parseSavePayload('{"unrelatedKey":"hello"}').ok, false);
  });

  it('ignores unknown keys while preserving valid game keys', () => {
    const res = parseSavePayload(
      JSON.stringify({
        version: 1,
        data: {
          stickman_selected_char_v1: 'nova',
          injected_unknown_key: 'bad',
        },
      })
    );
    assert.equal(res.ok, true);
    if (!res.ok) return;
    assert.equal(res.snapshot.data['stickman_selected_char_v1'], 'nova');
    assert.equal('injected_unknown_key' in res.snapshot.data, false);
    assert.ok(GAME_SAVE_KEYS.includes('stickman_selected_char_v1'));
  });
});
