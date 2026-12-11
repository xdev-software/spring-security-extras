# Vaadin

Secures [Vaadin (Flow)](https://github.com/vaadin/platform).

## Improvements

The overall goal is to
* give Spring Security full access control before any requests are processed by Vaadin
* only create Vaadin Sessions when they are really needed - as these are rather heavy (Vaadin stores the state of the UI in these)
  * optionally optimize the created VaadinSessions and try to remove them when they are no longer needed
* make Vaadin's ``VaadinWebSecurity``/``VaadinSecurityConfigurer`` better customizable

## Requirements

* ``com.vaadin:vaadin-spring`` must be provided manually (only included with scope ``provided`` by default to prevent versioning conflicts)

## Usage

```java
@EnableWebSecurity
@Configuration
public class MainWebSecurity
{
    @Bean
    protected SecurityFilterChain mainSecurityFilterChain(
        final HttpSecurity http,
        final OAuth2CookieRememberMeServices cookieRememberMeServices,
        final OAuth2RefreshFilter oAuth2RefreshFilter,
        final CSPGenerator cspGenerator,
        final CookieBasedRememberRedirectOAuth2LoginProvider rememberLoginProvider,
        final OAuth2LoginUrlStoreAdapter oAuth2LoginUrlStoreAdapter,
        final HstsApplier hstsApplier)
        throws Exception
    {
        http
            .headers(h -> hstsApplier.apply(h)
                .contentSecurityPolicy(p -> p.policyDirectives(cspGenerator.buildCSP()))
                .contentTypeOptions(Customizer.withDefaults())
                .referrerPolicy(p -> p.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN)))
            .oauth2Login(c -> {
                c.defaultSuccessUrl("/" + MainView.NAV);
                rememberLoginProvider.configureOAuth2Login(c);
                oAuth2LoginUrlStoreAdapter.postProcess(c);
            })
            .logout(rememberLoginProvider::configureOAuth2Logout)
            .addFilterBefore(oAuth2RefreshFilter, AnonymousAuthenticationFilter.class);
        
        cookieRememberMeServices.install(http);
        
        return http
            .with(new TotalVaadinFlowSecurityConfigurer(), Customizer.withDefaults())
            .build();
    }
}
```

### About handling logouts

When CSRF is completely disabled (e.g. when no `VaadinCSRFDisableRequestMatcherProvider` is present) and the browser navigates from a Vaadin page to `/logout`, Vaadin will detect the navigation and may send XHR requests AFTER the logout was already done.<br/>
These XHR requests will fail with `401 Unauthorized` which might cause `xhrAdapter.js` to try to reload the (old) page because - according to the browser - it's still on the original Vaadin page.

There are measures are in place that try to prevent this - like detecting `beforeunload` (however this is not supported by iOS browsers).<br/>
It's therefore STRONGLY recommended to NOT disable CSRF for the logout page so that Spring's "Confirm Logout" page shows up. The "Confirm Logout" page prevents this problem because it gives Vaadin a moment to finalize it's requests and fully unload.

## Other automatically on-demand applied modules

### CSP

Contains a pre-defined [Content Security Policy](../csp/) for Vaadin.

### CSRF

Whitelists CSRF requests that should not be processed by Vaadin.

### XHR Reload

Forces a page reload (for XHR requests) when the authentication expires (401).
