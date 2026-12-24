# Decisions

Why things are the way they are. Architecture decisions are presented to the owner first (options,
trade-offs, recommendation) and recorded here once the owner has chosen. Newest first.

The entries below were made before this file existed, so they record the choice and its consequences only.

## 2026-10-27: Hosted backend is a thin Cloudflare Worker proxy

- **Context:** players should need only the mod; hosting should cost nothing and need no upkeep.
- **Chosen by the owner:** a Cloudflare Worker (free plan) in `SkyProgression-API` that passes through
  profiles and builds the price bundle; no TypeScript copy of the engine.
- **Consequences:** reports are calculated by `core/` in the mod; the local companion stays as an
  alternative backend.

## 2026-10-27: Four icon tabs and a More page

- **Chosen by the owner:** fewer tabs, with item icons. See [DESIGN.md](DESIGN.md).

## 2026-10-26: Build our own engine

- **Context:** Mining Cat and SkyCompass show the wanted features but offer no public API or shared code.
- **Chosen by the owner:** compute everything ourselves from the Hypixel API, official resources, the wiki
  and Coflnet prices; no runtime dependency on either tool.
- **Consequences:** their output is comparison evidence only and is never scraped or copied.
