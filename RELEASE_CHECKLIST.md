# 🚀 Release Checklist

## Pre-Release Configuration (One-Time Setup)

### 1. Get Signing Certificates
- [ ] Go to https://plugins.jetbrains.com/author/me
- [ ] Navigate to **Certificates** section
- [ ] Generate new certificate chain
- [ ] Download certificate chain and private key
- [ ] Convert to base64 format

### 2. Get Marketplace Token
- [ ] Go to https://plugins.jetbrains.com/author/me/tokens
- [ ] Click **Generate New Token**
- [ ] Name: "Dartify Publishing"
- [ ] Scope: Marketplace → Upload plugin
- [ ] Copy token (starts with `perm:`)

### 3. Configure Credentials

**Option A: Environment Variables (Recommended)**
```bash
export CERTIFICATE_CHAIN="<base64-certificate-chain>"
export PRIVATE_KEY="<base64-private-key>"
export PRIVATE_KEY_PASSWORD="<your-password>"
export PUBLISH_TOKEN="perm:<your-token>"
```

**Option B: Local gradle.properties**
Create `~/.gradle/gradle.properties` (NOT in project):
```properties
certificateChain=<base64-certificate-chain>
privateKey=<base64-private-key>
privateKeyPassword=<your-password>
publishToken=perm:<your-token>
```

---

## Release Process

### Step 1: Prepare Release
- [ ] Update version in `build.gradle.kts`: `version = "1.0.0"`
- [ ] Update change notes in `build.gradle.kts`
- [ ] Update CHANGES.md or CHANGELOG.md
- [ ] Update README.md if needed
- [ ] Commit all changes

### Step 2: Build & Test
```bash
# Run all tests
./gradlew clean test

# Build plugin
./gradlew buildPlugin

# Verify compatibility
./gradlew verifyPlugin
```

- [ ] All tests pass
- [ ] Build succeeds
- [ ] Verification passes
- [ ] Manual testing completed

### Step 3: Manual Testing
- [ ] Install plugin from disk in Android Studio
- [ ] Test: Tools → Dartify → Generate Dart Model
- [ ] Test: JSON input validation
- [ ] Test: Dart code generation
- [ ] Test: File creation
- [ ] Test: Null-safety toggle
- [ ] Test: Copy to clipboard
- [ ] Uninstall test plugin

### Step 4: Sign Plugin
```bash
./gradlew signPlugin
```
- [ ] Signing completes without errors
- [ ] Check `build/distributions/dartify-plugin-1.0.0-signed.zip` exists

### Step 5: Publish to Marketplace
```bash
./gradlew publishPlugin
```
- [ ] Publishing completes successfully
- [ ] Check JetBrains Marketplace for new version
- [ ] Verify plugin page updated

### Step 6: Tag Release
```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```
- [ ] Tag created
- [ ] Tag pushed to remote

---

## Build Commands Quick Reference

| Command | Description |
|---------|-------------|
| `./gradlew clean` | Clean build directory |
| `./gradlew build` | Full build with tests |
| `./gradlew test` | Run all tests |
| `./gradlew buildPlugin` | Create unsigned ZIP |
| `./gradlew signPlugin` | Sign plugin ZIP |
| `./gradlew verifyPlugin` | Verify compatibility |
| `./gradlew publishPlugin` | Publish to marketplace |

---

## Version Numbering

### Semantic Versioning (X.Y.Z)
- **X (Major):** Breaking changes
- **Y (Minor):** New features (backward-compatible)
- **Z (Patch):** Bug fixes (backward-compatible)

### Examples
- `1.0.0` - Initial stable release
- `1.1.0` - Added new features
- `1.1.1` - Bug fixes
- `2.0.0` - Breaking changes

### Pre-releases
- `1.0.0-alpha.1` - Alpha testing
- `1.0.0-beta.1` - Beta testing
- `1.0.0-rc.1` - Release candidate

---

## Publishing Channels

### Update in build.gradle.kts:

**Stable Release (Production):**
```kotlin
channels.set(listOf("default"))
```

**Beta Release:**
```kotlin
channels.set(listOf("beta"))
```

**Alpha Release:**
```kotlin
channels.set(listOf("alpha"))
```

---

## Troubleshooting

### Build Fails
**Problem:** Tests failing
- Check test output: `./gradlew test --info`
- Fix failing tests
- Run tests again

### Signing Fails
**Problem:** Invalid certificate chain
- Verify base64 encoding (no line breaks)
- Check environment variables are set
- Verify password is correct

### Publishing Fails
**Problem:** 401 Unauthorized
- Check PUBLISH_TOKEN is set correctly
- Verify token has "Upload plugin" scope
- Generate new token if expired

### Verification Fails
**Problem:** Plugin incompatible with target IDE
- Check sinceBuild and untilBuild in build.gradle.kts
- Update IDE version in pluginVerification block
- Test manually in target IDE version

---

## Security Reminders

### ⚠️ NEVER Commit:
- ❌ Certificate chain (base64)
- ❌ Private key (base64)
- ❌ Private key password
- ❌ Marketplace token
- ❌ Files: *.key, *.crt, *.pem, chain.txt, key.txt

### ✅ Safe to Commit:
- ✅ build.gradle.kts (with placeholders)
- ✅ gradle.properties (with comments only)
- ✅ Documentation files
- ✅ .gitignore

---

## First Release Checklist

### Before First Publish:
- [ ] Plugin ID is unique: `com.dartify.plugin`
- [ ] Vendor info updated in plugin.xml (email, URL)
- [ ] Description is marketplace-ready
- [ ] Version is `1.0.0` (not SNAPSHOT)
- [ ] Change notes are descriptive
- [ ] README.md is complete
- [ ] License file exists (if open source)
- [ ] Icon added (optional but recommended)
- [ ] Screenshots prepared (optional but recommended)

### Marketplace Setup:
- [ ] JetBrains account created
- [ ] Verified email address
- [ ] Organization/vendor created (if needed)
- [ ] Certificates generated
- [ ] Token created with correct scopes

---

## Post-Release Tasks

### After Publishing:
- [ ] Verify plugin appears on marketplace
- [ ] Test installation from marketplace
- [ ] Announce release (Twitter, Reddit, Discord)
- [ ] Update GitHub README with marketplace badge
- [ ] Monitor reviews and feedback
- [ ] Respond to issues and questions

### Monitoring:
- [ ] Check download statistics
- [ ] Read user reviews
- [ ] Monitor issue tracker
- [ ] Track compatibility reports

---

## Gradle Configuration Files

### build.gradle.kts (Already Configured)
```kotlin
✅ Plugin signing block added
✅ Publishing block added
✅ Verification block configured
✅ Build tasks optimized
✅ Follows IntelliJ Platform best practices
```

### gradle.properties (Already Configured)
```properties
✅ Build optimizations enabled
✅ Configuration cache enabled
✅ Credential placeholders documented
✅ No secrets included
```

### .gitignore (Already Updated)
```
✅ Certificate files ignored
✅ Key files ignored
✅ Token files ignored
✅ Local gradle.properties ignored
```

---

## Status: ✅ Ready for Release

**Configuration:** Complete  
**Security:** Hardened  
**Documentation:** Comprehensive  
**Next Step:** Set up credentials and publish!

---

## Quick Commands for Release

```bash
# Full release process
./gradlew clean test buildPlugin signPlugin publishPlugin

# Build only (no publish)
./gradlew clean test buildPlugin signPlugin

# Test before release
./gradlew clean test verifyPlugin
```

---

**For detailed instructions, see:** `RELEASE_GUIDE.md`
