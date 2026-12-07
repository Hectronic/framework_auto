/*
 * framework_auto - E2E Web Test Automation Framework
 * Copyright (C) 2026 Hector Alvarez
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.hectoralvarez.automatedtests.demo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Lightweight embedded HTTP server serving static HTML pages from
 * {@code src/test/resources/demo-site/} on an ephemeral localhost port for
 * deterministic, offline E2E smoke tests.
 */
public final class LocalDemoServer implements AutoCloseable {

	private final HttpServer server;

	private LocalDemoServer(HttpServer server) {
		this.server = server;
	}

	/**
	 * Starts the embedded HTTP server bound to {@code 127.0.0.1} on a free port.
	 *
	 * @return running {@link LocalDemoServer}
	 * @throws IOException if the socket cannot be bound
	 */
	public static LocalDemoServer start() throws IOException {
		HttpServer httpServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		httpServer.createContext("/", LocalDemoServer::handleRequest);
		httpServer.start();
		return new LocalDemoServer(httpServer);
	}

	/**
	 * Returns the base URL of the running demo server (e.g., {@code http://127.0.0.1:54321}).
	 *
	 * @return base HTTP URL without trailing slash
	 */
	public String getBaseUrl() {
		return "http://127.0.0.1:" + server.getAddress().getPort();
	}

	private static void handleRequest(HttpExchange exchange) throws IOException {
		String reqPath = exchange.getRequestURI().getPath();
		if (reqPath == null || "/".equals(reqPath)) {
			reqPath = "/index.html";
		}
		if (reqPath.contains("..")) {
			sendResponse(exchange, 400, "text/plain", "Bad Request".getBytes(StandardCharsets.UTF_8));
			return;
		}
		String resourcePath = "demo-site" + reqPath;
		try (InputStream is = LocalDemoServer.class.getClassLoader().getResourceAsStream(resourcePath)) {
			if (is == null) {
				sendResponse(exchange, 404, "text/plain", "Not Found".getBytes(StandardCharsets.UTF_8));
				return;
			}
			byte[] content = is.readAllBytes();
			sendResponse(exchange, 200, "text/html; charset=UTF-8", content);
		}
	}

	private static void sendResponse(HttpExchange exchange, int status, String contentType, byte[] body)
			throws IOException {
		exchange.getResponseHeaders().set("Content-Type", contentType);
		exchange.sendResponseHeaders(status, body.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(body);
		}
	}

	@Override
	public void close() {
		server.stop(0);
	}
}
