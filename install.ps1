# Installs or updates Create: Convergence, Progression Rework, for Prism Launcher on Windows.
# Run it again to update. Your worlds, keys and video settings stay.
& {
$ErrorActionPreference = 'Stop'
$repo   = 'https://github.com/magicdongson/create-convergence.git'
$branch = 'convergence-progression-rework'
$name   = 'Create Convergence Progression Rework'
function Say($t) { Write-Host "`n$t" -ForegroundColor Cyan }
function Update-Path { $env:Path = @([Environment]::GetEnvironmentVariable('Path','Machine'), [Environment]::GetEnvironmentVariable('Path','User'), $env:Path) -join ';' }
function Install-App($id, $what) {
    if (-not (Get-Command winget -ErrorAction Ignore)) { throw "$what is missing. Please install it, then run this again." }
    Say "Installing $what (it is needed for the setup)"
    winget install --id $id -e --source winget | Out-Host
    Update-Path
}
function Find-Python {
    foreach ($c in @(@('py','-3'), @('python'), @('python3'))) {
        if (-not (Get-Command $c[0] -ErrorAction Ignore)) { continue }
        $rest = @($c | Select-Object -Skip 1)
        try { $ErrorActionPreference = 'Continue'; $ok = & $c[0] @rest -c "import sys; print(sys.version_info >= (3, 11))" 2>$null } catch { $ok = '' } finally { $ErrorActionPreference = 'Stop' }
        if ("$ok".Trim() -eq 'True') { return ,$c }
    }
}
function Invoke-Git { $ErrorActionPreference = 'Continue'; & git @args 2>&1 | ForEach-Object { "$_" } | Out-Host; if ($LASTEXITCODE) { throw "git could not finish: git $args" } }

if (Get-Process java, javaw -ErrorAction Ignore | Where-Object { $_.MainWindowTitle -like 'Minecraft*' }) { throw 'Please close Minecraft first, then run this again.' }

# Prism's data folder, and its instances folder if it was moved
$prism = if ($env:PRISM_DATA) { $env:PRISM_DATA } else {
    @("$env:APPDATA\PrismLauncher", "$env:USERPROFILE\scoop\persist\prismlauncher") | Where-Object { Test-Path "$_\prismlauncher.cfg" } | Select-Object -First 1 }
if (-not $prism) { throw 'Prism Launcher was not found. Install it from prismlauncher.org, open it once and sign in, then run this again.' }
$instances = Join-Path $prism 'instances'
$line = Get-Content "$prism\prismlauncher.cfg" -ErrorAction Ignore | Where-Object { $_ -like 'InstanceDir=*' } | Select-Object -First 1
if ($line) { $d = $line.Substring(12).Trim('"').Replace('\\','\'); if ($d) { $instances = if ([IO.Path]::IsPathRooted($d)) { $d } else { Join-Path $prism $d } } }
$env:PRISM_DATA = $prism
New-Item -ItemType Directory -Force $instances | Out-Null
$dir = Join-Path $instances $name

if (-not (Get-Command git -ErrorAction Ignore)) { Install-App 'Git.Git' 'Git' }
$py = Find-Python
if (-not $py) { Install-App 'Python.Python.3.13' 'Python'; $py = Find-Python }
if (-not $py) { throw 'Python was installed, but this window does not see it yet. Close it, open a new one and run the command again.' }

if (Test-Path "$dir\.git") {
    Say 'Updating the pack'
    $opt = "$dir\minecraft\options.txt"; $keep = $null
    if (Test-Path $opt) { $keep = [IO.File]::ReadAllBytes($opt) }
    Invoke-Git -C $dir fetch --depth 1 origin $branch
    # settings files the game rewrote are put aside, not lost: "git stash list" shows them
    Invoke-Git -C $dir -c user.name=player -c user.email=player@localhost stash push -q
    Invoke-Git -C $dir reset -q --hard FETCH_HEAD
    if ($keep) { [IO.File]::WriteAllBytes($opt, $keep) }
} elseif (Test-Path $dir) { throw "There is already a folder without this pack's data: $dir  Rename it, then run this again."
} else {
    Say 'Downloading the pack'
    Invoke-Git clone --depth 1 --branch $branch -c core.autocrlf=false -c core.longpaths=true $repo $dir
}
if (-not (Test-Path "$dir\instance.cfg")) {
    $t = [IO.File]::ReadAllText("$dir\instance.portable.cfg")
    $t = $t -replace '(?m)^name=.*$', "name=$name" -replace '(?m)^uuid=.*$', ('uuid=' + [guid]::NewGuid().ToString('N'))
    [IO.File]::WriteAllText("$dir\instance.cfg", $t)
}
Say 'Downloading the mods and textures (about 1 GB the first time)'
$ErrorActionPreference = 'Continue'
$rest = @($py | Select-Object -Skip 1)
& $py[0] @rest "$dir\tools\setup.py"
if ($LASTEXITCODE -eq 3) { throw 'One file is missing, and only you may download it (see just above). Save it in your Downloads folder, then run the same command again: it finds the file and finishes.' }
if ($LASTEXITCODE) { throw 'Not everything could be downloaded. Read the messages above, then run the same command again: it only gets what is missing.' }
Say "Done. Restart Prism Launcher and start `"$name`"."
}
