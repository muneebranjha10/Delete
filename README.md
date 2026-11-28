# App Delete FX — 0.2 alpha
Experimental LSPosed module, scope com.sec.android.app.launcher only. Not a KernelSU ZIP.

## Reference analysis
Supplied clip: first icon breaks up around 1.35–1.39 s; particles expand and decay until around 1.8 s. Second icon breaks up around 4.35–4.40 s; final specks vanish around 4.8 s. The blur recedes concurrently. Video is compressed and about 24 FPS, so exact subframe timing and 120 Hz behavior cannot be inferred.
Supplied biometric APK contains FingerprintProgressEffectView, VisualEffectContainer and fingerprint_registration_progress.json (60 FPS, vector shapes), plus touch effect JSON. No standalone reusable deletion particle engine was identified. No Samsung assets are redistributed.

## Implementation
480 ms reference-tuned effect: rapid collapse and breakup, source-colored micro particles, irregular square and circular fragments, fast expansion with cubic deceleration, variable lifetimes and white glints. Up to 1156 samples. Original launcher callbacks and background blur retained. When safe, hide only the separate icon child during its native animation and restore alpha on end/cancel. Overlay is local to launcher view, not a separate window.
The supplied launcher declares IconContainer.getRemoveAnimation(Function0): AnimatorSet. Firmware compatibility, actual deletion trigger, cancellation behavior, 120 FPS and visual equivalence must be tested on device. Stock fallback on missing signature or invalid state. No root commands or changes to uninstall confirmation.

## Install/test
Get the APK from Actions > successful build > Artifacts. Install, enable in LSPosed, scope One UI Home only, restart launcher or reboot. Preview is available without root. Remove a disposable shortcut and check logs for AppDeleteFX 0.2. Disable module if launcher misbehaves. One UI 8 compatibility is unverified. Debug APK is for testing; persistent signing needed for updates.

## 0.3 alpha
New uninstall path captures the exact selected icon before the confirmation dialog and listens for successful removal via LauncherApps.Callback for the current user. Renders once the launcher is visible/focused and the original icon is gone. Launcher-owned uninstall popup dim is disabled only for its own WindowManager call; normal package installer activity may still dim. No change to confirmation or package operations. Brighter and denser particle glints, shorter breakup. Firmware behavior and exact match remain unverified.

## 0.4 alpha
Opt-in one-tap uninstall via existing launcher DELETE_PACKAGES permission and PackageInstaller, scoped to the explicit stock Uninstall click and its final PackageUtils intent launch. No extra root grant. Only downloaded apps in current non-managed user; stock confirmation remains when permission, preferences or icon capture are missing, or Android requires confirmation. Enable the toggle in the module app after LSPosed activation. Local app data may be deleted. Corrected IconViewChild.getView() based on supplied APK (IconViewChild is an interface, not a View); reduced particle travel and white tint to better preserve the purple reference. Runtime and visual match unverified.

## 0.5 alpha
Capture original icon on touch-down before the long-press popup changes visibility. Match snapshot by selected item ID. Fall back to attached icon lookup including hidden views. Add package-removed broadcast backup with package absence check, and increase focus wait to 4 seconds. Log load, click, snapshot, confirmed removal and render stages. No change to particle design or one-tap eligibility. Runtime not yet validated.

## 0.6 alpha
Reference clip at ~23.7 fps: popup closes, icon fades for one frame, dense small white/source-colored specks expand and decelerate while wallpaper unblurs. The video does not establish OS package deletion timing. Direct uninstall no longer depends on successful icon capture; still requires opt-in, exact selected package/current user and OS permission. Begin visual feedback on accepted request as soon as launcher regains focus (up to 200 ms); actual deletion remains asynchronous. Restore hidden icon on failure or OS confirmation. Confirmed-removal fallback no longer waits for stale icon visibility. Use Samsung's actual Kotlin default argument helper for selected component/user. Renderer now uses a sparser selection of source-color motes, brighter sparkles and rapid expansion. Background blur remains native, not independently controlled. No device validation.

## 0.7 alpha
User recording shows a particle burst and original icon reappearance around 12–13 s. Increase effect to 850 ms using elapsed Choreographer frame time (honors animation-disabled setting, independent of nonzero animator duration scale). Hold brightness longer, slow expansion, increase particle density. Deduplicate bursts at the same icon location and suppress a second launcher removal effect briefly. Bound icon hiding and restore on failure. Does not remove OS confirmation; latest recording still shows it. Actual device behavior unverified.

## 0.8 alpha
Icon-colored bubble-pop: round particles sampled from the actual icon bitmap, no separate pure-white sparkle pass; small hue-preserving highlights, slight icon expansion and edge-first breakup, then outward drift. Keep 850 ms real-time playback based on user feedback, which is slower than the reference clip. Confirmed-removal path emits particles without redrawing an already-deleted icon. No changes to uninstall permission or confirmation flow. Added math tests for color order and scale. Device verification required.

## 0.9 alpha
1200 ms real-time bubble pop, 44×44 icon samples (up to 1936, with probabilistic selection and transparency masking), larger colored round bubbles, rims and hue-preserving specular glints, extended fade. Particle onset earlier in transition. One-tap path still submits Android's request immediately, retries launcher focus for up to 450 ms, and logs click-to-request and click-to-visual timing. This is a responsiveness target, not a guarantee of OS package removal in 500 ms. Added cancellation of active visual on uninstall failure or required OS confirmation; no change to permission checks. Runtime and frame rate are not verified.

