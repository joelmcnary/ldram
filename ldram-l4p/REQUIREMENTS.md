# LDRAM-L4P Requirements Specification

**Project:** `ldram-l4p` (`org.ldram:ldram-l4p`)
**Location:** `C:\Code\ldram\ldram-l4p`
**Status:** Approved v1.1 — Ready for Implementation
**Author:** LDRAM Engineering (White-Room Specification derived from public L3P documentation and LDraw/POV-Ray specifications)

---

## 1. Purpose & Scope

### 1.1 Background
The LDRAM animation suite currently converts per-frame LDraw models (`.mpd`, `.ldr`, `.dat`) into POV-Ray scene files (`.pov`) by shelling out to the external native executable **L3P** (by Lars C. Hassing, v1.4 BETA) inside `org.ldram.rendering.L3PPOVJobRenderer` (`ldram-renderingagent`). Relying on a closed-source, legacy 32-bit native binary introduces several limitations:

1. **Deployment friction:** Requires platform-specific L3P binaries (Win32 / Linux i386 / macOS) to be installed and configured (`l3p.application.location`, Docker image downloads in `ldram-renderingagent-container/Dockerfile`).
2. **Process-launch & I/O overhead:** Spawns a new OS process per animation frame, re-reading `ldconfig.ldr` and the LDraw parts/primitives library from disk for every single frame.
3. **No extensibility:** Cannot support LDRAM-specific scene features (such as per-actor `ALPHA` fade transitions already emitted by `ldram-pce` via `0 LDRAM NAME ... ALPHA <0-255>`), modern POV-Ray 3.7/3.8 constructs, or in-memory model translation.

### 1.2 Goals & Phased Roadmap
`ldram-l4p` ("L4P") is a **white-room Java 17 implementation** of L3P delivered across three structured phases:

- **Phase 0 (Repository Consolidation, Parent POM & JUnit 5 Migration):**
  1. Consolidate all subprojects under `C:\Code\ldram` into a single Git repository using `main` as the default branch (removing the 9 child `.git` directories; retaining no child commit history) and configure remote `origin` to `https://github.com/joelmcnary/ldram`.
  2. Introduce a root Maven parent POM at `C:\Code\ldram\pom.xml` (`org.ldram:ldram-parent:1.0-SNAPSHOT`) managing all existing modules plus `ldram-l4p`, centralizing Java 17, dependency versions, and quality plugins.
  3. Migrate the entire LDRAM suite (all existing modules and tests) from JUnit 4 to **JUnit 5 (Jupiter)** and verify a clean full-reactor `mvn test`.
- **Phase 1 (Core L4P — Strict L3P v1.4 Parity, POV-Ray 3.1+ SDL, No LGEO):**
  1. Upgrade `ldram-common` (`LDrawFileReader`, `LDrawColorFileLine`, `ProjectFile`, `ExtensionsServer`) to close full LDraw library parsing gaps for the entire suite.
  2. Implement `ldram-l4p` with strict L3P v1.4 functional parity targeting **POV-Ray 3.1+ compatible SDL** (matching `plane.pov` and `AddRemove-000.pov`), excluding LGEO / Anton Raves for simplicity, as both an embeddable Java library (`L4PConverter`) and a standalone CLI tool.
  3. Register a new **`L4P-POV`** rendering type (`L4PPOVJobRenderer`) in `ldram-renderingagent`'s `RenderingService` alongside the existing `L3P-POV` (`L3PPOVJobRenderer`) handler.
- **Phase 2 (LGEO/Anton Raves, Modern POV-Ray 3.7/3.8, & LDRAM Extensions):**
  1. Implement full **LGEO & Anton Raves** integration (`-lgeo`, `-ar`, `-nolgc`, `-nolgcf`, `-lgd`, `lg_elements.lst`, `lg_colors.lst`).
  2. Add a **modern POV-Ray 3.7 / 3.8 output mode** (`#version 3.7;`, `srgb`, `assumed_gamma 1.0`, `mesh2`, area lights, radiosity, HDRI sky domes).
  3. Add LDRAM-native extensions beyond L3P (per-actor `ALPHA` fade transitions from `ActorLine`, direct in-memory `ProjectFile` conversion, custom shaders/material overrides, and retiring external `l3p` from Docker/deployments once `L4P-POV` is validated).

### 1.3 White-Room / Clean-Room Boundary
All parsing, geometry, color, camera, primitive-substitution, and POV-Ray code-generation algorithms in `ldram-l4p` shall be authored from scratch in Java based strictly on:
- Public L3P documentation (`l3p.html`, `l3p_q.html`, `l3p_sw.html`, `l3p_ca.html`, `povtorus.html`).
- Official LDraw.org standards (File Format 1.0.2, MPD Extension, Colour Definition Language Extension `ldconfig.ldr`, Official Library Header Specification `!LDRAW_ORG`, Primitives Reference, `LDrawIni` specification).
- Official POV-Ray Scene Description Language (SDL) documentation.
- Integration requirements observed in the `C:\Code\ldram` codebase.

No reverse engineering, disassembly, or decompilation of L3P executables shall be performed.

---

## 2. LDRAM Ecosystem Integration

### 2.1 Findings from Existing `ldram` Modules
Review of `C:\Code\ldram` identified the following integration points and conventions:

| Module | Key Classes / Files | Relevance to `ldram-l4p` |
| --- | --- | --- |
| `ldram-renderingagent` | `L3PPOVJobRenderer`, `RenderingJobInstructions`, `RenderingEnvironment`, `RenderingService`, `RenderJobHandler` | Currently invokes `l3p` with: input file, output `.pov` file, camera commands (`-cg45,45,0` default or `CameraCommands`), three default lights (`-lg45,0,0`, `-lg30,120,0`, `-lg60,-120,0`), `-f<floorType>` (default `"g"`), `-b<backgroundColor>` (default `"0.3,0.8,1"`), `-sw<seamWidth>` (default `"0.5"`), `-q<quality>` (default `"3"`), `-bu`, `-car<aspectRatio>`, optional `-lgeo`, `-o`, and `LDRAWDIR`. |
| `ldram-pce` | `CameraCommands` | Generates L3P camera CLI fragments: either `-cg<lat>,<lon>,<rad> -cra<roll>` (globular mode) or `-cc<x>,<y>,<z> -cla<x>,<y>,<z> -cra<roll>` (Cartesian mode). |
| `ldram-desktop` | `LDRAMUnifiedProcessor`, `LDRAMParameters` | Populates `RenderingJobInstructions` per frame (`imageWidth`, `imageHeight`, `floorType`, `seamWidth`, `quality`, `cameraCommands`, `renderingType`). |
| `ldram-common` | `ThreeDPoint`, `TransformationMatrix`, `LDrawFile`, `ProjectFile`, `LDrawFileReader`, `LDrawFileWriter`, `ActorLine`, `Environment`, `Benchmarker`, `CommonDirectoryManager` | Provides shared math/types (`commons-math3` matrices, `doubleToPlaces`), environment property lookup (`ldrawdir.location` / `LDRAWDIR_LOCATION`), and benchmarking. |
| `ldram-int-tests` | `plane.mpd`, `AddRemove-000.mpd`, `twobricks.mpd`, `axes.mpd`, `galileo.mpd`, `ships.mpd`, etc. | Real LDRAM models and reference `.pov` / `.png` outputs suitable for regression and visual parity testing. |

