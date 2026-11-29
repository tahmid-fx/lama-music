# AGENTS.md — Lama Music

Project instructions for any agent session working in this repository.

## Release procedure for a new Lama Music version

When the user asks for a new version of Lama Music ("update to X", "cut a release", "ship a
build"), carry out the whole release in one pass, in this order. Do not stop halfway to ask
for permission at each step — the request to make a release is the authorization for them.
Two exceptions, both noted below: never publish the API to **production** on Sites without
asking, and never commit or upload signing material.

### 1. Bump the version

- The app is a **patched rebuild of the released APK**, not a Gradle build (see `REPORT.md`
  §2). The version lives in the decoded manifest, so bump it in the decoded tree:
  `work/apk-v2/AndroidManifest.xml` → `<manifest android:versionCode="…" android:versionName="…">`.
  Increment `versionCode` by 1 for every release; `versionName` is the user-visible version.
- Update the version/checksum table and release link in `README.md` and the deliverables
  section of `REPORT.md` so docs match the artifact that is actually shipped.
- If the release also touches the API under `api/`, bump `api/package.json` `"version"` and
  the `info.version` in `api/openapi.json`.

### 2. Build the universal APK to `out/`

```bash
# re-decode from the untouched upstream APK when starting a fresh version
java -jar tools/apktool.jar d -f -o work/apk-v2 input/LastWave-v5.3.0-universal.apk

# apply branding (strings, DEX presentation literals, icons, adaptive layers)
bun scripts/logo.mjs work/brand/logo-source.png work/brand/out
bun scripts/adaptive.mjs
bun scripts/rebrand.mjs work/apk-v2 work/brand/out --apply

# rebuild → out/
java -jar tools/apktool.jar b work/apk-v2 -o out/LamaMusic-v<version>-universal-unsigned.apk
```

Name the artifact exactly `out/LamaMusic-v<version>-universal.apk` (unsigned intermediate gets
the `-unsigned` suffix). Universal means all four ABIs are kept: arm64-v8a, armeabi-v7a, x86,
x86_64.

### 3. Sign with the local keystore

```bash
java -jar tools/uber-apk-signer.jar \
  -a out/LamaMusic-v<version>-universal-unsigned.apk \
  --ks keys/lamamusic-release.keystore --ksAlias lamamusic \
  --ksPass "$(cat keys/keystore-password.txt)" \
  --ksKeyPass "$(cat keys/keystore-password.txt)" \
  -o out/signed
```

- Alias `lamamusic`, RSA-4096 / SHA384withRSA. **Every future release must be signed with this
  same key**, or Android refuses to update in place.
- Verify before shipping: `apksigner verify --print-certs` (or uber-apk-signer's output) for
  v1+v2+v3, and confirm zipalign. Then record size and SHA-256:
  `shasum -a 256 out/LamaMusic-v<version>-universal.apk`.
- **Never commit or upload the keystore or its password.** `keys/`, `*.keystore`, `*.jks` are
  gitignored — keep it that way. They stay on the user's machine only, and are never pasted
  into chat, logs, commits or release notes.

### 4. Commit on `main`

- `git` is **not functional on this Mac** (an Xcode command-line-tools stub prints a
  `xcode-select` prompt instead of running). Do not try to fix it, and do not fall back to
  `sudo xcode-select`: use the **GitHub integration tools available in the session** to commit
  file contents to `tahmid-fx/lama-music` on `main`.
- Commit the source and doc changes for this release (scripts, `REPORT.md`, `README.md`,
  `api/**`). Do **not** commit build output: `out/`, `work/`, `input/`, `android-sdk/`,
  `tools/`, `testdata/`, `keys/` and `api/dist/` are all ignored on purpose. The APK ships as a
  release asset, never as a repository file.
- Verify the pushed files match local bytes (fetch the raw file and compare, e.g. `cmp`)
  before claiming the commit is correct.

### 5. Tag and release, attach the APK

- Tag the release `v<version>` on `main`, create a GitHub release for that tag, and attach
  `out/LamaMusic-v<version>-universal.apk` as a release asset.
- Release notes: what changed, the version + versionCode, APK size and SHA-256, and the
  standing caveats that still apply (different signing key → uninstall LastWave first; in-app
  updater still points upstream; package id `com.lastwave.app` kept).
- After uploading, confirm the asset is actually attached with the expected size and digest
  (list the release assets and re-read the digest) — do not report success from the upload
  call alone.

### 6. Report back

Give the user:

- the release link (`https://github.com/tahmid-fx/lama-music/releases/tag/v<version>`),
- the APK file name, size in bytes and **SHA-256**,
- what was checked and what was not (e.g. emulator runtime checks not run this time).

Never claim a build, signature or upload succeeded without the command output or API response
to back it.

## The catalog API (Sites)

The read-only API in `api/` is deployed on Freebuff Sites as one dependency-free Cloudflare
Worker:

- **Production:** <https://lama-music-api-5xtwvs.freebuff.site>
- **Preview:** <https://lama-music-api-5xtwvs-preview.freebuff.site>
- Keep it **zero-dependency**: `bun build worker/index.ts --target=browser --format=esm
  --minify --outfile=dist/worker.js` (`bun run build:worker`), then deploy with
  `api/deploy.json`. Do not add wrangler or npm packages.
- **Ask the user before publishing to production.** Deploying or updating the preview
  environment is fine as part of normal work; setting `published` on **production** requires
  explicit confirmation first — preview URLs are public but production is the live endpoint
  the app and README point at.

## Licensing and identity

- The app stays under **GPL-3.0** (`LICENSE`, `NOTICE.md`); the API under `api/` is **MIT**.
- Keep the package id `com.lastwave.app`, the `lastwave://` scheme and internal identifiers
  as-is unless the user explicitly asks to change them — changing them breaks upgrades, native
  code and Last.fm callbacks.
- "Lama Music" is an unofficial rebrand, not affiliated with the LastWave authors; keep that
  disclaimer in the README.
