# Release Configuration Guide

## Overview

This project is now configured for JetBrains Marketplace publishing with proper plugin signing and release management.

---

## 🔐 Plugin Signing

### Why Sign?

JetBrains Marketplace **requires** signed plugins for:
- Security verification
- User trust
- Automatic updates
- Professional credibility

### Required Certificates

You need:
1. **Certificate Chain** (public certificates)
2. **Private Key** (your signing key)
3. **Private Key Password** (to protect the key)

---

## 📋 Setup Instructions

### Step 1: Generate Signing Certificates

#### Option A: Using JetBrains Account (Recommended)

1. Go to https://plugins.jetbrains.com/author/me
2. Navigate to **Certificates** section
3. Generate a new certificate chain
4. Download the certificate chain and private key

#### Option B: Using OpenSSL (Manual - Self-Signed Certificate)

```bash
# Generate private key
openssl genrsa -out private.key 4096

# Generate certificate signing request
openssl req -new -key private.key -out certificate.csr \
  -subj "/C=US/ST=State/L=City/O=Organization/CN=Your Name"

# Generate self-signed certificate (valid for 10 years)
openssl x509 -req -days 3650 -in certificate.csr \
  -signkey private.key -out certificate.crt

# For self-signed certificate, the chain is just the certificate itself
cp certificate.crt chain.crt

# Note: If you have intermediate and root certificates from a CA, use:
# cat certificate.crt intermediate.crt root.crt > chain.crt
```

### Step 2: Encode Certificates to Base64

```bash
# Encode certificate chain
base64 -i chain.crt -o chain.txt

# Encode private key
base64 -i private.key -o key.txt

# Copy the contents of chain.txt and key.txt
```

### Step 3: Configure Credentials

#### Option A: Environment Variables (Recommended for CI/CD)

```bash
# macOS/Linux
export CERTIFICATE_CHAIN="$(cat chain.txt)"
export PRIVATE_KEY="$(cat key.txt)"
export PRIVATE_KEY_PASSWORD="your-password"
export PUBLISH_TOKEN="perm:your-jetbrains-token"

# Windows PowerShell
$env:CERTIFICATE_CHAIN = Get-Content chain.txt -Raw
$env:PRIVATE_KEY = Get-Content key.txt -Raw
$env:PRIVATE_KEY_PASSWORD = "your-password"
$env:PUBLISH_TOKEN = "perm:your-jetbrains-token"
```

#### Option B: Local gradle.properties (NOT for version control)

Create `~/.gradle/gradle.properties` or local `gradle.properties`:

```properties
certificateChain=<paste base64 chain here>
privateKey=<paste base64 key here>
privateKeyPassword=your-password
publishToken=perm:your-jetbrains-token
```

**⚠️ IMPORTANT:** Never commit credentials to version control!

### Step 4: Get Marketplace Token

1. Go to https://plugins.jetbrains.com/author/me/tokens
2. Click **Generate New Token**
3. Name: "Dartify Publishing"
4. Scopes: Select "Marketplace" → "Upload plugin"
5. Copy the token (starts with `perm:`)

---

## 🚀 Build & Release Commands

### Build Plugin (unsigned)

```bash
./gradlew clean buildPlugin
```

Output: `build/distributions/dartify-plugin-1.0.0.zip`

### Sign Plugin

```bash
./gradlew signPlugin
```

Output: `build/distributions/dartify-plugin-1.0.0-signed.zip`

**Note:** Requires signing credentials to be configured.

### Verify Plugin Compatibility

```bash
./gradlew verifyPlugin
```

Tests the plugin against specified IDE versions.

### Publish to Marketplace

```bash
./gradlew publishPlugin
```

**⚠️ This will publish to production!** Make sure you're ready.

---

## 📦 Gradle Tasks Reference

| Task | Description | Requires Signing | Requires Token |
|------|-------------|------------------|----------------|
| `buildPlugin` | Creates unsigned ZIP | No | No |
| `signPlugin` | Signs the plugin ZIP | Yes | No |
| `verifyPlugin` | Tests compatibility | No | No |
| `publishPlugin` | Publishes to marketplace | Yes | Yes |
| `buildSearchableOptions` | Generates searchable options | No | No |

---

## 🔄 Release Workflow

### Development Builds

