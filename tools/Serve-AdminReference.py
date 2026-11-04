"""Serve exactly one original reference file, read-only and loopback-only."""
import argparse
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from urllib.parse import urlsplit

parser = argparse.ArgumentParser()
parser.add_argument('--file', required=True)
parser.add_argument('--port', type=int, default=8097)
args = parser.parse_args()
reference = Path(args.file).resolve(strict=True)


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if urlsplit(self.path).path != '/reference.html':
            self.send_error(404)
            return
        body = reference.read_bytes()
        self.send_response(200)
        self.send_header('Content-Type', 'text/html; charset=utf-8')
        self.send_header('Cache-Control', 'no-store')
        self.send_header('Content-Length', str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_POST(self):
        self.send_error(405)

    do_PUT = do_DELETE = do_POST

    def log_message(self, *_):
        pass


HTTPServer(('127.0.0.1', args.port), Handler).serve_forever()
