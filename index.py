"""Verify a signed, single ARM64 APK and write the exact Vivy device index."""
import hashlib, json, os, re, subprocess, sys, zipfile
from pathlib import Path

apk = Path(sys.argv[1])
tools = Path(os.environ["ANDROID_HOME"]) / "build-tools/36.0.0"
def output(*args):
    return subprocess.check_output(args, text=True)
def require(condition, message):
    if not condition:
        raise SystemExit(message)

cert = output(tools/"apksigner","verify","--print-certs",apk)
pins = re.findall(r"Signer #\d+ certificate SHA-256 digest: ([0-9a-f]{64})",cert)
require(len(pins)==1 and "cn=android debug" not in cert.lower(),"Wrong signer")
require(pins[0] == os.environ["EXPECTED_SIGNER"],"Unapproved signer")
info = output(tools/"aapt","dump","badging",apk)
match = re.search(r"package: name='app.vivy.godot' versionCode='([1-9][0-9]*)' versionName='1.0.0'",info)
require(match and "application-debuggable" not in info and "native-code: 'arm64-v8a'" in info,"Wrong APK")
manifest = output(tools/"aapt","dump","xmltree",apk,"AndroidManifest.xml")
require(all(manifest.count(k)==2 for k in ['"app.vivy.id"', '"app.vivy.action.OPEN_V1"', '"godot"']),"Check Vivy entry")
with zipfile.ZipFile(apk) as archive:
    for name in ("libgodot_android.so","libc++_shared.so"):
        require(archive.getinfo("lib/arm64-v8a/"+name).file_size>0, name)
revision = int(match[1])
size = apk.stat().st_size
require(size <= 128*1024*1024, "Over Vivy download limit")
require(apk.name == f"GodotStudio-1.0.0-{revision}.apk", "Unexpected asset name")
index = dict(id="godot",hostApi=1,runtime="device",package="app.vivy.godot",
    versionCode=revision,signerSha256=pins[0],sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),
    bytes=size,tag=f"godot-1.0.0-{revision}",asset=apk.name)
output_path = Path(sys.argv[2]) if len(sys.argv) == 3 else Path("application/skills/godot/skill.json")
output_path.write_text(json.dumps(index,indent=2)+"\n")
print(json.dumps(index))
