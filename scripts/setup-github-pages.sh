#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT_DIR}"

log() {
	printf '\033[1;36m[gh-pages-setup]\033[0m %s\n' "$*"
}

warn() {
	printf '\033[1;33m[gh-pages-setup]\033[0m %s\n' "$*"
}

err() {
	printf '\033[1;31m[gh-pages-setup]\033[0m %s\n' "$*" >&2
}

# 1. Ensure GitHub CLI (gh) is installed on Garuda / Arch Linux
if ! command -v gh >/dev/null 2>&1; then
	log "GitHub CLI (gh) is not installed. Installing 'github-cli' via pacman..."
	if command -v pacman >/dev/null 2>&1; then
		sudo pacman -S --needed github-cli
	elif command -v paru >/dev/null 2>&1; then
		paru -S --needed github-cli
	else
		err "Could not find pacman or paru to install github-cli."
		exit 1
	fi
fi

log "Using $(gh --version | head -n 1)"

# 2. Ensure user is authenticated with GitHub CLI
if ! gh auth status >/dev/null 2>&1; then
	log "Authenticating with GitHub CLI..."
	gh auth login
fi

# 3. Ensure git repository has an initial commit
CURRENT_BRANCH="$(git symbolic-ref --short HEAD 2>/dev/null || echo "main")"
if ! git rev-parse --verify HEAD >/dev/null 2>&1; then
	log "No commits found yet. Staging files and creating initial commit..."
	git add .
	git commit -m "Initial commit: CompanyDoc Production RAG + TanStack frontend"
fi

# 4. Create or detect GitHub remote repository
if ! git remote get-url origin >/dev/null 2>&1; then
	REPO_NAME="$(basename "${ROOT_DIR}")"
	log "No 'origin' remote found. Creating GitHub repository '${REPO_NAME}' via gh..."
	gh repo create "${REPO_NAME}" --source=. --remote=origin --public --push
else
	log "Pushing '${CURRENT_BRANCH}' to origin..."
	git push -u origin "${CURRENT_BRANCH}"
fi

# 5. Extract owner/repo from origin URL via gh
REPO_NWO="$(gh repo view --json nameWithOwner -q '.nameWithOwner')"
log "Target repository: ${REPO_NWO}"

# 6. Enable GitHub Pages with GitHub Actions workflow source
log "Configuring GitHub Pages to deploy from GitHub Actions workflow..."
if gh api "repos/${REPO_NWO}/pages" >/dev/null 2>&1; then
	gh api --method PUT "repos/${REPO_NWO}/pages" -f build_type=workflow >/dev/null
else
	gh api --method POST "repos/${REPO_NWO}/pages" -f build_type=workflow >/dev/null
fi

# 7. Trigger deploy-pages.yml if not already triggered by push
log "Triggering 'Deploy Frontend to GitHub Pages' workflow..."
gh workflow run deploy-pages.yml --ref "${CURRENT_BRANCH}" || warn "Workflow may already be running from push."

PAGES_URL="$(gh api "repos/${REPO_NWO}/pages" -q '.html_url' 2>/dev/null || true)"
log "============================================================"
log "  GitHub Pages setup complete!"
if [[ -n "${PAGES_URL}" ]]; then
	log "  Pages URL : ${PAGES_URL}"
fi
log "  Check run : gh run list --workflow=deploy-pages.yml"
log "============================================================"
