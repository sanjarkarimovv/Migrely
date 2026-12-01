#!/usr/bin/env python3
"""Prints the test counts of an .xcresult bundle; exits 1 unless every test passed and at least one ran."""
import json
import subprocess
import sys

summary = json.loads(subprocess.run(
    ["xcrun", "xcresulttool", "get", "test-results", "summary", "--path", sys.argv[1], "--format", "json"],
    capture_output=True, text=True, check=True,
).stdout)
passed, failed = summary["passedTests"], summary["failedTests"]
skipped, total, result = summary["skippedTests"], summary["totalTestCount"], summary["result"]
print(f"iOS tests: {passed} passed, {failed} failed, {skipped} skipped ({total} total), result {result}")
for failure in summary.get("testFailures", []):
    print(f"  FAILED {failure.get('testIdentifierString', '?')}: {failure.get('failureText', '')}")
sys.exit(0 if result == "Passed" and failed == 0 and passed > 0 else 1)
