package software.xdev.sse.vaadin.xhrreload;

import java.util.Objects;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import software.xdev.sse.vaadin.xhrreload.config.XHRReloadConfig;


public class ReloadingHttpStatusEntryPoint implements AuthenticationEntryPoint
{
	private final HttpStatus httpStatus;
	private final XHRReloadConfig config;
	
	public ReloadingHttpStatusEntryPoint(
		final HttpStatus httpStatus,
		final XHRReloadConfig config)
	{
		this.httpStatus = Objects.requireNonNull(httpStatus);
		this.config = Objects.requireNonNull(config);
	}
	
	@Override
	public void commence(
		final HttpServletRequest request,
		final HttpServletResponse response,
		final AuthenticationException authException)
	{
		response.setStatus(this.httpStatus.value());
		response.setHeader(this.config.getHeader(), "1");
	}
}
