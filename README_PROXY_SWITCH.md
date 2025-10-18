# 🔄 Network Switcher - Quick Commands

Use these commands to quickly switch between proxy and non-proxy modes.

## PowerShell Commands

### Enable Proxy (University/Office Network)

```powershell
.\switch-proxy.ps1 -Mode enable
.\mvnw spring-boot:run
```

### Disable Proxy (Home/Direct Internet)

```powershell
.\switch-proxy.ps1 -Mode disable
.\mvnw spring-boot:run
```

## Manual Method

### Enable Proxy

1. Open `.env` file (project root)
2. Uncomment these lines:
   ```properties
   HTTP_PROXY_HOST=10.50.225.222
   HTTP_PROXY_PORT=3128
   ```
3. Save and restart application

### Disable Proxy

1. Open `.env` file (project root)
2. Comment out these lines:
   ```properties
   # HTTP_PROXY_HOST=10.50.225.222
   # HTTP_PROXY_PORT=3128
   ```
3. Save and restart application

## Verify Current Mode

Check application logs on startup:

**Proxy Enabled:**

```
INFO - Configuring OAuth2 client with proxy: 10.50.225.222:3128
INFO - Configuring WebClient with proxy: 10.50.225.222:3128
```

**Proxy Disabled:**

```
INFO - No proxy configuration detected. Using default OAuth2 client.
INFO - No proxy configuration detected. Using default WebClient.
```

## 🎯 Remember

- Always **restart the application** after changing `.env`
- The application **auto-detects** the network mode
- No code changes needed - just configuration!

---

For detailed documentation, see:

- `QUICK_START_PROXY.md` - Quick reference guide
- `PROXY_CONFIG.md` - Complete documentation
- `SUMMARY.md` - Project summary
