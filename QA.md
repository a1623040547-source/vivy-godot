# Verification

Pin the Git commit alongside Skill version 1.0.0. Verify discovery and inspection through Skill Creator, then review the native source before import. Confirm the host build includes both libgodot_android.so and libc++_shared.so under lib/arm64-v8a. The compile-only result and installed version are separate evidence.

Run `app.vivy.android.verifyGamePack` with `tests/GamePackTest.kt` and `application/skills/godot/native/GodotProject.kt` in a trusted Kotlin test project. The check reads back the generated ZIP and rejects traversal names, blank scripts and oversized input. For Compose preview, use `godotOverviewTest` with the icon SVG text as `icon` and `zh` true or false. Check narrow screens and enlarged text, New project and the second project selector.

On a test phone, open Orbit, run and check visible motion, touch response, Back and a second launch. Create a separate project, save, reopen and verify its contents. Decline a replacement and check that the original is retained. Never infer game behavior from a launch receipt.

On an Android 15 ARM64 emulator, a clean Vivy build from 02e489c imported d1e6bfb through Skill Creator and installed the rebuilt host. Orbit rendered at 890 × 400. A tap at (194, 151) moved its centre from (445, 200) to the tap. Changing the viewport divisor from 2 to 2.5, saving and cold-starting the app moved the centre to (356, 160) on the next run. This checks the saved script in a new runtime process. Physical hardware and desktop builds remain unverified.
