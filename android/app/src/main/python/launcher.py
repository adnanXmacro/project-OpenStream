"""OpenStream on-device launcher.

Starts, inside the app process:
  * the UNMODIFIED upstream backend (moviebox_api_server.app) on 127.0.0.1:8000
  * a tiny static file server for the bundled dashboard on 127.0.0.1:3000

Both are on the same host (127.0.0.1), so they are same-site and login cookies work.
Do not edit upstream files; configure it only through environment variables here.
"""
import functools
import http.server
import os
import threading

API_PORT = 8000
WEB_PORT = 3000

_started = False
_lock = threading.Lock()


class _QuietHandler(http.server.SimpleHTTPRequestHandler):
    def log_message(self, *args):  # keep logcat clean
        pass


def _serve_static(www_dir):
    handler = functools.partial(_QuietHandler, directory=www_dir)
    httpd = http.server.ThreadingHTTPServer(("127.0.0.1", WEB_PORT), handler)
    httpd.serve_forever()


def _serve_api():
    import uvicorn
    import moviebox_api_server as upstream  # upstream file, bundled unmodified

    config = uvicorn.Config(
        upstream.app,
        host="127.0.0.1",
        port=API_PORT,
        log_level="warning",
        loop="asyncio",
        http="h11",
    )
    uvicorn.Server(config).run()


def start(www_dir, data_dir):
    """Called from Kotlin. Returns immediately; servers run in daemon threads."""
    global _started
    with _lock:
        if _started:
            return
        _started = True

    os.makedirs(data_dir, exist_ok=True)
    os.chdir(data_dir)  # upstream writes local_history.json relative to cwd

    origins = f"http://127.0.0.1:{WEB_PORT},http://localhost:{WEB_PORT}"
    os.environ.setdefault("CORS_ORIGINS", origins)
    os.environ.setdefault("FRONTEND_URL", f"http://127.0.0.1:{WEB_PORT}")

    threading.Thread(target=_serve_static, args=(www_dir,), daemon=True).start()
    threading.Thread(target=_serve_api, daemon=True).start()
