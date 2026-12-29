# Godot Studio for Vivy

Edit GDScript and preview local 2D projects on ARM64 Android.

**Standalone editor** · [Download signed preview 3](https://github.com/a1623040547-source/vivy-godot/releases/tag/godot-1.0.0-3). For a fresh installation, specify the tag `godot-1.0.0-3` in Vivy. Studio updates independently. With Vivy 1005 or later, bind Studio in Applications to list, read, save or run projects from chat. Studio asks you to review each request. The compiled edition’s commands stay with that edition.

**Existing projects** · Download the standalone APK directly and launch Studio from Android. [Copy and verify your projects](https://github.com/a1623040547-source/vivy-godot/blob/godot-1.0.0-3/README.md#compatibility) before importing the standalone edition in Vivy. Import can hide the old editor. Keep both installations until you have verified every copy. Studio opens Orbit by default. Choose a saved project from Projects.

**Compiled Skill** · The default branch retains the original editor for existing installations. It builds into [Vivy](https://github.com/a1623040547-source/Vivy/tree/dev) and stores its projects separately. Neither edition exports APKs.

[Skill source](application/skills/godot/) · [Manifest](application/skills/godot/skill.json) · [Verification](QA.md)

[Vivy Skill contract](https://github.com/a1623040547-source/Vivy/blob/dev/skill-spec/README.md) · [Version index](https://github.com/a1623040547-source/Vivy/blob/dev/skill-spec/index.json)

## Install the compiled Skill from chat

Version 1.0.0 is a compiled Application Skill. It requires an ARM64 host built with the [Godot 4.4.1 compiler adapter](https://github.com/a1623040547-source/Vivy/commit/02e489cafec85c47c07a70522222ec849c0db757). Upgrade the host compiler **before** importing this package. An older build cannot resolve the engine. The on-device builder needs access to Maven Central for the first download (about 98 MiB). No engine binaries are stored here.

In a Vivy root project chat, ask:

> Add Godot Studio from https://github.com/a1623040547-source/vivy-godot

Review the pinned commit, source and permissions before rebuilding and installing Vivy. Start a new turn after installation. Open **Applications → Godot Studio → Orbit**, then select Run. Touch the scene to move the center. Return to the editor to change the script and run again.

## Project model

Each named project stores one Main.gd script in private Skill data. A preview generates project.godot and a Node2D scene and runs a snapshot through Godot's native OpenGL compatibility renderer. No asset importer, C# support or APK export is provided. The project store is local, not a Git checkout.

**Only run trusted code.** The private preview process shares Vivy's Android UID and permissions. It is not a security sandbox. Do not commit personal projects, logs, credentials or app data.

| Chat action | Result |
| --- | --- |
| `status` | List projects and check native files |
| `read` | Read the named script |
| `save` | Confirm creation or replacement of a whole script |
| `play` | Request a trusted preview; not proof of rendering |

## Attribution

Independent integration, not an official Godot distribution. [Godot Engine](https://godotengine.org/license/) is MIT licensed. Its notice is included in the editor. See [third-party notices](https://github.com/godotengine/godot/blob/4.4.1-stable/COPYRIGHT.txt) for the runtime. The original Skill code is available under [MITNC-1.0 (MIT + No Claude)](LICENSE). This source-available license does not replace third-party terms.
