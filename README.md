# Godot Studio for Android

Create and edit a single Main.gd per project, preview it in Godot 4.4.1 and save locally on ARM64 Android 9+. Open **Applications → Godot Studio** in Vivy or launch Godot Studio from Android. Use **+** for a copy of the Orbit example. Run previews the current editor snapshot. Save writes the project. Back stops a preview.

[Download the signed ARM64 preview](https://github.com/a1623040547-source/vivy-godot/releases/tag/godot-1.0.0-3). In Vivy, import this repository at `godot-1.0.0-3` to use the independent Android package. Android handles installation. Studio updates leave Vivy's APK alone.

**Already using the compiled Skill?** Keep the original installed. Install the standalone APK from the download link first. Use the Android launcher to copy and verify each project as described below **before** importing the device edition into Vivy. Importing through Vivy can hide the compiled editor. Your old projects stay in the original app.

## Build and index

Use JDK 17+, Gradle 8.13, Android SDK 36 and build-tools 36.0.0. Supply the unmodified Maven Central AAR org.godotengine:godot:4.4.1.stable. The build checks the same SHA-256 as the original Vivy compiler. Set ANDROID_HOME, GODOT_AAR (absolute path), REVISION (positive and increasing), SIGNING_STORE, SIGNING_ALIAS and EXPECTED_SIGNER (independently approved lowercase certificate SHA-256). Run in the source root. Signing prompts locally.

```sh
set -eu
gradle -PgodotAar="$GODOT_AAR" -Prevision="$REVISION" assembleRelease
APK="build/GodotStudio-1.0.0-$REVISION.apk"
"$ANDROID_HOME/build-tools/36.0.0/apksigner" sign --ks "$SIGNING_STORE" --ks-key-alias "$SIGNING_ALIAS" --out "$APK" build/outputs/apk/release/GodotStudio-release-unsigned.apk
python3 index.py "$APK"
```

The generated device manifest at `application/skills/godot/skill.json` must describe the exact signed APK. Before publishing separately, review the pin, SHA-256, size, tag and asset, explicitly stage only the verified production index with `git add -f application/skills/godot/skill.json`, freeze the source commit and independently test that exact package. The release asset belongs under the same GitHub repository and tag as the index specifies. Keep keys, APKs and private data out of Git. Never replace a tag in place.

## Compatibility

The logical ID remains godot. OPEN_V1 opens the editor without interpreting external project or script parameters. The separate PROJECT_V1 entry handles reviewed operations only. The preview process shares this app’s UID. Run trusted code only. It can access all Studio projects. No network or shared storage permission is requested.

The former compiled implementation (091ed94) keeps its files under Vivy's SkillUserSpace. The new app uses Android-private preferences in app.vivy.godot. These stores do not automatically transfer. Preserve scripts before retiring the original. For each project, open the original editor, select all of Main.gd and copy it. On a private device with clipboard syncing disabled, open Godot Studio from the Android launcher. Choose **Projects → Import copied script → Read clipboard**. Review the snippet, UTF-8 byte length and first 16 hex digits of the SHA-256. Choose an unused name, then **Save copy**. Reopen the copy and verify it before changing or retiring the original. Repeat for other scripts. Clear the clipboard when done. Do not copy sensitive code onto a shared clipboard.

Only one plain text script up to 32,000 UTF-16 units is accepted per import. The app never requests clipboard contents on launch, resolves clipboard URIs, overwrites projects on import or runs imported code automatically. Older stored whitespace is preserved verbatim. New writes store UTF-8 as unwrapped Base64 to avoid XML indentation changing trailing line feeds. This encoding provides no encryption.

The Android app can coexist with the compiled implementation, but Vivy hides duplicate device IDs. Vivy checks the same repository, clean inverse, pins and dependencies before retiring an eligible compiled entry. A local patch without repository provenance cannot be assumed eligible. Retirement alone does not migrate data. Do not uninstall to solve an identity conflict.

## Chat access from revision 3

Bind Godot Studio in Vivy’s Applications list. Vivy build 1005 or later lists the app with `projects=true`. The `device.project` tool takes `id=godot` and a single operation. Review **each** request in Studio. Cancel to return without performing it. Only share projects and scripts you trust your configured model to receive.

- `status` shares up to 256 names.
- `read` shares the exact Main.gd for one named project. Vivy calculates its UTF-8 SHA-256.
- `save` reviews a full replacement of up to 32,000 UTF-16 units. Provide the last read hash or an empty string for a new name. A mismatch returns `changed`. Read back after saving.
- `play` requests local execution of one stored script after a trusted-code warning. The launch receipt does not attest to rendering.

Names use 1–40 letters, numbers, underscores, hyphens or internal ASCII spaces. Only an Android activity result request from the pinned Vivy development package can reach the consent screen. Its public development certificate cannot establish user consent. The preview activity remains private. No persistent grant or background project service is installed.

There is no APK exporter, multi-file project importer or full Godot editor. For an app rollback rebuild known good behavior with a higher revision, the original signer and compatible project storage.

Original integration [MITNC-1.0](LICENSE). Independent of the Godot project. [Godot Engine](https://godotengine.org/license/) MIT notice in editor. Review [third-party notices](https://github.com/godotengine/godot/blob/4.4.1-stable/COPYRIGHT.txt) before distribution.
