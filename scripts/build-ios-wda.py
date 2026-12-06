#!/usr/bin/env python3
"""Build and sign real-device WDA using the repository's private local config."""

import os
from pathlib import Path
import subprocess


def main():
    root = Path(__file__).resolve().parents[1]
    config = {}
    for line in (root / "src/test/resources/config.properties").read_text().splitlines():
        if "=" in line and not line.lstrip().startswith(("#", "!")):
            key, value = line.split("=", 1)
            config[key.strip()] = value.strip()

    required = ("iosUdid", "iosXcodeOrgId", "iosXcodeSigningId",
                "iosUpdatedWDABundleId", "iosDerivedDataPath")
    missing = [key for key in required if not config.get(key)]
    if missing:
        raise SystemExit("Missing config properties: " + ", ".join(missing))

    appium_home = Path(os.environ.get("APPIUM_HOME", str(Path.home() / ".appium")))
    project = (appium_home / "node_modules/appium-xcuitest-driver/node_modules/"
               "appium-webdriveragent/WebDriverAgent.xcodeproj")
    if not project.exists():
        raise SystemExit("WDA project not found. Install the xcuitest driver or set APPIUM_HOME.")

    subprocess.run([
        "xcodebuild", "build-for-testing", "-project", str(project),
        "-scheme", "WebDriverAgentRunner", "-destination", "id=" + config["iosUdid"],
        "-derivedDataPath", config["iosDerivedDataPath"],
        "-allowProvisioningUpdates", "-allowProvisioningDeviceRegistration",
        "IPHONEOS_DEPLOYMENT_TARGET=" + config.get("iosWdaDeploymentTarget", "17.0"),
        "DEVELOPMENT_TEAM=" + config["iosXcodeOrgId"],
        "CODE_SIGN_IDENTITY=" + config["iosXcodeSigningId"],
        "CODE_SIGN_STYLE=Automatic",
        "PRODUCT_BUNDLE_IDENTIFIER=" + config["iosUpdatedWDABundleId"],
        "GCC_TREAT_WARNINGS_AS_ERRORS=0", "COMPILER_INDEX_STORE_ENABLE=NO",
    ], check=True)


if __name__ == "__main__":
    main()
