import { readFileSync } from 'node:fs';
import path from 'node:path';

const ENV_TARGET_SOURCE = String.raw`['"]?(?:[^\s'"|;&]*/)?\.env(?=$|[\s;&|'"` + '`' + String.raw`)])`;
const REDIRECT_RE = new RegExp(
  String.raw`(?:\d*>{1,2}|\btee(?:\s+-[a-zA-Z]+)*)\s*` + ENV_TARGET_SOURCE,
);
const INPLACE_OR_MUTATE_RE = new RegExp(
  String.raw`\b(?:touch|rm|truncate|dd|install|unlink)\b[^;&|\n]*` +
    String.raw`(?:^|[\s/'"` +
    '`' +
    String.raw`])\.env(?=$|[\s;&|'"` +
    '`' +
    String.raw`)])`,
);
const SED_PERL_INPLACE_RE = new RegExp(
  String.raw`\b(?:sed|perl)\b[^;&|\n]*\s-[a-zA-Z]*i[^;&|\n]*` +
    String.raw`(?:^|[\s/'"` +
    '`' +
    String.raw`])\.env(?=$|[\s;&|'"` +
    '`' +
    String.raw`)])`,
);
const SCRIPT_WRITE_RE = new RegExp(
  String.raw`\b(?:writeFile|writeFileSync|appendFile|appendFileSync|rmSync|unlinkSync|write_text|write_bytes)\b[^;&|\n]*` +
    String.raw`(?:^|[\s/'"` +
    '`' +
    String.raw`])\.env(?=$|[\s;&|'"` +
    '`' +
    String.raw`)])`,
);
const PYTHON_OPEN_WRITE_RE = new RegExp(
  String.raw`\bopen\([^)]*(?:^|[\s/'"` +
    '`' +
    String.raw`])\.env(?=$|[\s;&|'"` +
    '`' +
    String.raw`)])[^)]*['"][wax+]+['"]`,
);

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

function isDotEnvPath(rawPath) {
  if (typeof rawPath !== 'string' || !rawPath.trim()) {
    return false;
  }
  const normalized = rawPath.trim().replaceAll('\\', '/').replace(/\/+$/, '');
  return path.posix.basename(normalized) === '.env';
}

function stripQuotes(token) {
  if (
    token.length >= 2 &&
    ((token.startsWith('"') && token.endsWith('"')) ||
      (token.startsWith("'") && token.endsWith("'")))
  ) {
    return token.slice(1, -1);
  }
  return token;
}

function commandWritesDotEnvViaCopyMove(segment) {
  const tokens = segment.match(/(?:[^\s"']+|"[^"]*"|'[^']*')+/g);
  if (!tokens || tokens.length < 3) {
    return false;
  }
  const cmd = path.posix.basename(stripQuotes(tokens[0]));
  if (cmd !== 'cp' && cmd !== 'mv' && cmd !== 'ln') {
    return false;
  }
  const nonFlagArgs = tokens.slice(1).filter((token) => !token.startsWith('-'));
  if (nonFlagArgs.length < 2) {
    return false;
  }
  const dest = stripQuotes(nonFlagArgs[nonFlagArgs.length - 1]);
  return isDotEnvPath(dest);
}

function commandEditsDotEnv(commandLine) {
  if (typeof commandLine !== 'string' || !commandLine.trim()) {
    return false;
  }
  const segments = commandLine.split(/&&|\|\||[;\n|]/);
  return segments.some((rawSegment) => {
    const segment = rawSegment.trim();
    if (!segment) return false;
    return (
      REDIRECT_RE.test(segment) ||
      INPLACE_OR_MUTATE_RE.test(segment) ||
      SED_PERL_INPLACE_RE.test(segment) ||
      SCRIPT_WRITE_RE.test(segment) ||
      PYTHON_OPEN_WRITE_RE.test(segment) ||
      commandWritesDotEnvViaCopyMove(segment)
    );
  });
}

const input = readStdinJson();
const toolName = input.toolCall?.name;
const args = input.toolCall?.args ?? {};

if (toolName === 'edit_file' || toolName === 'write_file') {
  const targetPath = args.Path ?? args.path;
  if (isDotEnvPath(targetPath)) {
    respond({
      decision: 'deny',
      reason: 'Editing .env is blocked by workspace hook (.agents/hooks.json).',
    });
    process.exit(0);
  }
} else if (toolName === 'run_command') {
  const commandLine = args.CommandLine ?? args.commandLine;
  if (commandEditsDotEnv(commandLine)) {
    respond({
      decision: 'deny',
      reason: 'Modifying .env via run_command is blocked by workspace hook (.agents/hooks.json).',
    });
    process.exit(0);
  }
}

respond({ decision: 'allow' });