### 2.2 `ldram-common` Parser Upgrades
`ldram-common`'s existing `LDrawFileReader` and `ProjectFile` are currently tailored for LDRAM scene manipulation and have gaps relative to full LDraw library parsing. Rather than re-implementing an LDraw/MPD parser inside `ldram-l4p`, we will **upgrade `ldram-common`** (`LDrawFileReader`, `LDrawColorFileLine`, `ProjectFile`, and `ExtensionsServer` handlers) so the entire LDRAM project benefits from full LDraw library compliance:

1. **Direct/Hex Colors:** Update `LDrawColorFileLine.readLineHeader()` to parse both decimal and hexadecimal direct color codes (`0x02RRGGBB`, `0x03RRGGBB`, `0x04RGBRGB`–`0x07FFFFFF`) in addition to standard LDraw integer color codes.
2. **Case-Insensitive & Path-Normalized MPD Lookup:** Update `ProjectFile` lookup/indexing (`containsFile`, `getFile`, `filesIndex`) to match subfile names case-insensitively and normalize `\` / `/` path separators while preserving original filenames.
3. **Tolerant Parsing & Diagnostics:** Enhance `LDrawFileReader` to support leading whitespace before `0 FILE`/`0 NOFILE`, optional/tolerant handling of non-LDraw preamble lines (e.g., emailed models), ISO-8859-1 fallback alongside UTF-8, quoted filenames with spaces in Line Type 1 and `0 FILE`, and a diagnostic/warning collection mode (in addition to existing strict APIs) so malformed or questionable lines can be reported without aborting parsing.
4. **LDraw & L3P Meta-Command Extensions:** Register `ExtensionHandler` implementations in `ldram-common` (or pluggable via `ExtensionsServer`) for standard LDraw and L3P meta-commands (`0 !LDRAW_ORG`, `0 !COLOUR`, `0 STEP`, `0 BFC`, `0 TRANSLATE`/`ROTATE`/`SCALE`/`TRANSFORM`, `0 L3P IFPOV`/`IFNOTPOV`/`ELSEPOV`/`ENDPOV`, and `0 L3P CAMERA_CALC`).

`ldram-l4p` will consume `ldram-common`'s upgraded `LDrawFileReader`, `ProjectFile`, `LDrawFile`, line classes, `ThreeDPoint`, `TransformationMatrix`, `Environment`, `Benchmarker`, and `LDrawFileWriter` directly, and will only implement L4P-specific parsing (`ldraw.ini`, `lg_elements.lst`, `lg_colors.lst`, and L3P CLI switches).

### 2.3 Integration with `ldram-renderingagent` (`L4P-POV`)
- `ldram-l4p` shall expose a high-level Java API (`L4PConverter`) accepting either a structured `L4PConfig` object or an L3P-compatible argument list (allowing `RenderingJobInstructions.cameraCommands` strings like `"-cc600.0,0.0,0.0 -cla0.0,0.0,0.0 -cra0.0"` to be parsed seamlessly).
- `ldram-renderingagent` shall introduce a new **`L4PPOVJobRenderer`** registered in `RenderingService` under a new rendering type constant **`L4P_POV_RENDER = "L4P-POV"`**, coexisting alongside the existing `L3P_POV_RENDER = "L3P-POV"` (`L3PPOVJobRenderer`) so both engines can be compared side by side and switched cleanly.
- `L4PPOVJobRenderer` will invoke `L4PConverter` in-process to produce the `.pov` file and reuse the existing POV-Ray invocation and output-file handling (extracting shared POV-Ray runner logic from `L3PPOVJobRenderer` into a common base class where clean).

### 2.4 Monorepo Consolidation, Parent POM & Suite-Wide JUnit 5 Migration (Phase 0)
Before implementing `ldram-l4p`, the repository and build structure under `C:\Code\ldram` will be modernized:

1. **Single Git Repository:**
   - Remove the 9 child `.git` directories (`ldram-common`, `ldram-desktop`, `ldram-finalizer`, `ldram-grammar`, `ldram-hub`, `ldram-int-tests`, `ldram-pce`, `ldram-renderingagent`, `ldram-utils`).
   - Initialize a single root Git repository at `C:\Code\ldram` with default branch **`main`** (instead of `master`), set remote `origin` to `https://github.com/joelmcnary/ldram`, and create a unified root `.gitignore`.
2. **Root Parent Maven POM (`C:\Code\ldram\pom.xml`):**
   - Create `org.ldram:ldram-parent:1.0-SNAPSHOT` (`<packaging>pom</packaging>`) declaring all reactor modules:
     - `ldram-common`
     - `ldram-grammar`
     - `ldram-pce`
     - `ldram-l4p`
     - `ldram-renderingagent/ldram-renderingagent`
     - `ldram-renderingagent/ldram-renderingagent-standalone`
     - `ldram-finalizer/ldram-finalizer`
     - `ldram-finalizer/ldram-finalizer-standalone`
     - `ldram-desktop`
     - `ldram-utils`
   - Centralize shared properties (Java 17, Lombok, Commons, Jackson, SLF4J/Logback, JUnit 5 Jupiter), `<distributionManagement>` / `<repositories>`, `<dependencyManagement>`, and shared `<pluginManagement>` (Maven Compiler, Surefire 3.x with JUnit Platform, Spotless, SpotBugs, JaCoCo).
   - Update all child `pom.xml` files to inherit from `org.ldram:ldram-parent` with appropriate `<relativePath>`.
3. **Suite-Wide JUnit 5 (Jupiter) Migration:**
   - Replace `junit:junit:4.13.2` with `org.junit.jupiter:junit-jupiter` across the parent POM and all child modules.
   - Migrate all existing test classes (~25 test files across `ldram-common`, `ldram-grammar`, `ldram-pce`, `ldram-renderingagent`, `ldram-finalizer`, `ldram-desktop`) from `org.junit.*` to `org.junit.jupiter.api.*` (updating `Assert.*` → `Assertions.*`, `@Before`/`@After` → `@BeforeEach`/`@AfterEach`, `@BeforeClass`/`@AfterClass` → `@BeforeAll`/`@AfterAll`, `@Test(expected=...)` → `assertThrows(...)`, and converting JUnit 4 `@Rule` helpers such as `LoggerRule` to JUnit 5 extensions).
   - Verify a full multi-module `mvn test` passes cleanly (including Spotless and SpotBugs checks).

---

## 3. Functional Requirements

### 3.1 File Discovery, `LDRAWDIR`, `LGEODIR`, and `LDrawIni` Search Paths

