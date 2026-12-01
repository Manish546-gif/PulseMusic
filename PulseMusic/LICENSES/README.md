# Pulse Music license and notice index

This index points to license texts and attribution notices retained in the repository. It is an
index, not a replacement for the referenced texts. Preserve each component's own notices when
redistributing that component; the Pulse Music rebrand does not change upstream ownership or
license terms.

## Project

| Material | Terms | License or attribution |
| --- | --- | --- |
| Pulse Music application and inherited pulse source | GNU GPL-3.0 | [LICENSE](../LICENSE), [project notice](../NOTICE.md), and original source headers |
| Imported translations | GPL-3.0 with upstream translator attribution | [Translation attribution](../docs/translation-attribution.md) |

## Bundled code, assets, fonts, and data

| Component | Terms | Retained license text or notice |
| --- | --- | --- |
| Material Symbols | Apache-2.0 | [`assets/material-symbols/LICENSE`](../assets/material-symbols/LICENSE); source revision and generation details are in [development docs](../docs/development.md#icons) |
| Glyphmind romanization code and language data | GPL-3.0-only for the library; individual dictionaries and corpora have their own terms | [`glyphmind/NOTICE.md`](../shared/src/commonMain/composeResources/files/licenses/glyphmind/NOTICE.md), [`glyphmind/LICENSE`](../shared/src/commonMain/composeResources/files/licenses/glyphmind/LICENSE), and its [`licenses/`](../shared/src/commonMain/composeResources/files/licenses/glyphmind/licenses/) directory; see [romanization docs](../docs/romanization.md) |
| Google Sans Flex font | SIL Open Font License 1.1 | [`OFL.txt`](../shared/src/commonMain/composeResources/files/licenses/google-sans-flex/OFL.txt) |
| Opus decoder | BSD-style terms and patent notices | [`LICENSE-libopus.txt`](../opusDecoder/src/main/resources/META-INF/LICENSE-libopus.txt), [`COPYING`](../opusDecoder/src/main/jni/libopus/COPYING), and [`LICENSE_PLEASE_READ.txt`](../opusDecoder/src/main/jni/libopus/LICENSE_PLEASE_READ.txt) |
| Nucleus native-image metadata | MIT and third-party Apache-2.0, MIT, and BSD-3-Clause terms | [`THIRD_PARTY_NOTICES.md`](../scripts/desktop-native-image/resources/META-INF/native-image/com.pulse/desktop-experiment/nucleus/THIRD_PARTY_NOTICES.md) and its adjacent `LICENSE` and `licenses/` files |
| Apache-licensed progress indicators | Apache-2.0 | License headers in [`WavyProgress.kt`](../shared/src/commonMain/kotlin/com/pulse/shared/ui/components/sliders/WavyProgress.kt) and [`SquigglyProgress.kt`](../shared/src/commonMain/kotlin/com/pulse/shared/ui/components/sliders/SquigglyProgress.kt); [Apache license text](https://www.apache.org/licenses/LICENSE-2.0) |
| SponsorBlock segment data | CC BY-NC-SA 4.0 | [Playback documentation](../docs/playback.md) and [development documentation](../docs/development.md) |
| Generated test media and fixtures | CC0-1.0 where identified; external tools retain their own licenses and are not distributed | [Test-fixture provenance](../docs/test-fixtures.md) |

## Build dependencies

Gradle, Maven, native, and platform dependencies are resolved from their upstream repositories.
Their licenses are governed by each dependency's own metadata and license files; this index does
not replace a release-specific dependency/SBOM review. Before distributing a build, verify the
resolved dependency set for that variant and include any required notices in the distributed
materials.
