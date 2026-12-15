param([Parameter(Mandatory = $true)][string]$Text)

# Saves the desktop link to current-link.txt in this repo so the Blue OS app can find it.
# Needs GH_TOKEN and GITHUB_REPOSITORY in the environment (the workflow sets both).
$repo = $env:GITHUB_REPOSITORY
$path = "repos/$repo/contents/current-link.txt"
$b64 = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($Text))

$sha = gh api $path --jq .sha 2>$null
if ($LASTEXITCODE -ne 0) { $sha = $null }

if ($sha) {
    gh api -X PUT $path -f message="Update desktop link" -f content=$b64 -f sha=$sha | Out-Null
} else {
    gh api -X PUT $path -f message="Update desktop link" -f content=$b64 | Out-Null
}
if ($LASTEXITCODE -ne 0) { Write-Host "Could not save the link to the repo. The app will not find it, but you can paste it in." }
