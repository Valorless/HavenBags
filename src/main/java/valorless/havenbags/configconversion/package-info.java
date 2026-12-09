/**
 * Versioned configuration and data migrations for HavenBags.
 * <p>
 * Converters in this package run during startup when an older
 * {@code config-version} is detected. They perform one-time upgrades,
 * restructure legacy keys/files, and preserve compatibility between
 * plugin releases.
 */
package valorless.havenbags.configconversion;