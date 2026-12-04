# ObsidrelAPI 1.1.0 release preparation

Additive platform contract, API level 1, VisualUiService revision 6. No API removal, package rename or new dependency. The corresponding Core candidate is AntzBR/Obsidrel feat/ui-consolidation at 3d553139887ccab12e9610b8aba92a9ace1520d6: all 104 public Java files were compared before this metadata/Javadoc patch (102 identical, two comment/import-order differences). Synchronize ObsidrelApiVersion.VERSION and the updated public Javadocs in Core before its own release; keep the Core version independent. UltimateClans uses an optional reflective service bridge and runtime revision checks; no API classes should be bundled.

## Before publishing

1. Approve the non-publishing Validate Obsidrel API workflow on the exact PR head. It verifies the binary, sources, Javadoc and flattened POM using Java 21, no signing or deploy.
2. Merge to main and verify the main CI. Confirm the version has not been published to Maven Central, repo.obsidrel.com or R2.
3. Create the new numeric tag 1.1.0 on the approved main commit (not on an old candidate). The release workflow checks tag/POM equality and main ancestry before signing/upload.
4. Confirm the release workflow, then approve the Central Portal deployment if required (autoPublish=false remains unchanged). Check Maven Central availability after publication, the optional self-hosted Maven job, GitHub release and R2 version manifest/hash. Do not retag or overwrite a partially published version.
5. Continue to Core and UltimateClans acceptance. API compilation alone does not certify client renderer behavior or backward compatibility at runtime.

The API is compile-time only. The older Core can still supply the existing level-1 contracts; new services need the matching Core and runtime capability checks. No version of Core is released by this PR.
