import { spawnSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const MAX_OUTPUT_CHARS = 4000;

function readStdinJson() {
  try {
    const raw = readFileSync(0, 'utf8').trim();
    return raw ? JSON.parse(raw) : {};
  } catch {
    return {};
  }
}

function respond(payload) {
  process.stdout.write(`${JSON.stringify(payload)}\n`);
}

function resolveProjectDir(input) {
  if (typeof input.cwd === 'string' && existsSync(path.join(input.cwd, 'package.json'))) {
    return input.cwd;
  }
  const scriptDir = path.dirname(fileURLToPath(import.meta.url));
  return path.resolve(scriptDir, '..', '..');
}

const input = readStdinJson();

// Only run on normal turn completion (not errors, cancellations, or max-invocation stops).
if (input.terminationReason && input.terminationReason !== 'NO_TOOL_CALL') {
  respond({ decision: 'stop' });
  process.exit(0);
}

// Block at most once per turn so the hook can never loop forever.
if (input.continuationActive === true || (typeof input.executionNum === 'number' && input.executionNum > 0)) {
  respond({ decision: 'stop' });
  process.exit(0);
}

const projectDir = resolveProjectDir(input);
const result = spawnSync('npm', ['run', 'check:quick'], {
  cwd: projectDir,
  encoding: 'utf8',
  maxBuffer: 2 * 1024 * 1024,
});

if (result.status === 0) {
  respond({ decision: 'stop' });
  process.exit(0);
}

const combined = [result.stdout, result.stderr, result.error?.message]
  .filter(Boolean)
  .join('\n')
  .trim();
const snippet =
  combined.length > MAX_OUTPUT_CHARS
    ? `${combined.slice(0, MAX_OUTPUT_CHARS)}\n...[truncated]`
    : combined || `npm run check:quick exited with status ${result.status ?? 'unknown'}.`;

respond({
  decision: 'continue',
  reason: `npm run check:quick failed. Please fix the issues below before finishing:\n\n${snippet}`,
});
