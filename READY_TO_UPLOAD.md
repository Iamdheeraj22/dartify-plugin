# ✅ Pre-Upload Checklist - Are You Ready to Publish?

## Quick Answer: YES, if you complete these steps! 🚀

---

## Step-by-Step Upload Process

### Phase 1: Certificate Setup (One-Time) ✓

If you followed `CERTIFICATE_FIX.md`, you should have:

- [ ] `private.key` - Your private key
- [ ] `certificate.crt` - Your certificate
- [ ] `chain.crt` - Your certificate chain (copy of certificate.crt)
- [ ] `chain.txt` - Base64 encoded chain
- [ ] `key.txt` - Base64 encoded private key

**Verify you have these files:**
```bash
ls -la private.key certificate.crt chain.crt chain.txt key.txt
```

---

### Phase 2: Set Environment Variables ✓

```bash
# Set the credentials
export CERTIFICATE_CHAIN="$(cat chain.txt)"
export PRIVATE_KEY="$(cat key.txt)"
export PRIVATE_KEY_PASSWORD="your-password"

# Verify they're set
echo "CERTIFICATE_CHAIN length: ${#CERTIFICATE_CHAIN}"
echo "PRIVATE_KEY length: ${#PRIVATE_KEY}"
echo "PASSWORD set: $([[ -n $PRIVATE_KEY_PASSWORD ]] && echo 'YES' || echo 'NO')"
```

**Expected output:**
```
CERTIFICATE_CHAIN length: 1234 (some number > 0)
PRIVATE_KEY length: 3456 (some number > 0)
PASSWORD set: YES
```

---

### Phase 3: Get Marketplace Token ✓

**You still need this!**

1. Go to: https://plugins.jetbrains.com/author/me/tokens
2. Click **Generate New Token**
3. Name: "Dartify Publishing"
4. Scope: Check **"Marketplace"** → **"Upload plugin"**
5. Click **Generate**
6. Copy the token (format: `perm:xxxxxxxxxxxxx`)

**Set the token:**
```bash
export PUBLISH_TOKEN="perm:your-token-here"

# Verify
echo "TOKEN set: $([[ -n $PUBLISH_TOKEN ]] && echo 'YES' || echo 'NO')"
```

---

### Phase 4: Test Build & Sign ✓

```bash
cd /Users/imdheeraj/IdeaProjects/dartify-plugin

# 1. Clean build
./gradlew clean

# 2. Run tests
./gradlew test

# 3. Build plugin
./gradlew buildPlugin

# 4. Sign plugin (THIS TESTS YOUR CERTIFICATES)
./gradlew signPlugin
```

**Check for success:**
```bash
# Unsigned build
ls -lh build/distributions/dartify-plugin-1.0.0.zip

# Signed build (should exist after signPlugin)
ls -lh build/distributions/dartify-plugin-1.0.0-signed.zip
```

**If both files exist, certificates work! ✅**

---

### Phase 5: Manual Test (Recommended) ✓

Before publishing, test the plugin:

1. Open Android Studio
2. Go to **Settings** → **Plugins** → ⚙️ → **Install Plugin from Disk**
3. Select: `build/distributions/dartify-plugin-1.0.0-signed.zip`
4. Click **OK** and restart
5. Test: **Tools** → **Dartify** → **Generate Dart Model**
6. Verify it works correctly
7. Uninstall the plugin (Settings → Plugins → Dartify → Uninstall)

---

### Phase 6: Publish to Marketplace 🚀

**NOW YOU'RE READY!**

```bash
cd /Users/imdheeraj/IdeaProjects/dartify-plugin

# Publish to JetBrains Marketplace
./gradlew publishPlugin
```

**What happens:**
1. Gradle builds the plugin
2. Signs it with your certificate
3. Uploads to JetBrains Marketplace
4. Shows success message

**Expected output:**
```
> Task :publishPlugin
Publishing plugin to the JetBrains Marketplace...
Plugin published successfully!
Plugin URL: https://plugins.jetbrains.com/plugin/xxxxx/dartify--json-to-dart-model-generator

BUILD SUCCESSFUL in 45s
```

---

## Alternative: Manual Upload (If Gradle Fails)

If `./gradlew publishPlugin` doesn't work, you can upload manually:

1. Go to: https://plugins.jetbrains.com/
2. Click **Upload Plugin** (top right)
3. Select: `build/distributions/dartify-plugin-1.0.0-signed.zip`
4. Fill in marketplace details (if prompted)
5. Click **Upload**

---

## Complete Checklist

### ✅ One-Time Setup (Do Once)

