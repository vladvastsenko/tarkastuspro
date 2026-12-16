#!/usr/bin/env bash
set -euo pipefail
api=$1
opts=(-PofflinePreview=true -PpremiumCheckout=false -PproductionAds=false)
classes=fi.vladi.valvontapoytakirja.ProPdfActionsAndroidTest
if (( api < 29 )); then
  gradle :app:installDebug --no-daemon "${opts[@]}"
  adb shell pm grant fi.vladi.tarkastuspro android.permission.READ_EXTERNAL_STORAGE
  adb shell pm grant fi.vladi.tarkastuspro android.permission.WRITE_EXTERNAL_STORAGE
  adb shell am force-stop fi.vladi.tarkastuspro
else
  classes+=,fi.vladi.valvontapoytakirja.FireReportAndroidTest,fi.vladi.valvontapoytakirja.MoistureReportAndroidTest,fi.vladi.valvontapoytakirja.CustomPdfExportTest
fi
gradle :app:connectedDebugAndroidTest --no-daemon "${opts[@]}" "-Pandroid.testInstrumentationRunnerArguments.class=$classes"