## 0.9.1 alpha
Fix duplicate custom bursts: captured uninstall transactions exclusively own custom effects, including when Samsung swaps the icon view. Suppress generic custom-removal hook during capture and briefly after completion, with a longer bounded item-ID guard. A started effect stays latched even if OS confirmation appears; cancellation still restores the icon and does not bypass Android confirmation. Separate uninstalls get their own latch. Generic removal effects may be suppressed for 2.5 seconds after an uninstall, without changing stock removal. Renderer, bubble density, timing, colors and permission checks unchanged. Added pure Java regression tests. Device testing required.

## 0.9.2 alpha
UI-only redesign: adaptive light/dark palette, rounded cards, three sample icon colors, live preview using the existing renderer, compact settings and setup instructions. Existing one-tap preferences and confirmation retained. No changes to ParticleEffect, ParticleMath, UninstallBridge, LauncherHook or RemovalGate. Runtime layout and device rendering not yet verified.

## 0.9.3 alpha
Simplified app to one preview and launcher setup. Removed color selectors and uninstall preference UI. Preserve Samsung's standard uninstall confirmation as shown in the user's recording, including for upgrades where the former one-tap preference was enabled; optional direct uninstall hook is no longer registered. ParticleEffect, ParticleMath, LauncherHook and RemovalGate are unchanged. Light/dark support remains automatic. Device verification required.

## 0.9.4 alpha
Batch uninstall support targets MultiSelectPanel.onUninstallButtonClick, getSelectedItems, getItemView and ComponentKey methods verified in supplied launcher DEX. Captures selected icons before dialogs, observes current-user package removal, renders confirmed icons as soon as launcher is visible and focused; preserves stock confirmation and package operations. Renderer permits concurrent effects on distinct icons rather than cancelling earlier bursts. Native fallback deduplicated by selected item ID. Does not guarantee Android uninstall timing or change Samsung's native multi-app sequencing. Visual parameters and simplified UI unchanged. Device verification required.

## 0.9.5 RC1
Optional custom confirmation message, limited to 60 Unicode code points. Preserves the stock uninstall question, app identity and buttons. Hook verified against the supplied One UI Home DEX's DisableOrUninstallConfirmDialog.setBodyText(View), isUninstall field and body resource. It only affects that launcher dialog; other Android installer dialogs are unchanged. Empty message is a no-op. Requires LSPosed shared preferences; device visibility and layout not yet validated. No changes to particle renderer, duplicate gate or batch uninstall. CI publishes a prerelease for the release-marked commit after compilation and JVM tests; debug signing may differ between CI runs.

## 0.9.6 RC1
Replace the stock uninstall question, not the app name or buttons. Confirmed in supplied launcher DEX that setBodyText(View) writes disable_confirm_dialog_uninstall_message while setUpTitleView(View) writes the app identity. Fresh XSharedPreferences reload per dialog, so saved edits apply on the next launcher-owned uninstall dialog without restart, once module code is loaded. Separate preference key avoids unexpectedly promoting an older optional subtitle into a title. Empty input restores native localized question. Separate package installer windows are not modified. Actual live preference visibility and dialog behavior need device testing. Animation engine unchanged.

## 0.9.7 RC1
Startup crash mitigation: isolate optional shared preferences initialization until the layout is attached; catch runtime and linkage errors, handle malformed preference types and failed saves. Provide a native-widget fallback if the custom layout fails. Log actual exceptions to AppDeleteFX. Renderer, launcher hooks, title replacement and package removal behavior unchanged. Exact crash cause unknown without device logcat; device validation still required.

## 0.9.8 RC1
Native dark studio UI with animated orbit particles, shaded 3D-look orb, gradient cards, real bubble preview, custom title editor, and clickable S23_Hype Telegram credit. Private local title storage replaces world-readable preferences; read-only ContentProvider accepts title reads only from the module UID or verified One UI Home calling package. No remote writes. Launcher reads fresh title for every supported dialog, after initial module update/restart. If provider is unavailable, stock dialog remains. No changes to ParticleEffect, ParticleMath, LauncherHook, UninstallBridge, BatchRemoval or RemovalGate. The original startup exception has not been captured; new UI avoids prior drawable casts and LSPosed preference access at startup. Device test required; build only, not automatic release for this commit.

## 0.9.9 RC1
Rose anime edition: original vector illustration of an adult woman in tailored fashion, fixed artwork, no orb or preview controls. Native glass cards sample the same background artwork with Android 13+ RuntimeShader edge refraction and subtle chromatic dispersion, with translucent fallback. Private title storage, live title hook, creator link and all launcher animations unchanged. No full system-wide glass claim; shader and layout require device verification.

## 0.9.10 RC1
Recording confirms title saves in the module but stock question still appears. Add setUpViews and exact TextView attachment fallback for the DEX-verified body ID and localized uninstall-message resource, in addition to setBodyText. Read via launcher application context; provider checks actual Binder UID against launcher UID and rejects other packages. Logs installation and successful/failed title reads. No global string replacement or edits to app identity/buttons. No renderer, theme, uninstall or batch logic changes. Cause not established without device LSPosed logs; other installer windows remain unsupported. Initial restart after update required; future title edits read on dialog open.

## 1.0 RC1
Remove experimental custom uninstall title feature: no editor, no provider registered, no title hooks, no shared preference metadata. Native Rose anime artwork and refractive glass creator card, with clickable Telegram channel https://t.me/s23_hype. Retain stock uninstall question, default removal flow, existing particle engine, timing and batch/dedup logic. No new animation changes. Build candidate only; device verification required.
