#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
FRONTEND_DIR="${ROOT_DIR}/frontend"
LOG_DIR="${ROOT_DIR}/.logs"

BACKEND_PORT="${BACKEND_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-3000}"
OLLAMA_URL="${OLLAMA_URL:-http://localhost:11434}"
EMBED_MODEL="${OLLAMA_EMBED_MODEL:-mxbai-embed-large}"

START_OLLAMA=true
PULL_MODEL=true
START_PGVECTOR=false

usage() {
	cat <<EOF
Usage: ./run-all.sh [options]

Starts all CompanyDoc Production RAG services together:
  1. Ollama server (${OLLAMA_URL}) + embedding model check (${EMBED_MODEL})
  2. Optional pgvector Docker container (--with-pgvector)
  3. Micronaut RAG backend (http://localhost:${BACKEND_PORT})
  4. TanStack React frontend (http://localhost:${FRONTEND_PORT})

Options:
  --no-ollama       Do not auto-start Ollama
  --skip-pull       Skip pulling ${EMBED_MODEL} if missing
  --with-pgvector   Start a local pgvector Docker container on port 5432
  -h, --help        Show this help message
EOF
}

while [[ $# -gt 0 ]]; do
	case "$1" in
		--no-ollama)
			START_OLLAMA=false
			shift
			;;
		--skip-pull)
			PULL_MODEL=false
			shift
			;;
		--with-pgvector)
			START_PGVECTOR=true
			shift
			;;
		-h|--help)
			usage
			exit 0
			;;
		*)
			echo "Unknown option: $1" >&2
			usage
			exit 1
			;;
	esac
done

mkdir -p "${LOG_DIR}"

OLLAMA_PID=""
BACKEND_PID=""
FRONTEND_PID=""
PGVECTOR_STARTED=false

log() {
	printf '\033[1;36m[run-all]\033[0m %s\n' "$*"
}

warn() {
	printf '\033[1;33m[run-all]\033[0m %s\n' "$*"
}

err() {
	printf '\033[1;31m[run-all]\033[0m %s\n' "$*" >&2
}

require_cmd() {
	if ! command -v "$1" >/dev/null 2>&1; then
		err "Missing required command: $1"
		exit 1
	fi
}

cleanup() {
	local exit_code=$?
	trap - INT TERM EXIT
	echo ""
	log "Shutting down services..."

	for pid in "${FRONTEND_PID}" "${BACKEND_PID}" "${OLLAMA_PID}"; do
		if [[ -n "${pid}" ]] && kill -0 "${pid}" 2>/dev/null; then
			# Kill process group if possible, fallback to PID
			kill -TERM -- "-${pid}" 2>/dev/null || kill -TERM "${pid}" 2>/dev/null || true
		fi
	done

	sleep 1

	for pid in "${FRONTEND_PID}" "${BACKEND_PID}" "${OLLAMA_PID}"; do
		if [[ -n "${pid}" ]] && kill -0 "${pid}" 2>/dev/null; then
			kill -KILL -- "-${pid}" 2>/dev/null || kill -KILL "${pid}" 2>/dev/null || true
		fi
	done

	if [[ "${PGVECTOR_STARTED}" == "true" ]] && command -v docker >/dev/null 2>&1; then
		log "Stopping pgvector container (rag-pgvector)..."
		docker stop rag-pgvector >/dev/null 2>&1 || true
	fi

	log "All services stopped."
	exit "${exit_code}"
}

trap cleanup INT TERM EXIT

require_cmd java
require_cmd node
require_cmd npm
require_cmd curl

# 1. Optional pgvector container
if [[ "${START_PGVECTOR}" == "true" ]]; then
	require_cmd docker
	if docker ps --format '{{.Names}}' | grep -qx 'rag-pgvector'; then
		log "pgvector container 'rag-pgvector' is already running."
	elif docker ps -a --format '{{.Names}}' | grep -qx 'rag-pgvector'; then
		log "Starting existing pgvector container 'rag-pgvector'..."
		docker start rag-pgvector >/dev/null
		PGVECTOR_STARTED=true
	else
		log "Creating and starting pgvector container 'rag-pgvector' on port 5432..."
		docker run -d \
			--name rag-pgvector \
			-e POSTGRES_DB=ragdb \
			-e POSTGRES_USER=postgres \
			-e POSTGRES_PASSWORD=postgres \
			-p 5432:5432 \
			pgvector/pgvector:pg16 >/dev/null
		PGVECTOR_STARTED=true
	fi
fi