```bash
# Build and test locally
./gradlew clean build test

# Create unsigned distribution
./gradlew buildPlugin

# Test in IDE
# Go to Plugins → Install Plugin from Disk
```

### Beta/RC Releases

```bash
# Update version in build.gradle.kts
version = "1.0.0-beta.1"

# Update channel in build.gradle.kts
channels.set(listOf("beta"))

# Build, sign, and publish
./gradlew clean buildPlugin signPlugin publishPlugin
```

### Production Releases

```bash
# Update version in build.gradle.kts
version = "1.0.0"

# Ensure channel is default
channels.set(listOf("default"))

# Build, sign, and publish
./gradlew clean buildPlugin signPlugin publishPlugin
```

---

## 📊 Version Strategy

### Semantic Versioning (MAJOR.MINOR.PATCH)

**Format:** `X.Y.Z`

- **MAJOR (X):** Breaking changes, incompatible API changes
- **MINOR (Y):** New features, backward-compatible
- **PATCH (Z):** Bug fixes, backward-compatible

**Examples:**
- `1.0.0` - Initial release
- `1.1.0` - Added new features
- `1.1.1` - Bug fixes
- `2.0.0` - Breaking changes

### Pre-release Versions

- **Alpha:** `1.0.0-alpha.1` (early testing)
- **Beta:** `1.0.0-beta.1` (feature complete, testing)
- **RC:** `1.0.0-rc.1` (release candidate)

### Channel Strategy

| Channel | Purpose | Version Example |
|---------|---------|-----------------|
| `default` | Stable releases | `1.0.0` |
| `beta` | Beta testing | `1.1.0-beta.1` |
| `alpha` | Early access | `1.2.0-alpha.1` |
| `eap` | Experimental | `2.0.0-eap.1` |

---

## 🔒 Security Best Practices

### What to Keep Secret

**Never commit to Git:**
- ❌ Certificate chain (base64)
- ❌ Private key (base64)
- ❌ Private key password
- ❌ Marketplace token
- ❌ Local gradle.properties with credentials

### What's Safe to Commit

**Safe for Git:**
- ✅ build.gradle.kts (contains placeholders only)
- ✅ gradle.properties (with commented examples)
- ✅ This documentation
- ✅ Public plugin metadata

### .gitignore Configuration

Ensure these are in `.gitignore`:

```
# Local Gradle properties (credentials)
gradle.properties.local
local.properties

# Certificate files
*.key
*.crt
*.csr
*.pem
*.p12
*.jks
chain.txt
key.txt
```

---

## 🔧 Configuration Files

### build.gradle.kts

**Signing Configuration:**
```kotlin
signing {
    certificateChain.set(providers.environmentVariable("CERTIFICATE_CHAIN")
        .orElse(providers.gradleProperty("certificateChain")))
    privateKey.set(providers.environmentVariable("PRIVATE_KEY")
        .orElse(providers.gradleProperty("privateKey")))
    password.set(providers.environmentVariable("PRIVATE_KEY_PASSWORD")
        .orElse(providers.gradleProperty("privateKeyPassword")))
}
```

**Publishing Configuration:**
```kotlin
publishing {
    token.set(providers.environmentVariable("PUBLISH_TOKEN")
        .orElse(providers.gradleProperty("publishToken")))
    channels.set(listOf("default"))
}
```

### gradle.properties

**Development Settings:**
```properties
org.gradle.configuration-cache=true
org.gradle.caching=true
org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m
org.gradle.parallel=true
```

---

## 🧪 Testing Before Release

### Pre-flight Checklist

- [ ] All tests pass: `./gradlew test`
- [ ] Plugin builds: `./gradlew buildPlugin`
- [ ] Plugin verifies: `./gradlew verifyPlugin`
- [ ] Manual testing in Android Studio
- [ ] Version updated in build.gradle.kts
- [ ] Change notes updated in build.gradle.kts
- [ ] README.md updated
- [ ] CHANGES.md updated

### Manual Testing

1. Build plugin: `./gradlew buildPlugin`
2. Open Android Studio
3. Go to **Settings → Plugins → ⚙️ → Install Plugin from Disk**
4. Select `build/distributions/dartify-plugin-1.0.0.zip`
5. Restart IDE
6. Test all features:
   - Tools → Dartify → Generate Dart Model
   - JSON input and validation
   - Dart code generation
   - File creation
   - Null-safety toggle

---

## 📱 CI/CD Integration

