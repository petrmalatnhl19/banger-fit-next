"""Require execution evidence for all synthetic Android security tests."""
import ast
import os
from pathlib import Path
import xml.etree.ElementTree as ET

root = Path("core/data/build/outputs/androidTest-results/connected")
expected = {
    "BackupPickerCandidateTest": {
        "systemPickerCancellationLeavesNoSelectionOrNewPersistedGrant",
        "selectedBackupLosesAccessAfterReadGrantRelease",
        "documentReferenceWithoutReadGrantIsRejected",
    },
    "EncryptedJournalCandidateTest": {
        "encryptedRoundTripAndWrongKeyPreserveRecords", "nativeIdentityAndPageIntegrity",
    },
    "KeystoreEnvelopeCandidateTest": {
        "randomNonceRoundTripAndAuthenticatedContext", "wrongAndMissingKeyDoNotRegenerate",
        "atomicEnvelopeRoundTripAndFailedWritePreserveKey", "strictEnvelopeRejectsTruncationTrailingDataAndUnknownVersion",
    },
    "KeyLifecycleDecisionCandidateTest": {
        "onlyTwoCompleteStatesAreEligibleAcrossAllCombinations", "completeStatesDoNotConfuseCreationAndOpen",
    },
    "KeyLifecycleCoordinatorCandidateTest": {
        "interruptedInitializationNeverRegeneratesOrOpensPartialState",
        "explicitFirstInitializationThenExistingOpenDoesNotCreateAgain",
        "readyMarkerCommittedBeforeInterruptedAcknowledgmentAllowsExistingOnly",
    },
    "JournalCrossProcessCandidateTest": {
        "remoteProcessExcludesLocalWriterAndDeathReleasesLock",
        "remoteDeathAfterDurablePendingMarkerBlocksNewKeyAndDatabase",
        "remoteDeathAfterWrappingKeyPreservesEnvelopeAndBlocksInitialization",
        "remoteDeathAfterReadyMarkerReopensExistingVerifiedDatabase",
        "remoteDeathPreservesAuthenticatedRecoveryIntent",
        "remoteDeathDuringAuthenticatedWritePreservesEvidence",
        "remoteInterruptedJournalBlocksExistingDatabaseWrite",
    },
    "JournalExclusiveLockCandidateTest": {
        "competingWriterIsRejectedAndLaterObtainsLock", "callbackFailureReleasesLockWithoutRemovingFile",
        "nestedWriterRejectedBeforeOpeningAnotherDescriptor",
    },
    "JournalFileStateCandidateTest": {
        "absentAndOrphanAndMainArtifactsAreDistinct", "missingParentOrWrongObjectTypesAreUnknownNotFresh",
    },
    "JournalIntegratedBackendCandidateTest": {
        "explicitInitializationAndRestartPreserveSyntheticRecord",
        "missingSyntheticKeystoreAliasBlocksRecreationAndPreservesFiles",
        "interruptedPendingMarkerBlocksAutomaticRetry",
        "damagedHeaderAndPageAreRejectedWithoutChangingEvidence",
        "unexpectedWalIsPreservedBeforeAnyDatabaseOpen",
        "missingAfterSuccessfulPreflightDoesNotRecreate",
        "existingVersionZeroIsNeverTreatedAsFreshDatabase",
        "nativeWritableCorruptionHandlerPreservesMalformedSchema",
        "ordinarySqlErrorDoesNotTriggerRecoveryOrLoseRecords",
    },
    "JournalAuthenticationKeyCandidateTest": {"dedicatedKeyAuthenticatesAndRejectsTampering"},
    "JournalPersistentCandidateTest": {
        "persistentJournalRejectsUnauthorizedAndDamagedState",
        "authenticatedCompleteJournalWithoutIndependentAnchorHoldsRetirement",
    },
    "JournalFreshKeyRestoreCandidateTest": {
        "logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource",
        "portableRowAuthenticatesBeforeCreationAndReopensWithLocalKey",
        "androidPortableExportRestoresRoomRowAndPreservesSource",
        "priorAndroidRunExportRestoresWithoutSourceKeystore",
        "fileTransferRejectsIncompleteCopiesBeforeFreshRestore",
        "downloadsProviderRejectsPartialAndDeletedThenRestoresComplete",
        "remoteCopyDeathPreservesPartialAndAllowsFreshRetry",
        "revokedGrantDuringSegmentedImportPreservesExistingDatabase",
        "reselectedBackupRestoresFreshlyAfterReadGrantLoss",
        "reliablePipeFailureBlocksRestoreUntilFreshRead",
        "providerDeathDuringReadPreservesDatabaseAndAllowsRetry",
    },
    "PortableBackupEnvelopeCandidateTest": {
        "pythonPortableFixturesAuthenticateOnAndroidAndRejectTampering",
    },
    "JournalGenerationSwitchCandidateTest": {
        "atomicGenerationSwitchRetainsBothEncryptedDatabasesAndHoldsWrites",
        "remoteDeathAfterPointerSwitchPreservesBothSlotsAndIntent",
        "reopenedCompletedRecoveryRejectsPolicyDrift",
        "remoteDeathAfterResetAndPolicyDriftPreventCompletion",
        "remoteDeathDuringPolicyResetBlocksWritesUntilReview",
        "remoteDeathAfterSwitchedJournalPreservesBothSlotsAndBlocksWrites",
        "completedTwoSlotRecoveryRequiresAnchorAndAdmitsOnlyReplacement",
    },
    "JournalTransactionAdmissionCandidateTest": {
        "staleUnknownAndDuplicateWritesPreserveCommittedRow",
        "authenticatedCompleteJournalWithoutIndependentAnchorDeniesDatabaseWrite",
        "stagedJournalIoFailurePreservesExistingDatabaseAndDeniesWrite",
    },
    "JournalEnvelopeStoreCandidateTest": {
        "freshEnvelopeAuthenticatesAndCannotBeReplaced", "corruptAndPartialEnvelopeEvidenceIsPreserved",
    },
    "JournalInitializationMarkerCandidateTest": {
        "markerTransitionsAreDurableAcrossNewInstancesAndCannotRegress",
        "malformedAndRecoveryArtifactsArePreservedWithoutAutomaticRepair",
    },
}

