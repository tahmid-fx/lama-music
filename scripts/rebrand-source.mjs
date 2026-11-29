#!/usr/bin/env node
/**
 * Rebrand a LastWave-Native source tree to Lama Music.
 *
 * The 5.3.0 release was produced by patching the shipped APK (see scripts/rebrand.mjs).
 * v6.1.2 is built from source, so the same presentation-level work happens here:
 * icons, resource strings and user-facing Kotlin string literals.
 *
 * Usage: node scripts/rebrand-source.mjs <source-tree> <brand-assets-dir> [--apply]
 *   <source-tree>        LastWave-Native checkout (contains app/src/main)
 *   <brand-assets-dir>   output of scripts/logo.mjs + scripts/adaptive.mjs
 *
 * Without --apply it prints what it would do. Nothing outside the source tree is touched.
 */

import { readdirSync, readFileSync, writeFileSync, copyFileSync, mkdirSync, existsSync, statSync, rmSync } from "node:fs";
import { join, basename, extname } from "node:path";

const [, , sourceArg, assetsArg, ...flags] = process.argv;
const apply = flags.includes("--apply");

if (!sourceArg || !assetsArg) {
  console.error("usage: node scripts/rebrand-source.mjs <source-tree> <brand-assets-dir> [--apply]");
  process.exit(2);
}

const sourceRoot = sourceArg;
const resRoot = join(sourceRoot, "app/src/main/res");
const kotlinRoot = join(sourceRoot, "app/src/main/java");

if (!existsSync(resRoot)) {
  console.error(`not a LastWave source tree: ${resRoot} not found`);
  process.exit(1);
}

const report = { icons: 0, vectors: 0, strings: 0, literals: 0, skipped: [] };
const swapped = new Set();
const DENSITIES = ["ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi", "nodpi", "anydpi"];

// ---------------------------------------------------------------- icons
// Brand assets are flat: "drawable-mdpi_ic_launcher_logo.png" means
// res/drawable-mdpi/ic_launcher_logo.png. "drawable_ic_launcher_bg.xml" has no density.
const ASSET = /^(drawable|mipmap)(?:-([a-z]+))?_(.+)$/;

/** Looks like a URL, path, identifier or upstream project name: never rewrite. */
function isProtected(text) {
  return (
    text.includes("://") ||
    text.includes("/") ||
    text.includes("@") ||
    text.includes("com.") ||
    text.includes("LastWave-") ||
    text.includes("lastwave") ||
    /^[A-Za-z0-9_.]+$/.test(text) && !text.includes(" ")
  );
}

/**
 * XML rewrite is line-based: skip lines that carry a URL or a link so upstream
 * addresses and attribution links survive, rename the rest.
 */
function rewriteXml(text) {
  return text
    .split("\n")
    .map((line) => (line.includes("http") || line.includes("github") ? line : line.replace(/LastWave/g, "Lama Music")))
    .join("\n");
}

if (existsSync(assetsArg)) {
  for (const file of readdirSync(assetsArg)) {
    const match = ASSET.exec(file);
    if (!match) continue;
    const [, kind, density, rest] = match;
    const targetDir = join(resRoot, density ? `${kind}-${density}` : kind);
    const target = join(targetDir, rest);
    if (!statSync(join(assetsArg, file)).isFile()) continue;

    // The upstream tree draws its logos as vector XML (the four-bar mark). A
    // density PNG cannot override a vector sitting in the unqualified drawable
    // folder on every screen, so the vector is retired when its PNG replacement
    // is copied in - otherwise the old mark survives in-app and, worse, inside
    // the adaptive launcher icon.
    const vector = join(resRoot, "drawable", `${rest.replace(/\.png$/, "")}.xml`);
    const swapsVector = !existsSync(target) && existsSync(vector) && !swapped.has(rest);
    // Once a resource has been swapped, its remaining densities are copied over
    // too (and a re-run finishes densities a previous run skipped), so every
    // screen gets the brand PNG instead of the retired vector.
    const siblingDensity = DENSITIES.some((d2) => existsSync(join(resRoot, `${kind}-${d2}`, rest)));
    if (!existsSync(target) && (swapsVector || swapped.has(rest) || siblingDensity)) {
      if (swapsVector) report.vectors += 1;
      swapped.add(rest);
      if (apply) {
        if (swapsVector) rmSync(vector);
        mkdirSync(targetDir, { recursive: true });
        copyFileSync(join(assetsArg, file), target);
      }
      continue;
    }
    // Otherwise only replace files the source tree actually ships, never add strays.
    if (!existsSync(target)) {
      if (existsSync(targetDir)) report.skipped.push(`${file} (not in source)`);
      continue;
    }
    report.icons += 1;
    if (apply) copyFileSync(join(assetsArg, file), target);
  }
}

// ---------------------------------------------------------------- strings
for (const dir of readdirSync(resRoot)) {
  if (!dir.startsWith("values")) continue;
  const file = join(resRoot, dir, "strings.xml");
  if (!existsSync(file)) continue;
  const before = readFileSync(file, "utf8");
  if (!before.includes("LastWave")) continue;
  const after = rewriteXml(before);
  if (after === before) continue;
  report.strings += (before.match(/LastWave/g) || []).length;
  if (apply) writeFileSync(file, after);
}

// ---------------------------------------------------------------- Kotlin literals
function walk(dir) {
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const path = join(dir, entry.name);
    if (entry.isDirectory()) walk(path);
    else if (extname(entry.name) === ".kt") rewriteKotlin(path);
  }
}

function rewriteKotlin(path) {
  const before = readFileSync(path, "utf8");
  if (!before.includes("LastWave")) return;
  let changed = 0;
  const after = before.replace(/"((?:[^"\\\n]|\\.)*)"/g, (full, inner) => {
    if (!inner.includes("LastWave")) return full;
    if (isProtected(inner)) return full;
    changed += 1;
    return `"${inner.replace(/LastWave/g, "Lama Music")}"`;
  });
  if (!changed) return;
  report.literals += changed;
  if (apply) writeFileSync(path, after);
}

if (existsSync(kotlinRoot)) walk(kotlinRoot);

console.log(apply ? "applied" : "dry run (pass --apply to write)");
console.log(`  icons   : ${report.icons}`);
console.log(`  vectors : ${report.vectors} replaced by PNG`);
console.log(`  strings : ${report.strings} occurrences`);
console.log(`  kotlin  : ${report.literals} literals`);
if (report.skipped.length) {
  console.log(`  skipped : ${report.skipped.length} assets not present in source`);
  for (const item of report.skipped.slice(0, 8)) console.log(`    - ${item}`);
}
