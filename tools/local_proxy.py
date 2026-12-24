#!/usr/bin/env python3
"""Local forwarding proxy for Java-based build tools.

The build VM's egress proxy requires preemptive Basic authentication on
CONNECT requests. curl and Python send it, but Java (Gradle, sdkmanager)
waits for a 407 challenge that never arrives, so connections reset.

This tiny proxy listens on 127.0.0.1:18080 without authentication and
forwards CONNECT tunnels to the upstream proxy with the credentials from
the https_proxy environment variable. Point Gradle at it with:

    systemProp.https.proxyHost=127.0.0.1
    systemProp.https.proxyPort=18080
    systemProp.http.proxyHost=127.0.0.1
    systemProp.http.proxyPort=18080
"""

import base64
import os
import select
import socket
import socketserver
import sys
from urllib.parse import unquote, urlparse

LISTEN_HOST = "127.0.0.1"
LISTEN_PORT = 18080


def upstream():
    raw = os.environ.get("https_proxy") or os.environ.get("HTTPS_PROXY")
    if not raw:
        sys.exit("https_proxy is not set")
    url = urlparse(raw)
    auth = ""
    if url.username:
        credentials = f"{unquote(url.username)}:{unquote(url.password or '')}"
        auth = base64.b64encode(credentials.encode()).decode()
    return url.hostname, url.port or 3128, auth


UPSTREAM_HOST, UPSTREAM_PORT, UPSTREAM_AUTH = upstream()


def relay(left: socket.socket, right: socket.socket) -> None:
    sockets = [left, right]
    while True:
        readable, _, _ = select.select(sockets, [], [], 120)
        if not readable:
            return
        for source in readable:
            data = source.recv(65536)
            if not data:
                return
            target = right if source is left else left
            target.sendall(data)


class Handler(socketserver.BaseRequestHandler):
    def handle(self) -> None:
        try:
            self._handle()
        except Exception as error:  # keep the proxy alive, log the cause
            print(f"proxy error: {error!r}", flush=True)

    def _handle(self) -> None:
        request = b""
        while b"\r\n\r\n" not in request and len(request) < 65536:
            chunk = self.request.recv(4096)
            if not chunk:
                return
            request += chunk
        head, _, rest = request.partition(b"\r\n\r\n")
        lines = head.split(b"\r\n")
        if not lines:
            return
        method, target, _version = lines[0].decode("latin1").split(" ", 2)
        print(f"{method} {target}", flush=True)

        upstream_sock = socket.create_connection(
            (UPSTREAM_HOST, UPSTREAM_PORT), timeout=30
        )
        try:
            if method.upper() == "CONNECT":
                connect = (
                    f"CONNECT {target} HTTP/1.1\r\n"
                    f"Host: {target}\r\n"
                    f"Proxy-Authorization: Basic {UPSTREAM_AUTH}\r\n"
                    "Proxy-Connection: keep-alive\r\n\r\n"
                )
                upstream_sock.sendall(connect.encode())
                response = b""
                while b"\r\n\r\n" not in response:
                    chunk = upstream_sock.recv(4096)
                    if not chunk:
                        return
                    response += chunk
                status_line = response.split(b"\r\n", 1)[0]
                if b" 200 " not in status_line:
                    self.request.sendall(response)
                    return
                self.request.sendall(
                    b"HTTP/1.1 200 Connection Established\r\n\r\n"
                )
                leftover = response.partition(b"\r\n\r\n")[2]
                if leftover:
                    self.request.sendall(leftover)
                if rest:
                    upstream_sock.sendall(rest)
                relay(self.request, upstream_sock)
            else:
                # Plain HTTP: forward the request with proxy auth added.
                forwarded = [lines[0]]
                for line in lines[1:]:
                    if line.lower().startswith(b"proxy-authorization:"):
                        continue
                    forwarded.append(line)
                forwarded.append(
                    f"Proxy-Authorization: Basic {UPSTREAM_AUTH}".encode()
                )
                upstream_sock.sendall(b"\r\n".join(forwarded) + b"\r\n\r\n" + rest)
                relay(self.request, upstream_sock)
        finally:
            upstream_sock.close()


class Server(socketserver.ThreadingMixIn, socketserver.TCPServer):
    allow_reuse_address = True
    daemon_threads = True


if __name__ == "__main__":
    with Server((LISTEN_HOST, LISTEN_PORT), Handler) as server:
        print(f"local proxy listening on {LISTEN_HOST}:{LISTEN_PORT}", flush=True)
        server.serve_forever()
