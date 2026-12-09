#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

REPO_URL="https://github.com/Yahyaaliktk/player.git"
BRANCH="main"

if ! command -v pkg >/dev/null 2>&1; then
  echo "Run this script inside Termux on Android."
  exit 1
fi

pkg install -y git gh

if ! gh auth status -h github.com >/dev/null 2>&1; then
  echo "GitHub device login will open now. Complete it in your browser."
  gh auth login -h github.com -p https -w
fi

gh auth setup-git

GH_LOGIN="$(gh api user --jq .login)"
GH_USER_ID="$(gh api user --jq .id)"
git config user.name "$GH_LOGIN"
git config user.email "${GH_USER_ID}+${GH_LOGIN}@users.noreply.github.com"

if ! git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  git init -b "$BRANCH"
fi

if ! git remote get-url origin >/dev/null 2>&1; then
  git remote add origin "$REPO_URL"
else
  CURRENT_REMOTE="$(git remote get-url origin)"
  if [ "$CURRENT_REMOTE" != "$REPO_URL" ]; then
    echo "Refusing to push: origin is $CURRENT_REMOTE, expected $REPO_URL"
    exit 1
  fi
fi

if [ "$(git branch --show-current)" != "$BRANCH" ]; then
  git switch -c "$BRANCH"
fi

if [ -n "$(git status --porcelain)" ]; then
  git add -A
  git commit -m "chore: prepare Android project for cloud CI"
fi

echo "Checking the remote main branch..."
REMOTE_MAIN="$(git ls-remote --heads origin "$BRANCH" | awk '{print $1}')"
if [ -n "$REMOTE_MAIN" ]; then
  echo "Remote main is not empty ($REMOTE_MAIN). Refusing a potentially destructive push."
  echo "Inspect the remote history and merge it manually before publishing."
  exit 1
fi

git push -u origin "$BRANCH"
echo "Published. Check GitHub Actions: https://github.com/Yahyaaliktk/player/actions"
