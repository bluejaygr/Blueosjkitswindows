#!/bin/bash
# Saves the desktop link to current-link.txt in this repo so the Blue OS app can find it.
# Needs GH_TOKEN and GITHUB_REPOSITORY in the environment (the workflow sets both).
text="$1"
path="repos/$GITHUB_REPOSITORY/contents/current-link.txt"
b64=$(printf '%s' "$text" | base64 | tr -d '\n')
sha=$(gh api "$path" --jq .sha 2>/dev/null || true)
if [ -n "$sha" ]; then
  gh api -X PUT "$path" -f message="Update desktop link" -f content="$b64" -f sha="$sha" > /dev/null
else
  gh api -X PUT "$path" -f message="Update desktop link" -f content="$b64" > /dev/null
fi || echo "Could not save the link to the repo. The app will not find it, but you can paste it in."
