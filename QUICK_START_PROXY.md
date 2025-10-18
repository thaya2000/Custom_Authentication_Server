# Quick Start Guide - Proxy Configuration

## Your Current Setup

Your proxy configuration in `.env`:

```properties
HTTP_PROXY_HOST=10.50.225.222
HTTP_PROXY_PORT=3128
```

## What Was Changed

### 1. Created `ProxyConfig.java`

- Location: `Backend/user-service/src/main/java/com/user/userservice/config/ProxyConfig.java`
- Automatically detects proxy settings from environment variables
- Configures OAuth2 client to use proxy for GitHub authentication
- Handles the proxy URL parsing (removes http:// prefix automatically)

### 2. Updated `application.properties`

- Added proxy property mappings:
  - `http.proxy.host`
  - `http.proxy.port`
  - `http.non.proxy.hosts`

### 3. Updated Documentation

- Enhanced `PROXY_CONFIG.md` with specific instructions for your setup

## How to Use

### Step 1: Verify .env File

Make sure your `.env` file in the project root has:

```properties
HTTP_PROXY_HOST=10.50.225.222
HTTP_PROXY_PORT=3128
HTTP_NON_PROXY_HOSTS=localhost|127.*|[::1]|*.local
```

**Important:** Remove the `http://` prefix from `HTTP_PROXY_HOST`

### Step 2: Rebuild the Application

```bash
cd Backend/user-service
./mvnw clean install -DskipTests
```

### Step 3: Start the Application

```bash
./mvnw spring-boot:run
```

### Step 4: Test GitHub Login

1. Open browser and go to `http://localhost:8080`
2. Click "Login with GitHub"
3. You should be redirected to GitHub successfully
4. After authorization, you should be redirected back to your app

## What to Look For in Logs

**Success indicators:**

```
INFO ... - Configuring OAuth2 client with proxy: 10.50.225.222:3128
INFO ... - Configuring WebClient with proxy: 10.50.225.222:3128
DEBUG ... - Redirecting to https://github.com/login/oauth/authorize...
```

**No more errors like:**

```
❌ I/O error on POST request for "https://github.com/login/oauth/access_token": github.com
```

## Switching Networks

### When on Normal Network (Home, Coffee Shop, etc.)

Edit `.env` and comment out proxy settings:

```properties
# HTTP_PROXY_HOST=10.50.225.222
# HTTP_PROXY_PORT=3128
```

**OR use the helper script:**

```powershell
.\switch-proxy.ps1 -Mode disable
```

Then restart the application - it will work WITHOUT proxy! ✅

### When Behind Proxy (University, Office)

Uncomment the proxy settings:

```properties
HTTP_PROXY_HOST=10.50.225.222
HTTP_PROXY_PORT=3128
```

**OR use the helper script:**

```powershell
.\switch-proxy.ps1 -Mode enable
```

Then restart the application - it will work WITH proxy! ✅

### The Application Auto-Detects! 🎯

- **If proxy settings are present** → Uses proxy automatically
- **If proxy settings are empty/commented** → Works normally without proxy
- **No code changes needed** - just update `.env` and restart!

**You can test it now:**

1. Comment out proxy in `.env`
2. Restart the app
3. Try GitHub login - it should work on normal network too!

## Troubleshooting

### Still getting errors?

1. **Check .env file format** - No `http://` prefix in HOST
2. **Restart the application** - Changes require restart
3. **Check proxy accessibility** - Try: `curl -x http://10.50.225.222:3128 https://github.com`
4. **Review logs** - Look for "Configuring OAuth2 client with proxy" message

### Application won't start?

1. Run `./mvnw clean install` to rebuild
2. Check for compilation errors
3. Ensure Java 21 is installed

## Technical Summary

The solution works by:

1. Reading proxy settings from environment variables (`.env` file)
2. Configuring Spring's OAuth2 client to use these proxy settings
3. Setting Java system properties for HTTP/HTTPS proxy
4. Using Reactor Netty's proxy support for WebClient

No code changes needed when switching networks - just update `.env` file!

## Need Help?

- See full documentation: `Backend/user-service/PROXY_CONFIG.md`
- Check application logs for detailed error messages
- Verify GitHub OAuth app settings in your GitHub account