- **FR-1.1 Input Model Resolution:** Accept `.mpd`, `.ldr`, `.dat`, or extensionless model paths (probing `.dat`, `.ldr`, `.mpd` in order if no extension is provided and the exact path does not exist). Support both filesystem paths and in-memory `InputStream`/`Reader` inputs via the Java API.
- **FR-1.2 `LDRAWDIR` Discovery Order:** Resolve the LDraw library root in this exact priority order:
  1. Explicit `-ldd<dir>` CLI option or `L4PConfig.ldrawDir`
  2. `LDRAWDIR` environment variable (and LDRAM `ldrawdir.location` property when invoked via LDRAM integration)
  3. `BaseDirectory` key in `[LDraw]` section of `ldraw.ini` (or `org.ldraw.plist` on macOS)
  4. Platform default directories containing both `P` and `PARTS` subdirectories:
     - Windows: `C:\LDraw`
     - macOS/Linux: `$HOME/LDRAW`, `$HOME/Library/LDRAW` (macOS), `/Library/LDRAW` (macOS), `/usr/local/share/LDRAW`
  5. Current working directory (if it contains `P` and `PARTS` subdirectories)
- **FR-1.3 `ldraw.ini` Discovery Order:**
  1. `LDRAWINI` environment variable
  2. Platform defaults (Windows: `%USERPROFILE%\LDraw.ini`, `%ALLUSERSPROFILE%\LDraw.ini`, `<LDRAWDIR>\LDraw.ini`, `%windir%\LDraw.ini`, `C:\Windows\LDraw.ini`; macOS/Linux: `$HOME/Library/Preferences/org.ldraw.plist`, `/Library/Preferences/org.ldraw.plist`, `$HOME/.ldrawrc`, `$HOME/ldraw.ini`, `<LDRAWDIR>/LDraw.ini`, `/etc/ldraw.ini`).
- **FR-1.4 `SearchDirs` Resolution:**
  1. Always search embedded MPD subfiles first (when the input is an MPD).
  2. Next, resolve ordered `SearchDirs` from:
     a. `LDRAWSEARCH` environment variable (`|`-delimited)
     b. `LDRAWSEARCH01`, `LDRAWSEARCH02`, ... environment variables
     c. Numeric keys `1`, `2`, `3`, ... in `[LDrawSearch]` of `ldraw.ini`
     d. Default list: `<MODELDIR>`, `<HIDE><DEFPRIM><LDRAWDIR>/P`, `<DEFPART><LDRAWDIR>/PARTS`, `<LDRAWDIR>/MODELS`
  3. Substitute directory keywords: `<LDRAWDIR>`, `<MODELDIR>`, `<HOMEDIR>`.
  4. Honor directory flags: `<SKIP>`, `<HIDE>`, `<SHOW>`, `<DEFPART>`, `<DEFPRIM>` (with `<LDRAWDIR>/PARTS` implicitly `<DEFPART>` and `<LDRAWDIR>/P` implicitly `<DEFPRIM>`).
  5. File lookup within each search directory shall be case-insensitive and normalize `\` and `/` path separators (supporting subpaths such as `s\3001s01.dat` and `48\1-4cyli.dat`).
- **FR-1.5 `LGEODIR` Discovery Order:**
  1. `-lgd<dir>` CLI option or `L4PConfig.lgeoDir`
  2. `LGEODIR` environment variable
  3. `LgeoDirectory` key in `[LDraw]` of `ldraw.ini`
  4. Platform defaults: `<LDRAWDIR>/lgeo`, `<LDRAWDIR>/Apps/lgeo`, `$HOME/Library/lgeo` (macOS), `/Library/lgeo` (macOS), `/usr/local/share/lgeo` (Linux/macOS).
- **FR-1.6 File Type Classification:** Classify every loaded LDraw document as `MODEL`, `SUBMODEL`, `PART`, `SUBPART`, or `PRIMITIVE`:
  1. Inspect LDraw header lines (`0 !LDRAW_ORG <type>` and legacy LDraw header markers such as `Original LDraw Part`, `Unofficial Part`, `Primitive`, `Subpart`).
  2. If header detection is inconclusive, use the matched SearchDir's `<DEFPART>` / `<DEFPRIM>` flag or standard directory (`PARTS` vs `P`).
  3. Classification controls seam-width scaling (applied to Parts only, never Models/Submodels/Primitives) and primitive/LGEO substitution (never applied to MPD submodels).

---

### 3.2 LDraw File Parsing, Geometry & Meta-Commands

- **FR-2.1 MPD Multi-Part Files:**
  - Parse `0 FILE <filename>` and `0 NOFILE` boundaries (case-insensitive keywords, supporting filenames containing spaces or enclosed in double quotes).
  - The first `0 FILE` block is the main model; subsequent blocks are indexed case-insensitively as embedded submodels/parts.
  - Tolerate non-LDraw preamble/header lines before the first valid LDraw command (e.g., email headers).
- **FR-2.2 Line Type 0 (Comments & Meta-Commands):**
  - Extract Title (first comment line) and `Author:` metadata.
  - Recognize `0 STEP` for StepClock animation (`-sc` / `-scm`).
  - Support legacy Paul Gyugyi / LDAO transform meta-commands: `0 TRANSLATE`, `0 ROTATE`, `0 SCALE`, `0 TRANSFORM`.
  - Support conditional POV embedding meta-commands:
    - `0 L3P IFPOV` — subsequent `0 <pov code>` comment lines emit raw POV-Ray statements inside `#if (1) ... #end`.
    - `0 L3P IFNOTPOV` — subsequent LDraw lines emit normal POV geometry inside `#if (0) ... #end` (omitted entirely along with `#if`/`#end` when `-enp` is enabled).
    - `0 L3P ELSEPOV` — toggles between `IFPOV` and `IFNOTPOV` branches.
    - `0 L3P ENDPOV` — closes conditional block.
  - Support camera-calculation exclusion meta-commands in the main model:
    - `0 L3P CAMERA_CALC OFF` / `0 L3P CAMERA_CALC ON` — geometry inside the block is still rendered, but excluded from automatic camera bounding-box framing.
  - Emit original model and submodel LDraw lines as `//` comments in the generated `.pov` file for navigation and traceability.
- **FR-2.3 Line Type 1 (Subfile Reference):**
  - Parse `1 <color> <x> <y> <z> <a> <b> <c> <d> <e> <f> <g> <h> <i> <file>` (supporting spaces and quotes in `<file>`).
  - Convert LDraw's column-vector transform `(x, y, z, a..i)` to POV-Ray's row-vector matrix syntax:
    `matrix <a, d, g, b, e, h, c, f, i, x, y, z>`.
  - Detect and break cyclic subfile references (recursion detection) with an error/warning diagnostic rather than overflowing the stack.
  - Recognize `light.dat` references (at top level or nested within submodels) as POV-Ray `light_source` objects transformed into their parent object's coordinate space.
- **FR-2.4 Line Type 3 (Triangle) & Line Type 4 (Quad):**
  - Convert LT3 triangles and LT4 quads (split into two triangles) into POV-Ray `mesh { triangle { ... } }` blocks.
  - Group contiguous triangles/quads sharing the same color into a single `mesh` block for compact output and POV-Ray parsing performance.
  - Detect and skip degenerate (zero-area / collinear / coincident-vertex) triangles to prevent POV-Ray warnings/errors.
  - Handle non-convex / bowtie quads safely when triangulating, and validate quad co-planarity using the LDraw LSC dihedral-angle check against `-cpa<a>` (default `3.0°`; `1.0°` when `-check` is active).