### GitHub Actions Example

```yaml
name: Build and Publish

on:
  push:
    tags:
      - 'v*'

jobs:
  publish:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Setup Java
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
      
      - name: Build Plugin
        run: ./gradlew buildPlugin
      
      - name: Sign Plugin
        env:
          CERTIFICATE_CHAIN: ${{ secrets.CERTIFICATE_CHAIN }}
          PRIVATE_KEY: ${{ secrets.PRIVATE_KEY }}
          PRIVATE_KEY_PASSWORD: ${{ secrets.PRIVATE_KEY_PASSWORD }}
        run: ./gradlew signPlugin
      
      - name: Publish Plugin
        env:
          PUBLISH_TOKEN: ${{ secrets.PUBLISH_TOKEN }}
        run: ./gradlew publishPlugin
```

### Required GitHub Secrets

Add these in **Settings → Secrets and variables → Actions**:
- `CERTIFICATE_CHAIN` - Base64 encoded certificate chain
- `PRIVATE_KEY` - Base64 encoded private key
- `PRIVATE_KEY_PASSWORD` - Private key password
- `PUBLISH_TOKEN` - JetBrains Marketplace token

---

## 🐛 Troubleshooting

### Certificate Generation Issues

```
Problem: cat: intermediate.crt: No such file or directory
Solution: For self-signed certificates, you don't have intermediate/root certs.
          Just use: cp certificate.crt chain.crt
          The chain is only the single certificate.
```

### Build Fails

```
Problem: Plugin verification failed
Solution: Check IDE compatibility in build.gradle.kts
```

### Signing Fails

```
Problem: Invalid certificate chain
Solution: Verify base64 encoding is correct, no line breaks
```

### Publishing Fails

```
Problem: 401 Unauthorized
Solution: Check PUBLISH_TOKEN is valid and has correct scopes
```

### Token Issues

```
Problem: Token expired
Solution: Generate new token at https://plugins.jetbrains.com/author/me/tokens
```

---

## 📚 Resources

### Official Documentation

- [IntelliJ Platform Plugin SDK](https://plugins.jetbrains.com/docs/intellij/)
- [IntelliJ Platform Gradle Plugin](https://github.com/JetBrains/intellij-platform-gradle-plugin)
- [Plugin Signing Guide](https://plugins.jetbrains.com/docs/intellij/plugin-signing.html)
- [Publishing Plugins](https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html)

### Tools

- [JetBrains Marketplace](https://plugins.jetbrains.com/)
- [Plugin Certificate Management](https://plugins.jetbrains.com/author/me)
- [Token Management](https://plugins.jetbrains.com/author/me/tokens)

---

## ✅ Current Configuration Status

**build.gradle.kts:**
- ✅ Plugin signing configured
- ✅ Marketplace publishing configured
- ✅ Plugin verification configured
- ✅ Build tasks configured
- ✅ Follows IntelliJ Platform best practices

**gradle.properties:**
- ✅ Build optimization enabled
- ✅ Configuration cache enabled
- ✅ Credential placeholders documented
- ✅ No secrets committed

**Project Status:**
- ✅ Ready for local builds
- ✅ Ready for signing (after credentials setup)
- ✅ Ready for publishing (after credentials setup)
- ⚠️ Requires: Signing certificates and marketplace token

---

## 🚀 Quick Start (First-Time Setup)

1. **Generate Certificates:**
   - Go to https://plugins.jetbrains.com/author/me
   - Generate certificate chain

2. **Get Marketplace Token:**
   - Go to https://plugins.jetbrains.com/author/me/tokens
   - Generate new token with "Upload plugin" scope

3. **Set Environment Variables:**
   ```bash
   export CERTIFICATE_CHAIN="<your-base64-chain>"
   export PRIVATE_KEY="<your-base64-key>"
   export PRIVATE_KEY_PASSWORD="<your-password>"
   export PUBLISH_TOKEN="perm:<your-token>"
   ```

4. **Build and Test:**
   ```bash
   ./gradlew clean buildPlugin
   # Test manually in Android Studio
   ```

5. **Sign and Publish:**
   ```bash
   ./gradlew signPlugin publishPlugin
   ```

**Done!** Your plugin is now live on JetBrains Marketplace.

---

**Last Updated:** February 5, 2026  
**Configuration Version:** 1.0.0  
**Status:** Production Ready ✅
