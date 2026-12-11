#!/usr/bin/env bash
set -euo pipefail

frontend_url="${FRONTEND_URL:-http://localhost}"
backend_url="${BACKEND_URL:-http://localhost:5000/api/books/robots.txt}"

check_http() {
    local service="$1"
    local url="$2"
    local attempt

    for ((attempt = 1; attempt <= 20; attempt++)); do
        if curl --connect-timeout 2 --max-time 5 --fail --silent "$url" --output /dev/null; then
            printf '%s HTTP check passed: %s\n' "$service" "$url"
            return
        fi
        sleep 2
    done

    printf '%s did not become available within 40 seconds: %s\n' "$service" "$url" >&2
    curl --connect-timeout 2 --max-time 5 --fail --silent --show-error "$url" --output /dev/null
}

check_http Frontend "$frontend_url"
check_http Backend "$backend_url"
