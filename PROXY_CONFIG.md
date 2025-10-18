# Proxy Configuration for OAuth2 Login

This document explains how to configure the User Service to work behind a proxy server for GitHub OAuth2 login.

## Problem

When the application is behind a corporate or institutional proxy server, OAuth2 login (especially GitHub) fails with an error like:

```
An error occurred while attempting to retrieve the OAuth 2.0 Access Token Response:
I/O error on POST request for "https://github.com/login/oauth/access_token": github.com
```

## Solution

The application has been configured to support proxy settings for OAuth2 authentication.

## Configuration Methods

### Method 1: Using .env File (Recommended for Development)

1. Edit the `.env` file in the project root directory
2. Set the proxy configuration (without `http://` prefix):

```properties
# For proxy WITHOUT authentication
HTTP_PROXY_HOST=10.50.225.222
HTTP_PROXY_PORT=3128
HTTP_NON_PROXY_HOSTS=localhost|127.*|[::1]|*.local
```

**Important:**

- Do NOT include `http://` or `https://` in the `HTTP_PROXY_HOST`
- Use just the IP address or hostname
- Remove username/password lines if your proxy doesn't require authentication

### Method 2: Using Environment Variables

Set these environment variables before starting the application:

**Windows (PowerShell):**

```powershell
$env:HTTP_PROXY_HOST="10.50.225.222"
$env:HTTP_PROXY_PORT="3128"
$env:HTTP_NON_PROXY_HOSTS="localhost|127.*|[::1]"
```

**Windows (CMD):**

```cmd
set HTTP_PROXY_HOST=10.50.225.222
set HTTP_PROXY_PORT=3128
set HTTP_NON_PROXY_HOSTS=localhost|127.*|[::1]
```

**Linux/Mac:**

```bash
export HTTP_PROXY_HOST=10.50.225.222
export HTTP_PROXY_PORT=3128
export HTTP_NON_PROXY_HOSTS="localhost|127.*|[::1]"
```

**Note:** Only include username/password if your proxy requires authentication.

### Method 3: Application Properties

Directly edit `application.properties`:

```properties
http.proxy.host=10.50.225.222
http.proxy.port=3128
http.non.proxy.hosts=localhost|127.*|[::1]
```

**⚠️ Warning:** Don't commit sensitive proxy credentials to version control!

## Configuration Parameters

| Parameter              | Required               | Description                                   | Example                            |
| ---------------------- | ---------------------- | --------------------------------------------- | ---------------------------------- |
| `HTTP_PROXY_HOST`      | Yes (when using proxy) | Proxy server hostname or IP (without http://) | `10.50.225.222`                    |
| `HTTP_PROXY_PORT`      | Yes (when using proxy) | Proxy server port                             | `8080`, `3128`                     |
| `HTTP_NON_PROXY_HOSTS` | No                     | Hosts to bypass proxy (pipe-separated)        | `localhost\|127.*\|[::1]\|*.local` |

**Note:** Username and password parameters are only needed if your proxy requires authentication.

## How to Find Your Proxy Settings

### Windows

1. Open **Settings** → **Network & Internet** → **Proxy**
2. Look for "Manual proxy setup" section
3. Note the proxy address and port

### From Browser

1. Open browser settings
2. Search for "Proxy settings"
3. Check manual proxy configuration

### From System Administrator

Contact your IT department for:

- Proxy server address
- Proxy port
- Authentication credentials (if required)

## Testing the Configuration

1. **Set up the proxy configuration** using one of the methods above

2. **Restart the application**:

   ```bash
   ./mvnw spring-boot:run
   ```

3. **Test GitHub OAuth2 login**:

   - Navigate to `http://localhost:8080`
   - Click "Login with GitHub"
   - You should be redirected to GitHub authorization page
   - After authorization, you should be redirected back successfully

4. **Check logs** for successful connection:
   ```
   DEBUG ... DefaultRedirectStrategy : Redirecting to https://github.com/login/oauth/authorize...
   ```
   No I/O errors should appear.

## Troubleshooting

### Issue: Still getting I/O errors

**Solution:**

- Verify proxy host and port are correct
- Check if proxy requires authentication
- Ensure proxy credentials are correct
- Check firewall settings

### Issue: Works without proxy, fails with proxy

**Solution:**

- Verify `HTTP_NON_PROXY_HOSTS` includes localhost
- Test proxy connection: `curl -x http://proxy:port https://github.com`

### Issue: Authentication failure

**Solution:**

- Verify proxy username and password
- Check if proxy requires domain: `DOMAIN\\username`
- Contact IT for correct authentication method

### Issue: Connection timeout

**Solution:**

- Verify proxy server is reachable
- Check network connectivity
- Ensure GitHub is not blocked by proxy/firewall

## Development vs Production

### Development (Local Network)

- Leave proxy settings empty/commented
- Application works without proxy configuration

### Behind Proxy (Corporate/University Network)

- Configure proxy settings as shown above
- Application routes OAuth2 requests through proxy

### Production (Cloud Deployment)

- Usually no proxy needed
- If needed, use environment variables for configuration

## Security Best Practices

1. **Never commit credentials**:

   - Add `.env` to `.gitignore`
   - Use environment variables in production

2. **Use encrypted passwords**:

   - Consider using Spring Cloud Config with encryption
   - Use secret management services (AWS Secrets Manager, Azure Key Vault)

3. **Rotate credentials regularly**:
   - Update proxy passwords when changed by IT
   - Update OAuth2 client secrets periodically

## Additional Resources

- [Spring Security OAuth2 Client Documentation](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html)
- [Spring Boot Proxy Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/deployment.html#deployment.installing.nix-services.script-customization-when-it-runs)
- [GitHub OAuth Apps Documentation](https://docs.github.com/en/developers/apps/building-oauth-apps)

## Support

If you continue experiencing issues:

1. Check application logs with DEBUG level enabled
2. Verify proxy connectivity: `telnet proxy.company.com 8080`
3. Contact your IT department for proxy support
4. Review GitHub OAuth app settings in GitHub Developer Settings