# 2. Ollama service
if [[ "${START_OLLAMA}" == "true" ]]; then
	if curl -sf "${OLLAMA_URL}/api/tags" >/dev/null 2>&1; then
		log "Ollama is already running at ${OLLAMA_URL}."
	elif command -v ollama >/dev/null 2>&1; then
		log "Starting Ollama server..."
		setsid ollama serve >"${LOG_DIR}/ollama.log" 2>&1 &
		OLLAMA_PID=$!

		for _ in $(seq 1 30); do
			if curl -sf "${OLLAMA_URL}/api/tags" >/dev/null 2>&1; then
				break
			fi
			sleep 1
		done

		if ! curl -sf "${OLLAMA_URL}/api/tags" >/dev/null 2>&1; then
			warn "Ollama did not become ready in time; check ${LOG_DIR}/ollama.log"
		else
			log "Ollama is ready at ${OLLAMA_URL}."
		fi
	else
		warn "ollama not found in PATH — skipping Ollama startup."
	fi

	if [[ "${PULL_MODEL}" == "true" ]] && command -v ollama >/dev/null 2>&1; then
		if curl -sf "${OLLAMA_URL}/api/tags" >/dev/null 2>&1; then
			if ! ollama list 2>/dev/null | awk 'NR>1 {print $1}' | grep -q "^${EMBED_MODEL}"; then
				log "Pulling embedding model '${EMBED_MODEL}'..."
				ollama pull "${EMBED_MODEL}" || warn "Failed to pull ${EMBED_MODEL}; continuing anyway."
			else
				log "Embedding model '${EMBED_MODEL}' is present."
			fi
		fi
	fi
fi

# 3. Micronaut backend
log "Starting Micronaut RAG backend (port ${BACKEND_PORT})..."
(
	cd "${ROOT_DIR}"
	exec ./gradlew run --no-daemon
) >"${LOG_DIR}/backend.log" 2>&1 &
BACKEND_PID=$!

log "Waiting for backend health at http://localhost:${BACKEND_PORT}/api/health..."
BACKEND_READY=false
for _ in $(seq 1 90); do
	if ! kill -0 "${BACKEND_PID}" 2>/dev/null; then
		err "Backend process exited unexpectedly. Last 40 lines of ${LOG_DIR}/backend.log:"
		tail -n 40 "${LOG_DIR}/backend.log" >&2 || true
		exit 1
	fi
	if curl -sf "http://localhost:${BACKEND_PORT}/api/health" >/dev/null 2>&1; then
		BACKEND_READY=true
		break
	fi
	sleep 1
done

if [[ "${BACKEND_READY}" == "true" ]]; then
	log "Micronaut backend is healthy at http://localhost:${BACKEND_PORT}/api/health"
else
	warn "Backend did not respond to /api/health within 90s — check ${LOG_DIR}/backend.log (continuing to start frontend)."
fi

# 4. TanStack React frontend
if [[ ! -d "${FRONTEND_DIR}/node_modules" ]]; then
	log "Installing frontend dependencies..."
	(cd "${FRONTEND_DIR}" && npm install)
fi

log "Starting TanStack frontend (port ${FRONTEND_PORT})..."
(
	cd "${FRONTEND_DIR}"
	export VITE_RAG_BACKEND_URL="http://localhost:${BACKEND_PORT}"
	exec npm run dev -- --port "${FRONTEND_PORT}" --host 0.0.0.0
) >"${LOG_DIR}/frontend.log" 2>&1 &
FRONTEND_PID=$!

for _ in $(seq 1 30); do
	if ! kill -0 "${FRONTEND_PID}" 2>/dev/null; then
		err "Frontend process exited unexpectedly. Last 40 lines of ${LOG_DIR}/frontend.log:"
		tail -n 40 "${LOG_DIR}/frontend.log" >&2 || true
		exit 1
	fi
	if curl -sf "http://localhost:${FRONTEND_PORT}" >/dev/null 2>&1; then
		break
	fi
	sleep 1
done

echo ""
log "============================================================"
log "  All services are running!"
log "  Frontend UI : http://localhost:${FRONTEND_PORT}"
log "  Backend API : http://localhost:${BACKEND_PORT}/api/health"
if [[ "${START_OLLAMA}" == "true" ]]; then
	log "  Ollama API  : ${OLLAMA_URL}"
fi
log "  Logs        : ${LOG_DIR}/"
log "  Press Ctrl+C to stop all services."
log "============================================================"
echo ""

tail -n 20 -F "${LOG_DIR}/backend.log" "${LOG_DIR}/frontend.log" &
TAIL_PID=$!

# Keep waiting while either backend or frontend runs
while kill -0 "${BACKEND_PID}" 2>/dev/null && kill -0 "${FRONTEND_PID}" 2>/dev/null; do
	sleep 1
done

kill "${TAIL_PID}" 2>/dev/null || true
err "One of the services exited. Check logs in ${LOG_DIR}/."
exit 1