- [ ] Certificates generated (private.key, certificate.crt, chain.crt)
- [ ] Base64 files created (chain.txt, key.txt)
- [ ] Environment variables set (CERTIFICATE_CHAIN, PRIVATE_KEY, PRIVATE_KEY_PASSWORD)
- [ ] Marketplace token obtained
- [ ] Token set (PUBLISH_TOKEN)

### ✅ Before Each Release (Every Time)

- [ ] Version updated in `build.gradle.kts`
- [ ] Change notes updated in `build.gradle.kts`
- [ ] All tests pass: `./gradlew test`
- [ ] Plugin builds: `./gradlew buildPlugin`
- [ ] Plugin signs: `./gradlew signPlugin`
- [ ] Manual testing completed
- [ ] Vendor info updated in `plugin.xml` (email, URL)

### ✅ First Release Only

- [ ] Update vendor email in `plugin.xml` (line 10)
  - Change: `imdheeraj@example.com` → your real email
- [ ] Update GitHub URL in `plugin.xml` (line 10)
  - Change: `yourusername` → your GitHub username

### ✅ Publish

- [ ] Run: `./gradlew publishPlugin`
- [ ] Wait for success message
- [ ] Check marketplace: https://plugins.jetbrains.com/
- [ ] Verify plugin appears (may take 10-30 minutes for approval)

---

## Troubleshooting

### Error: "Certificate chain is invalid"
```bash
# Check base64 encoding has no line breaks
cat chain.txt | tr -d '\n' > chain-oneline.txt
export CERTIFICATE_CHAIN="$(cat chain-oneline.txt)"
```

### Error: "Private key password is incorrect"
```bash
# If you didn't set a password, use empty string
export PRIVATE_KEY_PASSWORD=""
```

### Error: "Invalid token"
```bash
# Make sure token starts with "perm:"
export PUBLISH_TOKEN="perm:your-token"

# Regenerate token if expired
# https://plugins.jetbrains.com/author/me/tokens
```

### Error: "Plugin verification failed"
```bash
# Check compatibility
./gradlew verifyPlugin

# If fails, update build.gradle.kts:
# - Check sinceBuild and untilBuild values
# - Update to match your target Android Studio version
```

---

## Quick Command Reference

```bash
# Set all credentials at once
export CERTIFICATE_CHAIN="$(cat chain.txt)"
export PRIVATE_KEY="$(cat key.txt)"
export PRIVATE_KEY_PASSWORD="your-password"
export PUBLISH_TOKEN="perm:your-token"

# Full release workflow
cd /Users/imdheeraj/IdeaProjects/dartify-plugin
./gradlew clean test buildPlugin signPlugin publishPlugin

# Just build and sign (no publish yet)
./gradlew clean buildPlugin signPlugin
```

---

## What Happens After Publishing?

### Immediate (0-5 minutes)
- ✅ Upload completes
- ✅ You get confirmation message
- ✅ Plugin enters review queue

### Review Process (1-48 hours)
- 🔄 JetBrains team reviews your plugin
- 🔄 Automated security scans run
- 🔄 Compatibility verified

### After Approval
- ✅ Plugin appears on marketplace
- ✅ Users can search and install
- ✅ You get email notification
- ✅ Dashboard shows download stats

---

## First Time Publishing?

### Before Clicking Publish:

**Double-check these in `plugin.xml`:**

```bash
# Edit this file first
nano src/main/resources/META-INF/plugin.xml

# Update these lines (around line 10):
<vendor email="YOUR-REAL-EMAIL@gmail.com" 
        url="https://github.com/YOUR-GITHUB-USERNAME/dartify-plugin">
    Dartify Development
</vendor>
```

**Then rebuild:**
```bash
./gradlew clean buildPlugin signPlugin
```

---

## Summary

### Can You Upload After Certificate Setup? **YES!** ✅

**You need:**
1. ✅ Certificates (from CERTIFICATE_FIX.md) - **YOU HAVE THIS**
2. ✅ Environment variables set - **DO THIS NOW**
3. ⏳ Marketplace token - **GET FROM JETBRAINS**
4. ⏳ Vendor info updated - **EDIT plugin.xml**

**Then:**
```bash
./gradlew publishPlugin
```

**And you're done!** 🎉

---

## Time Estimate

- **Certificate setup:** ✅ DONE (you just did this)
- **Get marketplace token:** 2 minutes
- **Update vendor info:** 1 minute
- **Build & sign:** 2 minutes
- **Publish:** 1 minute
- **Total:** ~6 minutes to first publish!

---

**Ready to publish?** Follow this checklist top to bottom! 🚀

**Questions?** See:
- `RELEASE_GUIDE.md` - Complete guide
- `RELEASE_CHECKLIST.md` - Step-by-step checklist
- `CERTIFICATE_FIX.md` - Certificate help