def room_names():
    path = Path(__file__).resolve().parents[1] / "quality/room_test_evidence.py"
    tree = ast.parse(path.read_text(encoding="utf-8"))
    assignments = [node.value for node in tree.body if isinstance(node, ast.Assign)
                   and any(isinstance(t, ast.Name) and t.id == "expected" for t in node.targets)]
    if len(assignments) != 1:
        raise ValueError("Missing or ambiguous Room manifest")
    names = ast.literal_eval(assignments[0])
    if not isinstance(names, set) or not names:
        raise ValueError("Invalid Room manifest")
    return names


def verify_report(report, required):
    document = ET.parse(report).getroot()
    if document.tag != "testsuites":
        raise ValueError("Unexpected Android result format")
    cases = list(document.iter("testcase"))
    for suite in [document, *document.iter("testsuite")]:
        if suite.get("tests") != str(sum(1 for _ in suite.iter("testcase"))):
            raise ValueError("Inconsistent Android test count")
        if any(suite.get(field) != "0" for field in ("failures", "errors", "skipped")):
            raise ValueError("Missing or unsuccessful Android result counters")
    if any(node.tag in {"failure", "error", "skipped"} for node in document.iter()):
        raise ValueError("Android test failed or skipped")
    identities = {(case.get("classname"), case.get("name")) for case in cases}
    if len(cases) != len(identities) or identities != required:
        raise ValueError("Duplicate, missing or unexpected Android test identity")


def verify_directory(directory, *, inventory=False):
    matrix = {**expected, "RoomJournalRepositoryTest": room_names()}
    if inventory:
        matrix["InitialReservationTest"] = {"reservationSurvivesRestart"}
        matrix["JournalRepositoryAccessTest"] = {
            "deniedAccessDiffersFromEmptyMissingAndDuplicate",
            "changedGenerationRollsBackInsertAndDelete",
            "cancelledDeletePreservesCommittedActivity",
        }
        matrix["JournalInventoryCandidateTest"] = {
            "remoteLockBlocksInventoryUntilPeerDeath",
            "missingAndBusyLockLeaveStorageUnchanged",
            "existingAliasAndRecoveryArtifactsSurviveInventory",
        }
    required = {("cz.banger.fit.data." + cls, test) for cls, tests in matrix.items() for test in tests}
    reports = list(directory.rglob("TEST-*.xml"))
    if not reports:
        raise ValueError("Missing Android reports")
    # Require each device's own complete matrix. Never combine partial runs.
    for report in reports:
        verify_report(report, required)
    for cls, names in matrix.items():
        print(f"{cls} Android tests executed successfully: {len(names)}")


if __name__ == "__main__":
    verify_directory(root, inventory=os.environ.get("STUDY_ABI") == "x86_64")