- **FR-2.5 Line Type 2 (Line) & Line Type 5 (Optional Line):**
  - Do not emit solid POV-Ray geometry for LT2 or LT5.
  - In validation mode, warn if LT2 uses color `16` instead of `24`.
  - Track files containing only LT2/LT5/comments so `-pp -check` can classify them as `irrelevant`.
- **FR-2.6 Special Colors 16 & 24:**
  - Color `16` inherits the referencing parent's color (or the `-c<color>` default part color at root level, defaulting to `7`).
  - Color `24` on LT 1, 3, or 4 shall emit a diagnostic warning/error (per LDraw standard and L3P v1.3).

---

### 3.3 Color System, `ldconfig.ldr`, Finishes & POV-Ray Materials

- **FR-3.1 `ldconfig.ldr` Support:**
  - By default, load `<LDRAWDIR>/ldconfig.ldr` per the LDraw Colour Definition Language Extension (`0 !COLOUR <name> CODE <code> VALUE #RRGGBB EDGE <val> [ALPHA <a>] [LUMINANCE <l>] [CHROME | PEARLESCENT | RUBBER | MATTE_METALLIC | METAL | MATERIAL ...]`).
  - `-ldc<path>`: load an alternative color definition file (searching current directory, `<LDRAWDIR>`, or absolute path).
  - `-ldc` (no path): skip `ldconfig.ldr` and use the built-in legacy L3P default color palette.
- **FR-3.2 Supported Color Domains (Unlimited Count):**
  - All colors defined in `ldconfig.ldr` plus built-in L3P fallback definitions (0–15, 17–23, 25–28, 32–47, 57, 256–511 including rubber colors 256 black rubber and 375 grey rubber).
  - Extended 24-bit True Colors: `0x02RRGGBB` (opaque) and `0x03RRGGBB` (transparent).
  - LDLite Direct Colors (`0x04000000`–`0x07FFFFFF`, decimal or `0x`/`0X` hex):
    - Top nibble `4`: opaque (average of first and second 12-bit RGB).
    - Top nibble `5`: transparent using first 12-bit RGB (digits 2–4).
    - Top nibble `6`: transparent using second 12-bit RGB (digits 5–7).
    - Top nibble `7`: invisible (not rendered).
  - Support arbitrary/unlimited simultaneous colors in a scene.
- **FR-3.3 CLI `<color>` Grammar:** Any CLI option accepting `<color>` (`-b`, `-c`, `-lg`, `-lc`, `-f`) shall accept:
  - LDraw color name (case-insensitive, from `ldconfig.ldr` or built-in names, e.g., `White`)
  - LDraw color number (decimal or `0x` hex, e.g., `15`, `0x02FFCC99`)
  - Web hex `#RRGGBB`
  - POV-Ray float triplet `<r>,<g>,<b>` with components in `[0.0, 1.0]` (e.g., `0.3,0.8,1`).
- **FR-3.4 POV-Ray Finish, Macro & Material Generation:**
  - Emit configurable `#declare` constants under `//// Defines`: `L3Ambient` (`0.4`), `L3Diffuse` (`0.4`), `L3Ior` (`1.25`), `L3NormalBumps` (`normal { bumps 0.01 scale 20 }`), `L3NormalSlope` (`normal { bumps 0.3 scale 0.5 }`), `L3Bumps` (`0` or `1`, controlled by `-bu` / `-bu1` / `-bu0`).
  - Emit `#ifndef`-guarded finish definitions under `//// Finishes`: `L3FinishOpaque`, `L3FinishChrome`, `L3FinishPearlescent`, `L3FinishRubber`, `L3FinishMatte_metallic`, `L3FinishMetal`, `L3FinishTransparent` (suppressing reflection/phong/specular when `L3Quality < 2`).
  - Emit `#ifndef`-guarded texture & material macros under `//// Macros`: `L3TextureOpaqueRGB`, `L3TextureChromeRGB`, `L3TexturePearlescentRGB`, `L3TextureRubberRGB`, `L3TextureMatte_metallicRGB`, `L3TextureMetalRGB`, `L3TextureTransparentRGBA` (mapping alpha 0–255 to POV `filter`), `L3TextureSlope`, `L3Material`, `L3MaterialT` (attaching `interior { ior L3Ior }` when `L3Quality > 1`).
  - For each distinct color used in the model, emit `#ifndef`-guarded `L3Texture<id>`, `L3Texture<id>_slope`, `L3Color<id>`, and `L3Color<id>_slope` declarations (allowing user overrides via `-ib`).
- **FR-3.5 Color Listing (`-pc`):** Print all known colors in `0 !COLOUR` format (marking built-in defaults not overridden by `ldconfig.ldr` with `*`). Honor `-ldc` specified prior to `-pc`.

---

### 3.4 Primitive Substitution, Studs & Quality Levels

