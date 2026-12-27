package id.dhloader;

/**
 * Design notes for a possible later injection prototype. This class performs no injection.
 * Loading Minecraft's private dex or native libraries has not been implemented or verified.
 */
final class InjectionPlan {
    private InjectionPlan() {}

    // TODO (stage 2): research package/version-specific access to MCBE APK dex and native .so.
    // TODO (stage 2): prototype a separate ClassLoader for Minecraft dex, with explicit compatibility checks.
    // TODO (stage 2): investigate loading our own native .so and required linker/ABI constraints.
    // TODO (stage 2): document that Android sandboxing, app signing, and MCBE updates may block this.
    // Stage 1 always launches MCBE through its ordinary launcher intent.
}
