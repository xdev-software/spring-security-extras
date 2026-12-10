/*
 * Copyright © 2025 XDEV Software (https://xdev.software)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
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