- **FR-4.1 Primitive Substitution (`-p` to disable):**
  - Replace curved/geometric LDraw primitives with analytical POV-Ray CSG equivalents (`cylinder`, `cone`, `disc`, `sphere`, `torus`, `difference`, `intersection`, `clipped_by`).
  - Strip numeric hi-res primitive prefixes (`48\`, `8\`, or any digit-only subdirectory of `P`) before matching equivalents (e.g., `48\1-4cyli.dat` maps identically to `1-4cyli.dat`).
  - Never substitute embedded MPD submodels.
- **FR-4.2 Supported Primitive Catalog (Minimum Parity with L3P v1.4):**
  - **Studs:** `stud.dat`, `stud2.dat`, `stud3.dat`, `stud4.dat`, `stud6.dat`, `stud6a.dat`, `stud10.dat` (with `L3Logo` union on `stud.dat` when `L3Quality >= 3`, and on `stud2.dat` when `L3Quality >= 4`).
  - **Cylinders:** `1-4cyli`, `2-4cyli`, `3-4cyli`, `4-4cyli`, `1-8cyli`, `3-8cyli`, `1-6cyli`, `1-16cyli`, `1-4cylc`, `2-4cylc`, `4-4cylc`, `1-4cyls`, `1-4cyls2`, `2-4cyls`, `3-8cyls`, `1-4ccyli`.
  - **Discs, N-Discs & Chords:** `1-4disc`, `2-4disc`, `3-4disc`, `4-4disc`, `1-8disc`, `1-4ndis`, `2-4ndis`, `3-4ndis`, `4-4ndis`, `1-8ndis`, `1-4chrd`.
  - **Parametric Rings (any `N`):** `ring<N>`, `rin<N>`, `1-4ring<N>`, `1-4rin<N>`, `2-4ring<N>`, `2-4rin<N>`, `3-4ring<N>`, `3-4rin<N>`, `4-4ring<N>`, `4-4rin<N>`, `1-8ring<N>`, `1-8rin<N>`, `3-8ring<N>`, `3-8rin<N>`.
  - **Parametric Cones (any `N`):** `1-4con<N>`, `2-4con<N>`, `3-4con<N>`, `4-4con<N>`.
  - **Spheres:** `1-8sphe`, `2-8sphe`, `4-8sphe`, `8-8sphe`, `1-8sphc`.
  - **Parametric Tori (any 4-digit tube radius `FFFF`):** `t04i<FFFF>`, `t04o<FFFF>`, `t04q<FFFF>` (with clean extension to general `t<NN><i|o|q><FFFF>`).
  - **Mechanical Primitives:** `axle`, `axlehole`, `axlehol4`, `axlehol5`, `axlehol6`, `axlehol7`, `connect`, `connect2`, `connect3`, `connect4`, `connect5`, `arm1`, `arm2`.
- **FR-4.3 Quality Levels (`-q<0..4>`, default `2`):**
  - Emit `#declare L3Quality = <n>;` so users can adjust quality directly in the `.pov` file:
    - `0`: Parts render as their local bounding box (`box { <min>, <max> }`), simple textures, no reflection/refraction.
    - `1`: Full part geometry, simple textures, no reflection/refraction/bumps.
    - `2`: Default — full finishes, reflection, refraction (`ior`), bumps (when `L3Bumps = 1`).
    - `3`: Adds 3D `L3Logo` relief on top of standard studs (`stud.dat` / `lg_knob`).
    - `4`: Also adds `L3Logo` on open Technic studs (`stud2.dat` / `lg_tech_knob`).
- **FR-4.4 Stud Toggle (`-studs0`):**
  - Emit `#declare L3Studs = 1;` (or `0` when `-studs0` is passed).
  - Wrap contiguous stud primitive references inside parts with `#if (L3Studs) ... #end`.
- **FR-4.5 Primitive Inspection (`-pp` & `-pp -check`):**
  - `-pp`: print list of all primitives/patterns with POV-Ray equivalents.
  - `-pp -check`: scan `<LDRAWDIR>/P` (including numeric subdirectories like `48`) and print each primitive with status (`L3P`, `irrelevant`, or blank) plus summary coverage percentage.

---

### 3.5 Seam Width & Anti-Coincidence Scaling

- **FR-5.1 Seam Width (`-sw<w>`, default `0.5` LDU):**
  - Emit `#declare L3SW = <w>;` and `#declare L3SWT = (L3SW ? L3SW : 0.001);`.
  - For each Part reference whose referencing matrix does **not** apply non-unit/exceptional scaling:
    - Compute the part's local bounding box `[min, max]`, extents `S_x, S_y, S_z`, and center `C_x, C_y, C_z`.
    - Select seam variable `V = L3SWT` if the referenced color is transparent (ensuring transparent bricks never suffer coincident-surface speckles even when `L3SW = 0`), otherwise `V = L3SW`.
    - Emit a symbolic seam-shrinking matrix immediately before the placement matrix:
      `matrix <1-V/Sx, 0, 0, 0, 1-V/Sy, 0, 0, 0, 1-V/Sz, C_x*V/Sx, C_y*V/Sy, C_z*V/Sz>`
      (handling zero-extent axes safely by leaving scale `1` and translation `0` on degenerate dimensions).
  - Do **not** apply seam scaling to Models, Submodels, or Primitives.

---

### 3.6 LGEO & Anton Raves Integration *(Deferred to Phase 2)*

> **Phase 1 Disposition:** To keep Phase 1 focused on clean, strict LDraw-to-POV parity, LGEO and Anton Raves catalog loading and part substitution are deferred to **Phase 2**. In Phase 1, the CLI parser shall recognize `-lgeo`, `-ar`, `-nolgc`, `-nolgcf`, and `-lgd<dir>` cleanly and emit a clear warning/diagnostic stating that LGEO/AR support is scheduled for Phase 2 (falling back to standard LDraw conversion).

Phase 2 LGEO/AR requirements:
- **FR-6.1 Library Catalog Parsing:**
  - Parse `lg_elements.lst` and `lg_colors.lst` from `LGEODIR` (v1.4 text format; legacy `.tab` binary files are not required, matching L3P v1.4).
- **FR-6.2 Activation & Precedence (`-lgeo`, `-ar`):**
  - `-lgeo`: substitute LGEO parts (`lg_*.inc`) and LGEO colors/finishes (`lg_color.inc`, `lg_defs.inc`).
  - `-ar`: substitute Anton Raves parts (`ar_*.inc`) and LGEO colors.
  - When both `-lgeo` and `-ar` are specified, option order determines precedence when a part exists in both libraries.
  - Unmapped parts fall back seamlessly to LDraw-generated POV geometry.
- **FR-6.3 LGEO Color & Finish Overrides (`-nolgc`, `-nolgcf`):**
  - `-nolgc`: use LDraw (`ldconfig.ldr`) colors with LGEO finishes.
  - `-nolgcf`: use LDraw colors and L3P finishes while still using LGEO part geometry.
- **FR-6.4 LGEO Primitive & Transparent Handling:**
  - Substitute `stud.dat` → `lg_knob`, `stud2.dat` → `lg_tech_knob`, `stud4.dat` → `lg_plate_cylinder` in non-LGEO parts when `-lgeo` is enabled (attaching `L3Logo` at `L3Quality >= 3`/`4`).
  - Apply small anti-coincidence scaling (`L3SWT`) to transparent LGEO parts.

---

### 3.7 Bounding Boxes, L3 Globe & Camera System

- **FR-7.1 Model Bounding Box & `ModelData`:**
  - Recursively compute axis-aligned bounding boxes (AABBs) for every primitive, part, submodel, and the root model (transforming child corners accurately through each Line Type 1 matrix).
  - Emit under `//// ModelData`:
    - `L3ModelBBoxMin`, `L3ModelBBoxMax`, `L3ModelBBoxCenter`, `L3ModelBBoxSize`, and `L3FloorY = L3ModelBBoxMax.y`.
- **FR-7.2 L3 Globe Coordinate System:**
  - Preserve LDraw's coordinate system (XZ floor plane, `-Y` up, `+Y` down).
  - Given Latitude $\phi \in [-90^\circ, +90^\circ]$, Longitude $\lambda \in [-180^\circ, +180^\circ]$, and Radius $r$:
    $$dx = r \cos\phi \sin\lambda, \quad dy = -r \sin\phi, \quad dz = -r \cos\phi \cos\lambda$$
    (Front = `0,0` along `-Z`, Left = `0,90` along `+X`, Right = `0,-90` along `-X`, Back = `0,180` along `+Z`, Over = `90,0` along `-Y`, Under = `-90,0` along `+Y`).
- **FR-7.3 Automatic Closest-Fit Camera Calculation:**
  - When camera is specified via `-cg<la>,<lo>` or `-cg<la>,<lo>,0` (or negative radius `-<pct>`), collect the transformed AABBs of top-level parts/submodels in the main model (excluding any inside `0 L3P CAMERA_CALC OFF` blocks).
  - Compute the closest camera position `L3Location` and corresponding `L3LookAt` along viewing direction `(la, lo)` (incorporating `L3ViewingAngle`, `L3AspectRatio`, `L3Sky`, and `L3RollAngle`) such that all 8 corners of every included bounding box fit cleanly inside the 4-plane viewing pyramid with zero clipping and minimal margin.
  - Negative radius `-<pct>` sets `L3PercentageBack = <pct>`.
- **FR-7.4 Camera Options:**
  - `-cg<la>,<lo>[,<r>]`: globe coordinates (default `30,45,0` in CLI mode). If `r > 0`, camera is placed at radius `r` from `L3LookAt` (defaulting to `L3ModelBBoxCenter` or `-cla`).
  - `-cc<x>,<y>,<z>`: explicit Cartesian camera location.
  - `-cla<x>,<y>,<z>`: explicit `look_at` target (applicable with `-cc` or `-cg` with `r > 0`; does not shift lights).
  - `-ca<a>`: horizontal viewing angle in degrees (default `67.3801` = $2\arctan(2/3)$).
  - `-car<ar>`: aspect ratio (default `4/3 ≈ 1.3333`); emit POV-Ray 3.5+ runtime aspect ratio validation check (`abs(L3AspectRatio - image_width/image_height) > 0.01`).
  - `-cra<a>`: camera roll angle in degrees (default `0`), applied via axis-rotation matrix around viewing ray.
  - `-csky<x>,<y>,<z>`: camera sky vector (default `<0,-1,0>` / `-y`).
  - `-cpct[<p>]`: percentage further back along `(L3Location - L3LookAt)` (default `0`), applicable to both `-cg` and `-cc`.
  - `-co[<s>]`: orthographic camera mode (with optional scale factor `<s>`; unlike L3P v1.4's incomplete stub, L4P shall compute a valid POV-Ray orthographic `up`/`right` frustum).
  - `-csa<a>`, `-csl`, `-csr`: stereo camera angle (default `5°`), left-eye (`-L3StereoAngle/2`), and right-eye (`+L3StereoAngle/2`).
  - `-ic[<file>]`: suppress default camera block, optionally emitting `#include "<file>"` under `//// IncludeFile Camera`.
  - Emit POV-Ray `rotate <0, 1e-5, 0>` camera nudge to avoid numerical gap artifacts between adjacent quads.

---

### 3.8 Floor, Background & Lighting

- **FR-8.1 Background (`-b[<color>]`):**
  - Omit `background { ... }` if `-b` is not specified (POV-Ray defaults to black).
  - `-b` without color emits `background { color rgb <0.3,0.8,1> }`.
  - `-b<color>` parses `<color>` per FR-3.3 and emits `background { color rgb <r,g,b> }`.
- **FR-8.2 Floor (`-f[g|c|w|<color>]`):**
  - Emit `plane { y, L3FloorY hollow }` under `//// Floor` when `-f` is specified:
    - `-f` or `-fg`: solid light-grey floor (`rgb <0.8,0.8,0.8>`, `finish { ambient 0.4 diffuse 0.4 }`).
    - `-fw`: solid white floor (`rgb <1,1,1>`).
    - `-fc`: checkered floor pattern.
    - `-f<color>`: solid floor in any `<color>` per FR-3.3.
- **FR-8.3 Lighting:**
  - Default 3-light rig (used when no `-lg`/`-lc` and no `light.dat` are present, or forced via `-ld`):
    - Globe coordinates `(45, 0, R)`, `(30, 120, R)`, `(60, -120, R)` relative to `L3ModelBBoxCenter`, where `R` is the computed camera distance, color `rgb <1,1,1>`.
  - `-lg<la>,<lo>,<r>[,<color>]`: add light at globe coordinates relative to `L3ModelBBoxCenter` (`r = 0` uses camera radius; unlimited lights supported).
  - `-lc<x>,<y>,<z>[,<color>]`: add light at absolute Cartesian coordinates.
  - `-ld`: always include the 3 default lights in addition to custom / `light.dat` lights.
  - `-lsl`: add `shadowless` keyword to generated light sources.
  - `-il[<file>]`: suppress default light block, optionally emitting `#include "<file>"` under `//// IncludeFile Lights`.

---

### 3.9 POV-Ray Output Format, Includes, Animation & Diagnostics

- **FR-9.1 Section Bookmarks:** Emit L3P v1.4 structural bookmarks so downstream scripts/parsers remain compatible:
  `//// MegaPOV`, `//// Defines`, `//// IncludeFile AtBeginning`, `//// Finishes`, `//// Macros`, `//// Textures for LGEO patterned parts`, `//// Color ...`, `//// Primitive ...`, `//// Part ...`, `//// Submodel ...`, `//// Model ...`, `//// ModelData`, `//// Floor`, `//// Background`, `//// Camera`, `//// IncludeFile Camera`, `//// Lights`, `//// IncludeFile Lights`, `//// ModelObject ...`, `//// Statistics`, `//// IncludeFile AtEnd`, `//// End`.
- **FR-9.2 POV Identifier Sanitization:** Deterministically map LDraw filenames to valid POV-Ray identifiers (prefix leading digits with `_`, replace `.` with `_dot_`, `-` with `_dash_`, path separators and non-alphanumerics with `_`, avoiding collisions with POV-Ray reserved keywords).
- **FR-9.3 Dependency-Ordered Declarations:** Emit `#ifndef (<id>) #declare <id> = ... #end` definitions in bottom-up topological order (primitives → subparts → parts → submodels → main model).
- **FR-9.4 Include Hooks & MegaPOV:**
  - `-ib<file>` → `//// IncludeFile AtBeginning` (`#include "<file>"`).
  - `-ie<file>` → `//// IncludeFile AtEnd` (`#include "<file>"`).
  - `-mp<v>` → `//// MegaPOV` (`#version unofficial megapov <v>;`).
- **FR-9.5 StepClock Animation (`-sc`, `-scm`):**
  - `-sc`: wrap groups following `0 STEP` lines in `#if (clock > <n>) ... #end` in both main model and submodels, and report total step count.
  - `-scm`: apply StepClock conditionals in the main model only.
- **FR-9.6 Statistics Footer:** Emit counts of DAT files loaded (`PARTS`, `P`, total), POV primitive equivalents substituted (count & percentage), total parts placed, and total studs placed.
- **FR-9.7 Overwrite Protection (`-o`):** Refuse to overwrite an existing output `.pov` file unless `-o` (or `L4PConfig.overwrite = true`) is set.
- **FR-9.8 Check & Diagnostic Mode (`-check`, `-w<level>`, `-cpa<a>`, `-stdout`):**
  - `-check`: validate input model and all recursively referenced files without writing a `.pov` file; report Title, Author, missing subfiles, circular references, duplicate lines (with previous line number), invalid color 24 on LT 1/3/4, color 16 on LT 2, malformed lines, and non-coplanar quads (default 1° in `-check`).
  - `-w<level>`: control warning threshold (0 = errors only, 1+ = warnings).
  - `-stdout`: when invoked as CLI, redirect error/warning streams to `stdout`.
  - Return exit code `0` on success and non-zero on failure.
- **FR-9.9 Legacy OS-Launcher Flags (`-pov`, `-upd`):**
  - `-pov` (launch OS-associated POV-Ray GUI) and `-upd` (open browser to hassings.dk): accept gracefully in CLI parser with an informational log message (or optional no-op), as LDRAM manages POV-Ray execution itself and hassings.dk update checks are inapplicable to L4P.

---

## 4. Non-Functional Requirements & Architecture

### 4.1 Platform, Build & Code Standards
To remain consistent with the consolidated `C:\Code\ldram` monorepo:
- **Java Version:** Java 17 (`maven.compiler.source/target/release = 17`), UTF-8 encoding.
- **Build System:** Multi-module Maven reactor rooted at `C:\Code\ldram\pom.xml` (`org.ldram:ldram-parent:1.0-SNAPSHOT`), with `ldram-l4p` (`org.ldram:ldram-l4p:1.0-SNAPSHOT`) inheriting shared dependencies and plugin management.
- **Core Dependencies:** `org.ldram:ldram-common`, `commons-lang3`, `commons-io`, `commons-math3`, `lombok`, `slf4j-api`, `logback-classic`.
- **Testing Framework:** **JUnit 5 (Jupiter)** across `ldram-l4p` and all migrated `ldram-*` modules.
- **Quality Gates:** Inherited from `ldram-parent`:
  - `spotless-maven-plugin` (Eclipse formatter + LDRAM copyright license header)
  - `spotbugs-maven-plugin` (effort `Max`)
  - `jacoco-maven-plugin` (coverage reporting)
  - `maven-surefire-plugin` (JUnit Platform)

### 4.2 Performance & Concurrency (Animation Workload)
- **Cross-Frame Library Caching:** Provide a reusable, thread-safe `LDrawLibraryCache` (caching parsed `P/` primitives, `PARTS/` files, `ldconfig.ldr`, LGEO catalogs, and part local bounding boxes) so rendering a 300-frame LDRAM animation parses shared parts only once per JVM lifecycle.
- **Streaming Output:** Write POV-Ray SDL directly to a `BufferedWriter` without materializing the entire `.pov` file in heap memory.
- **Thread Safety:** Concurrent calls to `L4PConverter.convert(...)` sharing an `LDrawLibraryCache` must be completely thread-safe (supporting `renderer.monitor.max_jobs > 1`).

### 4.3 Proposed Package Architecture

```text
org.ldram.l4p
├── api          # L4PConverter, L4PConfig, L4PResult, L4PDiagnostic, L4PExtensionHook
├── cli          # L4PMain, L4PCliParser (full L3P v1.4 switch parsing)
├── config       # LDrawIniLoader, SearchPathResolver, LDrawPathConfig
├── color        # ColorRegistry, LDrawColor, ColorFinish, LdConfigLoader, ColorExpressionParser
├── model        # LDrawDocument (wrapping ldram-common LDrawFile), LDrawFileType, BoundingBox
├── library      # LDrawLibraryCache, LDrawModelLoader (delegating to ldram-common LDrawFileReader/ProjectFile), LegacyTransformExpander
├── lgeo         # LgeoCatalog, LgeoListParser (lg_elements.lst / lg_colors.lst)
├── geometry     # BoundingBoxCalculator, SeamCalculator, CoplanarityChecker, PrimitiveCatalog
├── camera       # L3GlobeMath, AutoCameraCalculator, CameraSpec, LightSpec
└── pov          # PovGenerator, PovIdentifierSanitizer, PovMaterialWriter, PovGeometryWriter, PovSceneWriter
```

---

## 5. Phase 2 Scope (Post-Parity Enhancements)

While excluded from Phase 1 implementation, the architecture shall expose clean extension points (`L4PExtensionHook` / pluggable pipeline stages and POV-Ray backend strategies) so Phase 2 features slot in cleanly without rewriting core L3P-parity logic:

1. **LGEO & Anton Raves Integration (FR-6.1 – FR-6.4):** Full support for `-lgeo`, `-ar`, `-nolgc`, `-nolgcf`, `-lgd<dir>`, `lg_elements.lst`, `lg_colors.lst`, LGEO primitive substitution (`lg_knob`, `lg_tech_knob`, `lg_plate_cylinder`), and transparent LGEO anti-coincidence scaling.
2. **Modern POV-Ray 3.7 / 3.8 Output Mode:** Optional modern SDL backend supporting `#version 3.7;`, `srgb` color spaces, `assumed_gamma 1.0`, `emission`, `mesh2`, area lights, radiosity presets, and HDRI sky domes.
3. **Per-Actor Alpha Fading:** Interpret `0 LDRAM NAME <actor> ... ALPHA <0-255>` comments emitted by `ldram-pce` (`ActorLine`) to dynamically attenuate opacity (`transmit`/`filter`) per actor instance across animation frames.
4. **In-Memory `ProjectFile` Conversion:** Accept an `org.ldram.common.ldraw.file.ProjectFile` directly from `ldram-pce` / `ldram-renderingagent` without writing intermediate `.mpd` files to disk.
5. **Custom Shaders & Part Overrides:** Pluggable part/material override registries beyond LGEO.
6. **Legacy `L3P` Retirement:** Switch `ldram-desktop` / `ldram-renderingagent-container/Dockerfile` defaults to `L4P-POV` and drop the native `l3p` binary download once visual parity is signed off.

---

## 6. Verification & Acceptance Criteria

### 6.1 Unit Test Coverage
- CLI switch parser covering every L3P v1.4 option, defaults, error cases, and `CameraCommands` strings from `ldram-pce`.
- `ldconfig.ldr` parser, built-in fallback palette, 24-bit `0x02`/`0x03` colors, LDLite `0x04`–`0x07` direct colors, `#RRGGBB`, and POV `<r>,<g>,<b>` parsing.
- `LDrawIni` / `SearchDirs` keyword & flag expansion and case-insensitive file lookup.
- LDraw matrix → POV-Ray `matrix` transposition and nested transformation composition.
- L3 Globe trig conversions (verified against known reference coordinates).
- Automatic closest-fit camera frustum solver across standard and irregular bounding boxes, roll angles, aspect ratios, and `CAMERA_CALC OFF`.
- Seam-width symbolic matrix generation (opaque vs. transparent, zero-thickness edge cases, scaled-part suppression).
- Primitive substitution catalog (including `48\` stripping, parametric rings/cones/tori, and `-pp -check`).
- Diagnostics: recursion detection, duplicate lines, color 24/16 warnings, quad co-planarity angle threshold.

### 6.2 Integration & Visual Parity Tests
- Convert real LDRAM models from `C:\Code\ldram\ldram-int-tests` (`twobricks.mpd`, `axes.mpd`, `plane.mpd`, `AddRemove-000.mpd`, `galileo.mpd`, `ships.mpd`) using `ldram-l4p`.
- Verify generated `.pov` files compile and render in POV-Ray 3.7 with zero syntax errors.
- Compare framing, bounding boxes, light positions, seams, colors, and rendered images against existing L3P reference `.pov` and `.png` outputs in `ldram-int-tests`.
- Verify `ldram-renderingagent` integration tests pass with `ldram-l4p` replacing external `l3p` invocation.

---

## 7. Resolved Design Decisions & Phased Implementation Plan

### 7.1 Resolved Design Decisions
All initial design decisions have been finalized:

| # | Area | Decision |
| --- | --- | --- |
| 1 | **LGEO / Anton Raves Priority** | Excluded from Phase 1 (keep Phase 1 focused on strict LDraw-to-POV parity). Implemented in **Phase 2**. |
| 2 | **POV-Ray Target Compatibility** | Phase 1 targets **POV-Ray 3.1+ compatible SDL** (matching L3P v1.4 and existing `ldram-int-tests` `.pov` outputs). POV-Ray 3.7/3.8 enhancements (`srgb`, `assumed_gamma`, `mesh2`, etc.) are scheduled for **Phase 2**. |
| 3 | **`ldram-common` Parsing & Reuse** | Upgrade `ldram-common`'s `LDrawFileReader`, `LDrawColorFileLine`, `ProjectFile`, and `ExtensionsServer` directly so the entire LDRAM suite benefits; `ldram-l4p` consumes `ldram-common` instead of re-implementing LDraw/MPD parsing. |
| 4 | **`ldram-renderingagent` Cutover** | Register a new **`L4P-POV`** rendering type (`L4PPOVJobRenderer`) alongside existing `L3P-POV` (`L3PPOVJobRenderer`) in `RenderingService`. |
| 5 | **Unit Test Framework** | Adopt **JUnit 5 (Jupiter)** for `ldram-l4p` and migrate the entire `ldram` suite from JUnit 4 to JUnit 5. |
| 6 | **Repository & Build Layout** | Consolidate all child repositories under `C:\Code\ldram` into a single Git repository on branch `main` (removing child `.git` dirs) with remote `origin` set to `https://github.com/joelmcnary/ldram`, and introduce a root parent POM at `C:\Code\ldram\pom.xml`. |

### 7.2 Phased Implementation Plan

#### Phase 0 — Monorepo Consolidation, Parent POM & JUnit 5 Migration
1. Remove the 9 child `.git` directories under `C:\Code\ldram`, initialize a single root Git repository on branch **`main`** (replacing `master`), configure remote `origin` to `https://github.com/joelmcnary/ldram`, and create a consolidated `.gitignore`.
2. Create root parent POM [pom.xml](file:///C:/Code/ldram/pom.xml) (`org.ldram:ldram-parent:1.0-SNAPSHOT`) managing all modules (including `ldram-l4p`), shared properties, JUnit 5, and Maven plugins (Spotless, SpotBugs, JaCoCo, Surefire).
3. Update all child `pom.xml` files to reference `ldram-parent` and switch from JUnit 4 to JUnit 5 Jupiter.
4. Migrate all existing unit tests across `ldram-common`, `ldram-grammar`, `ldram-pce`, `ldram-renderingagent`, `ldram-finalizer`, and `ldram-desktop` to JUnit 5 (including replacing JUnit 4 `@Rule` helpers like `LoggerRule` with JUnit 5 extensions).
5. Run a full multi-module `mvn test` build and confirm 100% pass with Spotless and SpotBugs green.

#### Phase 1 — `ldram-common` Parser Upgrades, Core `ldram-l4p` & `L4P-POV` Integration
1. **Upgrade `ldram-common`:**
   - Support decimal and hexadecimal direct color parsing (`0x02`–`0x07`) in `LDrawColorFileLine`.
   - Make `ProjectFile` subfile indexing/lookup case-insensitive and separator-normalized (`\` vs `/`).
   - Enhance `LDrawFileReader` with tolerant parsing mode, diagnostic/warning collection, leading whitespace / quoted filenames / preamble handling, and ISO-8859-1 fallback.
   - Add `ExtensionsServer` handlers for `!LDRAW_ORG`, `!COLOUR`, `STEP`, `BFC`, legacy `TRANSLATE`/`ROTATE`/`SCALE`/`TRANSFORM`, `L3P IFPOV`/`IFNOTPOV`/`ELSEPOV`/`ENDPOV`, and `L3P CAMERA_CALC`.
2. **Build `ldram-l4p` (Core L3P v1.4 Parity, POV-Ray 3.1+ SDL, No LGEO):**
   - `config`: `LDRAWDIR` discovery, `ldraw.ini` / `SearchDirs` expansion, CLI switch parser (`L4PCliParser`).
   - `library`: `LDrawLibraryCache` (thread-safe cross-frame cache), `LDrawModelLoader`, file-type classifier, recursion detection, legacy transform expander.
   - `color`: `ldconfig.ldr` loader, legacy built-in fallback palette, 24-bit & LDLite direct color decoding, CLI `<color>` parser, `-pc` color listing.
   - `geometry`: Recursive bounding-box calculator, co-planarity checker (`-cpa`), seam-width symbolic matrix calculator (`L3SW`/`L3SWT`), analytical POV-Ray primitive substitution catalog (including `48\` stripping, parametric rings/cones/tori, studs + `L3Logo`, `-pp`, `-pp -check`).
   - `camera`: L3 Globe math, automatic closest-fit frustum solver (honoring `CAMERA_CALC OFF`, aspect ratio, roll angle, sky vector), explicit `-cc`/`-cla`, orthographic `-co`, stereo `-csa`/`-csl`/`-csr`, and lighting (`-lg`, `-lc`, `-ld`, `-lsl`, `light.dat`).
   - `pov`: Streaming POV-Ray 3.1+ SDL generator with L3P v1.4 bookmarks, `#ifndef`-guarded finishes/macros/colors/declarations, floor (`-f*`), background (`-b`), includes (`-ib`, `-ie`, `-ic`, `-il`), StepClock (`-sc`, `-scm`), MegaPOV (`-mp`), statistics, and `-check` validation mode.
   - `api` & `cli`: `L4PConverter` library API, `L4PMain` CLI entry point, and `L4PExtensionHook` interfaces for Phase 2.
3. **Integrate `L4P-POV` in `ldram-renderingagent`:**
   - Add `L4PPOVJobRenderer` and register `RenderingService.L4P_POV_RENDER = "L4P-POV"` alongside `L3P-POV`.
   - Write comprehensive JUnit 5 unit tests and parity integration tests against `ldram-int-tests` (`twobricks.mpd`, `axes.mpd`, `plane.mpd`, `AddRemove-000.mpd`, etc.).

#### Phase 2 — LGEO/Anton Raves, Modern POV-Ray 3.7/3.8 & LDRAM Extensions
1. Implement LGEO & Anton Raves support (`-lgeo`, `-ar`, `-nolgc`, `-nolgcf`, `-lgd`, `lg_elements.lst`, `lg_colors.lst`).
2. Add optional modern POV-Ray 3.7/3.8 SDL output backend (`#version 3.7;`, `srgb`, `assumed_gamma 1.0`, `mesh2`, area lights, radiosity, HDRI).
3. Implement LDRAM-specific extensions: per-actor `ALPHA` fading (`ActorLine`), direct in-memory `ProjectFile` conversion, and custom material/part override hooks.
4. Migrate `ldram-desktop` and `ldram-renderingagent-container/Dockerfile` to `L4P-POV` and retire the native `l3p` binary dependency.
